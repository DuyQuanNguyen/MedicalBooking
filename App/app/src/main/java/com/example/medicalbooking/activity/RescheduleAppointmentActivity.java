package com.example.medicalbooking.activity;

import android.app.DatePickerDialog;
import android.app.TimePickerDialog;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.Nullable;

import com.example.medicalbooking.R;
import com.example.medicalbooking.factory.Factory;
import com.example.medicalbooking.utils.DateTimeUtils;
import com.example.medicalbooking.utils.HttpRequest;
import com.example.medicalbooking.utils.NotificationUtil;

import org.json.JSONObject;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.HashMap;
import java.util.Locale;

public class RescheduleAppointmentActivity extends BaseActivity implements View.OnClickListener{

    private Calendar selectedDateTime;

    private ImageView backArrow;
    private LinearLayout dateTimePicker;
    private TextView dateTimeText;
    private Button confirmButton;
    private int appointmentId = -1;
    private Calendar curTime;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_reschedule_appointment); // You should create this layout

        appointmentId = getIntent().getIntExtra("appointment_id", -1);
        if (appointmentId == -1) {
            Toast.makeText(this, "Invalid appointment ID", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }
        curTime = DateTimeUtils.parseDateTime(getIntent().getStringExtra("cur_time"), "yyyy-MM-dd HH:mm:ss");

        initUI();
    }

    private void initUI() {
        backArrow = findViewById(R.id.backArrow);
        dateTimePicker = findViewById(R.id.dateTimePicker);
        dateTimeText = findViewById(R.id.dateTimeText);
        confirmButton = findViewById(R.id.confirmButton);

        backArrow.setOnClickListener(this);

        selectedDateTime = curTime;
        updateDateTimeText(); // Initial value

        dateTimePicker.setOnClickListener(this);
        confirmButton.setOnClickListener(this);
    }

    private void showDateTimePicker() {
        new DatePickerDialog(this, (view, year, month, dayOfMonth) -> {
            selectedDateTime.set(Calendar.YEAR, year);
            selectedDateTime.set(Calendar.MONTH, month);
            selectedDateTime.set(Calendar.DAY_OF_MONTH, dayOfMonth);

            // Show time picker after date is picked
            new TimePickerDialog(this, (timeView, hourOfDay, minute) -> {
                selectedDateTime.set(Calendar.HOUR_OF_DAY, hourOfDay);
                selectedDateTime.set(Calendar.MINUTE, minute);
                selectedDateTime.set(Calendar.SECOND, 0);
                updateDateTimeText();
            }, curTime.get(Calendar.HOUR_OF_DAY), curTime.get(Calendar.MINUTE), false).show();

        }, curTime.get(Calendar.YEAR), curTime.get(Calendar.MONTH), curTime.get(Calendar.DAY_OF_MONTH)).show();
    }

    private void updateDateTimeText() {
        SimpleDateFormat formatter = new SimpleDateFormat("MMM dd, yyyy · hh:mm a", Locale.getDefault());
        dateTimeText.setText(formatter.format(selectedDateTime.getTime()));
    }

    private void sendRescheduleRequest() {
        HashMap<String, String> headers = new HashMap<>();
        headers.put("Content-Type", "application/json");
        headers.put("authorization", Factory.getToken());

        JSONObject body = new JSONObject();
        try {
            body.put("user_id", Factory.getCurrentUser().getUserId());
            body.put("appointment_time", DateTimeUtils.toString(curTime, "yyyy-MM-dd HH:mm:ss"));
        } catch (Exception e) {
            e.printStackTrace();
        }

        HttpRequest httpRequest = new HttpRequest(this);
        httpRequest.executeJsonRequest("POST", Factory.getHostApi() + "/api/appointments/update/time/" + appointmentId, headers, body, new HttpRequest.JsonRequestCallback() {
            @Override
            public void onResponse(int statusCode, JSONObject response) {
                if(response.has("doctor_uid") && response.has("doctor_id")) {
                    try {
                        String notificationMessage = Factory.getCurrentUser().getFullName() + " has changed the appointment time to "
                                + DateTimeUtils.toString(selectedDateTime, "HH:mm MMM dd yyyy");
                        NotificationUtil.sendNotification(getBaseContext(), response.getString("doctor_uid"), notificationMessage);
                        NotificationUtil.storeNotification(response.getInt("doctor_id"), "Appointment booking", notificationMessage, "appointment");

                        runOnUiThread(() -> {
                            Toast.makeText(RescheduleAppointmentActivity.this, "Appointment rescheduled", Toast.LENGTH_SHORT).show();
                            finish();
                        });
                    } catch (Exception e) {
//                        Log.e("RescheduleAppointmentActivity", e.getMessage());
                    }
                }
            }

            @Override
            public void onErrorResponse(int statusCode, String response, com.android.volley.VolleyError error) {
                runOnUiThread(() -> {
                    Toast.makeText(RescheduleAppointmentActivity.this, "Failed to reschedule", Toast.LENGTH_SHORT).show();
                });
            }
        });
    }

    @Override
    public void onClick(View v) {
        int id = v.getId();
        if(id == R.id.backArrow) {
            this.finish();
        }
        else if(id == R.id.dateTimePicker) {
            showDateTimePicker();
        }
        else if(id == R.id.confirmButton) {
            sendRescheduleRequest();
        }
    }
}
