package com.autoling.app;

import android.accessibilityservice.AccessibilityService;
import android.accessibilityservice.GestureDescription;
import android.graphics.Path;
import android.os.Build;
import android.util.Log;
import android.view.accessibility.AccessibilityEvent;

/**
 * User-enabled gesture bridge. No game memory/process access.
 * Gesture dispatch is intentionally exposed only to app code after explicit user action.
 */
public class LingAccessibilityService extends AccessibilityService {
    private static volatile LingAccessibilityService instance;

    @Override public void onServiceConnected() {
        super.onServiceConnected();
        instance=this;
        Log.i("AutoLing","Aksesibilitas siap untuk gesture yang diminta pengguna.");
    }

    @Override public void onAccessibilityEvent(AccessibilityEvent event) { }
    @Override public void onInterrupt() { }

    @Override public void onDestroy() {
        if (instance==this) instance=null;
        super.onDestroy();
    }

    public static boolean isReady() { return instance!=null; }

    public static boolean swipe(float x1,float y1,float x2,float y2,long durationMs) {
        LingAccessibilityService service=instance;
        if (service==null || Build.VERSION.SDK_INT<24) return false;
        Path path=new Path();
        path.moveTo(x1,y1);
        path.lineTo(x2,y2);
        GestureDescription.StrokeDescription stroke=
            new GestureDescription.StrokeDescription(path,0,Math.max(80,durationMs));
        GestureDescription gesture=new GestureDescription.Builder().addStroke(stroke).build();
        return service.dispatchGesture(gesture,null,null);
    }

    public static boolean tap(float x,float y) {
        LingAccessibilityService service=instance;
        if (service==null || Build.VERSION.SDK_INT<24) return false;
        Path path=new Path();
        path.moveTo(x,y);
        GestureDescription.StrokeDescription stroke=
            new GestureDescription.StrokeDescription(path,0,80);
        GestureDescription gesture=new GestureDescription.Builder().addStroke(stroke).build();
        return service.dispatchGesture(gesture,null,null);
    }
}