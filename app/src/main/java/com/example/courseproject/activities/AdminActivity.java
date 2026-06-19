package com.example.courseproject.activities;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.MenuItem;
import androidx.annotation.NonNull;
import androidx.appcompat.app.ActionBarDrawerToggle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.view.GravityCompat;
import androidx.drawerlayout.widget.DrawerLayout;
import com.example.courseproject.R;
import com.example.courseproject.fragments.AdminAddAdminFragment;
import com.example.courseproject.fragments.AdminEventsFragment;
import com.example.courseproject.fragments.AdminReservationsFragment;
import com.example.courseproject.fragments.AdminUsersFragment;
import com.example.courseproject.utils.Constants;
import com.google.android.material.navigation.NavigationView;

public class AdminActivity extends AppCompatActivity implements NavigationView.OnNavigationItemSelectedListener {

    private DrawerLayout drawerLayout;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin);

        Toolbar toolbar = findViewById(R.id.admin_toolbar);
        setSupportActionBar(toolbar);

        drawerLayout = findViewById(R.id.admin_drawer_layout);
        NavigationView navigationView = findViewById(R.id.admin_nav_view);
        navigationView.setNavigationItemSelectedListener(this);

        ActionBarDrawerToggle toggle = new ActionBarDrawerToggle(this, drawerLayout, toolbar,
                R.string.navigation_drawer_open, R.string.navigation_drawer_close);
        drawerLayout.addDrawerListener(toggle);
        toggle.syncState();

        if (savedInstanceState == null) {
            getSupportFragmentManager().beginTransaction().replace(R.id.admin_fragment_container, new AdminEventsFragment()).commit();
            navigationView.setCheckedItem(R.id.nav_admin_home);
        }
    }

    @Override
    public boolean onNavigationItemSelected(@NonNull MenuItem item) {
        int id = item.getItemId();

        if (id == R.id.nav_admin_home) {
            getSupportFragmentManager().beginTransaction().replace(R.id.admin_fragment_container, new AdminEventsFragment()).commit();
        } else if (id == R.id.nav_admin_reservations) {
            getSupportFragmentManager().beginTransaction().replace(R.id.admin_fragment_container, new AdminReservationsFragment()).commit();
        } else if (id == R.id.nav_admin_users) {
            getSupportFragmentManager().beginTransaction().replace(R.id.admin_fragment_container, new AdminUsersFragment()).commit();
        } else if (id == R.id.nav_admin_add_admin) {
            getSupportFragmentManager().beginTransaction().replace(R.id.admin_fragment_container, new AdminAddAdminFragment()).commit();
        } else if (id == R.id.nav_admin_logout) {
            logout();
        }

        drawerLayout.closeDrawer(GravityCompat.START);
        return true;
    }

    private void logout() {
        SharedPreferences sharedPreferences = getSharedPreferences(Constants.PREFS_NAME, Context.MODE_PRIVATE);
        SharedPreferences.Editor editor = sharedPreferences.edit();
        editor.putBoolean(Constants.KEY_IS_LOGGED_IN, false);
        editor.remove(Constants.KEY_USER_EMAIL);
        editor.apply();

        Intent intent = new Intent(AdminActivity.this, LoginActivity.class);
        startActivity(intent);
        finish();
    }

    @Override
    public void onBackPressed() {
        if (drawerLayout.isDrawerOpen(GravityCompat.START)) {
            drawerLayout.closeDrawer(GravityCompat.START);
        } else {
            super.onBackPressed();
        }
    }
}