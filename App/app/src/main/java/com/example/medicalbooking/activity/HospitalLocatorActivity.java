package com.example.medicalbooking.activity;

import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.Toast;

import androidx.annotation.NonNull;

import com.android.volley.VolleyError;
import com.example.medicalbooking.R;
import com.example.medicalbooking.factory.Factory;
import com.example.medicalbooking.model.Clinic;
import com.example.medicalbooking.utils.HttpRequest;
import com.google.android.gms.maps.CameraUpdateFactory;
import com.google.android.gms.maps.GoogleMap;
import com.google.android.gms.maps.OnMapReadyCallback;
import com.google.android.gms.maps.SupportMapFragment;
import com.google.android.gms.maps.model.LatLng;
import com.google.android.gms.maps.model.Marker;
import com.google.android.gms.maps.model.MarkerOptions;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.HashMap;

public class HospitalLocatorActivity extends BaseActivity implements View.OnClickListener, OnMapReadyCallback {

    private GoogleMap mMap;
    private EditText searchEditText;
    private ImageButton searchButton;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_hospital_locator);

        initUI();
    }

    private void initUI() {
        // Initialize views
        searchEditText = findViewById(R.id.searchEditText);
        searchButton = findViewById(R.id.searchButton);

        // Setup Map Fragment
        SupportMapFragment mapFragment = (SupportMapFragment) getSupportFragmentManager()
                .findFragmentById(R.id.mapFragment);
        if (mapFragment != null) {
            mapFragment.getMapAsync(this);
        }

        searchEditText.setOnEditorActionListener((v, actionId, event) -> {
            String query = v.getText().toString();
            // TODO: Perform search logic
            return true;
        });
        searchButton.setOnClickListener(this);
    }

    @Override
    public void onMapReady(@NonNull GoogleMap googleMap) {
        mMap = googleMap;

        // Default location (e.g., city center)
        LatLng defaultLocation = new LatLng(21.036236, 105.790278); // Hanoi
        mMap.moveCamera(CameraUpdateFactory.newLatLngZoom(defaultLocation, 12));

    }

    private void searchClinic(String clinicName) {
        mMap.clear();

        HttpRequest httpRequest = new HttpRequest(this);

        // Set headers
        HashMap<String, String> headers = new HashMap<>();
        headers.put("Content-Type", "application/json");

        httpRequest.executeJsonRequest("GET", Factory.getHostApi() + "/api/clinics/search?name=" + clinicName,
            headers, new JSONObject(), new HttpRequest.JsonRequestCallback() {
                @Override
                public void onResponse(int statusCode, JSONObject response) {
                    try {
                        Log.d("HospitalLOcatorActivity", "searchClinic => " + response.toString());
                        JSONArray jsonArray = response.getJSONArray("data");

                        for (int i = 0; i < jsonArray.length(); i++) {
                            JSONObject obj = jsonArray.getJSONObject(i);
                            Clinic clinic = new Clinic(
                                obj.getInt("clinic_id"),
                                obj.getString("name"),
                                obj.getString("address"),
                                obj.getDouble("latitude"),
                                obj.getDouble("longitude"),
                                obj.getString("phone_number")
                            );

                            LatLng location = new LatLng(clinic.getLatitude(), clinic.getLongitude());

                            Marker marker = mMap.addMarker(new MarkerOptions()
                                    .position(location)
                                    .title(clinic.getName()));
                            marker.showInfoWindow();
                            mMap.moveCamera(CameraUpdateFactory.newLatLngZoom(location, 12));
                        }
                    }
                    catch (Exception e) {
                        e.printStackTrace();
                        Toast.makeText(HospitalLocatorActivity.this, "Parsing error", Toast.LENGTH_SHORT).show();
                    }
                }

                @Override
                public void onErrorResponse(int statusCode, String response, VolleyError error) {
                    Log.e("HospitalLocatorActivity", "searchClinics error(" + statusCode + ": " + error.toString());
                }
            });
    }

    @Override
    public void onClick(View v) {
        int id = v.getId();
        if(id == R.id.searchButton) {
            searchClinic(searchEditText.getText().toString());
        }
    }
}
