package com.example.courseproject.fragments;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.widget.SearchView;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.example.courseproject.R;
import com.example.courseproject.adapters.EventAdapter;
import com.example.courseproject.database.DatabaseHelper;
import com.example.courseproject.models.Event;
import java.util.ArrayList;

public class EventsFragment extends Fragment {

    private RecyclerView recyclerView;
    private EventAdapter adapter;
    private DatabaseHelper dbHelper;
    private SearchView searchView;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_events, container, false);

        recyclerView = view.findViewById(R.id.recycler_view_events);
        searchView = view.findViewById(R.id.search_view_events);
        dbHelper = new DatabaseHelper(requireContext());

        SharedPreferences prefs = requireActivity().getSharedPreferences("BZU_EVENTS_PREFS", Context.MODE_PRIVATE);
        String userEmail = prefs.getString("USER_EMAIL", "");

        ArrayList<Event> eventList = dbHelper.getAllEvents();
        adapter = new EventAdapter(requireContext(), eventList, userEmail, event -> {
            EventDetailFragment details = EventDetailFragment.newInstance(event);
            getParentFragmentManager().beginTransaction()
                    .replace(R.id.fragment_container, details)
                    .addToBackStack(null)
                    .commit();
        });

        recyclerView.setLayoutManager(new LinearLayoutManager(requireContext()));
        recyclerView.setAdapter(adapter);

        searchView.setOnQueryTextListener(new SearchView.OnQueryTextListener() {
            @Override
            public boolean onQueryTextSubmit(String query) {
                adapter.filter(query);
                return false;
            }

            @Override
            public boolean onQueryTextChange(String newText) {
                adapter.filter(newText);
                return false;
            }
        });

        return view;
    }
}
