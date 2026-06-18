package com.example.courseproject.fragments;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AlertDialog;
import com.example.courseproject.models.Event;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.stream.Collectors;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.example.courseproject.R;
import com.example.courseproject.database.DatabaseHelper;
import com.example.courseproject.models.Reservation;
import java.util.ArrayList;

public class AdminReservationsFragment extends Fragment {

    private RecyclerView recyclerView;
    private DatabaseHelper dbHelper;
    private AdminReservationsAdapter adapter;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_admin_reservations, container, false);
        recyclerView = view.findViewById(R.id.rv_admin_reservations);
        View fabAdd = view.findViewById(R.id.fab_add_reservation);
        dbHelper = new DatabaseHelper(requireContext());

        recyclerView.setLayoutManager(new LinearLayoutManager(requireContext()));
        loadReservations();

        fabAdd.setOnClickListener(v -> showAddReservationDialog());

        return view;
    }

    private void showAddReservationDialog() {
        View dialogView = LayoutInflater.from(requireContext()).inflate(R.layout.reservation_form, null);
        
        // Add extra fields for Admin: Event Spinner and User Email
        // We'll wrap the existing reservation_form in a dynamic layout or just find a way to add them.
        // For simplicity, let's create a specialized layout or modify the existing one to be flexible.
        // Actually, let's just build a custom dialog view here for the admin.
        
        AlertDialog.Builder builder = new AlertDialog.Builder(requireContext());
        builder.setTitle("Add Guest Reservation");
        
        View customLayout = LayoutInflater.from(requireContext()).inflate(R.layout.reservation_form, null);
        
        // We need to add Event Selection and Email to this dialog.
        // Since reservation_form.xml is a LinearLayout, we can inject views at the top.
        android.widget.LinearLayout layout = (android.widget.LinearLayout) customLayout;
        
        // Email Field
        EditText etEmail = new EditText(requireContext());
        etEmail.setHint("Guest Email (e.g., guest@example.com)");
        layout.addView(etEmail, 1); // Insert after title

        // Event Spinner
        Spinner spnEvents = new Spinner(requireContext());
        List<Event> events = dbHelper.getAllEvents();
        List<String> eventTitles = events.stream().map(Event::getTitle).collect(Collectors.toList());
        ArrayAdapter<String> eventAdapter = new ArrayAdapter<>(requireContext(), android.R.layout.simple_spinner_item, eventTitles);
        eventAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spnEvents.setAdapter(eventAdapter);
        layout.addView(spnEvents, 2);

        builder.setView(customLayout);
        AlertDialog dialog = builder.create();

        EditText etQuantity = customLayout.findViewById(R.id.et_res_quantity);
        EditText etType = customLayout.findViewById(R.id.et_res_type);
        EditText etInfo = customLayout.findViewById(R.id.et_res_info);
        Button btnConfirm = customLayout.findViewById(R.id.btn_confirm_reservation);

        btnConfirm.setOnClickListener(v -> {
            String email = etEmail.getText().toString().trim();
            String qtyStr = etQuantity.getText().toString().trim();
            String type = etType.getText().toString().trim();
            String info = etInfo.getText().toString().trim();

            if (email.isEmpty() || qtyStr.isEmpty() || type.isEmpty() || events.isEmpty()) {
                Toast.makeText(requireContext(), "Please fill all fields", Toast.LENGTH_SHORT).show();
                return;
            }

            int eventId = events.get(spnEvents.getSelectedItemPosition()).getId();
            int quantity = Integer.parseInt(qtyStr);
            String currentDate = new SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault()).format(new Date());

            if (dbHelper.addReservation(eventId, email, quantity, type, currentDate, "Confirmed", info)) {
                Toast.makeText(requireContext(), "Guest Reservation Added!", Toast.LENGTH_SHORT).show();
                loadReservations();
                dialog.dismiss();
            } else {
                Toast.makeText(requireContext(), "Failed to add reservation", Toast.LENGTH_SHORT).show();
            }
        });

        dialog.show();
    }

    private void loadReservations() {
        ArrayList<Reservation> reservations = dbHelper.getAllReservations();
        adapter = new AdminReservationsAdapter(reservations);
        recyclerView.setAdapter(adapter);
    }

    private class AdminReservationsAdapter extends RecyclerView.Adapter<AdminReservationsAdapter.ViewHolder> {
        private ArrayList<Reservation> reservations;

        public AdminReservationsAdapter(ArrayList<Reservation> reservations) {
            this.reservations = reservations;
        }

        @NonNull
        @Override
        public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_reservation, parent, false);
            return new ViewHolder(view);
        }

        @Override
        public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
            Reservation res = reservations.get(position);
            holder.txtEventTitle.setText(res.getEventTitle());
            holder.txtDate.setText("Date: " + res.getDate());
            holder.txtUserEmail.setText("User: " + res.getUserEmail());
            holder.txtDetails.setText("Qty: " + res.getQuantity() + " | Type: " + res.getType());
            holder.txtStatus.setText(res.getStatus());
        }

        @Override
        public int getItemCount() {
            return reservations.size();
        }

        class ViewHolder extends RecyclerView.ViewHolder {
            TextView txtEventTitle, txtDate, txtUserEmail, txtDetails, txtStatus;

            public ViewHolder(@NonNull View itemView) {
                super(itemView);
                txtEventTitle = itemView.findViewById(R.id.txt_res_event_title);
                txtDate = itemView.findViewById(R.id.txt_res_date);
                txtUserEmail = itemView.findViewById(R.id.txt_res_user_email);
                txtDetails = itemView.findViewById(R.id.txt_res_details);
                txtStatus = itemView.findViewById(R.id.txt_res_status);
            }
        }
    }
}