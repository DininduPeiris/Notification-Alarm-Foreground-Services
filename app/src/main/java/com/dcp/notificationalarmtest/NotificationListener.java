package com.dcp.notificationalarmtest;

import android.app.AlarmManager;
import android.app.Notification;
import android.app.PendingIntent;
import android.content.Intent;
import android.content.pm.ApplicationInfo;
import android.content.pm.PackageManager;
import android.service.notification.NotificationListenerService;
import android.service.notification.StatusBarNotification;
import android.util.Log;

import java.text.DateFormat;
import java.util.Arrays;
import java.util.Calendar;
import java.util.Date;

public class NotificationListener extends NotificationListenerService {
    private static final String TAG = "NotificationListener";

    private int allAppsSelected;
    private DatabaseHelper dbHelper;
    private String[] selectedAppsArray;

    @Override
    public void onCreate() {
        super.onCreate();

        // Initialize DBHelper
        dbHelper = new DatabaseHelper(this);

        allAppsSelected = dbHelper.getAllAppsPermission();

        // Retrieve selected apps from the database
        selectedAppsArray = dbHelper.getSelectedApps();
    }

    @Override
    public void onNotificationPosted(StatusBarNotification sbn) {

        Log.d(TAG, "Notification posted from: " + sbn.getPackageName());
        Log.d(TAG, "Notification User: " + sbn.getUser());

        // Convert the time to a human-readable format
        DateFormat dateFormat = DateFormat.getDateTimeInstance();
        String formattedTime = dateFormat.format(new Date(sbn.getPostTime()));
        Log.d(TAG, "Notification Time: " + formattedTime);

        String notificationTitle = getMessageFromNotification(sbn.getNotification());
        String appName = getAppNameFromSbn(sbn);

        Calendar now = Calendar.getInstance();
        int currentHour = now.get(Calendar.HOUR_OF_DAY);
        int currentMinute = now.get(Calendar.MINUTE);

        int currentTimeInMinutes = currentHour * 60 + currentMinute;
        int selectedStartTimeInMinutes = dbHelper.loadSelectedStartTime();
        int selectedEndTimeInMinutes = dbHelper.loadSelectedEndTime();

        boolean isInTimeGap = false;

        if (selectedStartTimeInMinutes >= selectedEndTimeInMinutes){
            if (currentTimeInMinutes >= selectedStartTimeInMinutes && currentTimeInMinutes <= selectedEndTimeInMinutes) {
                isInTimeGap = true;
            }
        } else {
            if (currentTimeInMinutes >= selectedStartTimeInMinutes && currentTimeInMinutes <= 24*60){
                isInTimeGap = true;
            }
            if (currentTimeInMinutes <= selectedEndTimeInMinutes){
                isInTimeGap = true;
            }
        }

        int allTimePermission = dbHelper.getAllTimePermission();

        boolean acceptNotificationsInThisTime = false;

        if (allTimePermission == 0){
            acceptNotificationsInThisTime = true;
        } else {
            if (isInTimeGap){
                acceptNotificationsInThisTime = true;
            }
        }

        if (acceptNotificationsInThisTime && notificationTitle != "" && !sbn.getPackageName().equals("com.dcp.notificationalarmtest")){
            if (allAppsSelected == 0){
                Intent intent = new Intent("NOTIFICATION_ACTION");
                intent.putExtra("packageName", appName);
                intent.putExtra("user", sbn.getUser());
                intent.putExtra("time", formattedTime); // formattedTime is the human-readable time
                intent.putExtra("message", notificationTitle);
                popupNotification(sbn.getPackageName(), notificationTitle);
                sendBroadcast(intent);
            } else {
                boolean contains = Arrays.stream(selectedAppsArray).anyMatch(sbn.getPackageName()::equals);
                if (contains){
                    Intent intent = new Intent("NOTIFICATION_ACTION");
                    intent.putExtra("packageName", appName);
                    intent.putExtra("user", sbn.getUser());
                    intent.putExtra("time", formattedTime); // formattedTime is the human-readable time
                    intent.putExtra("message", notificationTitle);
                    popupNotification(sbn.getPackageName(), notificationTitle);
                    sendBroadcast(intent);
                }
            }

        }
    }

    @Override
    public void onNotificationRemoved(StatusBarNotification sbn) {
        Log.d(TAG, "Notification removed from: " + sbn.getPackageName());
    }

    // Method to extract the notification message
    private String getMessageFromNotification(Notification notification) {
        CharSequence text = notification.extras.getCharSequence(Notification.EXTRA_TEXT);
        if (text != null) {
            return text.toString();
        } else {
            return ""; // Or handle null case as per your requirement
        }
    }

    private void popupNotification(String packageName, String message) {

        // Generate a unique request code
        int requestCode = Counter.getInstance().increaseCount();

        Intent intent = new Intent(NotificationListener.this, ReminderBroadcast.class);
        intent.putExtra("REMINDER_TITLE", packageName);
        intent.putExtra("CONTENT_TEXT", message);
        PendingIntent pendingIntent = PendingIntent.getBroadcast(NotificationListener.this, requestCode, intent, PendingIntent.FLAG_IMMUTABLE);

        AlarmManager alarmManager = (AlarmManager) getSystemService(ALARM_SERVICE);

        long timeAtButtonClick = System.currentTimeMillis();

        alarmManager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, timeAtButtonClick, pendingIntent);
    }

    private String getAppNameFromSbn(StatusBarNotification sbn) {
        PackageManager packageManager = getPackageManager();
        String packageName = sbn.getPackageName();
        try {
            ApplicationInfo applicationInfo = packageManager.getApplicationInfo(packageName, PackageManager.GET_META_DATA);
            CharSequence appName = packageManager.getApplicationLabel(applicationInfo);
            return appName != null ? appName.toString() : packageName;
        } catch (PackageManager.NameNotFoundException e) {
            e.printStackTrace();
            return packageName; // Return package name if app name is not found
        }
    }

}
