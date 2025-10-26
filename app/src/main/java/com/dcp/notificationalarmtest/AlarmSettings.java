package com.dcp.notificationalarmtest;

import androidx.appcompat.app.AppCompatActivity;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.TextView;

public class AlarmSettings extends AppCompatActivity {

    private Button saveSettingsBtn;
    private Button changeRingtoneBtn;
    private TextView ringtoneName;

    private RadioGroup radioGroup;
    private Button changeAppSelectionsBtn;

    private RadioGroup radioGroupTime;
    private Button changeTimeSelectionsBtn;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_alarm_settings);

        saveSettingsBtn = (Button) findViewById(R.id.saveSettingsBtn);
        changeRingtoneBtn = (Button) findViewById(R.id.changeRingtoneBtn);

        radioGroup = findViewById(R.id.groupRadio);
        changeAppSelectionsBtn = (Button) findViewById(R.id.changeAppSelectionsBtn);

        radioGroupTime = findViewById(R.id.groupRadioTime);
        changeTimeSelectionsBtn = (Button) findViewById(R.id.changeTimeSelectionsBtn);

        DatabaseHelper databaseHelper = new DatabaseHelper(this);

        int allAppsSelected = databaseHelper.getAllAppsPermission();
        ((RadioButton) radioGroup.getChildAt(allAppsSelected)).setChecked(true);

        int allTimeSelected = databaseHelper.getAllTimePermission();
        ((RadioButton) radioGroupTime.getChildAt(allTimeSelected)).setChecked(true);

        if (allAppsSelected == 0){
            changeAppSelectionsBtn.setVisibility(View.GONE);
        } else {
            changeAppSelectionsBtn.setVisibility(View.VISIBLE);
        }

        if (allTimeSelected == 0){
            changeTimeSelectionsBtn.setVisibility(View.GONE);
        } else {
            changeTimeSelectionsBtn.setVisibility(View.VISIBLE);
        }

        // Set a listener to listen for changes in the radio group
        radioGroup.setOnCheckedChangeListener(new RadioGroup.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(RadioGroup group, int checkedId) {
                // Check which radio button is selected
                RadioButton radioButton = findViewById(checkedId);
                if (radioButton != null && radioButton.getId() == R.id.radia_id2) {
                    // If the second option is selected, show the button
                    changeAppSelectionsBtn.setVisibility(View.VISIBLE);
                    databaseHelper.setAllAppsPermission(1);
                } else {
                    // If any other option is selected, hide the button
                    changeAppSelectionsBtn.setVisibility(View.GONE);
                    databaseHelper.setAllAppsPermission(0);
                }
            }
        });

        // Set a listener to listen for changes in the radio group
        radioGroupTime.setOnCheckedChangeListener(new RadioGroup.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(RadioGroup group, int checkedId) {
                // Check which radio button is selected
                RadioButton radioButton = findViewById(checkedId);
                if (radioButton != null && radioButton.getId() == R.id.radia_id2_time) {
                    // If the second option is selected, show the button
                    changeTimeSelectionsBtn.setVisibility(View.VISIBLE);
                    databaseHelper.setAllTimePermission(1);
                } else {
                    // If any other option is selected, hide the button
                    changeTimeSelectionsBtn.setVisibility(View.GONE);
                    databaseHelper.setAllTimePermission(0);
                }
            }
        });

        ringtoneName = (TextView) findViewById(R.id.ringtoneName);
        String ringtoneName_DB = databaseHelper.getRingtoneName();
        ringtoneName.setText(ringtoneName_DB);


        saveSettingsBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(AlarmSettings.this, MainActivity.class);
                intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                startActivity(intent);
                finish();
            }
        });

        changeRingtoneBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(AlarmSettings.this, NotificationToneSetting.class);
                startActivity(intent);
                finish();
            }
        });

        changeAppSelectionsBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(AlarmSettings.this, SelectApps.class);
                startActivity(intent);
//                finish();
            }
        });

        changeTimeSelectionsBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(AlarmSettings.this, SelectTime.class);
                startActivity(intent);
//                finish();
            }
        });
    }
}