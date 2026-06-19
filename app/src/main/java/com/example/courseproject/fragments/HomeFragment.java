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

public class HomeFragment extends Fragment {

    private RecyclerView recyclerFeatured, recyclerPopular;
    private DatabaseHelper dbHelper;
    private String userEmail;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_home, container, false);

        dbHelper = new DatabaseHelper(requireContext());

        SharedPreferences prefs = requireActivity().getSharedPreferences(Constants.PREFS_NAME, Context.MODE_PRIVATE);
        userEmail = prefs.getString(Constants.KEY_USER_EMAIL, "");

        // Note: Special sections were removed from the simplified UI (fragment_home.xml)
        // to prevent NullPointerException. Featured and Popular events can be viewed in Events tab.

        return view;
    }

    private void openDetails(Event event) {
        EventDetailFragment detailsFragment = EventDetailFragment.newInstance(event);
        requireActivity().getSupportFragmentManager().beginTransaction()
                .replace(R.id.fragment_container, detailsFragment)
                .addToBackStack(null)
                .commit();
    }
}
