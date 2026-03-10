package com.example.a26937_midterm_clinic.activities;

import android.app.DatePickerDialog;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

import com.example.a26937_midterm_clinic.R;
import com.example.a26937_midterm_clinic.dao.DatabaseHelper;
import com.example.a26937_midterm_clinic.model.Appointment;
import com.example.a26937_midterm_clinic.model.Patient;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class AppointmentActivity extends AppCompatActivity {
    private Spinner spinnerPatient;
    private EditText etAppointmentDate, etReason;
    private Button btnSaveAppointment;
    private DatabaseHelper dbHelper;
    private List<Patient> patientList;
    private String selectedDate = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_appointment);

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        getSupportActionBar().setTitle("Add Appointment");

        dbHelper = new DatabaseHelper(this);
        initializeViews();
        loadPatients();
        setupDatePicker();
        setupSaveButton();
    }

    private void initializeViews() {
        spinnerPatient = findViewById(R.id.spinnerPatient);
        etAppointmentDate = findViewById(R.id.etAppointmentDate);
        etReason = findViewById(R.id.etReason);
        btnSaveAppointment = findViewById(R.id.btnSaveAppointment);
    }

    private void loadPatients() {
        patientList = dbHelper.getAllPatients();
        List<String> patientNames = new ArrayList<>();
        patientNames.add("Select Patient");
        for (Patient patient : patientList) {
            patientNames.add(patient.getFullName());
        }
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, patientNames);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerPatient.setAdapter(adapter);
    }

    private void setupDatePicker() {
        etAppointmentDate.setFocusable(false);
        etAppointmentDate.setOnClickListener(v -> {
            Calendar calendar = Calendar.getInstance();
            int year = calendar.get(Calendar.YEAR);
            int month = calendar.get(Calendar.MONTH);
            int day = calendar.get(Calendar.DAY_OF_MONTH);

            DatePickerDialog datePickerDialog = new DatePickerDialog(AppointmentActivity.this,
                    (view, selectedYear, selectedMonth, selectedDay) -> {
                        selectedDate = selectedYear + "-" + (selectedMonth + 1) + "-" + selectedDay;
                        etAppointmentDate.setText(selectedDate);
                    }, year, month, day);
            datePickerDialog.getDatePicker().setMinDate(System.currentTimeMillis());
            datePickerDialog.show();
        });
    }

    private void setupSaveButton() {
        btnSaveAppointment.setOnClickListener(v -> {
            if (validateInputs()) {
                saveAppointment();
            }
        });
    }

    private boolean validateInputs() {
        if (spinnerPatient.getSelectedItemPosition() == 0) {
            Toast.makeText(this, "Please select a patient", Toast.LENGTH_SHORT).show();
            return false;
        }
        if (selectedDate.isEmpty()) {
            Toast.makeText(this, "Please select appointment date", Toast.LENGTH_SHORT).show();
            return false;
        }
        if (etReason.getText().toString().trim().isEmpty()) {
            etReason.setError("Reason is required");
            return false;
        }
        return true;
    }

    private void saveAppointment() {
        int patientId = patientList.get(spinnerPatient.getSelectedItemPosition() - 1).getId();
        Appointment appointment = new Appointment(
                patientId,
                selectedDate,
                etReason.getText().toString().trim()
        );

        long result = dbHelper.addAppointment(appointment);
        if (result > 0) {
            Toast.makeText(this, "Appointment added successfully", Toast.LENGTH_SHORT).show();
            clearFields();
        } else {
            Toast.makeText(this, "Failed to add appointment", Toast.LENGTH_SHORT).show();
        }
    }

    private void clearFields() {
        spinnerPatient.setSelection(0);
        etAppointmentDate.setText("");
        etReason.setText("");
        selectedDate = "";
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }
}
