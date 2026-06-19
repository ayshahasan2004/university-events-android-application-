package com.example.courseproject;

import android.content.Intent;
import android.os.AsyncTask;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.view.animation.AnimationUtils;
import android.widget.Button;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

import com.example.courseproject.activities.HomeActivity;
import com.example.courseproject.activities.LoginActivity;
import com.example.courseproject.database.DatabaseHelper;
import com.example.courseproject.models.Event;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.ArrayList;
import java.util.List;

public class MainActivity extends AppCompatActivity {

    private Button connectButton, skipButton, clearButton;
    private DatabaseHelper dbHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        dbHelper = new DatabaseHelper(this);
        connectButton = findViewById(R.id.connectButton);
        skipButton = findViewById(R.id.skipButton);
        clearButton = findViewById(R.id.clearButton);

        connectButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                v.startAnimation(AnimationUtils.loadAnimation(MainActivity.this, R.anim.button_click));
                new ConnectionAsyncTask().execute("http://10.0.2.2:8080/api/events/all");
            }
        });

        clearButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                v.startAnimation(AnimationUtils.loadAnimation(MainActivity.this, R.anim.button_click));
                dbHelper.deleteAllEvents();
                Toast.makeText(MainActivity.this, "All Local Events Removed", Toast.LENGTH_SHORT).show();
            }
        });

        skipButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                v.startAnimation(AnimationUtils.loadAnimation(MainActivity.this, R.anim.button_click));
                Intent intent = new Intent(MainActivity.this, LoginActivity.class);
                startActivity(intent);
                finish();
            }
        });
    }

    public static class HttpManager {
        public static String getData(String URL) {
            BufferedReader bufferedReader = null;
            try {
                URL url = new URL(URL);
                HttpURLConnection httpURLConnection = (HttpURLConnection) url.openConnection();
                bufferedReader = new BufferedReader(new InputStreamReader(httpURLConnection.getInputStream()));
                StringBuilder stringBuilder = new StringBuilder();
                String line = bufferedReader.readLine();
                while (line != null) {
                    stringBuilder.append(line).append('\n');
                    line = bufferedReader.readLine();
                }
                return stringBuilder.toString();
            } catch (Exception ex) {
                Log.d("HttpURLConnection", ex.toString());
            } finally {
                try { if (bufferedReader != null) bufferedReader.close(); } catch (Exception e) {}
            }
            return null;
        }
    }

    private class ConnectionAsyncTask extends AsyncTask<String, Void, String> {

        @Override
        protected void onPreExecute() {
            super.onPreExecute();
            connectButton.setText("connecting");
            connectButton.setEnabled(false);
        }

        @Override
        protected String doInBackground(String... params) {
            return HttpManager.getData(params[0]);
        }

        @Override
        protected void onPostExecute(String result) {
            super.onPostExecute(result);
            connectButton.setText("connected");
            connectButton.setEnabled(true);

            if (result != null) {
                List<Event> events = parseEventsJson(result);

                if (!events.isEmpty()) {
                    dbHelper.saveEvents(events);

                    Toast.makeText(MainActivity.this, "Connected & " + events.size() + " Events Saved Locally!", Toast.LENGTH_SHORT).show();

                    Intent intent = new Intent(MainActivity.this, LoginActivity.class);
                    startActivity(intent);
                    finish();
                } else {
                    Toast.makeText(MainActivity.this, "No events found or parsing error", Toast.LENGTH_SHORT).show();
                    connectButton.setText("Connect");
                }
            } else {
                Toast.makeText(MainActivity.this, "Failed to connect to Spring Boot!", Toast.LENGTH_LONG).show();
                connectButton.setText("Connect");
            }
        }
    }

    private List<Event> parseEventsJson(String jsonString) {
        List<Event> list = new ArrayList<>();
        try {
            JSONArray jsonArray = new JSONArray(jsonString);
            for (int i = 0; i < jsonArray.length(); i++) {
                JSONObject obj = jsonArray.getJSONObject(i);
                Event event = new Event();
                event.setId(obj.getInt("id"));
                event.setTitle(obj.getString("title"));
                event.setDescription(obj.getString("description"));
                event.setCategory(obj.getString("category"));
                event.setDate(obj.getString("date"));
                event.setTime(obj.getString("time"));
                event.setLocation(obj.getString("location"));
                event.setImage(obj.optString("image", ""));
                list.add(event);
            }
        } catch (Exception e) {
            Log.e("JsonParserError", "Error parsing JSON: " + e.getMessage());
        }
        return list;
    }
}