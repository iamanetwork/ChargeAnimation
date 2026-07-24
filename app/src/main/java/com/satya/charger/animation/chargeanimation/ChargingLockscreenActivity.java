package com.satya.charger.animation.chargeanimation;

import android.app.KeyguardManager;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.os.BatteryManager;
import android.os.Build;
import android.os.Bundle;
import android.view.View;
import android.view.WindowManager;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;

import java.util.Locale;

public class ChargingLockscreenActivity extends AppCompatActivity {

    private BroadcastReceiver batteryReceiver;
    private BroadcastReceiver dismissReceiver;
    private BroadcastReceiver unlockReceiver;
    private ChargingAnimationView animationCustomView;
    private TextView tvBatteryPercent;
    private TextView tvChargingStatus;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // Apply Window flags to draw on top of Lock Screen Keyguard
        setupLockscreenFlags();

        // Load res/layout/activity_charging_lockscreen.xml
        setContentView(R.layout.activity_charging_lockscreen);

        animationCustomView = findViewById(R.id.chargingCustomView);
        tvBatteryPercent = findViewById(R.id.tvBatteryPercent);
        tvChargingStatus = findViewById(R.id.tvChargingStatus);

        // Start animation
        if (animationCustomView != null) {
            animationCustomView.startAnimation();
        }

        // Register for battery updates
        batteryReceiver = new BroadcastReceiver() {
            @Override
            public void onReceive(Context context, Intent intent) {
                updateBatteryUI(intent);
            }
        };
        registerReceiver(batteryReceiver, new IntentFilter(Intent.ACTION_BATTERY_CHANGED));

        // Get initial battery status
        Intent batteryStatus = registerReceiver(null, new IntentFilter(Intent.ACTION_BATTERY_CHANGED));
        updateBatteryUI(batteryStatus);

        // Dismiss screen when charger is unplugged
        dismissReceiver = new BroadcastReceiver() {
            @Override
            public void onReceive(Context context, Intent intent) {
                finish();
            }
        };
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            registerReceiver(dismissReceiver, new IntentFilter("com.satya.charger.animation.DISMISS"), Context.RECEIVER_NOT_EXPORTED);
        } else {
            registerReceiver(dismissReceiver, new IntentFilter("com.satya.charger.animation.DISMISS"));
        }

        // Auto-close when user unlocks the phone
        unlockReceiver = new BroadcastReceiver() {
            @Override
            public void onReceive(Context context, Intent intent) {
                finish();
            }
        };
        registerReceiver(unlockReceiver, new IntentFilter(Intent.ACTION_USER_PRESENT));

        // Tap screen anywhere to close / unlock device
        findViewById(R.id.rootLayout).setOnClickListener(v -> finish());
    }

    private void updateBatteryUI(Intent intent) {
        if (intent == null) return;
        
        int level = intent.getIntExtra(BatteryManager.EXTRA_LEVEL, -1);
        int scale = intent.getIntExtra(BatteryManager.EXTRA_SCALE, -1);
        int batteryPct = (int) (level * 100 / (float) scale);

        if (tvBatteryPercent != null) {
            tvBatteryPercent.setText(String.format(Locale.getDefault(), "%d%%", batteryPct));
        }

        int status = intent.getIntExtra(BatteryManager.EXTRA_STATUS, -1);
        boolean isCharging = status == BatteryManager.BATTERY_STATUS_CHARGING ||
                             status == BatteryManager.BATTERY_STATUS_FULL;

        if (tvChargingStatus != null) {
            tvChargingStatus.setText(isCharging ? "FAST CHARGING" : "NOT CHARGING");
        }
    }

    private void setupLockscreenFlags() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O_MR1) {
            setShowWhenLocked(true);
            setTurnScreenOn(true);
            KeyguardManager keyguardManager = (KeyguardManager) getSystemService(Context.KEYGUARD_SERVICE);
            if (keyguardManager != null) {
                keyguardManager.requestDismissKeyguard(this, null);
            }
        } else {
            getWindow().addFlags(WindowManager.LayoutParams.FLAG_SHOW_WHEN_LOCKED
                    | WindowManager.LayoutParams.FLAG_DISMISS_KEYGUARD
                    | WindowManager.LayoutParams.FLAG_TURN_SCREEN_ON
                    | WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
        }

        // Immersive Sticky Fullscreen
        getWindow().getDecorView().setSystemUiVisibility(
                View.SYSTEM_UI_FLAG_LAYOUT_STABLE
                        | View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION
                        | View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN
                        | View.SYSTEM_UI_FLAG_HIDE_NAVIGATION
                        | View.SYSTEM_UI_FLAG_FULLSCREEN
                        | View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY);
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (animationCustomView != null) {
            animationCustomView.stopAnimation();
        }
        if (dismissReceiver != null) {
            unregisterReceiver(dismissReceiver);
        }
        if (batteryReceiver != null) {
            unregisterReceiver(batteryReceiver);
        }
        if (unlockReceiver != null) {
            unregisterReceiver(unlockReceiver);
        }
    }
}
