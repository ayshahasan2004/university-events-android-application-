package com.example.courseproject.fragments;

import android.app.DatePickerDialog;
import android.content.Context;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.Toast;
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
import com.example.courseproject.utils.Constants;
import com.google.android.material.chip.Chip;
import com.google.android.material.chip.ChipGroup;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.HashSet;
import java.util.Locale;
import java.util.Set;

public class EventsFragment extends Fragment {

    private RecyclerView recyclerView;
    private EventAdapter adapter;
    private DatabaseHelper dbHelper;
    private SearchView searchView;
    private ChipGroup chipGroup;
    private ImageButton btnFilterDate;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_events, container, false);

        recyclerView = view.findViewById(R.id.recycler_view_events);
        searchView = view.findViewById(R.id.search_view_events);
        chipGroup = view.findViewById(R.id.chip_group_categories);
        btnFilterDate = view.findViewById(R.id.btn_filter_date);
        dbHelper = new DatabaseHelper(requireContext());

        SharedPreferences prefs = requireActivity().getSharedPreferences(Constants.PREFS_NAME, Context.MODE_PRIVATE);
        String userEmail = prefs.getString(Constants.KEY_USER_EMAIL, "");

        ArrayList<Event> eventList = dbHelper.getAllEvents();
        
        setupCategoryChips(eventList);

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

        chipGroup.setOnCheckedStateChangeListener((group, checkedIds) -> {
            if (checkedIds.isEmpty()) {
                adapter.filterByCategory("All");
            } else {
                int checkedId = checkedIds.get(0);
                Chip chip = group.findViewById(checkedId);
                if (chip != null) {
                    adapter.filterByCategory(chip.getText().toString());
                }
            }
        });

        btnFilterDate.setOnClickListener(v -> showDatePicker());

        return view;
    }

    private void showDatePicker() {
        final Calendar c = Calendar.getInstance();
        int year = c.get(Calendar.YEAR);
        int month = c.get(Calendar.MONTH);
        int day = c.get(Calendar.DAY_OF_MONTH);

        DatePickerDialog datePickerDialog = new DatePickerDialog(requireContext(),
                (view, year1, monthOfYear, dayOfMonth) -> {
                    String selectedDate = String.format(Locale.US, "%04d-%02d-%02d", year1, (monthOfYear + 1), dayOfMonth);
                    adapter.filterByDate(selectedDate);
                    Toast.makeText(requireContext(), "Filtering by: " + selectedDate, Toast.LENGTH_SHORT).show();
                }, year, month, day);

        datePickerDialog.setButton(DatePickerDialog.BUTTON_NEUTRAL, "Clear", (dialog, which) -> {
            adapter.filterByDate("");
            Toast.makeText(requireContext(), "Date filter cleared", Toast.LENGTH_SHORT).show();
        });
        
        datePickerDialog.show();
    }

    private void setupCategoryChips(ArrayList<Event> events) {
        Set<String> categories = new HashSet<>();
        for (Event event : events) {
            if (event.getCategory() != null && !event.getCategory().trim().isEmpty()) {
                categories.add(event.getCategory());
            }
        }

        for (String category : categories) {
            Chip chip = new Chip(requireContext());
            chip.setText(category);
            chip.setCheckable(true);
            chip.setClickable(true);
            chip.setChipBackgroundColorResource(R.color.bg_light);
            chip.setTextColor(getResources().getColor(R.color.green_dark));
            chipGroup.addView(chip);
        }
    }
}