package com.example.medicalbooking.activity;

import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;

import com.example.medicalbooking.R;

public class SelectAccountTypeActivity extends BaseActivity implements View.OnClickListener{

    private ImageView backArrow;
    private LinearLayout userOption, doctorOption;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_select_account_type);

        initUI();
    }

    private void initUI() {
        backArrow = findViewById(R.id.backArrow);
        userOption = findViewById(R.id.userOption);
        doctorOption = findViewById(R.id.doctorOption);

        backArrow.setOnClickListener(this);
        userOption.setOnClickListener(this);
        doctorOption.setOnClickListener(this);
    }

    @Override
    public void onClick(View v) {
        int id = v.getId();

        if(id == R.id.userOption) {
            nextActivity(RegistrationActivity.class);
        }
        else if(id == R.id.doctorOption) {
            nextActivity(RegistrationDoctorActivity.class);
        }
        else if(id == R.id.backArrow) {
            this.finish();
        }
    }
}
