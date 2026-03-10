package com.example.a26937_midterm_clinic.dao;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteException;
import android.database.sqlite.SQLiteOpenHelper;
import android.util.Log;

import com.example.a26937_midterm_clinic.model.Appointment;
import com.example.a26937_midterm_clinic.model.Consultation;
import com.example.a26937_midterm_clinic.model.Patient;

import java.util.ArrayList;
import java.util.List;

public class DatabaseHelper extends SQLiteOpenHelper {
    private static final String DATABASE_NAME = "ClinicDB";
    private static final int DATABASE_VERSION = 1;

    private static final String TABLE_PATIENTS = "patients";
    private static final String TABLE_APPOINTMENTS = "appointments";
    private static final String TABLE_CONSULTATIONS = "consultations";

    public DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        try {
            db.execSQL("CREATE TABLE " + TABLE_PATIENTS + " (" +
                    "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                    "full_name TEXT NOT NULL, " +
                    "phone TEXT NOT NULL, " +
                    "gender TEXT NOT NULL, " +
                    "birth_date TEXT NOT NULL)");

            db.execSQL("CREATE TABLE " + TABLE_APPOINTMENTS + " (" +
                    "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                    "patient_id INTEGER NOT NULL, " +
                    "date TEXT NOT NULL, " +
                    "reason TEXT NOT NULL, " +
                    "FOREIGN KEY(patient_id) REFERENCES " + TABLE_PATIENTS + "(id) ON DELETE CASCADE)");

            db.execSQL("CREATE TABLE " + TABLE_CONSULTATIONS + " (" +
                    "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                    "appointment_id INTEGER NOT NULL, " +
                    "diagnosis TEXT NOT NULL, " +
                    "prescription TEXT NOT NULL, " +
                    "fee REAL NOT NULL, " +
                    "follow_up_required INTEGER NOT NULL, " +
                    "FOREIGN KEY(appointment_id) REFERENCES " + TABLE_APPOINTMENTS + "(id) ON DELETE CASCADE)");
        } catch (SQLiteException e) {
            Log.e("DatabaseHelper", "Error creating tables: " + e.getMessage());
        }
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        try {
            db.execSQL("DROP TABLE IF EXISTS " + TABLE_CONSULTATIONS);
            db.execSQL("DROP TABLE IF EXISTS " + TABLE_APPOINTMENTS);
            db.execSQL("DROP TABLE IF EXISTS " + TABLE_PATIENTS);
            onCreate(db);
        } catch (SQLiteException e) {
            Log.e("DatabaseHelper", "Error upgrading database: " + e.getMessage());
        }
    }

    @Override
    public void onConfigure(SQLiteDatabase db) {
        super.onConfigure(db);
        db.setForeignKeyConstraintsEnabled(true);
    }

    public long addPatient(Patient patient) {
        SQLiteDatabase db = null;
        try {
            db = this.getWritableDatabase();
            ContentValues values = new ContentValues();
            values.put("full_name", patient.getFullName());
            values.put("phone", patient.getPhone());
            values.put("gender", patient.getGender());
            values.put("birth_date", patient.getBirthDate());
            return db.insert(TABLE_PATIENTS, null, values);
        } catch (SQLiteException e) {
            Log.e("DatabaseHelper", "Error adding patient: " + e.getMessage());
            return -1;
        } finally {
            if (db != null) db.close();
        }
    }

    public List<Patient> getAllPatients() {
        List<Patient> patients = new ArrayList<>();
        SQLiteDatabase db = null;
        Cursor cursor = null;
        try {
            db = this.getReadableDatabase();
            cursor = db.rawQuery("SELECT p.id, p.full_name, p.phone, p.gender, p.birth_date, COUNT(a.id) as appointment_count " +
                    "FROM " + TABLE_PATIENTS + " p LEFT JOIN " + TABLE_APPOINTMENTS + " a ON p.id = a.patient_id " +
                    "GROUP BY p.id ORDER BY p.full_name ASC", null);
            if (cursor.moveToFirst()) {
                do {
                    Patient patient = new Patient(
                            cursor.getInt(0),
                            cursor.getString(1),
                            cursor.getString(2),
                            cursor.getString(3),
                            cursor.getString(4)
                    );
                    patient.setAppointmentCount(cursor.getInt(5));
                    patients.add(patient);
                } while (cursor.moveToNext());
            }
        } catch (SQLiteException e) {
            Log.e("DatabaseHelper", "Error getting patients: " + e.getMessage());
        } finally {
            if (cursor != null) cursor.close();
            if (db != null) db.close();
        }
        return patients;
    }

    public Patient getPatient(int id) {
        SQLiteDatabase db = null;
        Cursor cursor = null;
        try {
            db = this.getReadableDatabase();
            cursor = db.query(TABLE_PATIENTS, null, "id=?", new String[]{String.valueOf(id)}, null, null, null);
            if (cursor.moveToFirst()) {
                return new Patient(cursor.getInt(0), cursor.getString(1), cursor.getString(2), cursor.getString(3), cursor.getString(4));
            }
        } catch (SQLiteException e) {
            Log.e("DatabaseHelper", "Error getting patient: " + e.getMessage());
        } finally {
            if (cursor != null) cursor.close();
            if (db != null) db.close();
        }
        return null;
    }

    public int updatePatient(Patient patient) {
        SQLiteDatabase db = null;
        try {
            db = this.getWritableDatabase();
            ContentValues values = new ContentValues();
            values.put("full_name", patient.getFullName());
            values.put("phone", patient.getPhone());
            values.put("gender", patient.getGender());
            values.put("birth_date", patient.getBirthDate());
            return db.update(TABLE_PATIENTS, values, "id=?", new String[]{String.valueOf(patient.getId())});
        } catch (SQLiteException e) {
            Log.e("DatabaseHelper", "Error updating patient: " + e.getMessage());
            return 0;
        } finally {
            if (db != null) db.close();
        }
    }

    public void deletePatient(int id) {
        SQLiteDatabase db = null;
        try {
            db = this.getWritableDatabase();
            db.delete(TABLE_PATIENTS, "id=?", new String[]{String.valueOf(id)});
        } catch (SQLiteException e) {
            Log.e("DatabaseHelper", "Error deleting patient: " + e.getMessage());
        } finally {
            if (db != null) db.close();
        }
    }

    public long addAppointment(Appointment appointment) {
        SQLiteDatabase db = null;
        try {
            db = this.getWritableDatabase();
            ContentValues values = new ContentValues();
            values.put("patient_id", appointment.getPatientId());
            values.put("date", appointment.getDate());
            values.put("reason", appointment.getReason());
            return db.insert(TABLE_APPOINTMENTS, null, values);
        } catch (SQLiteException e) {
            Log.e("DatabaseHelper", "Error adding appointment: " + e.getMessage());
            return -1;
        } finally {
            if (db != null) db.close();
        }
    }

    public List<Appointment> getAllAppointments() {
        List<Appointment> appointments = new ArrayList<>();
        SQLiteDatabase db = null;
        Cursor cursor = null;
        try {
            db = this.getReadableDatabase();
            cursor = db.rawQuery("SELECT a.id, a.patient_id, a.date, a.reason, p.full_name FROM " + 
                    TABLE_APPOINTMENTS + " a INNER JOIN " + TABLE_PATIENTS + " p ON a.patient_id = p.id ORDER BY a.date DESC", null);
            if (cursor.moveToFirst()) {
                do {
                    Appointment appointment = new Appointment(cursor.getInt(0), cursor.getInt(1), cursor.getString(2), cursor.getString(3));
                    appointment.setPatientName(cursor.getString(4));
                    appointments.add(appointment);
                } while (cursor.moveToNext());
            }
        } catch (SQLiteException e) {
            Log.e("DatabaseHelper", "Error getting appointments: " + e.getMessage());
        } finally {
            if (cursor != null) cursor.close();
            if (db != null) db.close();
        }
        return appointments;
    }

    public Appointment getAppointment(int id) {
        SQLiteDatabase db = null;
        Cursor cursor = null;
        try {
            db = this.getReadableDatabase();
            cursor = db.rawQuery("SELECT a.id, a.patient_id, a.date, a.reason, p.full_name FROM " + 
                    TABLE_APPOINTMENTS + " a INNER JOIN " + TABLE_PATIENTS + " p ON a.patient_id = p.id WHERE a.id=?", 
                    new String[]{String.valueOf(id)});
            if (cursor.moveToFirst()) {
                Appointment appointment = new Appointment(cursor.getInt(0), cursor.getInt(1), cursor.getString(2), cursor.getString(3));
                appointment.setPatientName(cursor.getString(4));
                return appointment;
            }
        } catch (SQLiteException e) {
            Log.e("DatabaseHelper", "Error getting appointment: " + e.getMessage());
        } finally {
            if (cursor != null) cursor.close();
            if (db != null) db.close();
        }
        return null;
    }

    public int updateAppointment(Appointment appointment) {
        SQLiteDatabase db = null;
        try {
            db = this.getWritableDatabase();
            ContentValues values = new ContentValues();
            values.put("patient_id", appointment.getPatientId());
            values.put("date", appointment.getDate());
            values.put("reason", appointment.getReason());
            return db.update(TABLE_APPOINTMENTS, values, "id=?", new String[]{String.valueOf(appointment.getId())});
        } catch (SQLiteException e) {
            Log.e("DatabaseHelper", "Error updating appointment: " + e.getMessage());
            return 0;
        } finally {
            if (db != null) db.close();
        }
    }

    public void deleteAppointment(int id) {
        SQLiteDatabase db = null;
        try {
            db = this.getWritableDatabase();
            db.delete(TABLE_APPOINTMENTS, "id=?", new String[]{String.valueOf(id)});
        } catch (SQLiteException e) {
            Log.e("DatabaseHelper", "Error deleting appointment: " + e.getMessage());
        } finally {
            if (db != null) db.close();
        }
    }

    public long addConsultation(Consultation consultation) {
        SQLiteDatabase db = null;
        try {
            db = this.getWritableDatabase();
            ContentValues values = new ContentValues();
            values.put("appointment_id", consultation.getAppointmentId());
            values.put("diagnosis", consultation.getDiagnosis());
            values.put("prescription", consultation.getPrescription());
            values.put("fee", consultation.getFee());
            values.put("follow_up_required", consultation.isFollowUpRequired() ? 1 : 0);
            return db.insert(TABLE_CONSULTATIONS, null, values);
        } catch (SQLiteException e) {
            Log.e("DatabaseHelper", "Error adding consultation: " + e.getMessage());
            return -1;
        } finally {
            if (db != null) db.close();
        }
    }

    public List<Consultation> getAllConsultations() {
        List<Consultation> consultations = new ArrayList<>();
        SQLiteDatabase db = null;
        Cursor cursor = null;
        try {
            db = this.getReadableDatabase();
            cursor = db.query(TABLE_CONSULTATIONS, null, null, null, null, null, "id DESC");
            if (cursor.moveToFirst()) {
                do {
                    Consultation consultation = new Consultation(
                            cursor.getInt(0),
                            cursor.getInt(1),
                            cursor.getString(2),
                            cursor.getString(3),
                            cursor.getDouble(4),
                            cursor.getInt(5) == 1
                    );
                    consultations.add(consultation);
                } while (cursor.moveToNext());
            }
        } catch (SQLiteException e) {
            Log.e("DatabaseHelper", "Error getting consultations: " + e.getMessage());
        } finally {
            if (cursor != null) cursor.close();
            if (db != null) db.close();
        }
        return consultations;
    }

    public int updateConsultation(Consultation consultation) {
        SQLiteDatabase db = null;
        try {
            db = this.getWritableDatabase();
            ContentValues values = new ContentValues();
            values.put("appointment_id", consultation.getAppointmentId());
            values.put("diagnosis", consultation.getDiagnosis());
            values.put("prescription", consultation.getPrescription());
            values.put("fee", consultation.getFee());
            values.put("follow_up_required", consultation.isFollowUpRequired() ? 1 : 0);
            return db.update(TABLE_CONSULTATIONS, values, "id=?", new String[]{String.valueOf(consultation.getId())});
        } catch (SQLiteException e) {
            Log.e("DatabaseHelper", "Error updating consultation: " + e.getMessage());
            return 0;
        } finally {
            if (db != null) db.close();
        }
    }

    public void deleteConsultation(int id) {
        SQLiteDatabase db = null;
        try {
            db = this.getWritableDatabase();
            db.delete(TABLE_CONSULTATIONS, "id=?", new String[]{String.valueOf(id)});
        } catch (SQLiteException e) {
            Log.e("DatabaseHelper", "Error deleting consultation: " + e.getMessage());
        } finally {
            if (db != null) db.close();
        }
    }
}
