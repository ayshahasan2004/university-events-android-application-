package com.example.courseproject.fragments;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.example.courseproject.R;
import com.example.courseproject.adapters.EventAdapter;
import com.example.courseproject.database.DatabaseHelper;
import com.example.courseproject.models.Event;
import java.util.ArrayList;

public class SpecialSectionFragment extends Fragment {

    private RecyclerView recyclerFeatured, recyclerPopular;
    private DatabaseHelper dbHelper;
    private String userEmail;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_special_section, container, false);

        recyclerFeatured = view.findViewById(R.id.recycler_featured_events);
        recyclerPopular = view.findViewById(R.id.recycler_popular_events);
        dbHelper = new DatabaseHelper(requireContext());

        SharedPreferences prefs = requireActivity().getSharedPreferences("BZU_EVENTS_PREFS", Context.MODE_PRIVATE);
        userEmail = prefs.getString("USER_EMAIL", "");

        setupSpecialSections();

        return view;
    }

    private void setupSpecialSections() {
        ArrayList<Event> allEvents = dbHelper.getAllEvents();
        
        // Featured: First 3 events
        ArrayList<Event> featuredList = new ArrayList<>();
        for (int i = 0; i < Math.min(allEvents.size(), 3); i++) {
            featuredList.add(allEvents.get(i));
        }

        // Popular: Next few events
        ArrayList<Event> popularList = new ArrayList<>();
        for (int i = 3; i < Math.min(allEvents.size(), 6); i++) {
            popularList.add(allEvents.get(i));
        }

        EventAdapter featuredAdapter = new EventAdapter(requireContext(), featuredList, userEmail, event -> {
            openDetails(event);
        });

        EventAdapter popularAdapter = new EventAdapter(requireContext(), popularList, userEmail, event -> {
            openDetails(event);
        });

        recyclerFeatured.setLayoutManager(new LinearLayoutManager(requireContext()));
        recyclerFeatured.setAdapter(featuredAdapter);

        recyclerPopular.setLayoutManager(new LinearLayoutManager(requireContext()));
        recyclerPopular.setAdapter(popularAdapter);
    }

    private void openDetails(Event event) {
        EventDetailFragment detailsFragment = EventDetailFragment.newInstance(event);
        requireActivity().getSupportFragmentManager().beginTransaction()
                .replace(R.id.fragment_container, detailsFragment)
                .addToBackStack(null)
                .commit();
    }
}
