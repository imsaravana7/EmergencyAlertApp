package com.example.emergencyalertapp;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.Service;
import android.content.Intent;
import android.os.Build;
import android.os.Handler;
import android.os.IBinder;
import android.os.Looper;
import android.telephony.SmsManager;
import android.widget.Toast;
import androidx.annotation.Nullable;
import androidx.core.app.NotificationCompat;
public class EmergencyService extends Service {

    public static final String MONITOR_CHANNEL = "monitor_channel";
    public static final String ALERT_CHANNEL = "alert_channel";

    @Override
    public void onCreate() {
        super.onCreate();
        createChannels();
    }

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {

        boolean emergency =
                intent != null && intent.getBooleanExtra("EMERGENCY", false);

        if (emergency) {

            // Show Toast on main thread
            new Handler(Looper.getMainLooper()).post(() ->
                    Toast.makeText(getApplicationContext(),
                            "Emergency Triggered!", Toast.LENGTH_LONG).show()
            );

            // Show high-priority notification
            Notification alert =
                    new NotificationCompat.Builder(this, ALERT_CHANNEL)
                            .setContentTitle("Emergency Detected!")
                            .setContentText("Senior citizen may need help")
                            .setSmallIcon(android.R.drawable.ic_dialog_alert)
                            .setPriority(NotificationCompat.PRIORITY_MAX)
                            .setCategory(NotificationCompat.CATEGORY_ALARM)
                            .setAutoCancel(true)
                            .build();

            NotificationManager manager =
                    (NotificationManager) getSystemService(NOTIFICATION_SERVICE);

            manager.notify(1001, alert);

            // Send SMS
            sendSMS();

            // Stop the service after handling emergency
            stopSelf();
            return START_NOT_STICKY;
        }

        // Normal monitoring notification
        Notification monitoring =
                new NotificationCompat.Builder(this, MONITOR_CHANNEL)
                        .setContentTitle("Emergency Monitoring Active")
                        .setContentText("Monitoring running in background")
                        .setSmallIcon(android.R.drawable.ic_lock_idle_alarm)
                        .setOngoing(true)
                        .build();

        startForeground(1, monitoring);
        return START_STICKY;
    }

    private void sendSMS() {
        SmsManager.getDefault().sendTextMessage(
                "9789453323",  // Replace with actual number
                null,
                "Emergency alert! Please contact immediately.",
                null,
                null
        );
    }

    private void createChannels() {

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {

            NotificationChannel monitor =
                    new NotificationChannel(
                            MONITOR_CHANNEL,
                            "Monitoring",
                            NotificationManager.IMPORTANCE_LOW);
            NotificationChannel alert =
                    new NotificationChannel(
                            ALERT_CHANNEL,
                            "Emergency Alerts",
                            NotificationManager.IMPORTANCE_HIGH);
            alert.enableVibration(true);

            NotificationManager manager =
                    getSystemService(NotificationManager.class);

            manager.createNotificationChannel(monitor);
            manager.createNotificationChannel(alert);
        }
    }

    @Nullable
    @Override
    public IBinder onBind(Intent intent) {
        return null;
    }
}
