package com.satya.charger.animation.chargeanimation;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.os.Build;
import android.util.Log;

public class ChargingReceiver extends BroadcastReceiver {

    private static final String TAG = "ChargingReceiver";

    @Override
    public void onReceive(Context context, Intent intent) {
        String action = intent.getAction();
        if (action == null) return;

        Log.d(TAG, "Charger Event Received: " + action);

        if (Intent.ACTION_POWER_CONNECTED.equals(action)) {
            Log.d(TAG, "Charger Plugged In - Launching Animation");

            // Launch Activity - Activity flags handle showing over Lock Screen
            Intent launchIntent = new Intent(context, ChargingLockscreenActivity.class);
            launchIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK
                    | Intent.FLAG_ACTIVITY_CLEAR_TOP
                    | Intent.FLAG_ACTIVITY_SINGLE_TOP);
            context.startActivity(launchIntent);

        } else if (Intent.ACTION_POWER_DISCONNECTED.equals(action)) {
            Log.d(TAG, "Charger Unplugged - Closing Animation");

            // Broadcast close message to ChargingLockscreenActivity
            Intent closeIntent = new Intent("com.satya.charger.animation.DISMISS");
            context.sendBroadcast(closeIntent);
        }
    }
}
