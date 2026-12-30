package id.vchan.search;
import android.app.*;
import android.content.*;
import android.net.*;
import android.os.*;
import org.torproject.jni.TorService;

public class Tunnel extends VpnService implements ServiceConnection {
    static volatile boolean running,ready;
    static volatile String message="Belum terhubung";
    volatile boolean closed;
    boolean bound;
    ParcelFileDescriptor tun;
    Relay relay;
    Handler main=new Handler(Looper.getMainLooper());
    void notifyState(String text){
        message=text;
        NotificationManager nm=getSystemService(NotificationManager.class);
        nm.createNotificationChannel(new NotificationChannel("connection","Koneksi",NotificationManager.IMPORTANCE_LOW));
        PendingIntent open=PendingIntent.getActivity(this,0,new Intent(this,Search.class),PendingIntent.FLAG_IMMUTABLE);
        PendingIntent off=PendingIntent.getService(this,1,new Intent(this,Tunnel.class).setAction("off"),PendingIntent.FLAG_IMMUTABLE);
        startForeground(1,new Notification.Builder(this,"connection").setSmallIcon(android.R.drawable.ic_lock_lock)
          .setContentTitle("V-Chan").setContentText(text).setOngoing(true).setContentIntent(open)
          .addAction(new Notification.Action.Builder(null,"Matikan",off).build()).build());
    }
    public int onStartCommand(Intent intent,int flags,int id){
        if(intent==null || "off".equals(intent.getAction())){shutdown();return START_NOT_STICKY;}
        if(!running){
            running=true;
            notifyState("Menghubungkan Tor...");
            bound=bindService(new Intent(this,TorService.class),this,BIND_AUTO_CREATE);
            if(!bound)fail("Tor gagal dimulai");
        }
        return START_NOT_STICKY;
    }
    String finalText="Tidak aktif";
    void fail(String text){finalText=text;shutdown();}
    public void onServiceDisconnected(ComponentName n){fail("Tor terputus");}
    public void onServiceConnected(ComponentName n,IBinder binder){
        TorService tor=((TorService.LocalBinder)binder).getService();
        new Thread(()->{
            for(int i=0;i<120 && !closed;i++){
                try{Thread.sleep(1000);}catch(InterruptedException e){return;}
                int port=tor.getHttpTunnelPort();
                if(port>0 && "1".equals(tor.getInfo("status/circuit-established"))){
                    main.post(()->activate(port));return;
                }
            }
            main.post(()->{if(!closed)fail("Tor belum siap. Coba lagi.");});
        }).start();
    }
    void activate(int port){
        if(closed)return;
        try{
            relay=new Relay(port);
            tun=new Builder().setSession("V-Chan").addAllowedApplication("com.android.chrome")
              .addAddress("10.177.0.1",32).allowFamily(android.system.OsConstants.AF_INET6)
              .setHttpProxy(ProxyInfo.buildDirectProxy("127.0.0.1",relay.port()))
              .setMetered(false).establish();
            if(tun==null)throw new IllegalStateException();
            ready=true;notifyState("Tor aktif. Ketuk ON untuk mematikan.");
        }catch(Exception e){android.util.Log.e("VChan","VPN gagal",e);fail("VPN gagal. Periksa izin dan Chrome.");}
    }
    @Override public void onRevoke(){main.post(this::shutdown);}
    private void shutdown(){
        release();
        stopSelf();
    }
    private void release(){
        if(closed)return;
        closed=true;
        try{if(tun!=null)tun.close();}catch(Exception ignored){}
        if(relay!=null)relay.close();
        if(bound)unbindService(this);
        ready=false;running=false;message=finalText;
        stopForeground(STOP_FOREGROUND_REMOVE);
    }
    @Override public void onDestroy(){
        release();
        super.onDestroy();
    }
}

