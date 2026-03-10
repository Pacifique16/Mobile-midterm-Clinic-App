package com.example.a26937_midterm_clinic.activities;

import android.app.DatePickerDialog;
import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

import com.example.a26937_midterm_clinic.R;
import com.example.a26937_midterm_clinic.dao.DatabaseHelper;
import com.example.a26937_midterm_clinic.model.Patient;

import java.util.Calendar;

public class PatientActivity extends AppCompatActivity {
    private EditText etFullName, etPhone, etBirthDate;
    private Spinner spinnerGender;
    private Button btnSavePatient;
    private DatabaseHelper dbHelper;
    private String selectedDate = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_patient);

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        getSupportActionBar().setTitle("Add Patient");

        dbHelper = new DatabaseHelper(this);
        initializeViews();
        setupGenderSpinner();
        setupDatePicker();
        setupSaveButton();
    }

    private void initializeViews() {
        etFullName = findViewById(R.id.etFullName);
        etPhone = findViewById(R.id.etPhone);
        etBirthDate = findViewById(R.id.etBirthDate);
        spinnerGender = findViewById(R.id.spinnerGender);
        btnSavePatient = findViewById(R.id.btnSavePatient);
    }

    private void setupGenderSpinner() {
        String[] genders = {"Select Gender", "Male", "Female", "Other"};
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, genders);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerGender.setAdapter(adapter);
    }

    private void setupDatePicker() {
        etBirthDate.setFocusable(false);
        etBirthDate.setOnClickListener(v -> {
            Calendar calendar = Calendar.getInstance();
            int year = calendar.get(Calendar.YEAR);
            int month = calendar.get(Calendar.MONTH);
            int day = calendar.get(Calendar.DAY_OF_MONTH);

            DatePickerDialog datePickerDialog = new DatePickerDialog(PatientActivity.this,
                    (view, selectedYear, selectedMonth, selectedDay) -> {
                        selectedDate = selectedYear + "-" + (selectedMonth + 1) + "-" + selectedDay;
                        etBirthDate.setText(selectedDate);
                    }, year, month, day);
            datePickerDialog.getDatePicker().setMaxDate(System.currentTimeMillis());
            datePickerDialog.show();
        });
    }

    private void setupSaveButton() {
        btnSavePatient.setOnClickListener(v -> {
            if (validateInputs()) {
                savePatient();
            }
        });
    }

    private boolean validateInputs() {
        if (etFullName.getText().toString().trim().isEmpty()) {
            etFullName.setError("Full name is required");
            return false;
        }
        if (etPhone.getText().toString().trim().isEmpty()) {
            etPhone.setError("Phone number is required");
            return false;
        }
        if (spinnerGender.getSelectedItemPosition() == 0) {
            Toast.makeText(this, "Please select gender", Toast.LENGTH_SHORT).show();
            return false;
        }
        if (selectedDate.isEmpty()) {
            Toast.makeText(this, "Please select birth date", Toast.LENGTH_SHORT).show();
            return false;
        }
        return true;
    }

    private void savePatient() {
        Patient patient = new Patient(
                etFullName.getText().toString().trim(),
                etPhone.getText().toString().trim(),
                spinnerGender.getSelectedItem().toString(),
                selectedDate
        );

        long result = dbHelper.addPatient(patient);
        if (result > 0) {
            Toast.makeText(this, "Patient added successfully", Toast.LENGTH_SHORT).show();
            clearFields();
        } else {
            Toast.makeText(this, "Failed to add patient", Toast.LENGTH_SHORT).show();
        }
    }

    private void clearFields() {
        etFullName.setText("");
        etPhone.setText("");
        etBirthDate.setText("");
        spinnerGender.setSelection(0);
        selectedDate = "";
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }
}
