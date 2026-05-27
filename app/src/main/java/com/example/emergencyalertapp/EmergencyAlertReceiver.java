package com.example.emergencyalertapp;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.os.Build;

public class EmergencyAlertReceiver extends BroadcastReceiver {

    @Override
    public void onReceive(Context context, Intent intent) {

        if ("com.example.emergency.EMERGENCY_TRIGGERED".equals(intent.getAction())) {

            Intent serviceIntent = new Intent(context, EmergencyService.class);
            serviceIntent.putExtra("EMERGENCY", true);

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                context.startForegroundService(serviceIntent);
            } else {
                context.startService(serviceIntent);
            }
        }
    }
}
