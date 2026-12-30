package id.vchan.search;
import java.io.*;
import java.net.*;
import java.nio.charset.StandardCharsets;
import java.util.*;
import java.util.concurrent.*;

class Relay implements Closeable {
    final ServerSocket listener;
    final int tor;
    final Set<Socket> sockets=ConcurrentHashMap.newKeySet();
    final ExecutorService pool=Executors.newCachedThreadPool();
    final Semaphore slots=new Semaphore(64);
    final ScheduledExecutorService timer=Executors.newSingleThreadScheduledExecutor();
    final Map<Socket,StreamPair> streams=new ConcurrentHashMap<>();
    final long idleMillis;
    Relay(int port)throws IOException{this(port,180000);}
    Relay(int port,long idleMillis)throws IOException{
        this.idleMillis=idleMillis;
        tor=port;
        listener=new ServerSocket(0,64,InetAddress.getByName("127.0.0.1"));
        timer.scheduleWithFixedDelay(()->{
            for(StreamPair pair:streams.values()) if(System.nanoTime()-pair.last>TimeUnit.MILLISECONDS.toNanos(idleMillis)){
                drop(pair.client);drop(pair.remote);
            }
        },idleMillis/2,idleMillis/2,TimeUnit.MILLISECONDS);
        pool.execute(()->{
            while(!listener.isClosed())try{
                Socket c=listener.accept();
                if(!slots.tryAcquire()){error(c,"503 Service Unavailable");drop(c);continue;}
                sockets.add(c);
                try{pool.execute(()->serve(c));}catch(RejectedExecutionException e){drop(c);slots.release();}
            }catch(IOException ignored){break;}
        });
    }
    int port(){return listener.getLocalPort();}
    static boolean google(String host){
        return host.equalsIgnoreCase("google.com")||host.equalsIgnoreCase("www.google.com")||
            host.equalsIgnoreCase("images.google.com");
    }
    static String header(InputStream in)throws IOException{
        StringBuilder b=new StringBuilder();
        int tail=0;
        while(b.length()<32768){
            int n=in.read();if(n<0)throw new EOFException();
            b.append((char)n);tail=(tail<<8)|n;
            if(tail==0x0d0a0d0a)return b.toString();
        }
        throw new IOException();
    }
    static void send(Socket s,String data)throws IOException{
        s.getOutputStream().write(data.getBytes(StandardCharsets.ISO_8859_1));
    }
    static void error(Socket c,String reason){
        try{send(c,"HTTP/1.1 "+reason+"\r\nConnection: close\r\nContent-Length: 0\r\n\r\n");}
        catch(IOException ignored){}
    }
    void drop(Socket s){
        if(s==null)return;
        sockets.remove(s);
        try{s.close();}catch(IOException ignored){}
    }
    static final class StreamPair {
        final Socket client,remote;
        volatile long last=System.nanoTime();
        StreamPair(Socket c,Socket s){client=c;remote=s;}
        void pipe(Socket a,Socket b){
            try{
                byte[] buf=new byte[16384];int n;
                InputStream in=a.getInputStream();OutputStream out=b.getOutputStream();
                while((n=in.read(buf))!=-1){
                    last=System.nanoTime();
                    out.write(buf,0,n);
                }
                b.shutdownOutput();
            }catch(IOException ignored){try{b.close();}catch(IOException e){}}
        }
    }
    Socket dial(InetSocketAddress endpoint,int timeout)throws IOException{
        Socket s=new Socket(Proxy.NO_PROXY);
        sockets.add(s);
        try{
            if(listener.isClosed())throw new SocketException("stopped");
            s.connect(endpoint,timeout);
            return s;
        }catch(IOException|RuntimeException e){drop(s);throw e;}
    }
    Socket direct(InetAddress[] addresses,int port)throws IOException{
        // Try both IP families before retrying additional addresses in one family.
        List<InetAddress> candidates=new ArrayList<>();
        for(InetAddress address:addresses){
            if(address.isLoopbackAddress()||address.isAnyLocalAddress()||address.isMulticastAddress())continue;
            if(!candidates.isEmpty() && candidates.get(0).getClass()!=address.getClass()
                && (candidates.size()==1 || candidates.get(1).getClass()==candidates.get(0).getClass()))
                candidates.add(1,address);
            else candidates.add(address);
        }
        IOException failure=new ConnectException("No destination");
        long deadline=System.nanoTime()+TimeUnit.SECONDS.toNanos(15);
        for(int i=0;i<candidates.size();i++){
            long left=TimeUnit.NANOSECONDS.toMillis(deadline-System.nanoTime());
            if(left<=0 || listener.isClosed())break;
            int timeout=(int)Math.min(left,i+1<candidates.size()?2500:15000);
            try{return dial(new InetSocketAddress(candidates.get(i),port),timeout);}
            catch(IOException e){failure=e;}
        }
        throw failure;
    }
    void serve(Socket c){
        Socket s=null;
        boolean started=false;
        try{
            if(listener.isClosed())return;
            c.setSoTimeout(12000);
            String h=header(c.getInputStream());
            String[] first=h.substring(0,h.indexOf("\r\n")).split(" ");
            if(first.length!=3){error(c,"400 Bad Request");return;}
            boolean connect=first[0].equals("CONNECT");
            URI uri=new URI(connect?"https://"+first[1]:first[1]);
            String host=uri.getHost();
            if(host==null || uri.getUserInfo()!=null || (!connect && !"http".equals(uri.getScheme()))){
                error(c,"400 Bad Request");return;
            }
            int port=uri.getPort()<0?(connect?443:80):uri.getPort();
            if(port!=443 && port!=80 && port!=8443 && port!=8080){error(c,"403 Forbidden");return;}
            if(connect && google(host)){
                s=dial(new InetSocketAddress("127.0.0.1",tor),5000);
                s.setSoTimeout(40000);
                String dest=host+":"+port;
                send(s,"CONNECT "+dest+" HTTP/1.1\r\nHost: "+dest+"\r\n\r\n");
                if(!header(s.getInputStream()).matches("(?s)HTTP/1\\.[01] 200.*"))throw new IOException();
            }else{
                s=direct(InetAddress.getAllByName(host),port);
            }
            if(connect)send(c,"HTTP/1.1 200 Connection Established\r\n\r\n");
            else{
                String path=uri.getRawPath().isEmpty()?"/":uri.getRawPath();
                if(uri.getRawQuery()!=null)path+="?"+uri.getRawQuery();
                String headers=h.substring(h.indexOf("\r\n")+2).replaceAll("(?im)^(proxy-[^:]+|connection):[^\\r\\n]*\\r\\n","");
                send(s,first[0]+" "+path+" HTTP/1.1\r\nConnection: close\r\n"+headers);
            }
            started=true;
            c.setSoTimeout(0);s.setSoTimeout(0);
            StreamPair pair=new StreamPair(c,s);
            streams.put(c,pair);
            pool.execute(()->pair.pipe(c,pair.remote));
            pair.pipe(s,c);
        }catch(SocketTimeoutException e){if(!started)error(c,"504 Gateway Timeout");}
        catch(Exception e){if(!started)error(c,"502 Bad Gateway");}
        finally{streams.remove(c);drop(c);drop(s);slots.release();}
    }
    public void close(){
        try{listener.close();}catch(IOException ignored){}
        timer.shutdownNow();
        for(Socket socket:sockets)drop(socket);
        pool.shutdownNow();
    }
}
