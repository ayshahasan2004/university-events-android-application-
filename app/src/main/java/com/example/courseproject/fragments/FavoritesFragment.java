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
import com.example.courseproject.utils.Constants;
import java.util.ArrayList;

public class FavoritesFragment extends Fragment {

    private RecyclerView recyclerView;
    private EventAdapter adapter;
    private DatabaseHelper dbHelper;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_favorites, container, false);

        recyclerView = view.findViewById(R.id.recycler_view_favorites);
        dbHelper = new DatabaseHelper(requireContext());

        SharedPreferences prefs = requireActivity().getSharedPreferences(Constants.PREFS_NAME, Context.MODE_PRIVATE);
        String userEmail = prefs.getString(Constants.KEY_USER_EMAIL, "");

        ArrayList<Event> favoriteEvents = dbHelper.getFavoriteEvents(userEmail);
        adapter = new EventAdapter(requireContext(), favoriteEvents, userEmail, event -> {
            EventDetailFragment details = EventDetailFragment.newInstance(event);
            getParentFragmentManager().beginTransaction()
                    .replace(R.id.fragment_container, details)
                    .addToBackStack(null)
                    .commit();
        });

        // Set a listener for favorite status changes to refresh the list
        adapter.setOnFavoriteChangeListener(() -> {
            ArrayList<Event> updatedFavorites = dbHelper.getFavoriteEvents(userEmail);
            adapter.updateData(updatedFavorites);
        });

        recyclerView.setLayoutManager(new LinearLayoutManager(requireContext()));
        recyclerView.setAdapter(adapter);

        return view;
    }
}
