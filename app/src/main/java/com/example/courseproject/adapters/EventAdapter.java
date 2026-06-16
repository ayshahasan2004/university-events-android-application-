package com.example.courseproject.adapters;

import android.os.Bundle; // 👈 هذا الـ Import السحري اللي رح يحل مشكلة الـ Bundle
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.fragment.app.FragmentActivity;
import androidx.recyclerview.widget.RecyclerView;

import com.example.courseproject.R;
import com.example.courseproject.fragments.EventDetailsFragment;
import com.example.courseproject.models.Event;

import java.util.ArrayList;
import java.util.List;

public class EventAdapter extends RecyclerView.Adapter<EventAdapter.EventViewHolder> {

    private List<Event> filteredList;

    public EventAdapter(List<Event> eventList) {
        this.filteredList = new ArrayList<>(eventList);
    }

    @NonNull
    @Override
    public EventViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_event, parent, false);
        return new EventViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull EventViewHolder holder, int position) {
        Event event = filteredList.get(position);

        holder.txtTitle.setText(event.getTitle());
        holder.txtCategory.setText(event.getCategory());
        holder.txtDateTime.setText(event.getDate() + " | " + event.getTime());
        holder.txtLocation.setText(event.getLocation());

        // كود الانتقال لصفحة التفاصيل عند الضغط على العنصر
        holder.itemView.setOnClickListener(v -> {
            FragmentActivity activity = (FragmentActivity) v.getContext();
            EventDetailsFragment detailsFragment = new EventDetailsFragment();

            Bundle bundle = new Bundle();
            bundle.putString("title", event.getTitle());
            bundle.putString("category", event.getCategory());
            bundle.putString("date_time", event.getDate() + " | " + event.getTime());
            bundle.putString("location", event.getLocation());
            bundle.putString("description", event.getDescription());
            detailsFragment.setArguments(bundle);

            activity.getSupportFragmentManager().beginTransaction()
                    .replace(R.id.fragment_container, detailsFragment)
                    .addToBackStack(null)
                    .commit();
        });

        holder.btnFavorite.setOnClickListener(v -> {
            Toast.makeText(v.getContext(), "Added to Favorites: " + event.getTitle(), Toast.LENGTH_SHORT).show();
        });

        holder.btnJoin.setOnClickListener(v -> {
            Toast.makeText(v.getContext(), "Reserved successfully for: " + event.getTitle(), Toast.LENGTH_SHORT).show();
        });
    }

    @Override
    public int getItemCount() {
        return filteredList.size();
    }

    public void filterList(List<Event> newList) {
        this.filteredList = newList;
        notifyDataSetChanged();
    }

    static class EventViewHolder extends RecyclerView.ViewHolder {
        ImageView imgEvent;
        TextView txtTitle, txtCategory, txtDateTime, txtLocation;
        ImageButton btnFavorite;
        Button btnJoin;

        public EventViewHolder(@NonNull View itemView) {
            super(itemView);
            imgEvent = itemView.findViewById(R.id.img_event);
            txtTitle = itemView.findViewById(R.id.txt_event_title);
            txtCategory = itemView.findViewById(R.id.txt_event_category);
            txtDateTime = itemView.findViewById(R.id.txt_event_date_time);
            txtLocation = itemView.findViewById(R.id.txt_event_location);
            btnFavorite = itemView.findViewById(R.id.btn_favorite);
            btnJoin = itemView.findViewById(R.id.btn_join);
        }
    }
}