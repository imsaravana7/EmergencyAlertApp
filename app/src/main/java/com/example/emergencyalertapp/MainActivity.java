package com.example.emergencyalertapp;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

public class MainActivity extends AppCompatActivity {

    TextView tvStatus;
    Button btnStart, btnStop, btnSimulate;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        tvStatus = findViewById(R.id.tvStatus);
        btnStart = findViewById(R.id.btnStartService);
        btnStop = findViewById(R.id.btnStopService);
        btnSimulate = findViewById(R.id.btnSimulateEmergency);

        requestPermissions();

        btnStart.setOnClickListener(v -> {
            Intent i = new Intent(this, EmergencyService.class);
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                startForegroundService(i);
            } else {
                startService(i);
            }
            tvStatus.setText("Emergency monitoring is ON");
        });

        btnStop.setOnClickListener(v -> {
            stopService(new Intent(this, EmergencyService.class));
            tvStatus.setText("Emergency monitoring is OFF");
        });

        btnSimulate.setOnClickListener(v -> {
            Intent intent = new Intent(this, EmergencyAlertReceiver.class);
            intent.setAction("com.example.emergency.EMERGENCY_TRIGGERED");
            sendBroadcast(intent);
        });

    }

    private void requestPermissions() {

        if (ContextCompat.checkSelfPermission(this,
                Manifest.permission.SEND_SMS) != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this,
                    new String[]{Manifest.permission.SEND_SMS}, 1);
        }

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(this,
                    Manifest.permission.POST_NOTIFICATIONS)
                    != PackageManager.PERMISSION_GRANTED) {
                ActivityCompat.requestPermissions(this,
                        new String[]{Manifest.permission.POST_NOTIFICATIONS}, 2);
            }
        }
    }
}
