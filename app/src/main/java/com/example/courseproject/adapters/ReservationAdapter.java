package com.example.courseproject.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.example.courseproject.R;
import com.example.courseproject.models.Reservation;
import java.util.List;

public class ReservationAdapter extends RecyclerView.Adapter<ReservationAdapter.ReservationViewHolder> {

    private List<Reservation> reservations;

    public ReservationAdapter(List<Reservation> reservations) {
        this.reservations = reservations;
    }

    @NonNull
    @Override
    public ReservationViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_reservation, parent, false);
        return new ReservationViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ReservationViewHolder holder, int position) {
        Reservation res = reservations.get(position);
        holder.txtTitle.setText(res.getEventTitle());
        holder.txtDate.setText("Reserved on: " + res.getDate());
        holder.txtUserEmail.setText("User: " + res.getUserEmail());
        holder.txtDetails.setText("Qty: " + res.getQuantity() + " | Type: " + res.getType());
        holder.txtStatus.setText(res.getStatus());
    }

    @Override
    public int getItemCount() {
        return reservations.size();
    }

    public static class ReservationViewHolder extends RecyclerView.ViewHolder {
        TextView txtTitle, txtDate, txtUserEmail, txtDetails, txtStatus;

        public ReservationViewHolder(@NonNull View itemView) {
            super(itemView);
            txtTitle = itemView.findViewById(R.id.txt_res_event_title);
            txtDate = itemView.findViewById(R.id.txt_res_date);
            txtUserEmail = itemView.findViewById(R.id.txt_res_user_email);
            txtDetails = itemView.findViewById(R.id.txt_res_details);
            txtStatus = itemView.findViewById(R.id.txt_res_status);
        }
    }
}
