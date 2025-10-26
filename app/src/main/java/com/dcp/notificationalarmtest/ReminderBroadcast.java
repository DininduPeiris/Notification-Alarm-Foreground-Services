package com.dcp.notificationalarmtest;

import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.media.RingtoneManager;

import androidx.core.app.NotificationCompat;

public class ReminderBroadcast extends BroadcastReceiver {

    private static final int NOTIFICATION_ID = 123;

    @Override
    public void onReceive(Context context, Intent intent) {

        // Generate a unique request code
        int requestCode = Counter.getInstance().increaseCount();;

        // Retrieve the title and message from the intent
        String title = intent.getStringExtra("REMINDER_TITLE");
        String notificationMsg = intent.getStringExtra("CONTENT_TEXT");

        // Create an intent to start the desired activity when notification is clicked
        Intent activityIntent = new Intent(context, NotificationView.class);

        activityIntent.putExtra("REMINDER_TITLE", title);
        activityIntent.putExtra("CONTENT_TEXT", notificationMsg);

        activityIntent.setFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP | Intent.FLAG_ACTIVITY_CLEAR_TOP);
        PendingIntent pendingIntent = PendingIntent.getActivity(context, requestCode, activityIntent, PendingIntent.FLAG_IMMUTABLE);

        // Play the ringing tone // retrieve the tone from db ==========================================================================
        RingtoneSetting ringtoneSetting = RingtoneSetting.getInstance(context);
        ringtoneSetting.startAlarmRinging();

        // Build the notification
        NotificationCompat.Builder builder = new NotificationCompat.Builder(context, "CHANNEL_DCP")
                .setSmallIcon(R.drawable.ic_baseline_add_alert_24)
                .setContentTitle(title)
                .setContentText(notificationMsg)
                .setContentIntent(pendingIntent)
                .setPriority(NotificationCompat.PRIORITY_DEFAULT)
                .setAutoCancel(true);

        // Notify the user
        NotificationManager notificationManager = (NotificationManager) context.getSystemService(Context.NOTIFICATION_SERVICE);
        notificationManager.notify(NOTIFICATION_ID, builder.build());
    }

}
