package com.example.inventorymobile;

import androidx.appcompat.app.AppCompatActivity;
import androidx.constraintlayout.widget.ConstraintLayout;
import androidx.constraintlayout.widget.ConstraintSet;
import androidx.fragment.app.Fragment;
import androidx.interpolator.view.animation.FastOutSlowInInterpolator;

import android.os.Bundle;
import android.transition.AutoTransition;
import android.transition.TransitionManager;
import android.view.Menu;
import android.view.MenuItem;

import com.example.inventorymobile.dashboard.FragmentHome;
import com.example.inventorymobile.dashboard.FragmentNotification;
import com.example.inventorymobile.dashboard.FragmentProfile;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.floatingactionbutton.FloatingActionButton;

public class MainActivity extends AppCompatActivity {
    private BottomNavigationView bottomNav;
    private FloatingActionButton fabButton;
    private int currentPosition = 1; // Posisi awal di tengah (home)

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        bottomNav = findViewById(R.id.bottom_navigation);
        fabButton = findViewById(R.id.fab_add);

        setupBottomNavigation();

        if (savedInstanceState == null) {
            loadFragment(new FragmentHome());
            updateFabButton(1); // Set home sebagai floating awal
        }
    }

    private void setupBottomNavigation() {
        bottomNav.setOnItemSelectedListener(item -> {
            Fragment fragment = null;
            int newPosition;

            if (item.getItemId() == R.id.nav_notification) {
                fragment = new FragmentNotification();
                newPosition = 0;
            } else if (item.getItemId() == R.id.nav_profile) {
                fragment = new FragmentProfile();
                newPosition = 2;
            } else {
                fragment = new FragmentHome();
                newPosition = 1;
            }

            if (fragment != null) {
                loadFragment(fragment);
                updateFabButton(newPosition);
                return true;
            }
            return false;
        });

        fabButton.setOnClickListener(v -> {
            Fragment fragment;
            Menu menu = bottomNav.getMenu();

            if (currentPosition == 0) {
                fragment = new FragmentNotification();
                menu.getItem(0).setChecked(true);
            } else if (currentPosition == 1) {
                fragment = new FragmentHome();
                menu.getItem(1).setChecked(true);
            } else {
                fragment = new FragmentProfile();
                menu.getItem(2).setChecked(true);
            }
            loadFragment(fragment);
        });
    }

    private void updateFabButton(int newPosition) {
        // Update icon
        if (newPosition == 0) {
            fabButton.setImageResource(R.drawable.ic_notifications);
        } else if (newPosition == 1) {
            fabButton.setImageResource(R.drawable.ic_home);
        } else {
            fabButton.setImageResource(R.drawable.ic_person);
        }

        // Update FAB constraints untuk memindahkan posisi
        ConstraintLayout container = findViewById(R.id.bottom_navigation_container);
        ConstraintSet constraintSet = new ConstraintSet();
        constraintSet.clone(container);

        // Reset semua constraint horizontal
        constraintSet.clear(R.id.fab_add, ConstraintSet.START);
        constraintSet.clear(R.id.fab_add, ConstraintSet.END);

        // Set posisi baru
        if (newPosition == 0) { // Kiri
            constraintSet.connect(R.id.fab_add, ConstraintSet.START, ConstraintSet.PARENT_ID, ConstraintSet.START);
            constraintSet.setMargin(R.id.fab_add, ConstraintSet.START, dpToPx(32));
        } else if (newPosition == 1) { // Tengah
            constraintSet.connect(R.id.fab_add, ConstraintSet.START, ConstraintSet.PARENT_ID, ConstraintSet.START);
            constraintSet.connect(R.id.fab_add, ConstraintSet.END, ConstraintSet.PARENT_ID, ConstraintSet.END);
        } else { // Kanan
            constraintSet.connect(R.id.fab_add, ConstraintSet.END, ConstraintSet.PARENT_ID, ConstraintSet.END);
            constraintSet.setMargin(R.id.fab_add, ConstraintSet.END, dpToPx(32));
        }

        // Pastikan vertical constraint tetap ada
        constraintSet.connect(R.id.fab_add, ConstraintSet.TOP, ConstraintSet.PARENT_ID, ConstraintSet.TOP);
        constraintSet.connect(R.id.fab_add, ConstraintSet.BOTTOM, ConstraintSet.PARENT_ID, ConstraintSet.BOTTOM);

        // Animate perubahan constraints
        TransitionManager.beginDelayedTransition(container, new AutoTransition());
        constraintSet.applyTo(container);

        // Update menu items
        Menu menu = bottomNav.getMenu();
        for (int i = 0; i < menu.size(); i++) {
            MenuItem item = menu.getItem(i);
            if (i == newPosition) {
                item.setEnabled(false);
                item.setIcon(null);
            } else {
                item.setEnabled(true);
                if (i == 0) {
                    item.setIcon(R.drawable.ic_notifications);
                } else if (i == 1) {
                    item.setIcon(R.drawable.ic_home);
                } else {
                    item.setIcon(R.drawable.ic_person);
                }
            }
        }

        currentPosition = newPosition;
    }

    private int dpToPx(int dp) {
        return (int) (dp * getResources().getDisplayMetrics().density);
    }

    private void loadFragment(Fragment fragment) {
        getSupportFragmentManager()
                .beginTransaction()
                .replace(R.id.fragment_container, fragment)
                .commit();
    }
}