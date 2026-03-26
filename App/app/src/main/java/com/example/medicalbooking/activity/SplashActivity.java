package com.example.medicalbooking.activity;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.util.Log;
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

import org.json.JSONObject;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Timer;
import java.util.TimerTask;

public class SplashActivity extends BaseActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_splash);

        checkLoggedIn();
    }

    private void tryLoginByToken(String token) {
        HttpRequest httpRequest = new HttpRequest(this);

        // Set headers
        HashMap<String, String> headers = new HashMap<>();
        List<Doctor> doctors = new ArrayList<>();

        JSONObject body = new JSONObject();
        try {
            body.put("auth_token", token);
        } catch (Exception e) {
            //
        }

        httpRequest.executeJsonRequest("POST", Factory.getHostApi() + "/api/users/login_by_token", headers, body, new HttpRequest.JsonRequestCallback() {
            @Override
            public void onResponse(int statusCode, JSONObject response) {
                try {
                    Factory.setToken(token);
                    String uid = response.getString("uid");
                    loadUserInformation(uid);
                }
                catch (Exception e) {
                    e.printStackTrace();
                    Toast.makeText(SplashActivity.this, "Parsing error", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onErrorResponse(int statusCode, String response, VolleyError error) {
                //
                nextActivityNoBack(LoginActivity.class);
            }
        });
    }

    private void checkLoggedIn() {
        try {
            MasterKey masterKey = new MasterKey.Builder(this)
                    .setKeyScheme(MasterKey.KeyScheme.AES256_GCM)
                    .build();
            SharedPreferences prefs = EncryptedSharedPreferences.create(
                    this, "medicalbooking", masterKey,
                    EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
                    EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM);
            String token = prefs.getString("auth_token", "");

            tryLoginByToken(token);
//            FirebaseAuth.getInstance().getFirebaseAuthSettings().setAppVerificationDisabledForTesting(true);
//            FirebaseAuth.getInstance().signInWithEmailAndPassword(email, password)
//                .addOnCompleteListener(task -> {
//                    if (task.isSuccessful()) {
//                        loadUserInformation(FirebaseAuth.getInstance().getCurrentUser().getUid());
//                    }
//                    else {
//                        new Timer().schedule(new TimerTask() {
//                            @Override
//                            public void run() {
//                                nextActivity(LoginActivity.class);
//                            }
//                        }, 2000);
//                    }
//                }
//            );
        }
        catch (Exception e) {
            Log.e("SplashActivity", "checkLoggedIn error: " + e.getMessage());
            new Timer().schedule(new TimerTask() {
                @Override
                public void run() {
                    nextActivity(LoginActivity.class);
                }
            }, 2000);
        }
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
                    Toast.makeText(SplashActivity.this, "Parsing error", Toast.LENGTH_SHORT).show();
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
}