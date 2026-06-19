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
import com.example.courseproject.adapters.ReservationAdapter;
import com.example.courseproject.database.DatabaseHelper;
import com.example.courseproject.models.Reservation;
import com.example.courseproject.utils.Constants;
import java.util.ArrayList;

public class ReservationsFragment extends Fragment {

    private RecyclerView recyclerView;
    private ReservationAdapter adapter;
    private DatabaseHelper dbHelper;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_reservations, container, false);

        recyclerView = view.findViewById(R.id.recycler_view_reservations);
        dbHelper = new DatabaseHelper(requireContext());

        String userEmail;
        if (getArguments() != null && getArguments().containsKey(Constants.KEY_USER_EMAIL)) {
            userEmail = getArguments().getString(Constants.KEY_USER_EMAIL);
        } else {
            SharedPreferences prefs = requireActivity().getSharedPreferences(Constants.PREFS_NAME, Context.MODE_PRIVATE);
            userEmail = prefs.getString(Constants.KEY_USER_EMAIL, "");
        }

        ArrayList<Reservation> reservations = dbHelper.getUserReservations(userEmail);
        adapter = new ReservationAdapter(reservations);

        recyclerView.setLayoutManager(new LinearLayoutManager(requireContext()));
        recyclerView.setAdapter(adapter);

        return view;
    }
}
