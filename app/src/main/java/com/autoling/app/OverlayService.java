package com.autoling.app;

import android.app.Service;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.PixelFormat;
import android.graphics.drawable.GradientDrawable;
import android.os.Build;
import android.os.IBinder;
import android.view.Gravity;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.LinearLayout;

public class OverlayService extends Service {
    private WindowManager wm;
    private LinearLayout panel;
    @Override public void onCreate() {
        super.onCreate();
        wm=(WindowManager)getSystemService(WINDOW_SERVICE);
        panel=new LinearLayout(this); panel.setOrientation(1); panel.setPadding(8,8,8,8);
        GradientDrawable bg=new GradientDrawable(); bg.setColor(Color.rgb(74,42,108)); bg.setCornerRadius(24);
        panel.setBackground(bg);
        Button take=new Button(this); take.setText("AMBIL 4 PEDANG"); take.setAllCaps(false);
        take.setTextColor(Color.WHITE); take.setBackgroundColor(Color.rgb(126,75,190));
        take.setOnClickListener(v -> {
            Intent i=new Intent(this,CaptureService.class); i.setAction(CaptureService.ACTION_FRAME);
            if (Build.VERSION.SDK_INT>=26) startForegroundService(i); else startService(i);
        });
        Button close=new Button(this); close.setText("TUTUP"); close.setOnClickListener(v -> stopSelf());
        panel.addView(take); panel.addView(close);
        int type=Build.VERSION.SDK_INT>=26 ? WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY
            : WindowManager.LayoutParams.TYPE_PHONE;
        WindowManager.LayoutParams p=new WindowManager.LayoutParams(
            WindowManager.LayoutParams.WRAP_CONTENT,WindowManager.LayoutParams.WRAP_CONTENT,
            type,WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE,PixelFormat.TRANSLUCENT);
        p.gravity=Gravity.TOP|Gravity.RIGHT; p.x=16; p.y=180;
        wm.addView(panel,p);
    }
    @Override public void onDestroy() { if(panel!=null) wm.removeView(panel); super.onDestroy(); }
    @Override public IBinder onBind(Intent i) { return null; }
}