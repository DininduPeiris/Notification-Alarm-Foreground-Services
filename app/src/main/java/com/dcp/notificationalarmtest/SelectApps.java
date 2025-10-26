package com.dcp.notificationalarmtest;

import androidx.appcompat.app.AppCompatActivity;

import android.content.Context;
import android.content.pm.ApplicationInfo;
import android.content.pm.PackageManager;
import android.graphics.drawable.Drawable;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.CheckBox;
import android.widget.CompoundButton;
import android.widget.ImageView;
import android.widget.ListView;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class SelectApps extends AppCompatActivity {

    private Set<AppInfo> selectedApps;
    private DatabaseHelper dbHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_select_apps);

        ListView listView = findViewById(R.id.listView);

        // Initialize selected apps set
        selectedApps = new HashSet<>();

        // Initialize DBHelper
        dbHelper = new DatabaseHelper(this);

        // Retrieve selected apps from the database
        String[] selectedAppsArrayDB = dbHelper.getSelectedApps();

        // Add selected apps to the selectedApps set
//        selectedApps.addAll(Arrays.asList(selectedAppsArray));

        List<AppInfo> installedAppsList = getInstalledApps();

        for (AppInfo installedApp: installedAppsList) {
            if (Arrays.stream(selectedAppsArrayDB).anyMatch(installedApp.getPackageName()::equals)){
                selectedApps.add(installedApp);
            }
        }


        // Display the list using ListView
        AppListAdapter adapter = new AppListAdapter(this, installedAppsList);
        listView.setAdapter(adapter);
    }

    // Method to get a list of all installed applications
    private List<AppInfo> getInstalledApps() {

        PackageManager packageManager = this.getPackageManager();
        List<ApplicationInfo> allAppsInfo = packageManager.getInstalledApplications(PackageManager.GET_META_DATA);
        List<AppInfo> installedApps = new ArrayList<>();

        for (ApplicationInfo info : allAppsInfo){
            String appPackageName = info.packageName;
            String appName = (String) packageManager.getApplicationLabel(info);
            Drawable appIcon = info.loadIcon(packageManager);

            if (appIcon != null){
                installedApps.add(new AppInfo(appName, appPackageName, appIcon));
            }
        }

        return installedApps;

    }

    // Custom adapter for the ListView
    private class AppListAdapter extends ArrayAdapter<AppInfo> {

        private Context mContext;

        public AppListAdapter(Context context, List<AppInfo> apps) {
            super(context, 0, apps);
            mContext = context;
        }

        @Override
        public View getView(int position, View convertView, ViewGroup parent) {
            final AppInfo appInfo = getItem(position);

            if (convertView == null) {
                convertView = LayoutInflater.from(getContext()).inflate(R.layout.item_app, parent, false);
            }

            CheckBox checkBox = convertView.findViewById(R.id.checkbox);
            ImageView icon = convertView.findViewById(R.id.icon);

            checkBox.setText(appInfo.getAppName());
            icon.setImageDrawable(appInfo.getAppIcon());

            checkBox.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
                @Override
                public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
                    if (isChecked) {
                        selectedApps.add(appInfo);
                        dbHelper.insertSelectedApp(appInfo.getPackageName());
                    } else {
                        selectedApps.remove(appInfo);
                        dbHelper.deleteSelectedApp(appInfo.getPackageName());
                    }
                }
            });

            // Set the checkbox state based on selection
            checkBox.setChecked(selectedApps.contains(appInfo));
            return convertView;
        }
    }

    // Inner class to represent app information including package name and icon
    public static class AppInfo {
        private String packageName;
        private String appName;
        private Drawable appIcon;

        public AppInfo(String appName, String packageName, Drawable appIcon) {
            this.appName = appName;
            this.packageName = packageName;
            this.appIcon = appIcon;
        }

        public String getAppName() {
            return appName;
        }

        public String getPackageName() {
            return packageName;
        }

        public Drawable getAppIcon() {
            return appIcon;
        }
    }
}