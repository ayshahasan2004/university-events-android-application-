package com.example.courseproject.adapters;

import android.content.Context;
import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.example.courseproject.R;
import com.example.courseproject.database.DatabaseHelper;
import com.example.courseproject.models.Event;
import java.util.ArrayList;
import java.util.List;

public class EventAdapter extends RecyclerView.Adapter<EventAdapter.EventViewHolder> {

    private Context context;
    private List<Event> eventList;
    private List<Event> filteredList;
    private DatabaseHelper dbHelper;
    private String userEmail;
    private OnEventClickListener listener;
    private OnFavoriteChangeListener favoriteChangeListener;

    public interface OnEventClickListener {
        void onEventClick(Event event);
    }

    public interface OnFavoriteChangeListener {
        void onFavoriteChanged();
    }

    public EventAdapter(Context context, List<Event> eventList, String userEmail, OnEventClickListener listener) {
        this.context = context;
        this.eventList = eventList;
        this.filteredList = new ArrayList<>(eventList);
        this.dbHelper = new DatabaseHelper(context);
        this.userEmail = userEmail;
        this.listener = listener;
    }

    public void setOnFavoriteChangeListener(OnFavoriteChangeListener listener) {
        this.favoriteChangeListener = listener;
    }

    public void updateData(List<Event> newList) {
        this.eventList = newList;
        applyFilters();
    }

    @NonNull
    @Override
    public EventViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_event, parent, false);
        return new EventViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull EventViewHolder holder, int position) {
        Event event = filteredList.get(position);
        holder.title.setText(event.getTitle());
        holder.category.setText(event.getCategory());
        holder.dateTime.setText(event.getDate() + " | " + event.getTime());
        holder.location.setText(event.getLocation());

        if (dbHelper.isFavorite(event.getId(), userEmail)) {
            holder.btnFavorite.setImageResource(android.R.drawable.btn_star_big_on);
        } else {
            holder.btnFavorite.setImageResource(android.R.drawable.btn_star_big_off);
        }

        holder.btnFavorite.setOnClickListener(v -> {
            boolean isNowFav = dbHelper.toggleFavorite(event.getId(), userEmail);
            if (isNowFav) {
                holder.btnFavorite.setImageResource(android.R.drawable.btn_star_big_on);
                Toast.makeText(context, "Added to Favorites", Toast.LENGTH_SHORT).show();
            } else {
                holder.btnFavorite.setImageResource(android.R.drawable.btn_star_big_off);
                Toast.makeText(context, "Removed from Favorites", Toast.LENGTH_SHORT).show();
            }
            if (favoriteChangeListener != null) {
                favoriteChangeListener.onFavoriteChanged();
            }
        });

        holder.btnJoin.setOnClickListener(v -> {
            listener.onEventClick(event);
        });

        holder.itemView.setOnClickListener(v -> listener.onEventClick(event));
    }

    @Override
    public int getItemCount() {
        return filteredList.size();
    }

    private String currentQuery = "";
    private String currentCategory = "All";
    private String currentDate = "";

    public void filter(String query) {
        this.currentQuery = query;
        applyFilters();
    }

    public void filterByCategory(String category) {
        this.currentCategory = category;
        applyFilters();
    }

    public void filterByDate(String date) {
        this.currentDate = date;
        applyFilters();
    }

    private void applyFilters() {
        filteredList.clear();
        for (Event event : eventList) {
            boolean matchesQuery = currentQuery.isEmpty() || 
                                   event.getTitle().toLowerCase().contains(currentQuery.toLowerCase());
            boolean matchesCategory = currentCategory.equals("All") || 
                                      event.getCategory().equalsIgnoreCase(currentCategory);
            boolean matchesDate = currentDate.isEmpty() || 
                                  event.getDate().equals(currentDate);

            if (matchesQuery && matchesCategory && matchesDate) {
                filteredList.add(event);
            }
        }
        notifyDataSetChanged();
    }

    public static class EventViewHolder extends RecyclerView.ViewHolder {
        TextView title, category, dateTime, location;
        ImageButton btnFavorite;
        Button btnJoin;
        View cardBackground;

        public EventViewHolder(@NonNull View itemView) {
            super(itemView);
            title = itemView.findViewById(R.id.txt_event_title);
            category = itemView.findViewById(R.id.txt_event_category);
            dateTime = itemView.findViewById(R.id.txt_event_date_time);
            location = itemView.findViewById(R.id.txt_event_location);
            btnFavorite = itemView.findViewById(R.id.btn_favorite);
            btnJoin = itemView.findViewById(R.id.btn_join);
            cardBackground = itemView.findViewById(R.id.img_event);
        }
    }
}
