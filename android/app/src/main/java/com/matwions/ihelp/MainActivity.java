package com.matwions.ihelp;

import android.app.Activity;
import android.content.Intent;
import android.media.projection.MediaProjectionManager;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.provider.Settings;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;

public class MainActivity extends Activity {
    private static final int OVERLAY_REQUEST = 100;
    private static final int CAPTURE_REQUEST = 101;
    private MediaProjectionManager projectionManager;

    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        projectionManager = (MediaProjectionManager)getSystemService(MEDIA_PROJECTION_SERVICE);
        if (getIntent() != null && "CAPTURE".equals(getIntent().getAction())) {
            requestCapturePermission();
            return;
        }
        showHome();
    }

    private void showHome() {
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(36, 56, 36, 36);
        root.setBackgroundColor(0xFF101522);
        TextView title = new TextView(this);
        title.setText("I help — AI помічник");
        title.setTextColor(0xFFFFFFFF);
        title.setTextSize(24);
        root.addView(title);
        TextView info = new TextView(this);
        info.setText("Дозволь показ поверх інших програм, щоб відкрити плаваюче віконце. Знімок екрана робиться тільки після натискання кнопки у віконці.");
        info.setTextColor(0xFFD5DCEF);
        info.setTextSize(16);
        info.setPadding(0, 24, 0, 24);
        root.addView(info);
        Button start = new Button(this);
        start.setText("Увімкнути плаваюче віконце");
        root.addView(start);
        start.setOnClickListener(v -> enableOverlay());
        setContentView(root);
    }

    private void enableOverlay() {
        if (!Settings.canDrawOverlays(this)) {
            Intent intent = new Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION, Uri.parse("package:" + getPackageName()));
            startActivityForResult(intent, OVERLAY_REQUEST);
        } else startOverlay();
    }

    private void startOverlay() {
        startService(new Intent(this, OverlayService.class).setAction("SHOW"));
        finish();
    }

    private void requestCapturePermission() {
        startActivityForResult(projectionManager.createScreenCaptureIntent(), CAPTURE_REQUEST);
    }

    @Override protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == OVERLAY_REQUEST) {
            if (Settings.canDrawOverlays(this)) startOverlay();
            else showHome();
        } else if (requestCode == CAPTURE_REQUEST) {
            if (resultCode == RESULT_OK && data != null) {
                Intent service = new Intent(this, OverlayService.class);
                service.setAction("CAPTURE_GRANTED");
                service.putExtra("resultCode", resultCode);
                service.putExtra("projectionData", data);
                startService(service);
            }
            finish();
        }
    }
}
