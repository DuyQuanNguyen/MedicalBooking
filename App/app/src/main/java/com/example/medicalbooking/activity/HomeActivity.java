package com.example.medicalbooking.activity;

import android.Manifest;
import android.annotation.SuppressLint;
import android.app.AlarmManager;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Bundle;
import android.provider.Settings;
import android.util.Log;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.constraintlayout.widget.ConstraintLayout;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

import com.android.volley.VolleyError;
import com.example.medicalbooking.R;
import com.example.medicalbooking.factory.Factory;
import com.example.medicalbooking.utils.HttpRequest;

import org.json.JSONObject;

import java.util.HashMap;

public class HomeActivity extends BaseActivity implements View.OnClickListener {

    private TextView notificationCount;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_home);

        initUI();
    }

    @Override
    protected void onStart() {
        super.onStart();
        requestNotificationPermission();
    }

    @Override
    protected void onResume() {
        super.onResume();
        getUnreadNotificationCount();
    }

    private void initUI() {
        notificationCount = findViewById(R.id.notificationBadge);
        ((LinearLayout) findViewById(R.id.bookAppointmentLayout)).setOnClickListener(this);
        ((LinearLayout) findViewById(R.id.upcomingAppointmentsLayout)).setOnClickListener(this);
        ((LinearLayout) findViewById(R.id.medicalHistoryLayout)).setOnClickListener(this);
        ((LinearLayout) findViewById(R.id.medicationReminderLayout)).setOnClickListener(this);
        ((LinearLayout) findViewById(R.id.mapLayout)).setOnClickListener(this);
        ((ConstraintLayout) findViewById(R.id.notificationIconLayout)).setOnClickListener(this);
        ((ImageView) findViewById(R.id.settingsIcon)).setOnClickListener(this);
        ((ImageView) findViewById(R.id.profileIcon)).setOnClickListener(this);
    }

    private void requestNotificationPermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS)
                    != PackageManager.PERMISSION_GRANTED) {
                ActivityCompat.requestPermissions(
                        this,
                        new String[]{Manifest.permission.POST_NOTIFICATIONS},
                        101
                );
            }
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            AlarmManager alarmManager = (AlarmManager) getSystemService(Context.ALARM_SERVICE);
            if (!alarmManager.canScheduleExactAlarms()) {
                Intent reqIntent = new Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM);
                startActivity(reqIntent);
            }
        }
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);

        if (requestCode == 101) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                Toast.makeText(this, "Notification permission granted", Toast.LENGTH_SHORT).show();
            } else {
                Toast.makeText(this, "Notification permission denied", Toast.LENGTH_SHORT).show();
            }
        }
    }

    private void getUnreadNotificationCount() {
        HttpRequest httpRequest = new HttpRequest(this);

        // Set headers
        HashMap<String, String> headers = new HashMap<>();
        headers.put("Content-Type", "application/json");
        headers.put("authorization", Factory.getToken());

        // Prepare body
        JSONObject body = new JSONObject();
        try {
            body.put("user_id", Factory.getCurrentUser().getUserId());
        } catch (Exception e) {
            e.printStackTrace();
        }

        httpRequest.executeJsonRequest("POST", Factory.getHostApi() + "/api/notifications/unread-count",
            headers, body, new HttpRequest.JsonRequestCallback() {
                @Override
                public void onResponse(int statusCode, JSONObject response) {
                    try {
                        notificationCount.setText("" + response.getJSONObject("data").getInt("unread_count"));
                    }
                    catch (Exception e) {
                        e.printStackTrace();
                        Toast.makeText(HomeActivity.this, "Parsing error", Toast.LENGTH_SHORT).show();
                    }
                }

                @Override
                public void onErrorResponse(int statusCode, String response, VolleyError error) {
                    Log.e("HomeActivity", "load unread notification count error(" + statusCode + ": " + error.toString());
                }
            }
        );
    }

    @Override
    public void onClick(View v) {
        int id = v.getId();
        if(id == R.id.bookAppointmentLayout) {
            nextActivity(BookAppointmentActivity.class);
        }
        else if(id == R.id.upcomingAppointmentsLayout) {
            nextActivity(UpcomingAppointmentsActivity.class);
        }
        else if(id == R.id.medicalHistoryLayout) {
            nextActivity(TreatmentHistoryActivity.class);
        }
        else if(id == R.id.medicationReminderLayout) {
            nextActivity(MedicationReminderActivity.class);
        }
        else if(id == R.id.mapLayout) {
            nextActivity(HospitalLocatorActivity.class);
        }
        else if(id == R.id.notificationIconLayout) {
            nextActivity(NotificationsActivity.class);
        }
        else if(id == R.id.settingsIcon) {
            nextActivity(SettingsActivity.class);
        }
        else if(id == R.id.profileIcon) {
            nextActivity(ProfileActivity.class);
        }
    }

    @SuppressLint("MissingSuperCall")
    @Override
    public void onBackPressed() {

    }
}
