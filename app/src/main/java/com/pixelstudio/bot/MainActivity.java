package com.pixelstudio.bot;

import android.content.Intent;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.provider.Settings;
import android.widget.Button;
import android.widget.RadioGroup;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

public class MainActivity extends AppCompatActivity {
    private String targetPackage = "com.dts.freefireth";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        RadioGroup versionGroup = findViewById(R.id.game_selector_group);
        Button startButton = findViewById(R.id.start_bot_btn);

        versionGroup.setOnCheckedChangeListener((group, checkedId) -> {
            if (checkedId == R.id.radio_ff_max) {
                targetPackage = "com.dts.freefiremax";
            } else {
                targetPackage = "com.dts.freefireth";
            }
        });

        startButton.setOnClickListener(v -> {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M && !Settings.canDrawOverlays(this)) {
                Intent intent = new Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION, Uri.parse("package:" + getPackageName()));
                startActivityForResult(intent, 1234);
            } else {
                startService(new Intent(MainActivity.this, FloatingService.class));
                Intent launchIntent = getPackageManager().getLaunchIntentForPackage(targetPackage);
                if (launchIntent != null) {
                    startActivity(launchIntent);
                } else {
                    Toast.makeText(this, "Game version not found on device!", Toast.LENGTH_LONG).show();
                }
                finish();
            }
        });
    }
}