package com.matwions.ihelp;

import android.app.*;
import android.content.*;
import android.graphics.*;
import android.hardware.display.*;
import android.media.*;
import android.media.projection.*;
import android.os.*;
import android.util.DisplayMetrics;
import android.view.*;
import android.webkit.*;
import android.widget.*;
import java.io.ByteArrayOutputStream;
import java.nio.ByteBuffer;

public class OverlayService extends Service {
    private WindowManager windowManager;
    private View overlay;
    private WebView web;
    private MediaProjection projection;
    private ImageReader imageReader;
    private VirtualDisplay virtualDisplay;
    private final Handler handler = new Handler(Looper.getMainLooper());

    @Override public void onCreate() {
        super.onCreate();
        windowManager = (WindowManager)getSystemService(WINDOW_SERVICE);
    }

    @Override public int onStartCommand(Intent intent, int flags, int startId) {
        if (intent == null) return START_STICKY;
        String action = intent.getAction();
        if ("SHOW".equals(action)) showOverlay();
        if ("CAPTURE_GRANTED".equals(action)) {
            int code = intent.getIntExtra("resultCode", Activity.RESULT_CANCELED);
            Intent data = intent.getParcelableExtra("projectionData");
            if (data != null && code == Activity.RESULT_OK) beginCapture(code, data);
        }
        return START_STICKY;
    }

    private void showOverlay() {
        if (overlay != null) return;
        web = new WebView(this);
        web.setBackgroundColor(Color.TRANSPARENT);
        web.getSettings().setJavaScriptEnabled(true);
        web.getSettings().setDomStorageEnabled(true);
        web.addJavascriptInterface(new Bridge(), "IHelp");
        web.loadUrl("file:///android_asset/index.html");
        int width = (int)(getResources().getDisplayMetrics().widthPixels * 0.92);
        WindowManager.LayoutParams p = new WindowManager.LayoutParams(width, WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE | WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,
            PixelFormat.TRANSLUCENT);
        p.gravity = Gravity.TOP | Gravity.CENTER_HORIZONTAL;
        p.y = 70;
        overlay = web;
        windowManager.addView(overlay, p);
    }

    private class Bridge {
        @JavascriptInterface public void requestCapture() {
            handler.post(() -> {
                Intent i = new Intent(OverlayService.this, MainActivity.class);
                i.setAction("CAPTURE");
                i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                startActivity(i);
            });
        }
        @JavascriptInterface public void saveKey(String key) {
            getSharedPreferences("ihelp", MODE_PRIVATE).edit().putString("api_key", key).apply();
        }
        @JavascriptInterface public String getKey() {
            return getSharedPreferences("ihelp", MODE_PRIVATE).getString("api_key", "");
        }
        @JavascriptInterface public void close() { handler.post(() -> stopSelf()); }
    }

    private void beginCapture(int resultCode, Intent data) {
        try {
            if (Build.VERSION.SDK_INT >= 26) {
                String channel = "ihelp_capture";
                NotificationManager nm = (NotificationManager)getSystemService(NOTIFICATION_SERVICE);
                nm.createNotificationChannel(new NotificationChannel(channel, "I help screen capture", NotificationManager.IMPORTANCE_LOW));
                Notification n = new Notification.Builder(this, channel).setContentTitle("I help").setContentText("Зчитування екрана після вашого дозволу").setSmallIcon(android.R.drawable.ic_menu_view).build();
                if (Build.VERSION.SDK_INT >= 29) startForeground(7, n, android.content.pm.ServiceInfo.FOREGROUND_SERVICE_TYPE_MEDIA_PROJECTION);
                else startForeground(7, n);
            }
            DisplayMetrics dm = new DisplayMetrics();
            windowManager.getDefaultDisplay().getRealMetrics(dm);
            int density = dm.densityDpi;
            imageReader = ImageReader.newInstance(dm.widthPixels, dm.heightPixels, PixelFormat.RGBA_8888, 2);
            projection = ((MediaProjectionManager)getSystemService(MEDIA_PROJECTION_SERVICE)).getMediaProjection(resultCode, data);
            projection.registerCallback(new MediaProjection.Callback() {}, handler);
            virtualDisplay = projection.createVirtualDisplay("IHelpCapture", dm.widthPixels, dm.heightPixels, density,
                DisplayManager.VIRTUAL_DISPLAY_FLAG_AUTO_MIRROR, imageReader.getSurface(), null, handler);
            handler.postDelayed(this::readFrame, 650);
        } catch (Exception e) { sendError(e.getMessage()); stopCapture(); }
    }

    private void readFrame() {
        Image image = null;
        try {
            image = imageReader.acquireLatestImage();
            if (image == null) { handler.postDelayed(this::readFrame, 250); return; }
            Image.Plane plane = image.getPlanes()[0];
            ByteBuffer buffer = plane.getBuffer();
            int pixelStride = plane.getPixelStride(), rowStride = plane.getRowStride();
            int rowPadding = rowStride - pixelStride * image.getWidth();
            Bitmap full = Bitmap.createBitmap(image.getWidth() + rowPadding / pixelStride, image.getHeight(), Bitmap.Config.ARGB_8888);
            full.copyPixelsFromBuffer(buffer);
            Bitmap cropped = Bitmap.createBitmap(full, 0, 0, image.getWidth(), image.getHeight());
            ByteArrayOutputStream out = new ByteArrayOutputStream();
            cropped.compress(Bitmap.CompressFormat.JPEG, 72, out);
            String encoded = android.util.Base64.encodeToString(out.toByteArray(), android.util.Base64.NO_WRAP);
            if (web != null) web.evaluateJavascript("window.onScreenCaptured && window.onScreenCaptured('" + encoded + "')", null);
            full.recycle(); cropped.recycle();
        } catch (Exception e) { sendError(e.getMessage()); }
        finally { if (image != null) image.close(); stopCapture(); }
    }

    private void sendError(String message) {
        if (web != null) web.evaluateJavascript("window.onCaptureError && window.onCaptureError(" + JSONObjectQuote(message) + ")", null);
    }
    private String JSONObjectQuote(String s) {
        return "\"" + (s == null ? "Невідома помилка" : s.replace("\\", "\\\\").replace("\"", "\\\"").replace("\n", " ")) + "\"";
    }
    private void stopCapture() {
        if (virtualDisplay != null) { virtualDisplay.release(); virtualDisplay = null; }
        if (imageReader != null) { imageReader.close(); imageReader = null; }
        if (projection != null) { projection.stop(); projection = null; }
        stopForeground(true);
    }

    @Override public void onDestroy() {
        stopCapture();
        if (overlay != null) { windowManager.removeView(overlay); overlay = null; }
        if (web != null) { web.destroy(); web = null; }
        super.onDestroy();
    }
    @Override public android.os.IBinder onBind(Intent intent) { return null; }
}
