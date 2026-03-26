package com.example.medicalbooking.activity;

import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.ImageView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.android.volley.VolleyError;
import com.example.medicalbooking.R;
import com.example.medicalbooking.adapter.AppointmentAdapter;
import com.example.medicalbooking.factory.Factory;
import com.example.medicalbooking.model.Appointment;
import com.example.medicalbooking.utils.HttpRequest;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

public class UpcomingAppointmentsActivity extends BaseActivity implements View.OnClickListener {

    private ImageView backArrow;
    private RecyclerView appointmentsRecyclerView;
    private AppointmentAdapter adapter;
    private List<Appointment> appointmentList;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_upcoming_appointments);

        initUI();
    }

    @Override
    protected void onResume() {
        super.onResume();
        if(Factory.getCurrentUser().getRole().equals("doctor"))
            loadUpcomingAppointmentForDoctor();
        else
            loadUpcomingAppointmentForUser();
    }

    private void initUI() {
        backArrow = findViewById(R.id.backArrow);
        appointmentsRecyclerView = findViewById(R.id.appointmentsRecyclerView);
        appointmentsRecyclerView.setLayoutManager(new LinearLayoutManager(this));

        backArrow.setOnClickListener(this);
    }

    private void loadUpcomingAppointmentForUser() {
        HttpRequest httpRequest = new HttpRequest(this);

        // Set headers
        HashMap<String, String> headers = new HashMap<>();
        headers.put("Content-Type", "application/json");
        headers.put("authorization", Factory.getToken());

        JSONObject body = new JSONObject();
        try {
            body.put("user_id", Factory.getCurrentUser().getUserId());
        } catch (Exception e) {
            //
        }

        appointmentList = new ArrayList<>();

        httpRequest.executeJsonRequest("POST", Factory.getHostApi() + "/api/appointments/upcoming/user",
                headers, body, new HttpRequest.JsonRequestCallback() {
            @Override
            public void onResponse(int statusCode, JSONObject response) {
                try {
                    JSONArray jsonArray = response.getJSONArray("data");

                    for (int i = 0; i < jsonArray.length(); i++) {
                        JSONObject obj = jsonArray.getJSONObject(i);
                        Appointment appointment = new Appointment(
                                obj.getInt("appointment_id"),
                                obj.getString("appointment_time"),
                                obj.getString("doctor_name"),
                                obj.getString("clinic_name"),
                                "",
                                obj.getString("symptoms"));
                        appointmentList.add(appointment);
                    }

                    adapter = new AppointmentAdapter(appointmentList, false, new AppointmentAdapter.OnAppointmentActionListener() {
                        @Override
                        public void onCancelClicked(Appointment appointment, int position) {
                            new AlertDialog.Builder(UpcomingAppointmentsActivity.this)
                                    .setTitle("Cancel Appointment")
                                    .setMessage("Are you sure you want to cancel this appointment?")
                                    .setPositiveButton("Yes", (dialog, which) -> {
                                        cancelAppointment(appointment.getAppointmentId());
                                    })
                                    .setNegativeButton("No", null)
                                    .show();
                        }

                        @Override
                        public void onRescheduleClicked(Appointment appointment, int position) {
                            Bundle bundle = new Bundle();
                            bundle.putInt("appointment_id", appointment.getAppointmentId());
                            bundle.putString("cur_time", appointment.getAppointmentTime());
                            nextActivityWithParam(RescheduleAppointmentActivity.class, bundle);
                        }

                        @Override
                        public void onTreatmentUpdateClicked(Appointment appointment, int position) {

                        }
                    });
                    appointmentsRecyclerView.setAdapter(adapter);
                }
                catch (Exception e) {
                    e.printStackTrace();
                    Toast.makeText(UpcomingAppointmentsActivity.this, "Parsing error", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onErrorResponse(int statusCode, String response, VolleyError error) {
                Log.e("UpcomingAppointmentsActivity", "loadUpcomingAppointments error(" + statusCode + ": " + error.toString());
            }
        });
    }

    private void loadUpcomingAppointmentForDoctor() {
        HttpRequest httpRequest = new HttpRequest(this);

        // Set headers
        HashMap<String, String> headers = new HashMap<>();
        headers.put("Content-Type", "application/json");
        headers.put("authorization", Factory.getToken());

        JSONObject body = new JSONObject();
        try {
            body.put("user_id", Factory.getCurrentUser().getUserId());
        } catch (Exception e) {
            //
        }

        appointmentList = new ArrayList<>();

        httpRequest.executeJsonRequest("POST", Factory.getHostApi() + "/api/appointments/doctor",
                headers, body, new HttpRequest.JsonRequestCallback() {
            @Override
            public void onResponse(int statusCode, JSONObject response) {
                try {
                    JSONArray jsonArray = response.getJSONArray("data");

                    for (int i = 0; i < jsonArray.length(); i++) {
                        JSONObject obj = jsonArray.getJSONObject(i);
                        Appointment appointment = new Appointment(
                                obj.getInt("appointment_id"),
                                obj.getString("appointment_time"),
                                "",
                                "",
                                obj.getString("patient_name"),
                                obj.getString("symptoms"));
                        appointmentList.add(appointment);
                    }

                    if(jsonArray.length() == 0) {

                    }

                    adapter = new AppointmentAdapter(appointmentList, true, new AppointmentAdapter.OnAppointmentActionListener() {
                        @Override
                        public void onCancelClicked(Appointment appointment, int position) {

                        }

                        @Override
                        public void onRescheduleClicked(Appointment appointment, int position) {

                        }

                        @Override
                        public void onTreatmentUpdateClicked(Appointment appointment, int position) {
                            Bundle bundle = new Bundle();
                            bundle.putInt("appointment_id", appointment.getAppointmentId());
                            nextActivityWithParam(UpdateTreatmentActivity.class, bundle);
                        }
                    });
                    appointmentsRecyclerView.setAdapter(adapter);
                }
                catch (Exception e) {
                    e.printStackTrace();
                    Toast.makeText(UpcomingAppointmentsActivity.this, "Parsing error", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onErrorResponse(int statusCode, String response, VolleyError error) {
                Log.e("UpcomingAppointmentsActivity", "loadUpcomingAppointments error(" + statusCode + ": " + error.toString());
            }
        });
    }

    private void cancelAppointment(int appointmentId) {
        HttpRequest httpRequest = new HttpRequest(this);

        // Set headers
        HashMap<String, String> headers = new HashMap<>();
        headers.put("Content-Type", "application/json");
        headers.put("authorization", Factory.getToken());

        JSONObject body = new JSONObject();
        try {
            body.put("user_id", Factory.getCurrentUser().getUserId());
        } catch (Exception e) {
            //
        }

        appointmentList = new ArrayList<>();

        httpRequest.executeJsonRequest("POST", Factory.getHostApi() + "/api/appointments/cancel/" + appointmentId,
            headers, body, new HttpRequest.JsonRequestCallback() {
                @Override
                public void onResponse(int statusCode, JSONObject response) {
                    try {
                        Toast.makeText(getBaseContext(), "Appointment cancelled", Toast.LENGTH_SHORT).show();
                        loadUpcomingAppointmentForUser();
                    }
                    catch (Exception e) {
                        e.printStackTrace();
                    }
                }

                @Override
                public void onErrorResponse(int statusCode, String response, VolleyError error) {
                    Log.e("UpcomingAppointmentsActivity", "cancelAppointment error(" + statusCode + ": " + error.toString());
                }
            });
    }

    @Override
    public void onClick(View v) {
        int id = v.getId();
        if(id == R.id.backArrow) {
            this.finish();
        }
    }
}
