package com.example.medicalbooking.activity;

import android.app.DatePickerDialog;
import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Spinner;
import android.widget.Toast;

import com.example.medicalbooking.R;
import com.example.medicalbooking.factory.Factory;
import com.example.medicalbooking.model.User;
import com.example.medicalbooking.utils.DateTimeUtils;
import com.example.medicalbooking.utils.HttpRequest;

import org.json.JSONObject;

import java.util.Calendar;
import java.util.HashMap;

public class UpdateProfileActivity extends BaseActivity implements View.OnClickListener{

    private ImageView backArrow;
    private EditText fullNameEditText, phoneEditText, dobEditText, addressEditText;
    private Spinner genderSpinner;
    private Button updateButton;
    private ArrayAdapter<String> genderAdapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_update_profile);

        initUI();
        loadUserInfo();
    }

    private void initUI() {
        backArrow = findViewById(R.id.backArrow);
        fullNameEditText = findViewById(R.id.fullNameEditText);
        phoneEditText = findViewById(R.id.phoneEditText);
        genderSpinner = findViewById(R.id.genderSpinner);
        dobEditText = findViewById(R.id.dobEditText);
        addressEditText = findViewById(R.id.addressEditText);
        updateButton = findViewById(R.id.updateButton);

        String[] genderOptions = {"Male", "Female"};
        genderAdapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, genderOptions);
        genderAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        genderSpinner.setAdapter(genderAdapter);

        backArrow.setOnClickListener(this);
        dobEditText.setOnClickListener(this);
        updateButton.setOnClickListener(this);
    }

    private void loadUserInfo() {
        User currentUser = Factory.getCurrentUser();
        if (currentUser == null) return;

        fullNameEditText.setText(currentUser.getFullName());
        phoneEditText.setText(currentUser.getPhoneNumber());
        addressEditText.setText(currentUser.getAddress());

        // Set gender in Spinner
        String gender = currentUser.getGender();
        if (gender != null) {
            int spinnerPosition = genderAdapter.getPosition(gender);
            genderSpinner.setSelection(spinnerPosition);
        }

        // Set DOB (assuming it’s in format yyyy-MM-dd)
        String dob = currentUser.getDateOfBirth();
        if (dob != null) {
            dobEditText.setText(DateTimeUtils.toString(DateTimeUtils.parseDateTime(dob, "yyyy-MM-dd"), "dd/MM/yyyy"));
        }
    }

    private void updateProfile() {
        String fullName = fullNameEditText.getText().toString().trim();
        String phone = phoneEditText.getText().toString().trim();
        String gender = genderSpinner.getSelectedItem().toString();
        String dob = DateTimeUtils.toString(DateTimeUtils.parseDateTime(dobEditText.getText().toString().trim(), "dd/MM/yyyy"), "yyyy-MM-dd");
        String address = addressEditText.getText().toString().trim();

        if (fullName.isEmpty() || phone.isEmpty() || dob.isEmpty() || address.isEmpty()) {
            Toast.makeText(this, "Please fill in all fields", Toast.LENGTH_SHORT).show();
            return;
        }

        int userId = Factory.getCurrentUser().getUserId();

        HashMap<String, String> headers = new HashMap<>();
        headers.put("Content-Type", "application/json");
        headers.put("authorization", Factory.getToken());

        // Build JSON
        JSONObject json = new JSONObject();
        try {
            json.put("user_id", Factory.getCurrentUser().getUserId());
            json.put("full_name", fullName);
            json.put("phone_number", phone);
            json.put("gender", gender);
            json.put("date_of_birth", dob);
            json.put("address", address);
        } catch (Exception e) {
            e.printStackTrace();
        }

        HttpRequest httpRequest = new HttpRequest(this);
        httpRequest.executeJsonRequest("POST", Factory.getHostApi() + "/api/users/update_profile", headers, json, new HttpRequest.JsonRequestCallback() {
            @Override
            public void onResponse(int statusCode, JSONObject response) {
                Factory.getCurrentUser().setFullName(fullName);
                Factory.getCurrentUser().setPhoneNumber(phone);
                Factory.getCurrentUser().setGender(gender);
                Factory.getCurrentUser().setDateOfBirth(dob);
                Factory.getCurrentUser().setAddress(address);
                runOnUiThread(() -> {
                    Toast.makeText(UpdateProfileActivity.this, "Profile updated successfully", Toast.LENGTH_SHORT).show();
                    finish(); // close activity
                });
            }

            @Override
            public void onErrorResponse(int statusCode, String response, com.android.volley.VolleyError error) {
                runOnUiThread(() -> {
                    Toast.makeText(UpdateProfileActivity.this, "Update failed: " + error.getMessage(), Toast.LENGTH_LONG).show();
                });
            }
        });
    }


    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }

    @Override
    public void onClick(View v) {
        int id = v.getId();
        if(id == R.id.dobEditText) {
            Calendar calendar = Calendar.getInstance();
            DatePickerDialog datePickerDialog = new DatePickerDialog(this,
                (view, year, month, dayOfMonth) -> {
                    calendar.set(year, month, dayOfMonth);
                    dobEditText.setText(DateTimeUtils.toString(calendar, "dd/MM/yyyy"));
                },
                calendar.get(Calendar.YEAR),
                calendar.get(Calendar.MONTH),
                calendar.get(Calendar.DAY_OF_MONTH));
            datePickerDialog.show();
        }
        else if(id == R.id.updateButton) {
            updateProfile();
        }
        else if(id == R.id.backArrow) {
            this.finish();
        }
    }
}
