package com.example.courseproject.fragments;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.example.courseproject.R;

public class EventDetailsFragment extends Fragment {

    private TextView txtTitle, txtCategory, txtDateTime, txtLocation, txtDesc;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_event_details, container, false);
        if (getActivity() != null && ((androidx.appcompat.app.AppCompatActivity) getActivity()).getSupportActionBar() != null) {
            ((androidx.appcompat.app.AppCompatActivity) getActivity()).getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }
        txtTitle = view.findViewById(R.id.txt_details_title);
        txtCategory = view.findViewById(R.id.txt_details_category);
        txtDateTime = view.findViewById(R.id.txt_details_date_time);
        txtLocation = view.findViewById(R.id.txt_details_location);
        txtDesc = view.findViewById(R.id.txt_details_desc);

        if (getArguments() != null) {
            txtTitle.setText(getArguments().getString("title"));
            txtCategory.setText(getArguments().getString("category"));
            txtDateTime.setText(getArguments().getString("date_time"));
            txtLocation.setText(getArguments().getString("location"));
            txtDesc.setText(getArguments().getString("description"));
        }

        return view;
    }
}