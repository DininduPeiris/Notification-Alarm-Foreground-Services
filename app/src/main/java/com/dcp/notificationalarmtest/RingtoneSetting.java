package com.dcp.notificationalarmtest;

import android.content.Context;
import android.media.Ringtone;
import android.media.RingtoneManager;
import android.net.Uri;

public class RingtoneSetting {

    private static RingtoneSetting single_instance = null;
    private Ringtone alarmRingtone;
    private static Context context;
    private Uri ringtoneUri;

    DatabaseHelper databaseHelper;

    public void setRingtoneUri(Uri ringtoneUri) {
        this.ringtoneUri = ringtoneUri;
    }

    private RingtoneSetting(Context context) {
        this.context = context;
        databaseHelper = new DatabaseHelper(context);

        Uri temp = Uri.parse(databaseHelper.getRingtone());
        if (temp != null){
            this.ringtoneUri = temp;
        } else {
            this.ringtoneUri = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_ALARM);
        }

    }

    public static RingtoneSetting getInstance(Context context)
    {
        if (single_instance == null)

            single_instance = new RingtoneSetting(context);

        return single_instance;
    }

    public void stopAlarmRinging() {
        if (alarmRingtone != null && alarmRingtone.isPlaying()) {
            alarmRingtone.stop();
        }
    }

    public void startAlarmRinging() {
        if (alarmRingtone != null) {
            if (alarmRingtone.isPlaying()) {
                alarmRingtone.stop();
            }
            alarmRingtone.play();
        }else{
            alarmRingtone = RingtoneManager.getRingtone(context, ringtoneUri);
            alarmRingtone.play();
        }

    }
}
