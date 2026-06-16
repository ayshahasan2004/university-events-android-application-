package com.example.courseproject.activities;

import android.content.Intent;
import android.os.Bundle;
import android.view.MenuItem;
import android.widget.Toast;
import androidx.activity.OnBackPressedCallback;
import androidx.annotation.NonNull;
import androidx.appcompat.app.ActionBarDrawerToggle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.view.GravityCompat;
import androidx.drawerlayout.widget.DrawerLayout;
import com.example.courseproject.R;
import com.google.android.material.navigation.NavigationView;

public class HomeActivity extends AppCompatActivity implements NavigationView.OnNavigationItemSelectedListener {

    private DrawerLayout drawerLayout;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_home);

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle("BZU Smart Events");
        }

        drawerLayout = findViewById(R.id.drawer_layout);
        NavigationView navigationView = findViewById(R.id.nav_view);
        navigationView.setNavigationItemSelectedListener(this);

        navigationView.setItemIconTintList(null);

        ActionBarDrawerToggle toggle = new ActionBarDrawerToggle(this, drawerLayout, toolbar,
                R.string.navigation_drawer_open, R.string.navigation_drawer_close);
        drawerLayout.addDrawerListener(toggle);
        toggle.syncState();

        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                if (drawerLayout.isDrawerOpen(GravityCompat.START)) {
                    drawerLayout.closeDrawer(GravityCompat.START);
                } else {
                    setEnabled(false);
                    HomeActivity.super.onBackPressed();
                }
            }
        });

        if (savedInstanceState == null) {
            Toast.makeText(this, "Welcome to BZU Events Home!", Toast.LENGTH_SHORT).show();
            navigationView.setCheckedItem(R.id.nav_home);
        }
    }

    @Override
    public boolean onNavigationItemSelected(@NonNull MenuItem item) {
        int id = item.getItemId();

        if (id == R.id.nav_home) {
            Toast.makeText(this, "Home Layout Clicked", Toast.LENGTH_SHORT).show();

        } else if (id == R.id.nav_events) {
            Toast.makeText(this, "Opening Events / Trips Section...", Toast.LENGTH_SHORT).show();

        } else if (id == R.id.nav_reservations) {
            Toast.makeText(this, "My Reservations Section", Toast.LENGTH_SHORT).show();

        } else if (id == R.id.nav_favorites) {
            Toast.makeText(this, "Favorites Section", Toast.LENGTH_SHORT).show();

        } else if (id == R.id.nav_special) {
            Toast.makeText(this, "Special Section", Toast.LENGTH_SHORT).show();

        } else if (id == R.id.nav_profile) {
            Toast.makeText(this, "Profile Management", Toast.LENGTH_SHORT).show();

        } else if (id == R.id.nav_contact) {
            Toast.makeText(this, "Contact Us Clicked", Toast.LENGTH_SHORT).show();

        } else if (id == R.id.nav_logout) {
            try {
                Class<?> loginClass = Class.forName("com.example.courseproject.activities.LoginActivity");
                Intent intent = new Intent(HomeActivity.this, loginClass);
                intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                startActivity(intent);
                finish();
            } catch (ClassNotFoundException e) {
                Toast.makeText(this, "Logout Success (Sign In Screen)", Toast.LENGTH_SHORT).show();
            }
        }

        drawerLayout.closeDrawer(GravityCompat.START);
        return true;
    }
}