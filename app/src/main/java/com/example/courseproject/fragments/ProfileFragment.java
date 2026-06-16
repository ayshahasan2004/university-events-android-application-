package com.example.courseproject.fragments;

import android.content.Context;
import android.content.SharedPreferences;
import android.database.Cursor;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import com.example.courseproject.R;
import com.example.courseproject.database.DatabaseHelper;
import com.google.android.material.textfield.TextInputEditText;

public class ProfileFragment extends Fragment {

    private TextInputEditText etFName, etLName, etPhone, etMajor, etNewPass;
    private Button btnUpdateProfile, btnUpdatePass;
    private DatabaseHelper dbHelper;
    private String userEmail;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_profile, container, false);

        etFName = view.findViewById(R.id.et_profile_fname);
        etLName = view.findViewById(R.id.et_profile_lname);
        etPhone = view.findViewById(R.id.et_profile_phone);
        etMajor = view.findViewById(R.id.et_profile_major);
        etNewPass = view.findViewById(R.id.et_profile_new_pass);
        btnUpdateProfile = view.findViewById(R.id.btn_update_profile);
        btnUpdatePass = view.findViewById(R.id.btn_update_password);

        dbHelper = new DatabaseHelper(requireContext());
        SharedPreferences prefs = requireActivity().getSharedPreferences("BZU_EVENTS_PREFS", Context.MODE_PRIVATE);
        userEmail = prefs.getString("USER_EMAIL", "");

        loadUserData();

        btnUpdateProfile.setOnClickListener(v -> {
            String fName = etFName.getText().toString().trim();
            String lName = etLName.getText().toString().trim();
            String phone = etPhone.getText().toString().trim();
            String major = etMajor.getText().toString().trim();

            if (fName.isEmpty() || lName.isEmpty() || phone.isEmpty() || major.isEmpty()) {
                Toast.makeText(requireContext(), "Please fill all fields", Toast.LENGTH_SHORT).show();
            } else {
                if (dbHelper.updateUserInfo(userEmail, fName, lName, "Other", major, phone)) {
                    Toast.makeText(requireContext(), "Profile updated!", Toast.LENGTH_SHORT).show();
                } else {
                    Toast.makeText(requireContext(), "Update failed", Toast.LENGTH_SHORT).show();
                }
            }
        });

        btnUpdatePass.setOnClickListener(v -> {
            String newPass = etNewPass.getText().toString().trim();
            if (newPass.length() < 6) {
                Toast.makeText(requireContext(), "Password must be at least 6 characters", Toast.LENGTH_SHORT).show();
            } else {
                if (dbHelper.updatePassword(userEmail, newPass)) {
                    Toast.makeText(requireContext(), "Password updated!", Toast.LENGTH_SHORT).show();
                    etNewPass.setText("");
                } else {
                    Toast.makeText(requireContext(), "Update failed", Toast.LENGTH_SHORT).show();
                }
            }
        });

        return view;
    }

    private void loadUserData() {
        Cursor cursor = dbHelper.getUserData(userEmail);
        if (cursor != null && cursor.moveToFirst()) {
            etFName.setText(cursor.getString(cursor.getColumnIndexOrThrow("first_name")));
            etLName.setText(cursor.getString(cursor.getColumnIndexOrThrow("last_name")));
            etPhone.setText(cursor.getString(cursor.getColumnIndexOrThrow("phone")));
            etMajor.setText(cursor.getString(cursor.getColumnIndexOrThrow("major")));
            cursor.close();
        }
    }
}
