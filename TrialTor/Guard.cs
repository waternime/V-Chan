using System;
using System.Diagnostics;
using System.IO;
using System.Net;
using System.Net.Sockets;
using System.Text;
using System.Threading;

class Guard {
    static readonly string exe=Path.GetFullPath(@"tor\tor.exe");
    static Process tor;
    static volatile string status="starting";
    static void Log(string text){
        File.AppendAllText("guard.log",DateTime.Now.ToString("s")+" "+text+Environment.NewLine);
    }
    static Process FindTor(){
        foreach(var p in Process.GetProcessesByName("tor")){
            try{if(String.Equals(p.MainModule.FileName,exe,StringComparison.OrdinalIgnoreCase))return p;}catch{}
        }
        return null;
    }
    static bool Socks(){
        try{
            using(var c=new TcpClient()){
                c.Connect(IPAddress.Loopback,19050);
                c.ReceiveTimeout=1500;
                var stream=c.GetStream();
                stream.Write(new byte[]{5,1,0},0,3);
                return stream.ReadByte()==5 && stream.ReadByte()==0;
            }
        }catch{return false;}
    }
    static void Report(TcpListener listener){
        while(true){
            TcpClient c;
            try{c=listener.AcceptTcpClient();}catch{return;}
            using(c)try{
                c.ReceiveTimeout=1000;c.SendTimeout=1000;
                var s=c.GetStream();
                var data=new byte[2048];
                int n=s.Read(data,0,data.Length);
                if(!Encoding.ASCII.GetString(data,0,n).StartsWith("GET /status HTTP/1."))continue;
                string body="vchan:"+status;
                byte[] bytes=Encoding.ASCII.GetBytes("HTTP/1.1 200 OK\r\nCache-Control: no-store\r\nConnection: close\r\nContent-Type: text/plain\r\nContent-Length: "+body.Length+"\r\n\r\n"+body);
                s.Write(bytes,0,bytes.Length);
            }catch{}
        }
    }
    static void StopTor(){
        if(tor!=null && !tor.HasExited){tor.Kill();tor.WaitForExit(4000);}
    }
    static void Main(){
        Directory.SetCurrentDirectory(AppDomain.CurrentDomain.BaseDirectory);
        var server=new TcpListener(IPAddress.Loopback,19051);
        try{server.Start();}catch(SocketException){return;}
        new Thread(()=>Report(server)){IsBackground=true}.Start();
        int failures=0;
        DateTime retry=DateTime.MinValue;
        bool boot=false;
        Log("watch started");
        while(!File.Exists("stop.guard")){
            try{
                if(tor!=null && tor.HasExited){
                    Log("Tor exited code="+tor.ExitCode);tor.Dispose();tor=null;status="starting";boot=false;
                }
                if(tor==null && DateTime.UtcNow>=retry){
                    retry=DateTime.UtcNow.AddSeconds(12);
                    tor=FindTor();
                    if(tor==null){
                        if(Socks()){status="conflict";Thread.Sleep(1000);continue;}
                        File.WriteAllText("watch-tor.log","");
                        tor=Process.Start(new ProcessStartInfo(exe,"-f trial.conf --Log \"notice file watch-tor.log\""){
                           UseShellExecute=false,CreateNoWindow=true,WorkingDirectory=Environment.CurrentDirectory});
                        Log("started Tor pid="+tor.Id);
                    }else{boot=true;Log("existing Tor pid="+tor.Id);}
                    failures=0;
                }
                if(tor!=null){
                    if(!boot){
                        using(var f=new FileStream("watch-tor.log",FileMode.Open,FileAccess.Read,FileShare.ReadWrite))
                        using(var r=new StreamReader(f))boot=r.ReadToEnd().Contains("Bootstrapped 100%");
                    }
                    if(Socks()){
                        failures=0;
                        if(boot && status!="ready"){status="ready";Log("SOCKS ready");}
                    }else if(++failures>=4){
                        status="starting";Log("SOCKS unavailable, restarting");StopTor();
                    }
                }
            }catch(Exception e){status="error";Log(e.GetType().Name);}
            Thread.Sleep(2500);
        }
        status="stopped";server.Stop();StopTor();Log("watch stopped");
    }
}
