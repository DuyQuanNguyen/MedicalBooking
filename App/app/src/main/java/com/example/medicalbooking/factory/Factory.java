package com.example.medicalbooking.factory;

import static android.content.Context.MODE_PRIVATE;

import android.content.SharedPreferences;

import com.example.medicalbooking.activity.BaseActivity;
import com.example.medicalbooking.activity.LoginActivity;
import com.example.medicalbooking.model.User;
import com.example.medicalbooking.utils.NotificationUtil;
import com.google.firebase.auth.FirebaseAuth;

public class Factory {

    private static final String hostApi = "http://192.168.1.29:3000";

    private static BaseActivity currentActivity = null;

    private static User currentUser;

    private static String token;

    public static BaseActivity getCurrentActivity() {
        return currentActivity;
    }

    public static void setCurrentActivity(BaseActivity currentActivity) {
        Factory.currentActivity = currentActivity;
    }

    public static String getHostApi() {
        return hostApi;
    }

    public static User getCurrentUser() {
        return currentUser;
    }

    public static void setCurrentUser(User currentUser) {
        Factory.currentUser = currentUser;
    }

    public static String getToken() {
        return token;
    }

    public static void setToken(String token) {
        Factory.token = token;
    }

    public static void logout() {
        if(currentActivity == null)
            return;

        SharedPreferences prefs = currentActivity.getSharedPreferences("medicalbooking", MODE_PRIVATE);
        SharedPreferences.Editor editor = prefs.edit();
        editor.clear();
        editor.apply();

        NotificationUtil.unsubscribe();

        FirebaseAuth.getInstance().signOut();

        currentActivity.nextActivityNoBack(LoginActivity.class);
    }
}
