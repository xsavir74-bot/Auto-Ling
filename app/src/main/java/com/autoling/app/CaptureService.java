package com.autoling.app;

import android.app.*;
import android.content.*;
import android.graphics.Bitmap;
import android.hardware.display.DisplayManager;
import android.hardware.display.VirtualDisplay;
import android.media.Image;
import android.media.ImageReader;
import android.media.projection.MediaProjection;
import android.media.projection.MediaProjectionManager;
import android.content.ContentValues;
import android.net.Uri;
import android.os.Environment;
import android.provider.MediaStore;
import java.io.OutputStream;
import java.io.File;
import android.os.*;
import android.util.DisplayMetrics;
import android.view.WindowManager;
import java.nio.ByteBuffer;
import java.util.List;

public class CaptureService extends Service {
    public static final String EXTRA_RESULT="capture_result";
    public static final String EXTRA_DATA="capture_data";
    public static final String ACTION_FRAME="com.autoling.app.CAPTURE_FRAME";
    private MediaProjection projection;
    private VirtualDisplay display;
    private ImageReader reader;
    private volatile boolean framePending=false;
    private HandlerThread workerThread;

    @Override public void onCreate() {
        super.onCreate();
        workerThread=new HandlerThread("AutoLingFrameWorker");
        workerThread.start();
        NotificationManager nm=(NotificationManager)getSystemService(NOTIFICATION_SERVICE);
        if (Build.VERSION.SDK_INT>=26) nm.createNotificationChannel(
            new NotificationChannel("autoling_capture","Auto Ling capture",NotificationManager.IMPORTANCE_LOW));
    }

    @Override public int onStartCommand(Intent intent,int flags,int id) {
        if (intent!=null && ACTION_FRAME.equals(intent.getAction())) {
            captureNext();
            return START_STICKY;
        }
        if (intent!=null && intent.hasExtra(EXTRA_DATA) && projection==null) {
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
        reader=ImageReader.newInstance(dm.widthPixels,dm.heightPixels,android.graphics.PixelFormat.RGBA_8888,3);
        reader.setOnImageAvailableListener(r -> {
            Image image=r.acquireLatestImage();
            if (image==null) return;
            try {
                if (framePending) {
                    framePending=false;
                    Bitmap bitmap=toBitmap(image);
                    if (bitmap!=null) {
                        analyze(bitmap);
                        bitmap.recycle();
                    }
                }
            } catch (Exception e) {
                android.util.Log.e("AutoLing","Gagal memproses frame layar",e);
            } finally {
                image.close();
            }
        },new Handler(workerThread.getLooper()));
        display=projection.createVirtualDisplay("AutoLingScreen",dm.widthPixels,dm.heightPixels,
            dm.densityDpi,DisplayManager.VIRTUAL_DISPLAY_FLAG_AUTO_MIRROR,reader.getSurface(),null,null);
    }

    private Bitmap toBitmap(Image image) {
        Image.Plane[] planes=image.getPlanes();
        if (planes==null || planes.length==0) return null;
        Image.Plane plane=planes[0];
        ByteBuffer buffer=plane.getBuffer();
        int width=image.getWidth(), height=image.getHeight();
        int rowStride=plane.getRowStride(), pixelStride=plane.getPixelStride();
        int[] colors=new int[width*height];
        for (int y=0;y<height;y++) {
            int row=y*rowStride;
            for (int x=0;x<width;x++) {
                int p=row+x*pixelStride;
                int red=buffer.get(p)&255;
                int green=buffer.get(p+1)&255;
                int blue=buffer.get(p+2)&255;
                int alpha=buffer.get(p+3)&255;
                colors[y*width+x]=(alpha<<24)|(red<<16)|(green<<8)|blue;
            }
        }
        return Bitmap.createBitmap(colors,width,height,Bitmap.Config.ARGB_8888);
    }

    private void analyze(Bitmap bitmap) {
        List<FrameAnalyzer.Line> lines=FrameAnalyzer.findLineCandidates(bitmap);
        StringBuilder report=new StringBuilder("Frame uji ").append(bitmap.getWidth())
            .append("x").append(bitmap.getHeight()).append("; kandidat garis: ").append(lines.size());
        for (int i=0;i<lines.size() && i<5;i++) {
            FrameAnalyzer.Line line=lines.get(i);
            report.append(" | ").append(Math.round(line.angle)).append(" derajat/")
                .append(line.votes).append(" suara");
        }
        report.append(". Ini kandidat tepi/garis, BELUM klasifikasi pedang Ling.");
        android.util.Log.i("AutoLing",report.toString());
        saveDiagnosticFrame(bitmap);
    }

    private void saveDiagnosticFrame(Bitmap bitmap) {
        OutputStream stream=null;
        Uri uri=null;
        try {
            String name="AutoLing_Uji_"+System.currentTimeMillis()+".jpg";
            ContentValues values=new ContentValues();
            values.put(MediaStore.Images.Media.DISPLAY_NAME,name);
            values.put(MediaStore.Images.Media.MIME_TYPE,"image/jpeg");
            if (Build.VERSION.SDK_INT>=29) {
                values.put(MediaStore.Images.Media.RELATIVE_PATH,Environment.DIRECTORY_PICTURES+"/Auto Ling");
                values.put(MediaStore.Images.Media.IS_PENDING,1);
            } else {
                if (checkSelfPermission(android.Manifest.permission.WRITE_EXTERNAL_STORAGE)
                    !=android.content.pm.PackageManager.PERMISSION_GRANTED) {
                    android.util.Log.e("AutoLing","Izin penyimpanan belum diberikan; frame tidak disimpan.");
                    return;
                }
                File folder=new File(Environment.getExternalStoragePublicDirectory(
                    Environment.DIRECTORY_PICTURES),"Auto Ling");
                if (!folder.exists() && !folder.mkdirs()) throw new java.io.IOException("Gagal membuat folder");
                File file=new File(folder,name);
                values.put(MediaStore.Images.Media.DATA,file.getAbsolutePath());
            }
            uri=getContentResolver().insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI,values);
            if (uri==null) throw new java.io.IOException("MediaStore tidak memberi URI");
            stream=getContentResolver().openOutputStream(uri);
            if (stream==null || !bitmap.compress(Bitmap.CompressFormat.JPEG,92,stream))
                throw new java.io.IOException("Gagal menulis JPEG");
            stream.flush();
            if (Build.VERSION.SDK_INT>=29) {
                ContentValues done=new ContentValues(); done.put(MediaStore.Images.Media.IS_PENDING,0);
                getContentResolver().update(uri,done,null,null);
            }
            android.util.Log.i("AutoLing","Foto diagnostik tersimpan: "+uri);
        } catch (Exception e) {
            if (uri!=null) getContentResolver().delete(uri,null,null);
            android.util.Log.e("AutoLing","Gagal menyimpan foto diagnostik",e);
        } finally {
            if (stream!=null) try { stream.close(); } catch (Exception ignored) {}
        }
    }

    private void captureNext() {
        if (projection==null || reader==null) {
            android.util.Log.w("AutoLing","Capture belum siap; izinkan tangkap layar dahulu");
            return;
        }
        framePending=true;
        android.util.Log.i("AutoLing","Menunggu frame terbaru untuk analisis garis.");
    }

    @Override public void onDestroy() {
        framePending=false;
        if (display!=null) display.release();
        if (reader!=null) reader.close();
        if (projection!=null) projection.stop();
        if (workerThread!=null) workerThread.quitSafely();
        super.onDestroy();
    }
    @Override public android.os.IBinder onBind(Intent i) { return null; }
}