package com.example.courseproject.fragments;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.Fragment;
import com.example.courseproject.R;
import com.example.courseproject.database.DatabaseHelper;
import com.example.courseproject.models.Event;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class EventDetailFragment extends Fragment {

    private static final String ARG_EVENT = "event";
    private Event event;
    private DatabaseHelper dbHelper;
    private String userEmail;

    public static EventDetailFragment newInstance(Event event) {
        EventDetailFragment fragment = new EventDetailFragment();
        Bundle args = new Bundle();
        args.putSerializable(ARG_EVENT, event);
        fragment.setArguments(args);
        return fragment;
    }

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (getArguments() != null) {
            event = (Event) getArguments().getSerializable(ARG_EVENT);
        }
        dbHelper = new DatabaseHelper(requireContext());
        SharedPreferences prefs = requireActivity().getSharedPreferences("BZU_EVENTS_PREFS", Context.MODE_PRIVATE);
        userEmail = prefs.getString("USER_EMAIL", "");
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_event_details, container, false);

        TextView txtTitle = view.findViewById(R.id.txt_details_title);
        TextView txtCategory = view.findViewById(R.id.txt_details_category);
        TextView txtDateTime = view.findViewById(R.id.txt_details_date_time);
        TextView txtLocation = view.findViewById(R.id.txt_details_location);
        TextView txtDesc = view.findViewById(R.id.txt_details_desc);
        Button btnJoin = view.findViewById(R.id.btn_join_event);

        if (event != null) {
            txtTitle.setText(event.getTitle());
            txtCategory.setText(event.getCategory());
            txtDateTime.setText(event.getDate() + " | " + event.getTime());
            txtLocation.setText(event.getLocation());
            txtDesc.setText(event.getDescription());

            btnJoin.setOnClickListener(v -> showReservationDialog());
        }

        return view;
    }

    private void showReservationDialog() {
        View dialogView = LayoutInflater.from(requireContext()).inflate(R.layout.reservation_form, null);
        AlertDialog dialog = new AlertDialog.Builder(requireContext())
                .setView(dialogView)
                .create();

        EditText etQuantity = dialogView.findViewById(R.id.et_res_quantity);
        EditText etType = dialogView.findViewById(R.id.et_res_type);
        EditText etInfo = dialogView.findViewById(R.id.et_res_info);
        Button btnConfirm = dialogView.findViewById(R.id.btn_confirm_reservation);

        btnConfirm.setOnClickListener(v -> {
            String qtyStr = etQuantity.getText().toString().trim();
            String type = etType.getText().toString().trim();
            String info = etInfo.getText().toString().trim();

            if (qtyStr.isEmpty() || type.isEmpty()) {
                Toast.makeText(requireContext(), "Please enter quantity and type", Toast.LENGTH_SHORT).show();
                return;
            }

            int quantity = Integer.parseInt(qtyStr);
            String currentDate = new SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault()).format(new Date());

            if (dbHelper.addReservation(event.getId(), userEmail, quantity, type, currentDate, "Confirmed", info)) {
                Toast.makeText(requireContext(), "Reservation Successful!", Toast.LENGTH_SHORT).show();
                dialog.dismiss();
            } else {
                Toast.makeText(requireContext(), "Reservation Failed", Toast.LENGTH_SHORT).show();
            }
        });

        dialog.show();
    }
}
