package com.studysprint.app.activities;

import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;

import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.studysprint.app.R;
import com.studysprint.app.fragments.AcademicsHubFragment;
import com.studysprint.app.fragments.HomeFragment;
import com.studysprint.app.fragments.TaskPlannerFragment;
import com.studysprint.app.fragments.TaskbotFragment;

/**
 * Root host activity managing the four primary StudySprint navigation destinations.
 */
public class MainActivity extends AppCompatActivity {

    private BottomNavigationView bottomNavigation;
    private String pendingPlannerFilter = "ALL";
    private String pendingPlannerDateIso = null;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        bottomNavigation = findViewById(R.id.bottomNavigation);
        bottomNavigation.setOnItemSelectedListener(item -> {
            int id = item.getItemId();
            if (id == R.id.nav_home) {
                switchFragment(new HomeFragment());
                return true;
            } else if (id == R.id.nav_tasks) {
                TaskPlannerFragment planner = TaskPlannerFragment.newInstance(pendingPlannerDateIso, pendingPlannerFilter);
                pendingPlannerFilter = "ALL";
                pendingPlannerDateIso = null;
                switchFragment(planner);
                return true;
            } else if (id == R.id.nav_taskbot) {
                switchFragment(new TaskbotFragment());
                return true;
            } else if (id == R.id.nav_academics) {
                switchFragment(new AcademicsHubFragment());
                return true;
            }
            return false;
        });

        if (savedInstanceState == null) {
            bottomNavigation.setSelectedItemId(R.id.nav_home);
        }
    }

    public void navigateToHome() {
        bottomNavigation.setSelectedItemId(R.id.nav_home);
    }

    public void navigateToPlanner(String dateIso, String filterMode) {
        this.pendingPlannerDateIso = dateIso;
        this.pendingPlannerFilter = filterMode == null ? "ALL" : filterMode;
        bottomNavigation.setSelectedItemId(R.id.nav_tasks);
    }

    private void switchFragment(Fragment fragment) {
        getSupportFragmentManager()
                .beginTransaction()
                .replace(R.id.fragmentContainer, fragment)
                .commit();
    }
}
