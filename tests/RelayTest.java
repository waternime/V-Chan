package id.vchan.search;
import java.io.*;
import java.net.*;
import java.util.*;
public class RelayTest{
 static void check(boolean ok,String name){if(!ok)throw new AssertionError(name);System.out.println("PASS "+name);}
 static Socket open(Relay r,String host,int code)throws Exception{
   Socket c=new Socket("127.0.0.1",r.port());c.setSoTimeout(4000);
   Relay.send(c,"CONNECT "+host+" HTTP/1.1\r\nHost: "+host+"\r\n\r\n");
   String h=Relay.header(c.getInputStream());check(h.startsWith("HTTP/1.1 "+code),"HTTP "+code);return c;
 }
 public static void main(String[] args)throws Exception{
   try(ServerSocket mock=new ServerSocket(0,5,InetAddress.getByName("127.0.0.1"));Relay r=new Relay(mock.getLocalPort(),600)){
     try(Socket c=open(r,"example.org:9999",403)){}
     try(Socket c=open(r,"127.0.0.1:443",502)){}
     r.slots.acquire(64);try(Socket c=open(r,"example.com:443",503)){}finally{r.slots.release(64);}
     Thread server=new Thread(()->{try(Socket s=mock.accept()){
        s.setSoTimeout(3000);
        if(!Relay.header(s.getInputStream()).startsWith("CONNECT www.google.com:443 "))throw new IOException();
        Relay.send(s,"HTTP/1.1 200 OK\r\n\r\n");
        for(int i=0;i<14;i++){Relay.send(s,"x");Thread.sleep(120);}
        Thread.sleep(1600);
     }catch(Exception e){throw new RuntimeException(e);}});
     server.start();
     try(Socket c=open(r,"www.google.com:443",200)){
        InputStream in=c.getInputStream();
        for(int i=0;i<14;i++)if(in.read()!=120)throw new AssertionError();
        check(true,"one-way transfer exceeds idle limit");check(in.read()==-1,"idle closed");
     }
     server.join();check(r.slots.availablePermits()==64 && r.sockets.isEmpty(),"cleanup");
   }
   try(Relay test=new Relay(1){
     int calls;
     Socket dial(InetSocketAddress a,int t)throws IOException{
       calls++;
       if(calls==1)throw new SocketTimeoutException();
       if(!(a.getAddress() instanceof Inet4Address))throw new IOException();
       return new Socket();
     }
   }){
    try(Socket result=test.direct(new InetAddress[]{InetAddress.getByName("2001:db8::1"),InetAddress.getByName("2001:db8::2"),InetAddress.getByName("192.0.2.1")},443)){
      check(result!=null,"IPv6 timeout then IPv4");
    }
   }
 }
}
