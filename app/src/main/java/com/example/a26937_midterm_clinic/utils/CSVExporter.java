package com.example.a26937_midterm_clinic.utils;

import android.content.Context;
import android.os.Environment;
import android.util.Log;

import com.example.a26937_midterm_clinic.model.Patient;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.util.List;

public class CSVExporter {
    
    public static String exportPatientsToCSV(Context context, List<Patient> patients) {
        try {
            File exportDir = new File(Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOCUMENTS), "ClinicExports");
            if (!exportDir.exists()) {
                exportDir.mkdirs();
            }
            
            File file = new File(exportDir, "patients_" + System.currentTimeMillis() + ".csv");
            FileWriter writer = new FileWriter(file);
            
            writer.append("ID,Full Name,Phone,Gender,Birth Date,Total Appointments\n");
            
            for (Patient patient : patients) {
                writer.append(String.valueOf(patient.getId())).append(",");
                writer.append(patient.getFullName()).append(",");
                writer.append(patient.getPhone()).append(",");
                writer.append(patient.getGender()).append(",");
                writer.append(patient.getBirthDate()).append(",");
                writer.append(String.valueOf(patient.getAppointmentCount())).append("\n");
            }
            
            writer.flush();
            writer.close();
            
            return file.getAbsolutePath();
        } catch (IOException e) {
            Log.e("CSVExporter", "Error exporting CSV: " + e.getMessage());
            return null;
        }
    }
}
