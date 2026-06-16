package com.example.courseproject.fragments;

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
import java.util.List;

public class EventsFragment extends Fragment {

    private RecyclerView recyclerView;
    private EventAdapter eventAdapter;
    private SearchView searchView;
    private DatabaseHelper dbHelper;
    private List<Event> allEventsList;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        // 1️⃣ ربط واجهة الـ XML بالجاڤا
        View view = inflater.inflate(R.layout.fragment_events, container, false);

        dbHelper = new DatabaseHelper(requireContext());

        recyclerView = view.findViewById(R.id.recycler_view_events);
        searchView = view.findViewById(R.id.search_view_events);

        recyclerView.setLayoutManager(new LinearLayoutManager(requireContext()));

        // 2️⃣ سحب الفعاليات من قاعدة البيانات المحلية وعرضها
        allEventsList = dbHelper.getAllEvents();
        eventAdapter = new EventAdapter(allEventsList);
        recyclerView.setAdapter(eventAdapter);

        // 3️⃣ تفعيل ميزة البحث الفوري (Search & Filtering) المطلوبة في المشروع
        setupSearchView();

        return view;
    }

    private void setupSearchView() {
        searchView.setOnQueryTextListener(new SearchView.OnQueryTextListener() {
            @Override
            public boolean onQueryTextSubmit(String query) {
                filter(query);
                return false;
            }

            @Override
            public boolean onQueryTextChange(String newText) {
                filter(newText);
                return true;
            }
        });
    }

    // دالة الفلترة الذكية حسب العنوان أو الفئة (Category)
    private void filter(String text) {
        List<Event> filteredList = new ArrayList<>();

        for (Event event : allEventsList) {
            // البحث يفحص العنوان أو الفئة مع تجاهل حالة الأحرف الكبيرة والصغيرة
            if (event.getTitle().toLowerCase().contains(text.toLowerCase()) ||
                    event.getCategory().toLowerCase().contains(text.toLowerCase())) {
                filteredList.add(event);
            }
        }

        // تحديث الـ Adapter بالقائمة الجديدة المصفاة فوراً
        eventAdapter.filterList(filteredList);
    }
}