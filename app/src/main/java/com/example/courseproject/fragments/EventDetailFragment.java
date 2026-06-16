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
import com.example.courseproject.models.Event;

public class EventDetailFragment extends Fragment {

    private static final String ARG_EVENT = "event";
    private Event event;

    public static EventDetailFragment newInstance(Event event) {
        EventDetailFragment fragment = new EventDetailFragment();
        Bundle args = new Bundle();
        args.putSerializable(ARG_EVENT, event);
        fragment.setArguments(args);
        return fragment;
    }

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (getArguments() != null) {
            event = (Event) getArguments().getSerializable(ARG_EVENT);
        }
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_event_details, container, false);

        TextView txtTitle = view.findViewById(R.id.txt_details_title);
        TextView txtCategory = view.findViewById(R.id.txt_details_category);
        TextView txtDateTime = view.findViewById(R.id.txt_details_date_time);
        TextView txtLocation = view.findViewById(R.id.txt_details_location);
        TextView txtDesc = view.findViewById(R.id.txt_details_desc);

        if (event != null) {
            txtTitle.setText(event.getTitle());
            txtCategory.setText(event.getCategory());
            txtDateTime.setText(event.getDate() + " | " + event.getTime());
            txtLocation.setText(event.getLocation());
            txtDesc.setText(event.getDescription());
        }

        return view;
    }
}
