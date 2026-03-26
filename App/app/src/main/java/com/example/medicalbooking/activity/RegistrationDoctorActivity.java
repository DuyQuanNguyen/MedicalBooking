package com.example.medicalbooking.activity;

import android.os.Bundle;
import android.text.TextUtils;
import android.util.Log;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import com.android.volley.VolleyError;
import com.example.medicalbooking.R;
import com.example.medicalbooking.factory.Factory;
import com.example.medicalbooking.model.Clinic;
import com.example.medicalbooking.model.Specialty;
import com.example.medicalbooking.utils.HttpRequest;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

public class RegistrationDoctorActivity extends BaseActivity implements View.OnClickListener {

    private ImageView backArrow;
    private EditText fullNameEditText, emailEditText, passwordEditText, confirmPasswordEditText;
    private Spinner specialtySpinner, clinicSpinner;
    private Button registerButton;
    private TextView loginLink;
    private FirebaseAuth mAuth;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_registration_doctor);

        // Initialize Firebase Auth
        mAuth = FirebaseAuth.getInstance();

        initUI();
    }

    private void initUI() {
        fullNameEditText = findViewById(R.id.fullNameEditText);
        emailEditText = findViewById(R.id.emailEditText);
        passwordEditText = findViewById(R.id.passwordEditText);
        specialtySpinner = findViewById(R.id.specializationSpinner);
        clinicSpinner = findViewById(R.id.clinicSpinner);
        confirmPasswordEditText = findViewById(R.id.confirmPasswordEditText);
        registerButton = findViewById(R.id.registerButton);
        backArrow = findViewById(R.id.backArrow);
        loginLink = findViewById(R.id.loginLink);

        // Specialties
        loadSpecialties();
        specialtySpinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                Specialty selectedSpecialty = (Specialty) specialtySpinner.getSelectedItem();
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {

            }
        });

        // Clinics
        loadClinics();
        clinicSpinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {

            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {

            }
        });

        backArrow.setOnClickListener(this);
        registerButton.setOnClickListener(this);
        loginLink.setOnClickListener(this);
    }

    private void loadSpecialties() {
        HttpRequest httpRequest = new HttpRequest(this);

        // Set headers
        HashMap<String, String> headers = new HashMap<>();

        List<Specialty> specialties = new ArrayList<>();
        specialties.add(new Specialty(-1, "Choose specialty", ""));

        httpRequest.executeJsonRequest("GET", Factory.getHostApi() + "/api/specialties", headers, new JSONObject(), new HttpRequest.JsonRequestCallback() {
            @Override
            public void onResponse(int statusCode, JSONObject response) {
                try {
                    JSONArray jsonArray = response.getJSONArray("data");

                    for (int i = 0; i < jsonArray.length(); i++) {
                        JSONObject obj = jsonArray.getJSONObject(i);
                        Specialty s = new Specialty(obj.getInt("specialty_id"), obj.getString("name"), obj.getString("description"));
                        specialties.add(s);
                    }

                    ArrayAdapter<Specialty> departmentAdapter = new ArrayAdapter<Specialty>(getBaseContext(), android.R.layout.simple_spinner_dropdown_item, specialties);
                    specialtySpinner.setAdapter(departmentAdapter);
                }
                catch (Exception e) {
                    e.printStackTrace();
                    Toast.makeText(RegistrationDoctorActivity.this, "Parsing error", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onErrorResponse(int statusCode, String response, VolleyError error) {
                Toast.makeText(RegistrationDoctorActivity.this, "Failed to load specialties", Toast.LENGTH_SHORT).show();
                Log.e("RegistrationDoctorActivity",  "loadSpecialties error: " + error.toString());
            }
        });
    }

    private void loadClinics() {
        HttpRequest httpRequest = new HttpRequest(this);

        // Set headers
        HashMap<String, String> headers = new HashMap<>();

        List<Clinic> clinics = new ArrayList<>();
        clinics.add(new Clinic(-1, "Choose clinics", "", 0, 0, ""));

        httpRequest.executeJsonRequest("GET", Factory.getHostApi() + "/api/clinics", headers, new JSONObject(), new HttpRequest.JsonRequestCallback() {
            @Override
            public void onResponse(int statusCode, JSONObject response) {
                try {
                    JSONArray jsonArray = response.getJSONArray("data");

                    for (int i = 0; i < jsonArray.length(); i++) {
                        JSONObject obj = jsonArray.getJSONObject(i);
                        Clinic s = new Clinic(obj.getInt("clinic_id"), obj.getString("name"), obj.getString("address"),
                                obj.getDouble("latitude"), obj.getDouble("longitude"), obj.getString("phone_number"));
                        clinics.add(s);
                    }

                    ArrayAdapter<Clinic> clinicAdapter = new ArrayAdapter<Clinic>(getBaseContext(), android.R.layout.simple_spinner_dropdown_item, clinics);
                    clinicSpinner.setAdapter(clinicAdapter);
                }
                catch (Exception e) {
                    e.printStackTrace();
                    Toast.makeText(RegistrationDoctorActivity.this, "Parsing error", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onErrorResponse(int statusCode, String response, VolleyError error) {
                Toast.makeText(RegistrationDoctorActivity.this, "Failed to load clinics", Toast.LENGTH_SHORT).show();
                Log.e("RegistrationDoctorActivity",  "loadClinics error: " + error.toString());
            }
        });
    }

    private void registerUser() {
        String fullName = fullNameEditText.getText().toString().trim();
        String email = emailEditText.getText().toString().trim();
        String password = passwordEditText.getText().toString();
        String confirmPassword = confirmPasswordEditText.getText().toString();

        // Validation
        if (TextUtils.isEmpty(fullName)) {
            fullNameEditText.setError("Full name is required");
            return;
        }
        if (TextUtils.isEmpty(email)) {
            emailEditText.setError("Email is required");
            return;
        }
        if (TextUtils.isEmpty(password)) {
            passwordEditText.setError("Password is required");
            return;
        }
        if (password.length() < 6) {
            passwordEditText.setError("Password must be at least 6 characters");
            return;
        }
        if (!password.equals(confirmPassword)) {
            confirmPasswordEditText.setError("Passwords do not match");
            return;
        }

        // Register with Firebase
        registerButton.setEnabled(false);
        registerButton.setText("Registering...");

        mAuth.createUserWithEmailAndPassword(email, password)
                .addOnCompleteListener(task -> {
                    registerButton.setEnabled(true);
                    registerButton.setText("Register");

                    if (task.isSuccessful()) {
                        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
                        if(user != null) {
                            callRegisterApi(user.getUid(), fullName, email);
                        }
                    } else {
                        Toast.makeText(this, "Error: " + task.getException().getMessage(), Toast.LENGTH_LONG).show();
                    }
                });
    }

    private void callRegisterApi(String firebaseUid, String fullName, String email) {
        String url = Factory.getHostApi() +  "/api/users/register";

        HttpRequest httpRequest = new HttpRequest(this);

        // Set headers
        HashMap<String, String> headers = new HashMap<>();
        headers.put("Content-Type", "application/json");

        // Build JSON body
        JSONObject body = new JSONObject();
        try {
            body.put("firebase_uid", firebaseUid);
            body.put("full_name", fullName);
            body.put("email", email);
            body.put("phone_number", "");
            body.put("gender", "male");
            body.put("date_of_birth", "1900-01-01");
            body.put("address", "");
            body.put("role", "doctor");
            body.put("specialty_id", ((Specialty) specialtySpinner.getSelectedItem()).getSpecialtyId());
            body.put("clinic_id", ((Clinic) clinicSpinner.getSelectedItem()).getClinicId());
        } catch (Exception e) {
            Toast.makeText(this, "Error creating request body", Toast.LENGTH_SHORT).show();
            return;
        }

        // Call API
        httpRequest.executeJsonRequest("POST", url, headers, body, new HttpRequest.JsonRequestCallback() {
            @Override
            public void onResponse(int statusCode, JSONObject response) {
                // Success
                Toast.makeText(getApplicationContext(), "Registration successful!", Toast.LENGTH_SHORT).show();
                nextActivityNoBack(LoginActivity.class);
            }

            @Override
            public void onErrorResponse(int statusCode, String response, VolleyError error) {
                Toast.makeText(RegistrationDoctorActivity.this, "API error: " + response, Toast.LENGTH_LONG).show();
            }
        });
    }


    @Override
    public void onClick(View v) {
        int id = v.getId();
        if(id == R.id.loginLink) {
            nextActivity(LoginActivity.class);
        }
        else if(id == R.id.registerButton) {
            registerUser();
        }
        else if(id == R.id.backArrow) {
            this.finish();
        }
    }
}
