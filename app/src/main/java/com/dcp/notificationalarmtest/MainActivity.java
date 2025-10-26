package com.dcp.notificationalarmtest;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;

import android.app.AlarmManager;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

public class MainActivity extends AppCompatActivity {

    private LinearLayout notificationContainer;
    private Button settingsOpenBtn;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        settingsOpenBtn = (Button) findViewById(R.id.settingsBtn);
        notificationContainer = findViewById(R.id.notificationContainer);

        ActivityCompat.requestPermissions(MainActivity.this, new String[]{android.Manifest.permission.BIND_NOTIFICATION_LISTENER_SERVICE},
                PackageManager.PERMISSION_GRANTED);

        createNotificationChannel();

        BroadcastReceiver notificationReceiver = new BroadcastReceiver() {
            @Override
            public void onReceive(Context context, Intent intent) {
                // Extract notification data from the intent
                String packageName = intent.getStringExtra("packageName");
                String user = intent.getStringExtra("user");
                String time = intent.getStringExtra("time");
                String message = intent.getStringExtra("message");

                // Inflate the notification card layout
                View notificationCard = LayoutInflater.from(context).inflate(R.layout.notification_card, null);

                // Populate the notification card with notification data
                TextView appNameTextView = notificationCard.findViewById(R.id.appNameTextView);
                TextView dateTimeTextView = notificationCard.findViewById(R.id.dateTimeTextView);
                TextView msgTextView = notificationCard.findViewById(R.id.msgTextView);

                appNameTextView.setText(packageName);
                dateTimeTextView.setText(time);
                msgTextView.setText(message);

                // Add the notification card to the notification container
                notificationContainer.addView(notificationCard);

            }
        };

        // Register the BroadcastReceiver to receive notification broadcasts
        IntentFilter filter = new IntentFilter("NOTIFICATION_ACTION");
        registerReceiver(notificationReceiver, filter);

        settingsOpenBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(MainActivity.this, AlarmSettings.class);
                startActivity(intent);
            }
        });
    }

    private void createNotificationChannel() {
        // Create the NotificationChannel, but only on API 26+ because
        // the NotificationChannel class is not in the Support Library.
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            CharSequence name = "CHANNEL DININDU";
            String CHANNEL_ID = "CHANNEL_DCP";
            String description = "Channel Description";
            int importance = NotificationManager.IMPORTANCE_DEFAULT;
            NotificationChannel channel = new NotificationChannel(CHANNEL_ID, name, importance);
            channel.setDescription(description);
            // Register the channel with the system. You can't change the importance
            // or other notification behaviors after this.
            NotificationManager notificationManager = getSystemService(NotificationManager.class);
            notificationManager.createNotificationChannel(channel);
        }
    }

    public void OPEN_APP_ACCESS_SETTINGS(View view) {
        Intent intent = new Intent("android.settings.ACTION_NOTIFICATION_LISTENER_SETTINGS");
        startActivity(intent);
    }
}