package com.example.courseproject.fragments;

import android.os.Bundle;
import android.text.TextUtils;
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

public class AdminAddAdminFragment extends Fragment {

    private TextInputEditText edtEmail, edtFirstName, edtLastName, edtPassword;
    private Button btnSave;
    private DatabaseHelper dbHelper;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_admin_add_admin, container, false);

        dbHelper = new DatabaseHelper(requireContext());

        edtEmail = view.findViewById(R.id.edt_admin_email);
        edtFirstName = view.findViewById(R.id.edt_admin_first_name);
        edtLastName = view.findViewById(R.id.edt_admin_last_name);
        edtPassword = view.findViewById(R.id.edt_admin_password);
        btnSave = view.findViewById(R.id.btn_save_admin);

        btnSave.setOnClickListener(v -> {
            String email = edtEmail.getText().toString().trim();
            String firstName = edtFirstName.getText().toString().trim();
            String lastName = edtLastName.getText().toString().trim();
            String password = edtPassword.getText().toString().trim();

            if (TextUtils.isEmpty(email) || TextUtils.isEmpty(firstName) || TextUtils.isEmpty(lastName) || TextUtils.isEmpty(password)) {
                Toast.makeText(requireContext(), "All fields are required", Toast.LENGTH_SHORT).show();
                return;
            }

            String encryptedPassword = encryptPassword(password);

            if (dbHelper.insertAdmin(email, firstName, lastName, encryptedPassword)) {
                Toast.makeText(requireContext(), "Admin account created successfully!", Toast.LENGTH_SHORT).show();
                edtEmail.setText("");
                edtFirstName.setText("");
                edtLastName.setText("");
                edtPassword.setText("");
            } else {
                Toast.makeText(requireContext(), "Failed to create account. Email might already exist.", Toast.LENGTH_SHORT).show();
            }
        });

        return view;
    }

    private String encryptPassword(String password) {
        try {
            java.security.MessageDigest digest = java.security.MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest(password.getBytes("UTF-8"));
            StringBuilder hexString = new StringBuilder();
            for (byte b : hash) {
                String hex = Integer.toHexString(0xff & b);
                if (hex.length() == 1) hexString.append('0');
                hexString.append(hex);
            }
            return hexString.toString();
        } catch (Exception e) {
            return password;
        }
    }
}