package id.vchan.search;
import android.app.*;
import android.os.*;
import android.content.*;
import android.net.*;
import android.widget.*;
import android.view.*;
import android.graphics.drawable.GradientDrawable;

public class Search extends Activity {
    Button power, chrome;
    TextView status;
    Handler handler=new Handler(Looper.getMainLooper());
    int dp(int n){ return Math.round(n*getResources().getDisplayMetrics().density); }
    TextView label(LinearLayout parent,String s,int size,int color){
        TextView t=new TextView(this);
        t.setText(s);t.setTextColor(color);t.setTextSize(size);
        t.setGravity(Gravity.CENTER);t.setPadding(0,dp(10),0,dp(10));
        parent.addView(t);return t;
    }
    @Override public void onCreate(Bundle b){
        super.onCreate(b);
        LinearLayout root=new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(0xff15122c);root.setGravity(Gravity.CENTER);
        root.setPadding(dp(24),dp(32),dp(24),dp(32));
        ScrollView scroll=new ScrollView(this);scroll.setFillViewport(true);scroll.addView(root);
        setContentView(scroll);
        label(root,"V-CHAN    /    0.3.1",16,0xff9f8cff);
        label(root,"Google di Chrome",26,0xffffffff);
        status=label(root,"",15,0xffbfbad6);
        power=new Button(this);power.setTextSize(28);power.setTextColor(0xffffffff);
        root.addView(power,dp(152),dp(152));
        label(root,"Ketuk untuk menyalakan atau mematikan",13,0xffbfbad6);
        chrome=new Button(this);chrome.setText("Buka Chrome");chrome.setAllCaps(false);
        root.addView(chrome);
        label(root,"Google Search dan Images via Tor. Situs lain memakai koneksi biasa lewat proxy lokal. VPN ini hanya untuk Chrome dan menggantikan VPN yang aktif.",14,0xffc9c4df);
        power.setOnClickListener(v->{
            if(Tunnel.running){startService(new Intent(this,Tunnel.class).setAction("off"));return;}
            Intent request=VpnService.prepare(this);
            if(request!=null)startActivityForResult(request,1);else enable();
        });
        chrome.setOnClickListener(v->{
            try{startActivity(new Intent(Intent.ACTION_VIEW,Uri.parse("https://www.google.com/?hl=id")).setPackage("com.android.chrome"));}
            catch(ActivityNotFoundException e){Toast.makeText(this,"Chrome tidak ditemukan",Toast.LENGTH_SHORT).show();}
        });
    }
    void enable(){startForegroundService(new Intent(this,Tunnel.class));}
    protected void onActivityResult(int r,int result,Intent data){
        super.onActivityResult(r,result,data);
        if(r==1 && result==RESULT_OK)enable();
    }
    String previous="";
    Runnable tick=new Runnable(){public void run(){
        String msg=Tunnel.message;
        if(!previous.equals(msg)){
            previous=msg; status.setText(msg);chrome.setEnabled(Tunnel.ready);
            power.setText(Tunnel.ready?"ON":Tunnel.running?"BATAL":"OFF");
            GradientDrawable bg=new GradientDrawable();bg.setShape(GradientDrawable.OVAL);
            bg.setColor(Tunnel.ready?0xff097665:0xff6742d9);bg.setStroke(dp(4),0xffb6a9ff);power.setBackground(bg);
        }
        handler.postDelayed(this,400);
    }};
    protected void onResume(){super.onResume();tick.run();}
    protected void onPause(){handler.removeCallbacks(tick);super.onPause();}
}

