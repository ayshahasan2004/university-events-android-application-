package com.example.courseproject.fragments;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.database.Cursor;
import android.net.Uri;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.animation.AnimationUtils;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.example.courseproject.R;
import com.example.courseproject.database.DatabaseHelper;
import com.google.android.material.textfield.TextInputEditText;

import java.util.regex.Pattern;

public class ProfileFragment extends Fragment {

    private TextInputEditText etFName, etLName, etPhone, etMajor, etNewPass;
    private Spinner spnGender;
    private Button btnUpdateProfile, btnUpdatePass, btnChangePhoto;
    private ImageView imgProfile;

    private DatabaseHelper dbHelper;
    private String userEmail;

    private final ActivityResultLauncher<Intent> imagePickerLauncher =
            registerForActivityResult(new ActivityResultContracts.StartActivityForResult(), result -> {
                if (result.getResultCode() == Activity.RESULT_OK && result.getData() != null) {
                    Uri selectedImageUri = result.getData().getData();
                    if (selectedImageUri != null) {
                        imgProfile.setImageURI(selectedImageUri);
                        dbHelper.updateUserImage(userEmail, selectedImageUri.toString());
                        Toast.makeText(requireContext(), "Profile picture updated!", Toast.LENGTH_SHORT).show();
                    }
                }
            });

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_profile, container, false);

        initViews(view);
        setupGenderSpinner();

        dbHelper = new DatabaseHelper(requireContext());
        SharedPreferences prefs = requireActivity().getSharedPreferences("BZU_EVENTS_PREFS", Context.MODE_PRIVATE);
        userEmail = prefs.getString("USER_EMAIL", "");

        loadUserData();

        btnChangePhoto.setOnClickListener(v -> {
            v.startAnimation(AnimationUtils.loadAnimation(requireContext(), R.anim.button_bounce));
            Intent intent = new Intent(Intent.ACTION_PICK);
            intent.setType("image/*");
            imagePickerLauncher.launch(intent);
        });

        btnUpdateProfile.setOnClickListener(v -> {
            v.startAnimation(AnimationUtils.loadAnimation(requireContext(), R.anim.button_bounce));
            if (validateInputs()) {
                String fName = etFName.getText().toString().trim();
                String lName = etLName.getText().toString().trim();
                String phone = etPhone.getText().toString().trim();
                String major = etMajor.getText().toString().trim();
                String gender = spnGender.getSelectedItem().toString();

                if (dbHelper.updateUserInfo(userEmail, fName, lName, gender, major, phone)) {
                    Toast.makeText(requireContext(), "Profile updated!", Toast.LENGTH_SHORT).show();
                }
            }
        });

        btnUpdatePass.setOnClickListener(v -> {
            v.startAnimation(AnimationUtils.loadAnimation(requireContext(), R.anim.button_bounce));
            String newPass = etNewPass.getText().toString().trim();
            if (validatePassword(newPass)) {
                if (dbHelper.updatePassword(userEmail, encryptPassword(newPass))) {
                    Toast.makeText(requireContext(), "Password updated!", Toast.LENGTH_SHORT).show();
                    etNewPass.setText("");
                }
            }
        });

        return view;
    }

    private void initViews(View view) {
        imgProfile = view.findViewById(R.id.img_profile);
        btnChangePhoto = view.findViewById(R.id.btn_change_photo);
        etFName = view.findViewById(R.id.et_profile_fname);
        etLName = view.findViewById(R.id.et_profile_lname);
        etPhone = view.findViewById(R.id.et_profile_phone);
        etMajor = view.findViewById(R.id.et_profile_major);
        spnGender = view.findViewById(R.id.spn_profile_gender);
        etNewPass = view.findViewById(R.id.et_profile_new_pass);
        btnUpdateProfile = view.findViewById(R.id.btn_update_profile);
        btnUpdatePass = view.findViewById(R.id.btn_update_password);
    }

    private void setupGenderSpinner() {
        String[] genders = {"Male", "Female", "Other"};
        ArrayAdapter<String> adapter = new ArrayAdapter<>(requireContext(), android.R.layout.simple_spinner_item, genders);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spnGender.setAdapter(adapter);
    }

    private void loadUserData() {
        Cursor cursor = dbHelper.getUserData(userEmail);
        if (cursor != null && cursor.moveToFirst()) {
            etFName.setText(cursor.getString(cursor.getColumnIndexOrThrow("first_name")));
            etLName.setText(cursor.getString(cursor.getColumnIndexOrThrow("last_name")));
            etPhone.setText(cursor.getString(cursor.getColumnIndexOrThrow("phone")));
            etMajor.setText(cursor.getString(cursor.getColumnIndexOrThrow("major")));
            
            String gender = cursor.getString(cursor.getColumnIndexOrThrow("gender"));
            if (gender != null) {
                ArrayAdapter myAdapter = (ArrayAdapter) spnGender.getAdapter();
                int spinnerPosition = myAdapter.getPosition(gender);
                spnGender.setSelection(spinnerPosition);
            }

            String imageUriStr = cursor.getString(cursor.getColumnIndexOrThrow("profile_image"));
            if (imageUriStr != null && !imageUriStr.isEmpty()) {
                try { imgProfile.setImageURI(Uri.parse(imageUriStr)); } catch (Exception ignored) {}
            }
            cursor.close();
        }
    }

    private boolean validateInputs() {
        if (etFName.getText().toString().trim().length() < 3) { etFName.setError("Min 3 chars"); return false; }
        if (etLName.getText().toString().trim().length() < 3) { etLName.setError("Min 3 chars"); return false; }
        if (etPhone.getText().toString().trim().isEmpty()) { etPhone.setError("Required"); return false; }
        return true;
    }

    private boolean validatePassword(String pass) {
        if (!Pattern.compile("^(?=.*[A-Za-z])(?=.*\\d).{6,}$").matcher(pass).matches()) {
            etNewPass.setError("Must contain letter, number, and 6+ chars");
            return false;
        }
        return true;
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
        } catch (Exception e) { return password; }
    }
}
