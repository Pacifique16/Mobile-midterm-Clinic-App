package com.example.a26937_midterm_clinic.activities;

import android.Manifest;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Bundle;
import android.widget.Button;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

import com.example.a26937_midterm_clinic.R;
import com.example.a26937_midterm_clinic.dao.DatabaseHelper;
import com.example.a26937_midterm_clinic.model.Patient;
import com.example.a26937_midterm_clinic.utils.CSVExporter;
import com.example.a26937_midterm_clinic.utils.PatientAdapter;

import java.util.List;

public class PatientListActivity extends AppCompatActivity {
    private ListView listViewPatients;
    private Button btnExportCSV;
    private TextView tvExportPath;
    private DatabaseHelper dbHelper;
    private PatientAdapter adapter;
    private static final int PERMISSION_REQUEST_CODE = 100;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_patient_list);

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        getSupportActionBar().setTitle("Patient List");

        dbHelper = new DatabaseHelper(this);
        initializeViews();
        loadPatients();
        setupExportButton();
    }

    private void initializeViews() {
        listViewPatients = findViewById(R.id.listViewPatients);
        btnExportCSV = findViewById(R.id.btnExportCSV);
        tvExportPath = findViewById(R.id.tvExportPath);
    }

    private void loadPatients() {
        List<Patient> patients = dbHelper.getAllPatients();
        adapter = new PatientAdapter(this, patients);
        listViewPatients.setAdapter(adapter);
    }

    private void setupExportButton() {
        btnExportCSV.setOnClickListener(v -> {
            if (checkPermission()) {
                exportToCSV();
            } else {
                requestPermission();
            }
        });
    }

    private boolean checkPermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            return true;
        }
        return ContextCompat.checkSelfPermission(this, Manifest.permission.WRITE_EXTERNAL_STORAGE) == PackageManager.PERMISSION_GRANTED;
    }

    private void requestPermission() {
        ActivityCompat.requestPermissions(this, new String[]{Manifest.permission.WRITE_EXTERNAL_STORAGE}, PERMISSION_REQUEST_CODE);
    }

    private void exportToCSV() {
        List<Patient> patients = dbHelper.getAllPatients();
        if (patients.isEmpty()) {
            Toast.makeText(this, "No patients to export", Toast.LENGTH_SHORT).show();
            return;
        }

        String filePath = CSVExporter.exportPatientsToCSV(this, patients);
        if (filePath != null) {
            tvExportPath.setText("Exported to: " + filePath);
            Toast.makeText(this, "CSV exported successfully", Toast.LENGTH_LONG).show();
        } else {
            Toast.makeText(this, "Failed to export CSV", Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, String[] permissions, int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == PERMISSION_REQUEST_CODE) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                exportToCSV();
            } else {
                Toast.makeText(this, "Permission denied", Toast.LENGTH_SHORT).show();
            }
        }
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }
}
