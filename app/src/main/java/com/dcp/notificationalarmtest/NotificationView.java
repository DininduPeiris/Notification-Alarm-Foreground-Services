package com.dcp.notificationalarmtest;

import androidx.appcompat.app.AppCompatActivity;

import android.app.AlarmManager;
import android.app.PendingIntent;
import android.content.Intent;
import android.media.RingtoneManager;
import android.os.Bundle;
import android.view.View;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.TextView;
import android.widget.Toast;

public class NotificationView extends AppCompatActivity {

    private String packageName;
    private String message;

    private TextView appNameTextView;
    private TextView notificationMsgTextView;
    private RadioGroup radioGroup;

    private RingtoneSetting ringtoneSetting = RingtoneSetting.getInstance(this);

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_notification_view);

        packageName = getIntent().getStringExtra("REMINDER_TITLE");
        message = getIntent().getStringExtra("CONTENT_TEXT");

        radioGroup = (RadioGroup) findViewById(R.id.groupRadio);

        radioGroup.setOnCheckedChangeListener(new RadioGroup.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(RadioGroup group, int checkedId) {
                // Get the selected Radio Button
                RadioButton
                        radioButton
                        = (RadioButton) group
                        .findViewById(checkedId);
            }
        });

        // Display information in TextViews or any other views
        appNameTextView = findViewById(R.id.appNameTextView);
        notificationMsgTextView = findViewById(R.id.notificationMsg);

        // Update views with notification details
        updateNotificationView(packageName, message);

    }

    // Method to update the NotificationView with new notification details
    private void updateNotificationView(String appName, String notificationMsg) {
        appNameTextView.setText(appName);
        notificationMsgTextView.setText(notificationMsg);
    }

    public void stopAlarm(View view) {
        ringtoneSetting.stopAlarmRinging();
        finish();
    }

    public void snoozeAlarm(View view){
        ringtoneSetting.stopAlarmRinging();

        // Generate a unique request code
        int requestCode = Counter.getInstance().increaseCount();;

        int snoozeMin = 5;

        int selectedId = radioGroup.getCheckedRadioButtonId();

        if (selectedId == -1) {
            snoozeMin = 5;
        }
        else {
            RadioButton radioButton
                    = (RadioButton)radioGroup
                    .findViewById(selectedId);

            if (radioButton.getText().equals("10 Minutes")){
                snoozeMin = 10;
            }else if (radioButton.getText().equals("20 Minutes")){
                snoozeMin = 20;
            }

        }

        Toast.makeText(NotificationView.this, "Reminder Set!", Toast.LENGTH_SHORT).show();

        Intent intent = new Intent(NotificationView.this, ReminderBroadcast.class);
        intent.putExtra("REMINDER_TITLE", packageName);
        intent.putExtra("CONTENT_TEXT", message);
        PendingIntent pendingIntent = PendingIntent.getBroadcast(NotificationView.this, requestCode, intent, PendingIntent.FLAG_IMMUTABLE);

        AlarmManager alarmManager = (AlarmManager) getSystemService(ALARM_SERVICE);

        long timeAtButtonClick = System.currentTimeMillis();
        long delayTime = 1000 * snoozeMin * 60;

        alarmManager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, timeAtButtonClick + delayTime, pendingIntent);
        finish();
    }
}