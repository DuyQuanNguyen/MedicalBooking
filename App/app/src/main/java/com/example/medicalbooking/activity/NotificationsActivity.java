package com.example.medicalbooking.activity;

import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.ImageView;
import android.widget.Toast;

import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.android.volley.VolleyError;
import com.example.medicalbooking.R;
import com.example.medicalbooking.adapter.NotificationAdapter;
import com.example.medicalbooking.factory.Factory;
import com.example.medicalbooking.model.NotificationItem;
import com.example.medicalbooking.utils.HttpRequest;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

public class NotificationsActivity extends BaseActivity implements View.OnClickListener {

    private ImageView backArrow;
    private RecyclerView recyclerView;
    private NotificationAdapter adapter;
    private List<NotificationItem> notificationList;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_notifications);

        initUI();
    }

    private void initUI() {
        backArrow = findViewById(R.id.backArrow);
        backArrow.setOnClickListener(this);

        recyclerView = findViewById(R.id.notificationRecyclerView);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        loadNotifications();
    }

    private void loadNotifications() {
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

        notificationList = new ArrayList<>();

        httpRequest.executeJsonRequest("POST", Factory.getHostApi() + "/api/notifications/",
            headers, body, new HttpRequest.JsonRequestCallback() {
                @Override
                public void onResponse(int statusCode, JSONObject response) {
                    try {
                        JSONArray jsonArray = response.getJSONArray("data");

                        for (int i = 0; i < jsonArray.length(); i++) {
                            JSONObject obj = jsonArray.getJSONObject(i);
                            NotificationItem notificationItem = new NotificationItem(
                                    obj.getInt("user_id"),
                                    obj.getString("title"),
                                    obj.getString("message"),
                                    obj.getString("type"),
                                    obj.getInt("is_read") == 1,
                                    obj.getString("created_at")
                            );
                            notificationList.add(notificationItem);
                        }

                        adapter = new NotificationAdapter(notificationList, new NotificationAdapter.OnNotificationActionListener() {
                            @Override
                            public void onClicked(NotificationItem notification, int position) {
                                Log.d("NotificationActivity", "onclick " + position);
                            }
                        });
                        recyclerView.setAdapter(adapter);
                    }
                    catch (Exception e) {
                        e.printStackTrace();
                        Toast.makeText(NotificationsActivity.this, "Parsing error", Toast.LENGTH_SHORT).show();
                    }
                }

                @Override
                public void onErrorResponse(int statusCode, String response, VolleyError error) {
                    Log.e("NotificationsActivity", "loadNotifications error(" + statusCode + ": " + error.toString());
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
