package com.example.a26937_midterm_clinic.activities;

import android.content.Intent;
import android.content.IntentFilter;
import android.content.SharedPreferences;
import android.net.ConnectivityManager;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.example.a26937_midterm_clinic.R;
import com.example.a26937_midterm_clinic.utils.NetworkReceiver;

public class MainActivity extends AppCompatActivity {
    private NetworkReceiver networkReceiver;
    private TextView tvClinicName;
    private Button btnPatients, btnAppointments, btnConsultations, btnViewPatients;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        initializeViews();
        setupSharedPreferences();
        setupClickListeners();
        registerNetworkReceiver();
    }

    private void initializeViews() {
        tvClinicName = findViewById(R.id.tvClinicName);
        btnPatients = findViewById(R.id.btnPatients);
        btnAppointments = findViewById(R.id.btnAppointments);
        btnConsultations = findViewById(R.id.btnConsultations);
        btnViewPatients = findViewById(R.id.btnViewPatients);
    }

    private void setupSharedPreferences() {
        SharedPreferences prefs = getSharedPreferences("ClinicPrefs", MODE_PRIVATE);
        String clinicName = prefs.getString("clinic_name", null);
        
        if (clinicName == null) {
            SharedPreferences.Editor editor = prefs.edit();
            editor.putString("clinic_name", "HealthCare Clinic");
            editor.putString("default_fee", "50000");
            editor.apply();
            tvClinicName.setText("HealthCare Clinic");
        } else {
            tvClinicName.setText(clinicName);
        }
    }

    private void setupClickListeners() {
        btnPatients.setOnClickListener(v -> startActivity(new Intent(MainActivity.this, PatientActivity.class)));
        btnAppointments.setOnClickListener(v -> startActivity(new Intent(MainActivity.this, AppointmentActivity.class)));
        btnConsultations.setOnClickListener(v -> startActivity(new Intent(MainActivity.this, ConsultationActivity.class)));
        btnViewPatients.setOnClickListener(v -> startActivity(new Intent(MainActivity.this, PatientListActivity.class)));
    }

    private void registerNetworkReceiver() {
        networkReceiver = new NetworkReceiver();
        IntentFilter filter = new IntentFilter(ConnectivityManager.CONNECTIVITY_ACTION);
        registerReceiver(networkReceiver, filter);
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (networkReceiver != null) {
            unregisterReceiver(networkReceiver);
        }
    }
}
