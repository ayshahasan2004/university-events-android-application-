package com.example.courseproject.fragments;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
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
        dbHelper = new DatabaseHelper(requireContext());

        recyclerView.setLayoutManager(new LinearLayoutManager(requireContext()));
        loadReservations();

        return view;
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
            holder.txtUserEmail.setText("User: " + res.getUserEmail());
            holder.txtDetails.setText("Qty: " + res.getQuantity() + " | Type: " + res.getType() + " | Status: " + res.getStatus());
        }

        @Override
        public int getItemCount() {
            return reservations.size();
        }

        class ViewHolder extends RecyclerView.ViewHolder {
            TextView txtEventTitle, txtUserEmail, txtDetails;

            public ViewHolder(@NonNull View itemView) {
                super(itemView);
                txtEventTitle = itemView.findViewById(R.id.txt_res_event_title);
                txtUserEmail = itemView.findViewById(R.id.txt_res_user_email);
                txtDetails = itemView.findViewById(R.id.txt_res_details);
            }
        }
    }
}