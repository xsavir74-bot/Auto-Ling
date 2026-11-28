package com.autoling.app;

import android.app.Activity;
import android.Manifest;
import android.content.pm.PackageManager;
import android.os.Build;
import android.content.Context;
import android.content.Intent;
import android.media.projection.MediaProjectionManager;
import android.net.Uri;
import android.os.Bundle;
import android.provider.Settings;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.view.Gravity;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;

public class MainActivity extends Activity {
    private static final int REQ_CAPTURE = 41;
    private static final int REQ_STORAGE = 42;
    private TextView status;
    private LinearLayout root;

    private GradientDrawable shape(int color, int radius) {
        GradientDrawable d = new GradientDrawable();
        d.setColor(color); d.setCornerRadius(radius); return d;
    }
    private TextView text(String s, int size, int color) {
        TextView t = new TextView(this); t.setText(s); t.setTextSize(size);
        t.setTextColor(color); return t;
    }
    private Button button(String s) {
        Button b = new Button(this); b.setText(s); b.setAllCaps(false);
        b.setTextColor(Color.WHITE); b.setBackground(shape(Color.rgb(126,75,190),18));
        return b;
    }
    @Override public void onCreate(Bundle b) {
        super.onCreate(b);
        getWindow().setStatusBarColor(Color.rgb(34,20,54));
        getWindow().setNavigationBarColor(Color.rgb(34,20,54));
        render();
    }
    private void render() {
        root = new LinearLayout(this); root.setOrientation(1); root.setPadding(24,28,24,24);
        root.setBackground(new GradientDrawable(GradientDrawable.Orientation.TL_BR,
            new int[]{Color.rgb(26,15,43),Color.rgb(69,32,112)}));
        setContentView(root);
        TextView title=text("AUTO LING",30,Color.WHITE); title.setTypeface(null,Typeface.BOLD);
        title.setGravity(Gravity.CENTER); root.addView(title,new LinearLayout.LayoutParams(-1,70));
        TextView sub=text("UJI TANGKAP LAYAR",14,Color.rgb(220,202,255));
        sub.setGravity(Gravity.CENTER); root.addView(sub,new LinearLayout.LayoutParams(-1,42));
        LinearLayout panel=new LinearLayout(this); panel.setOrientation(1); panel.setPadding(18,20,18,20);
        panel.setBackground(shape(Color.rgb(65,45,88),22)); root.addView(panel);
        status=text("Status: belum ada izin tangkap layar",15,Color.WHITE);
        panel.addView(status);
        Button capture=button("IZINKAN TANGKAP LAYAR");
        panel.addView(capture); capture.setOnClickListener(v -> requestCapture());
        Button overlay=button("IZINKAN TOMBOL MELAYANG");
        panel.addView(overlay); overlay.setOnClickListener(v -> requestOverlay());
        Button start=button("AKTIFKAN PANEL AUTO LING");
        panel.addView(start); start.setOnClickListener(v -> {
            if (!Settings.canDrawOverlays(this)) { requestOverlay(); return; }
            startService(new Intent(this, OverlayService.class));
            status.setText("Panel aktif. Tekan tombol melayang saat ingin mengambil frame layar.");
        });
        Button access=button("BUKA PENGATURAN AKSESIBILITAS");
        panel.addView(access); access.setOnClickListener(v ->
            startActivity(new Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)));
        TextView info=text("Tahap ini menyiapkan tangkap layar dan panel manual. Saat tombol AMBIL 4 PEDANG ditekan, satu frame diagnostik disimpan ke Galeri > Pictures/Auto Ling. Foto ini diperlukan untuk menguji pengenalan pedang; tap otomatis belum diaktifkan.",13,Color.rgb(230,218,255));
        info.setPadding(4,18,4,0); root.addView(info);
        TextView footer=text("Tanpa activation key • Tanpa Firebase",11,Color.rgb(220,202,255));
        footer.setGravity(Gravity.CENTER); root.addView(footer);
    }
    private void requestCapture() {
        if (Build.VERSION.SDK_INT<=28 && checkSelfPermission(Manifest.permission.WRITE_EXTERNAL_STORAGE)!=PackageManager.PERMISSION_GRANTED) {
            requestPermissions(new String[]{Manifest.permission.WRITE_EXTERNAL_STORAGE},REQ_STORAGE);
            return;
        }
        launchCaptureConsent();
    }
    private void launchCaptureConsent() {
        MediaProjectionManager m=(MediaProjectionManager)getSystemService(Context.MEDIA_PROJECTION_SERVICE);
        startActivityForResult(m.createScreenCaptureIntent(),REQ_CAPTURE);
    }
    @Override public void onRequestPermissionsResult(int request,String[] permissions,int[] results) {
        super.onRequestPermissionsResult(request,permissions,results);
        if (request==REQ_STORAGE) {
            if (results.length>0 && results[0]==PackageManager.PERMISSION_GRANTED) launchCaptureConsent();
            else status.setText("Izin simpan foto ditolak; frame tidak dapat disimpan pada Android lama.");
        }
    }
    private void requestOverlay() {
        if (!Settings.canDrawOverlays(this)) {
            Intent i=new Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                Uri.parse("package:"+getPackageName())); startActivity(i);
        } else status.setText("Izin tombol melayang sudah aktif.");
    }
    @Override protected void onActivityResult(int request,int result,Intent data) {
        super.onActivityResult(request,result,data);
        if (request==REQ_CAPTURE && result==RESULT_OK && data!=null) {
            Intent s=new Intent(this,CaptureService.class);
            s.putExtra(CaptureService.EXTRA_RESULT,result); s.putExtra(CaptureService.EXTRA_DATA,data);
            if (android.os.Build.VERSION.SDK_INT>=26) startForegroundService(s); else startService(s);
            status.setText("Izin tangkap layar diberikan. Aktifkan tombol melayang untuk uji frame.");
        } else if (request==REQ_CAPTURE) status.setText("Izin tangkap layar belum diberikan.");
    }
}
