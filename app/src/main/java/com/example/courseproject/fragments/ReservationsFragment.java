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

public class ReservationsFragment extends Fragment {

    private RecyclerView recyclerView;
    private EventAdapter adapter;
    private DatabaseHelper dbHelper;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_reservations, container, false);

        recyclerView = view.findViewById(R.id.recycler_view_reservations);
        dbHelper = new DatabaseHelper(requireContext());

        SharedPreferences prefs = requireActivity().getSharedPreferences("BZU_EVENTS_PREFS", Context.MODE_PRIVATE);
        String userEmail = prefs.getString("USER_EMAIL", "");

        ArrayList<Event> reservedEvents = dbHelper.getReservedEvents(userEmail);
        adapter = new EventAdapter(requireContext(), reservedEvents, userEmail, event -> {
            EventDetailFragment details = EventDetailFragment.newInstance(event);
            getParentFragmentManager().beginTransaction()
                    .replace(R.id.fragment_container, details)
                    .addToBackStack(null)
                    .commit();
        });

        recyclerView.setLayoutManager(new LinearLayoutManager(requireContext()));
        recyclerView.setAdapter(adapter);

        return view;
    }
}
