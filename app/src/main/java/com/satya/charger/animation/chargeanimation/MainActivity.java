package com.satya.charger.animation.chargeanimation;

import android.content.Intent;
import android.os.Build;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

public class MainActivity extends AppCompatActivity {

    private TextView tvPermissionStatus;
    private Button btnGrantPermission;
    private Button btnToggleOverlayService;
    private boolean isServiceRunning = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        tvPermissionStatus = findViewById(R.id.tvPermissionStatus);
        btnGrantPermission = findViewById(R.id.btnGrantPermission);
        Button btnTestLockscreenActivity = findViewById(R.id.btnTestLockscreenActivity);
        btnToggleOverlayService = findViewById(R.id.btnToggleOverlayService);

        checkPermission();

        btnGrantPermission.setOnClickListener(v -> {
            OverlayPermissionHelper.requestOverlayPermission(this);
        });

        btnTestLockscreenActivity.setOnClickListener(v -> {
            Intent intent = new Intent(this, ChargingLockscreenActivity.class);
            startActivity(intent);
        });

        btnToggleOverlayService.setOnClickListener(v -> {
            Intent serviceIntent = new Intent(this, ChargingOverlayService.class);
            if (!isServiceRunning) {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                    startForegroundService(serviceIntent);
                } else {
                    startService(serviceIntent);
                }
                isServiceRunning = true;
                btnToggleOverlayService.setText("Stop Charging Service");
                Toast.makeText(this, "Service Started - Animation will show on Lock Screen", Toast.LENGTH_SHORT).show();
            } else {
                stopService(serviceIntent);
                isServiceRunning = false;
                btnToggleOverlayService.setText("Start Charging Service");
                Toast.makeText(this, "Service Stopped", Toast.LENGTH_SHORT).show();
            }
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        checkPermission();
    }

    private void checkPermission() {
        boolean hasPermission = OverlayPermissionHelper.hasOverlayPermission(this);
        if (hasPermission) {
            tvPermissionStatus.setText("System Overlay Permission: GRANTED");
            tvPermissionStatus.setTextColor(0xFF00E676); // Green
            btnGrantPermission.setEnabled(false);
            btnGrantPermission.setAlpha(0.5f);
        } else {
            tvPermissionStatus.setText("System Overlay Permission: NOT GRANTED");
            tvPermissionStatus.setTextColor(0xFFFF5252); // Red
            btnGrantPermission.setEnabled(true);
            btnGrantPermission.setAlpha(1.0f);
        }
    }
}
