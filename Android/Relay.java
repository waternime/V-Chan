package id.vchan.search;
import java.io.*;
import java.net.*;
import java.nio.charset.StandardCharsets;
import java.util.*;
import java.util.concurrent.*;

final class Relay implements Closeable {
    final ServerSocket listener;
    final int tor;
    final Set<Socket> sockets=ConcurrentHashMap.newKeySet();
    final ExecutorService pool=Executors.newCachedThreadPool();
    final Semaphore slots=new Semaphore(64);
    Relay(int port)throws IOException{
        tor=port;
        listener=new ServerSocket(0,64,InetAddress.getByName("127.0.0.1"));
        pool.execute(()->{
            while(!listener.isClosed())try{
                Socket c=listener.accept();
                if(!slots.tryAcquire()){c.close();continue;}
                sockets.add(c);
                try{pool.execute(()->serve(c));}catch(RejectedExecutionException e){c.close();}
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
    static void pipe(Socket a,Socket b){
        try{
            byte[] buf=new byte[16384];int n;
            InputStream in=a.getInputStream();OutputStream out=b.getOutputStream();
            while((n=in.read(buf))!=-1)out.write(buf,0,n);
            b.shutdownOutput();
        }catch(IOException ignored){try{b.close();}catch(IOException e){}}
    }
    void serve(Socket c){
        Socket s=new Socket(Proxy.NO_PROXY);sockets.add(s);
        boolean started=false;
        try(Socket client=c;Socket upstream=s){
            if(listener.isClosed())return;
            c.setSoTimeout(12000);
            String h=header(c.getInputStream());
            String[] first=h.substring(0,h.indexOf("\r\n")).split(" ");
            if(first.length!=3)return;
            boolean connect=first[0].equals("CONNECT");
            URI uri=new URI(connect?"https://"+first[1]:first[1]);
            String host=uri.getHost();
            if(host==null || uri.getUserInfo()!=null || (!connect && !"http".equals(uri.getScheme())))return;
            int port=uri.getPort()<0?(connect?443:80):uri.getPort();
            if(port!=443 && port!=80 && port!=8443 && port!=8080)return;
            boolean viaTor=connect && google(host);
            if(viaTor){
                s.connect(new InetSocketAddress("127.0.0.1",tor),5000);
                s.setSoTimeout(40000);
                String dest=host+":"+port;
                send(s,"CONNECT "+dest+" HTTP/1.1\r\nHost: "+dest+"\r\n\r\n");
                if(!header(s.getInputStream()).matches("(?s)HTTP/1\\.[01] 200.*"))throw new IOException();
            }else{
                InetAddress address=InetAddress.getByName(host);
                if(address.isLoopbackAddress()||address.isAnyLocalAddress())return;
                s.connect(new InetSocketAddress(address,port),15000);
            }
            if(connect)send(c,"HTTP/1.1 200 Connection Established\r\n\r\n");
            else{
                String path=uri.getRawPath().isEmpty()?"/":uri.getRawPath();
                if(uri.getRawQuery()!=null)path+="?"+uri.getRawQuery();
                String headers=h.substring(h.indexOf("\r\n")+2).replaceAll("(?im)^(proxy-[^:]+|connection):[^\\r\\n]*\\r\\n","");
                send(s,first[0]+" "+path+" HTTP/1.1\r\nConnection: close\r\n"+headers);
            }
            started=true;
            c.setSoTimeout(180000);s.setSoTimeout(180000);
            pool.execute(()->pipe(c,s));pipe(s,c);
        }catch(Exception ignored){}
        finally{sockets.remove(c);sockets.remove(s);slots.release();}
    }
    public void close(){
        try{listener.close();}catch(IOException ignored){}
        for(Socket socket:sockets)try{socket.close();}catch(IOException ignored){}
        pool.shutdownNow();
    }
}
