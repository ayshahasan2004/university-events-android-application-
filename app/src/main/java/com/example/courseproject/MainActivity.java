package com.example.courseproject;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

import com.example.courseproject.api.ApiClient;
import com.example.courseproject.api.ApiService;
import com.example.courseproject.activities.LoginActivity;
import com.example.courseproject.database.DatabaseHelper;
import com.example.courseproject.models.Event;

import java.util.ArrayList;
import java.util.List;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class MainActivity extends AppCompatActivity {

    private Button connectButton;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_introduction);

        connectButton = findViewById(R.id.btnConnect);

        connectButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                connectButton.setText("Connecting...");
                connectButton.setEnabled(false);

                fetchEventsFromServer();
            }
        });
    }

    private void fetchEventsFromServer() {
        ApiService apiService = ApiClient.getApiService();

        apiService.getAllEvents().enqueue(new Callback<List<Event>>() {
            @Override
            public void onResponse(Call<List<Event>> call, Response<List<Event>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    List<Event> eventList = response.body();

                    DatabaseHelper dbHelper = new DatabaseHelper(MainActivity.this);
                    dbHelper.saveEvents(eventList);

                    Toast.makeText(MainActivity.this, "Connected & Data Saved! Events: " + eventList.size(), Toast.LENGTH_SHORT).show();

                    Intent intent = new Intent(MainActivity.this, LoginActivity.class);
                    startActivity(intent);
                    finish();
                } else {
                    resetConnectButton();
                    Toast.makeText(MainActivity.this, "Server error, failed to load events", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<List<Event>> call, Throwable t) {
                resetConnectButton();
                Log.e("SpringServerError", "Error: " + t.getMessage());
                Toast.makeText(MainActivity.this, "Failed to connect! Is Spring Boot Server Running?", Toast.LENGTH_LONG).show();
            }
        });
    }

    private void resetConnectButton() {
        connectButton.setText("Connect");
        connectButton.setEnabled(true);
    }
}
