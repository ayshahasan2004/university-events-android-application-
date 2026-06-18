package com.example.courseproject.fragments;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.example.courseproject.R;
import com.example.courseproject.database.DatabaseHelper;
import com.example.courseproject.models.Event;
import java.util.ArrayList;

public class AdminEventsFragment extends Fragment {

    private RecyclerView recyclerView;
    private DatabaseHelper dbHelper;
    private AdminEventsAdapter adapter;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_admin_events, container, false);
        recyclerView = view.findViewById(R.id.rv_admin_events);
        View fabAdd = view.findViewById(R.id.fab_add_event);
        dbHelper = new DatabaseHelper(requireContext());

        recyclerView.setLayoutManager(new LinearLayoutManager(requireContext()));
        loadEvents();

        fabAdd.setOnClickListener(v -> {
            getParentFragmentManager().beginTransaction()
                    .replace(R.id.admin_fragment_container, new AdminAddEventFragment())
                    .addToBackStack(null)
                    .commit();
        });

        return view;
    }

    private void loadEvents() {
        ArrayList<Event> events = dbHelper.getAllEvents();
        adapter = new AdminEventsAdapter(events);
        recyclerView.setAdapter(adapter);
    }

    private class AdminEventsAdapter extends RecyclerView.Adapter<AdminEventsAdapter.ViewHolder> {
        private ArrayList<Event> events;

        public AdminEventsAdapter(ArrayList<Event> events) {
            this.events = events;
        }

        @NonNull
        @Override
        public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_admin_event, parent, false);
            return new ViewHolder(view);
        }

        @Override
        public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
            Event event = events.get(position);
            holder.txtTitle.setText(event.getTitle());
            holder.txtDate.setText(event.getDate());
            
            holder.itemView.setOnClickListener(v -> {
                AdminAddEventFragment fragment = AdminAddEventFragment.newInstance(event);
                getParentFragmentManager().beginTransaction()
                        .replace(R.id.admin_fragment_container, fragment)
                        .addToBackStack(null)
                        .commit();
            });

            holder.btnDelete.setOnClickListener(v -> {
                if (dbHelper.deleteEvent(event.getId())) {
                    Toast.makeText(requireContext(), "Event Deleted", Toast.LENGTH_SHORT).show();
                    events.remove(position);
                    notifyItemRemoved(position);
                    notifyItemRangeChanged(position, events.size());
                }
            });
        }

        @Override
        public int getItemCount() {
            return events.size();
        }

        class ViewHolder extends RecyclerView.ViewHolder {
            TextView txtTitle, txtDate;
            ImageButton btnDelete;

            public ViewHolder(@NonNull View itemView) {
                super(itemView);
                txtTitle = itemView.findViewById(R.id.txt_admin_event_title);
                txtDate = itemView.findViewById(R.id.txt_admin_event_date);
                btnDelete = itemView.findViewById(R.id.btn_delete_event);
            }
        }
    }
}