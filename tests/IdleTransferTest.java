package id.vchan.search;
import java.io.*;
import java.net.*;
import java.util.concurrent.*;
public final class IdleTransferTest {
 public static void main(String[] args)throws Exception{
  try(ServerSocket server=new ServerSocket(0,1,InetAddress.getByName("127.0.0.1"));
      Relay relay=new Relay(server.getLocalPort())){
    CompletableFuture<Void> producer=CompletableFuture.runAsync(()->{
      try(Socket remote=server.accept()){
        Relay.header(remote.getInputStream());
        Relay.send(remote,"HTTP/1.1 200 OK\r\n\r\n");
        for(int i=0;i<39;i++){
          Thread.sleep(5000);
          remote.getOutputStream().write(i);
        }
      }catch(Exception ex){throw new CompletionException(ex);}
    });
    try(Socket c=new Socket("127.0.0.1",relay.port())){
      c.setSoTimeout(14000);
      Relay.send(c,"CONNECT www.google.com:443 HTTP/1.1\r\nHost: www.google.com:443\r\n\r\n");
      InputStream in=c.getInputStream();
      if(!Relay.header(in).startsWith("HTTP/1.1 200"))throw new IOException();
      long start=System.nanoTime();
      for(int i=0;i<39;i++)if(in.read()!=i)throw new IOException("Transfer broke at "+i);
      producer.join();
      System.out.println("PASS one-way stream for "+TimeUnit.NANOSECONDS.toSeconds(System.nanoTime()-start)+" seconds");
    }
  }
 }
}
