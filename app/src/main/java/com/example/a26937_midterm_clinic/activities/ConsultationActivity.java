package com.example.a26937_midterm_clinic.activities;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

import com.example.a26937_midterm_clinic.R;
import com.example.a26937_midterm_clinic.dao.DatabaseHelper;
import com.example.a26937_midterm_clinic.model.Appointment;
import com.example.a26937_midterm_clinic.model.Consultation;

import java.util.ArrayList;
import java.util.List;

public class ConsultationActivity extends AppCompatActivity {
    private Spinner spinnerAppointment;
    private EditText etDiagnosis, etPrescription, etFee;
    private CheckBox cbFollowUp;
    private Button btnSaveConsultation;
    private DatabaseHelper dbHelper;
    private List<Appointment> appointmentList;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_consultation);

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        getSupportActionBar().setTitle("Add Consultation");

        dbHelper = new DatabaseHelper(this);
        initializeViews();
        loadAppointments();
        loadDefaultFee();
        setupSaveButton();
    }

    private void initializeViews() {
        spinnerAppointment = findViewById(R.id.spinnerAppointment);
        etDiagnosis = findViewById(R.id.etDiagnosis);
        etPrescription = findViewById(R.id.etPrescription);
        etFee = findViewById(R.id.etFee);
        cbFollowUp = findViewById(R.id.cbFollowUp);
        btnSaveConsultation = findViewById(R.id.btnSaveConsultation);
    }

    private void loadAppointments() {
        appointmentList = dbHelper.getAllAppointments();
        List<String> appointmentInfo = new ArrayList<>();
        appointmentInfo.add("Select Appointment");
        for (Appointment appointment : appointmentList) {
            appointmentInfo.add(appointment.getPatientName() + " - " + appointment.getDate());
        }
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, appointmentInfo);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerAppointment.setAdapter(adapter);
    }

    private void loadDefaultFee() {
        SharedPreferences prefs = getSharedPreferences("ClinicPrefs", MODE_PRIVATE);
        String defaultFee = prefs.getString("default_fee", "50000");
        etFee.setText(defaultFee);
    }

    private void setupSaveButton() {
        btnSaveConsultation.setOnClickListener(v -> {
            if (validateInputs()) {
                saveConsultation();
            }
        });
    }

    private boolean validateInputs() {
        if (spinnerAppointment.getSelectedItemPosition() == 0) {
            Toast.makeText(this, "Please select an appointment", Toast.LENGTH_SHORT).show();
            return false;
        }
        if (etDiagnosis.getText().toString().trim().isEmpty()) {
            etDiagnosis.setError("Diagnosis is required");
            return false;
        }
        if (etPrescription.getText().toString().trim().isEmpty()) {
            etPrescription.setError("Prescription is required");
            return false;
        }
        if (etFee.getText().toString().trim().isEmpty()) {
            etFee.setError("Fee is required");
            return false;
        }
        
        String feeStr = etFee.getText().toString().trim();
        if (feeStr.length() < 5) {
            etFee.setError("Fee must be at least 5 digits");
            return false;
        }
        
        try {
            double fee = Double.parseDouble(feeStr);
            if (fee < 10000) {
                etFee.setError("Fee must be at least 10000");
                return false;
            }
        } catch (NumberFormatException e) {
            etFee.setError("Invalid fee format");
            return false;
        }
        
        return true;
    }

    private void saveConsultation() {
        int appointmentId = appointmentList.get(spinnerAppointment.getSelectedItemPosition() - 1).getId();
        Consultation consultation = new Consultation(
                appointmentId,
                etDiagnosis.getText().toString().trim(),
                etPrescription.getText().toString().trim(),
                Double.parseDouble(etFee.getText().toString().trim()),
                cbFollowUp.isChecked()
        );

        long result = dbHelper.addConsultation(consultation);
        if (result > 0) {
            Toast.makeText(this, "Consultation added successfully", Toast.LENGTH_SHORT).show();
            clearFields();
        } else {
            Toast.makeText(this, "Failed to add consultation", Toast.LENGTH_SHORT).show();
        }
    }

    private void clearFields() {
        spinnerAppointment.setSelection(0);
        etDiagnosis.setText("");
        etPrescription.setText("");
        loadDefaultFee();
        cbFollowUp.setChecked(false);
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }
}
