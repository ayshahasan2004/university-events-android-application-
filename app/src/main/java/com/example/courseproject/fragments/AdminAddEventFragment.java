package com.example.courseproject.fragments;

import android.app.DatePickerDialog;
import android.app.TimePickerDialog;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import com.example.courseproject.R;
import com.example.courseproject.database.DatabaseHelper;
import com.example.courseproject.models.Event;
import com.google.android.material.textfield.TextInputEditText;
import java.util.Calendar;

public class AdminAddEventFragment extends Fragment {

    private TextInputEditText edtTitle, edtDescription, edtCategory, edtDate, edtTime, edtLocation, edtImage;
    private Button btnSave;
    private TextView txtHeader;
    private DatabaseHelper dbHelper;
    private Event eventToEdit;

    public static AdminAddEventFragment newInstance(Event event) {
        AdminAddEventFragment fragment = new AdminAddEventFragment();
        Bundle args = new Bundle();
        args.putSerializable("event", event);
        fragment.setArguments(args);
        return fragment;
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_admin_add_event, container, false);

        dbHelper = new DatabaseHelper(requireContext());

        txtHeader = view.findViewById(R.id.txt_add_event_header);
        edtTitle = view.findViewById(R.id.edt_event_title);
        edtDescription = view.findViewById(R.id.edt_event_description);
        edtCategory = view.findViewById(R.id.edt_event_category);
        edtDate = view.findViewById(R.id.edt_event_date);
        edtTime = view.findViewById(R.id.edt_event_time);
        edtLocation = view.findViewById(R.id.edt_event_location);
        edtImage = view.findViewById(R.id.edt_event_image);
        btnSave = view.findViewById(R.id.btn_save_event);

        if (getArguments() != null) {
            eventToEdit = (Event) getArguments().getSerializable("event");
            if (eventToEdit != null) {
                txtHeader.setText("Edit Event");
                btnSave.setText("Update Event");
                fillFields(eventToEdit);
            }
        }

        edtDate.setOnClickListener(v -> showDatePicker());
        edtTime.setOnClickListener(v -> showTimePicker());

        btnSave.setOnClickListener(v -> saveEvent());

        return view;
    }

    private void fillFields(Event event) {
        edtTitle.setText(event.getTitle());
        edtDescription.setText(event.getDescription());
        edtCategory.setText(event.getCategory());
        edtDate.setText(event.getDate());
        edtTime.setText(event.getTime());
        edtLocation.setText(event.getLocation());
        edtImage.setText(event.getImage());
    }

    private void showDatePicker() {
        Calendar calendar = Calendar.getInstance();
        int year = calendar.get(Calendar.YEAR);
        int month = calendar.get(Calendar.MONTH);
        int day = calendar.get(Calendar.DAY_OF_MONTH);

        DatePickerDialog datePickerDialog = new DatePickerDialog(requireContext(), (view, year1, month1, dayOfMonth) -> {
            String selectedDate = year1 + "-" + String.format("%02d", (month1 + 1)) + "-" + String.format("%02d", dayOfMonth);
            edtDate.setText(selectedDate);
        }, year, month, day);
        datePickerDialog.show();
    }

    private void showTimePicker() {
        Calendar calendar = Calendar.getInstance();
        int hour = calendar.get(Calendar.HOUR_OF_DAY);
        int minute = calendar.get(Calendar.MINUTE);

        TimePickerDialog timePickerDialog = new TimePickerDialog(requireContext(), (view, hourOfDay, minute1) -> {
            String selectedTime = String.format("%02d:%02d", hourOfDay, minute1);
            edtTime.setText(selectedTime);
        }, hour, minute, true);
        timePickerDialog.show();
    }

    private void saveEvent() {
        String title = edtTitle.getText().toString().trim();
        String description = edtDescription.getText().toString().trim();
        String category = edtCategory.getText().toString().trim();
        String date = edtDate.getText().toString().trim();
        String time = edtTime.getText().toString().trim();
        String location = edtLocation.getText().toString().trim();
        String image = edtImage.getText().toString().trim();

        if (TextUtils.isEmpty(title) || TextUtils.isEmpty(description) || TextUtils.isEmpty(category) ||
                TextUtils.isEmpty(date) || TextUtils.isEmpty(time) || TextUtils.isEmpty(location)) {
            Toast.makeText(requireContext(), "Please fill all required fields", Toast.LENGTH_SHORT).show();
            return;
        }

        Event event = (eventToEdit != null) ? eventToEdit : new Event();
        event.setTitle(title);
        event.setDescription(description);
        event.setCategory(category);
        event.setDate(date);
        event.setTime(time);
        event.setLocation(location);
        event.setImage(image);

        boolean success;
        if (eventToEdit != null) {
            success = dbHelper.updateEvent(event);
        } else {
            success = dbHelper.insertEvent(event);
        }

        if (success) {
            Toast.makeText(requireContext(), "Event saved successfully!", Toast.LENGTH_SHORT).show();
            requireActivity().getSupportFragmentManager().popBackStack();
        } else {
            Toast.makeText(requireContext(), "Failed to save event", Toast.LENGTH_SHORT).show();
        }
    }
}
