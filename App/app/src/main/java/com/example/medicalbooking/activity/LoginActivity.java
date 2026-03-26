package com.example.medicalbooking.activity;

import android.annotation.SuppressLint;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.security.crypto.EncryptedSharedPreferences;
import androidx.security.crypto.MasterKey;

import com.android.volley.VolleyError;
import com.example.medicalbooking.R;
import com.example.medicalbooking.factory.Factory;
import com.example.medicalbooking.model.Doctor;
import com.example.medicalbooking.model.User;
import com.example.medicalbooking.utils.HttpRequest;
import com.example.medicalbooking.utils.NotificationUtil;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;

import org.json.JSONObject;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

public class LoginActivity extends BaseActivity implements View.OnClickListener {

    private EditText emailEditText, passwordEditText;
    private Button loginButton;
    private TextView registerLink, forgotPasswordText;
    private FirebaseAuth mAuth;
    private ProgressBar progressBar;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        // Initialize Firebase Auth
        mAuth = FirebaseAuth.getInstance();

        initUI();
    }

    private void initUI() {
        emailEditText = findViewById(R.id.emailEditText);
        passwordEditText = findViewById(R.id.passwordEditText);
        loginButton = findViewById(R.id.loginButton);
        registerLink = findViewById(R.id.registerLink);
        forgotPasswordText = findViewById(R.id.forgotPasswordText);

        registerLink.setOnClickListener(this);
        loginButton.setOnClickListener(this);
        forgotPasswordText.setOnClickListener(this);
    }

    private void login() {
        String email = emailEditText.getText().toString().trim();
        String password = passwordEditText.getText().toString();

        if (TextUtils.isEmpty(email)) {
            emailEditText.setError("Email is required");
            return;
        }
        if (TextUtils.isEmpty(password)) {
            passwordEditText.setError("Password is required");
            return;
        }

        loginButton.setEnabled(false);
        loginButton.setText("Logging in...");

        mAuth.signInWithEmailAndPassword(email, password)
            .addOnCompleteListener(task -> {
                loginButton.setEnabled(true);
                loginButton.setText("Login");

                if (task.isSuccessful()) {
                    // Store to the Share Preference
                    FirebaseUser currentUser = FirebaseAuth.getInstance().getCurrentUser();
                    try {
                        getLoginToken(currentUser.getUid());
                    }
                    catch (Exception e) {
                        //
                    }

                    Toast.makeText(LoginActivity.this, "Login successful!", Toast.LENGTH_SHORT).show();
                }
                else {
                    Toast.makeText(LoginActivity.this, "Login failed: " + task.getException().getMessage(), Toast.LENGTH_LONG).show();
                }
            });
    }

    private void forgotPassword() {
        String email = emailEditText.getText().toString().trim();
        if (TextUtils.isEmpty(email)) {
            emailEditText.setError("Enter your email first");
            return;
        }

        mAuth.sendPasswordResetEmail(email)
            .addOnSuccessListener(unused -> Toast.makeText(LoginActivity.this, "Reset link sent to email", Toast.LENGTH_SHORT).show())
            .addOnFailureListener(e -> Toast.makeText(LoginActivity.this, "Error: " + e.getMessage(), Toast.LENGTH_SHORT).show());
    }

    private void getLoginToken(String uid) {
        HttpRequest httpRequest = new HttpRequest(this);

        // Set headers
        HashMap<String, String> headers = new HashMap<>();
        List<Doctor> doctors = new ArrayList<>();

        JSONObject body = new JSONObject();
        try {
            body.put("uid", uid);
        } catch (Exception e) {
            //
        }

        httpRequest.executeJsonRequest("POST", Factory.getHostApi() + "/api/users/get_token", headers, body, new HttpRequest.JsonRequestCallback() {
            @Override
            public void onResponse(int statusCode, JSONObject response) {
                try {
                    String token = response.getString("token");
                    if(token.length() == 64) {
                        Factory.setToken(token);
                        MasterKey masterKey = new MasterKey.Builder(LoginActivity.this)
                                .setKeyScheme(MasterKey.KeyScheme.AES256_GCM)
                                .build();
                        SharedPreferences prefs = EncryptedSharedPreferences.create(
                                LoginActivity.this, "medicalbooking", masterKey,
                                EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
                                EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM);
                        SharedPreferences.Editor editor = prefs.edit();
                        editor.putString("auth_token", token);
                        editor.apply();

                        loadUserInformation(uid);
                    }
                }
                catch (Exception e) {
                    e.printStackTrace();
                    Toast.makeText(LoginActivity.this, "Parsing error", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onErrorResponse(int statusCode, String response, VolleyError error) {
                //
            }
        });
    }

    private void loadUserInformation(String uid) {
        HttpRequest httpRequest = new HttpRequest(this);

        // Set headers
        HashMap<String, String> headers = new HashMap<>();
        headers.put("authorization", Factory.getToken());
        List<Doctor> doctors = new ArrayList<>();

        JSONObject body = new JSONObject();
        try {
            body.put("uid", uid);
        } catch (Exception e) {
            //
        }

        httpRequest.executeJsonRequest("POST", Factory.getHostApi() + "/api/users/get_info", headers, body, new HttpRequest.JsonRequestCallback() {
            @Override
            public void onResponse(int statusCode, JSONObject response) {
                try {
                    JSONObject jsonObject = response.getJSONObject("data");
                    Factory.setCurrentUser(User.fromJson(jsonObject));
                    NotificationUtil.initialize();
                    if(Factory.getCurrentUser().getRole().equals("doctor"))
                        nextActivityNoBack(DoctorHomeActivity.class);
                    else
                        nextActivityNoBack(HomeActivity.class);
                }
                catch (Exception e) {
                    e.printStackTrace();
                    Toast.makeText(LoginActivity.this, "Parsing error", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onErrorResponse(int statusCode, String response, VolleyError error) {
                if(statusCode == 410) {
                    Factory.logout();
                }
            }
        });
    }

    @Override
    public void onClick(View v) {
        int id = v.getId();
        if(id == R.id.registerLink) {
            nextActivity(SelectAccountTypeActivity.class);
        }
        else if(id == R.id.loginButton) {
            login();
//                nextActivity(HomeActivity.class);
        }
        else if(id == R.id.forgotPasswordText) {
            forgotPassword();
        }
    }

    @SuppressLint("MissingSuperCall")
    @Override
    public void onBackPressed() {

    }
}
