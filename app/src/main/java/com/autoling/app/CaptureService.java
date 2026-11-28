package com.autoling.app;

import android.app.*;
import android.content.*;
import android.hardware.display.DisplayManager;
import android.hardware.display.VirtualDisplay;
import android.media.Image;
import android.media.ImageReader;
import android.media.projection.MediaProjection;
import android.media.projection.MediaProjectionManager;
import android.os.*;
import android.util.DisplayMetrics;
import android.view.WindowManager;

public class CaptureService extends Service {
    public static final String EXTRA_RESULT="capture_result";
    public static final String EXTRA_DATA="capture_data";
    public static final String ACTION_FRAME="com.autoling.app.CAPTURE_FRAME";
    private MediaProjection projection;
    private VirtualDisplay display;
    private ImageReader reader;
    private boolean framePending=false;

    @Override public void onCreate() {
        super.onCreate();
        NotificationManager nm=(NotificationManager)getSystemService(NOTIFICATION_SERVICE);
        if (Build.VERSION.SDK_INT>=26) nm.createNotificationChannel(
            new NotificationChannel("autoling_capture","Auto Ling capture",NotificationManager.IMPORTANCE_LOW));
    }
    @Override public int onStartCommand(Intent intent,int flags,int id) {
        if (intent!=null && ACTION_FRAME.equals(intent.getAction())) { captureNext(); return START_STICKY; }
        if (intent!=null && intent.hasExtra(EXTRA_DATA)) {
            Notification.Builder nb=Build.VERSION.SDK_INT>=26
                ? new Notification.Builder(this,"autoling_capture") : new Notification.Builder(this);
            nb.setContentTitle("Auto Ling aktif").setContentText("Menunggu tombol ambil frame")
                .setSmallIcon(android.R.drawable.ic_menu_camera);
            startForeground(17,nb.build());
            MediaProjectionManager m=(MediaProjectionManager)getSystemService(MEDIA_PROJECTION_SERVICE);
            projection=m.getMediaProjection(intent.getIntExtra(EXTRA_RESULT,Activity.RESULT_CANCELED),
                (Intent)intent.getParcelableExtra(EXTRA_DATA));
            if (projection!=null) setupDisplay();
        }
        return START_STICKY;
    }
    private void setupDisplay() {
        DisplayMetrics dm=new DisplayMetrics();
        WindowManager wm=(WindowManager)getSystemService(WINDOW_SERVICE);
        wm.getDefaultDisplay().getRealMetrics(dm);
        reader=ImageReader.newInstance(dm.widthPixels,dm.heightPixels,android.graphics.PixelFormat.RGBA_8888,2);
        reader.setOnImageAvailableListener(r -> {
            Image image=r.acquireLatestImage();
            if (image==null) return;
            if (framePending) {
                int w=image.getWidth(),h=image.getHeight();
                framePending=false;
                android.util.Log.i("AutoLing","Frame uji diterima: "+w+"x"+h+
                    ". Deteksi bentuk dan kemiringan pedang belum diaktifkan/tervalidasi.");
            }
            image.close();
        },new Handler(Looper.getMainLooper()));
        display=projection.createVirtualDisplay("AutoLingScreen",dm.widthPixels,dm.heightPixels,
            dm.densityDpi,DisplayManager.VIRTUAL_DISPLAY_FLAG_AUTO_MIRROR,reader.getSurface(),null,null);
    }
    private void captureNext() {
        if (projection==null || reader==null) {
            android.util.Log.w("AutoLing","Capture belum siap"); return;
        }
        framePending=true;
        android.util.Log.i("AutoLing","Meminta frame layar untuk pengujian deteksi.");
    }
    @Override public void onDestroy() {
        if (display!=null) display.release();
        if (reader!=null) reader.close();
        if (projection!=null) projection.stop();
        super.onDestroy();
    }
    @Override public android.os.IBinder onBind(Intent i) { return null; }
}