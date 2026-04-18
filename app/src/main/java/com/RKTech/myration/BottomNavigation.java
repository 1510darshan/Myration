package com.RKTech.myration;

import android.content.Intent;
import android.os.Bundle;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;
import androidx.fragment.app.FragmentTransaction;

import com.RKTech.myration.databinding.ActivityBottomNavigationBinding;

public class BottomNavigation extends AppCompatActivity {

    ActivityBottomNavigationBinding bottomNavigationBinding;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);

        // Initialize view binding
        bottomNavigationBinding = ActivityBottomNavigationBinding.inflate(getLayoutInflater());
        setContentView(bottomNavigationBinding.getRoot());

        // Apply window insets for edge-to-edge display
        ViewCompat.setOnApplyWindowInsetsListener(bottomNavigationBinding.main, (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        // Load default fragment (Dashboard) when activity starts
        if (savedInstanceState == null) {
            loadFragment(new DashboardFragment());
        }

        // Set up bottom navigation listener
        bottomNavigationBinding.NavBottom.setOnItemSelectedListener(item -> {
            Fragment selectedFragment = null;
            int itemId = item.getItemId();

            if (itemId == R.id.dashboard) {
                selectedFragment = new DashboardFragment();
            } else if (itemId == R.id.beneficiary) {
                selectedFragment = new BeneficiaryFragment();
            } else if (itemId == R.id.inventory) {
                selectedFragment = new InventoryFragment();
            } else if (itemId == R.id.report) {
                selectedFragment = new ReportFragment();
            }

            if (selectedFragment != null) {
                loadFragment(selectedFragment);
                return true;
            }

            return false;
        });
    }

    private void loadFragment(Fragment fragment) {
        FragmentManager fragmentManager = getSupportFragmentManager();
        FragmentTransaction fragmentTransaction = fragmentManager.beginTransaction();
        fragmentTransaction.replace(R.id.BottomNavigationview, fragment);
        fragmentTransaction.commit();
    }


    @Override
    protected void onNewIntent(Intent intent) {
        super.onNewIntent(intent);
        setIntent(intent);
        handleIncomingIntent();
    }
    private void handleIncomingIntent() {
        Intent intent = getIntent();
        if (intent != null && intent.hasExtra("OPEN_FRAGMENT")) {
            String fragmentToOpen = intent.getStringExtra("OPEN_FRAGMENT");

            if ("BENEFICIARY".equals(fragmentToOpen)) {
                // Load BeneficiaryFragment
                loadFragment(new BeneficiaryFragment());

                // Select the beneficiary tab in bottom navigation
                bottomNavigationBinding.NavBottom.setSelectedItemId(R.id.beneficiary);
            }
        }
    }
}