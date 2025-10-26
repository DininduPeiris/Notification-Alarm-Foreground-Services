package com.dcp.notificationalarmtest;

import androidx.appcompat.app.AppCompatActivity;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TimePicker;

import java.util.Calendar;
import java.util.Date;

public class SelectTime extends AppCompatActivity {

    private TimePicker timePicker1;
    private TimePicker timePicker2;

    private int selectedStartTimeInMinutes;
    private int selectedEndTimeInMinutes;

    private int loadedStartTime;
    private int loadedEndTime;

    private Button saveBtn;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_select_time);

        timePicker1 = (TimePicker) findViewById(R.id.timePicker1);
        timePicker2 = (TimePicker) findViewById(R.id.timePicker2);

        DatabaseHelper databaseHelper = new DatabaseHelper(this);

        loadedStartTime = databaseHelper.loadSelectedStartTime();
        loadedEndTime = databaseHelper.loadSelectedEndTime();

        timePicker1.setHour(loadedStartTime / 60);
        timePicker1.setMinute(loadedStartTime % 60);

        timePicker2.setHour(loadedEndTime / 60);
        timePicker2.setMinute(loadedEndTime % 60);

        timePicker1.setOnTimeChangedListener(new TimePicker.OnTimeChangedListener() {
            @Override
            public void onTimeChanged(TimePicker view, int hourOfDay, int minute) {
                selectedStartTimeInMinutes = hourOfDay * 60 + minute;
            }
        });

        timePicker2.setOnTimeChangedListener(new TimePicker.OnTimeChangedListener() {
            @Override
            public void onTimeChanged(TimePicker view, int hourOfDay, int minute) {
                selectedEndTimeInMinutes = hourOfDay * 60 + minute;
            }
        });

        saveBtn = findViewById(R.id.saveBtn);

        saveBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                databaseHelper.saveSelectedTimes(selectedStartTimeInMinutes, selectedEndTimeInMinutes);
                finish();
            }
        });
    }
}