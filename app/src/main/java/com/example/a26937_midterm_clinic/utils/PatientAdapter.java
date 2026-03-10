package com.example.a26937_midterm_clinic.utils;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.TextView;

import com.example.a26937_midterm_clinic.R;
import com.example.a26937_midterm_clinic.model.Patient;

import java.util.List;

public class PatientAdapter extends BaseAdapter {
    private Context context;
    private List<Patient> patients;

    public PatientAdapter(Context context, List<Patient> patients) {
        this.context = context;
        this.patients = patients;
    }

    @Override
    public int getCount() {
        return patients.size();
    }

    @Override
    public Object getItem(int position) {
        return patients.get(position);
    }

    @Override
    public long getItemId(int position) {
        return patients.get(position).getId();
    }

    @Override
    public View getView(int position, View convertView, ViewGroup parent) {
        if (convertView == null) {
            convertView = LayoutInflater.from(context).inflate(R.layout.item_patient, parent, false);
        }

        Patient patient = patients.get(position);

        TextView tvName = convertView.findViewById(R.id.tvPatientName);
        TextView tvPhone = convertView.findViewById(R.id.tvPatientPhone);
        TextView tvGender = convertView.findViewById(R.id.tvPatientGender);
        TextView tvBirthDate = convertView.findViewById(R.id.tvPatientBirthDate);

        tvName.setText(patient.getFullName());
        tvPhone.setText("Phone: " + patient.getPhone());
        tvGender.setText("Gender: " + patient.getGender());
        tvBirthDate.setText("DOB: " + patient.getBirthDate());

        return convertView;
    }
}
