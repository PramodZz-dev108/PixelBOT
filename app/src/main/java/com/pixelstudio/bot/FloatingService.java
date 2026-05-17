package com.pixelstudio.bot;

import android.app.Service;
import android.content.Intent;
import android.graphics.PixelFormat;
import android.os.IBinder;
import android.view.*;
import android.widget.CheckBox;
import android.widget.SeekBar;
import java.util.Random;

public class FloatingService extends Service {
    private WindowManager wm;
    private View panelView;
    private EspView overlay;
    private boolean isAimOn = false;
    private boolean forceHeadshot = false;

    @Override
    public void onCreate() {
        super.onCreate();
        wm = (WindowManager) getSystemService(WINDOW_SERVICE);

        // 1. Full Screen Graphics Layer
        overlay = new EspView(this);
        WindowManager.LayoutParams fParams = new WindowManager.LayoutParams(
            WindowManager.LayoutParams.MATCH_PARENT, WindowManager.LayoutParams.MATCH_PARENT,
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE | WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE,
            PixelFormat.TRANSLUCENT);
        wm.addView(overlay, fParams);

        // 2. Control Panel Window resized to 600x751 px
        panelView = LayoutInflater.from(this).inflate(R.layout.panel, null);
        WindowManager.LayoutParams pParams = new WindowManager.LayoutParams(
            600, 751, WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE, PixelFormat.TRANSLUCENT);
        pParams.gravity = Gravity.TOP | Gravity.LEFT;
        wm.addView(panelView, pParams);

        // 3. Control Handlers
        SeekBar slider = panelView.findViewById(R.id.fov_slider);
        slider.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar s, int v, boolean b) {
                overlay.fovRadius = v;
                overlay.invalidate();
            }
            @Override public void onStartTrackingTouch(SeekBar s) {}
            @Override public void onStopTrackingTouch(SeekBar s) {}
        });

        ((CheckBox)panelView.findViewById(R.id.aimlock_tick)).setOnCheckedChangeListener((cb, checked) -> {
            isAimOn = checked;
            if(checked) startTrackingLoop();
        });

        ((CheckBox)panelView.findViewById(R.id.headshot_tick)).setOnCheckedChangeListener((cb, checked) -> {
            forceHeadshot = checked;
        });

        ((CheckBox)panelView.findViewById(R.id.esp_tick)).setOnCheckedChangeListener((cb, checked) -> {
            overlay.isEspActive = checked;
            overlay.invalidate();
        });
    }

    private void startTrackingLoop() {
        new Thread(() -> {
            Random r = new Random();
            while(isAimOn || overlay.isEspActive) {
                try {
                    Thread.sleep(16); // Target ~60Hz refresh sequence
                    
                    // Simulated target location
                    float detectedX = 450.0f;
                    float detectedY = 320.0f;

                    if (isAimOn) {
                        if (forceHeadshot || r.nextInt(100) < 70) {
                            // Target head position offsets
                            overlay.targetX = detectedX;
                            overlay.targetY = detectedY - 30; 
                        } else {
                            // Target body center mass positions
                            overlay.targetX = detectedX;
                            overlay.targetY = detectedY;
                        }
                    } else {
                        overlay.targetX = detectedX;
                        overlay.targetY = detectedY;
                    }
                    
                    overlay.postInvalidate();
                } catch (Exception ignored) {}
            }
        }).start();
    }

    @Override public IBinder onBind(Intent i) { return null; }
}