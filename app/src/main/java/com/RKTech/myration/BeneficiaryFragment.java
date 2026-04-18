package com.RKTech.myration;

import com.RKTech.myration.Adapter.BeneficiaryRecyclerViewAdapter;
import com.RKTech.myration.Database.DBHandler;
import com.RKTech.myration.Models.Beneficiary;

import android.content.DialogInterface;
import android.content.Intent;
import android.database.Cursor;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.bottomsheet.BottomSheetDialog;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.floatingactionbutton.FloatingActionButton;

import java.util.ArrayList;
import java.util.Collections;

public class BeneficiaryFragment extends Fragment {

    private static final String TAG = "BeneficiaryFragment";

    private DBHandler dbHandler;
    private RecyclerView recyclerViewBeneficiaries;
    private BeneficiaryRecyclerViewAdapter adapter;
    private ArrayList<Beneficiary> beneficiaryList;
    private ArrayList<Beneficiary> filteredList;

    // UI Elements
    private EditText etSearchBeneficiary;
    private TextView btnAddBeneficiary;
    private FloatingActionButton fabAddBeneficiary;
    private Spinner spinnerFilter;
    private LinearLayout emptyStateBeneficiary;
    private FrameLayout loadingContainer;
    private MaterialButton btnEmptyStateAdd;

    // Current filter state
    private int currentFilterOption = 0;
    private String currentSearchQuery = "";

    @Nullable
    @Override
    public View onCreateView(
            @NonNull LayoutInflater inflater,
            @Nullable ViewGroup container,
            @Nullable Bundle savedInstanceState
    ) {
        View view = inflater.inflate(R.layout.fragment_beneficiary, container, false);

        // Initialize database
        dbHandler = new DBHandler(requireContext());

        // Initialize views
        initializeViews(view);

        // Setup RecyclerView
        setupRecyclerView();

        // Setup listeners
        setupListeners();

        // Load data
        loadBeneficiariesFromDB();

        return view;
    }

    private void initializeViews(View view) {
        recyclerViewBeneficiaries = view.findViewById(R.id.recyclerViewBeneficiaries);
        etSearchBeneficiary = view.findViewById(R.id.etSearchBeneficiary);
        btnAddBeneficiary = view.findViewById(R.id.btnAddBeneficiary);
        fabAddBeneficiary = view.findViewById(R.id.fabAddBeneficiary);
        spinnerFilter = view.findViewById(R.id.spinnerFilter);
        emptyStateBeneficiary = view.findViewById(R.id.emptyStateBeneficiary);
        loadingContainer = view.findViewById(R.id.loadingContainer);
        btnEmptyStateAdd = view.findViewById(R.id.btnEmptyStateAdd);
    }

    private void setupRecyclerView() {
        recyclerViewBeneficiaries.setLayoutManager(new LinearLayoutManager(requireContext()));
        beneficiaryList = new ArrayList<>();
        filteredList = new ArrayList<>();
        adapter = new BeneficiaryRecyclerViewAdapter(requireContext(), filteredList);
        recyclerViewBeneficiaries.setAdapter(adapter);

        // Setup item click listener
        adapter.setOnItemClickListener((beneficiary, position) ->
                openBeneficiaryDetails(beneficiary));

        // Setup item long click listener
        adapter.setOnItemLongClickListener((beneficiary, position, view) ->
                showBeneficiaryOptionsMenu(beneficiary, position));
    }

    private void setupListeners() {
        // Add Beneficiary button (in search bar)
        if (btnAddBeneficiary != null) {
            btnAddBeneficiary.setOnClickListener(v -> openAddBeneficiary());
        }

        // Floating Action Button
        if (fabAddBeneficiary != null) {
            fabAddBeneficiary.setOnClickListener(v -> openAddBeneficiary());
        }

        // Empty State Add Button
        if (btnEmptyStateAdd != null) {
            btnEmptyStateAdd.setOnClickListener(v -> openAddBeneficiary());
        }

        // Search functionality
        if (etSearchBeneficiary != null) {
            etSearchBeneficiary.addTextChangedListener(new TextWatcher() {
                @Override
                public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

                @Override
                public void onTextChanged(CharSequence s, int start, int before, int count) {
                    currentSearchQuery = s.toString();
                    applyFilters();
                }

                @Override
                public void afterTextChanged(Editable s) {}
            });
        }


        // Filter/Sort spinner - Setup with custom layouts
        setupFilterSpinner();
    }


    /**
     * Setup filter spinner with custom black text color
     */
    private void setupFilterSpinner() {
        if (spinnerFilter != null) {
            // Create adapter with custom layouts
            android.widget.ArrayAdapter<CharSequence> adapter =
                    android.widget.ArrayAdapter.createFromResource(
                            requireContext(),
                            R.array.filter_options,
                            R.layout.spinner_item  // Custom layout with black text
                    );
            adapter.setDropDownViewResource(R.layout.spinner_dropdown_item);
            spinnerFilter.setAdapter(adapter);

            spinnerFilter.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
                @Override
                public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                    currentFilterOption = position;
                    applyFilters();
                }

                @Override
                public void onNothingSelected(AdapterView<?> parent) {}
            });
        }
    }

    /**
     * Show bottom sheet with beneficiary options
     */
    private void showBeneficiaryOptionsMenu(Beneficiary beneficiary, int position) {
        try {
            // Create bottom sheet dialog
            BottomSheetDialog bottomSheetDialog = new BottomSheetDialog(requireContext());
            View bottomSheetView = getLayoutInflater().inflate(
                    R.layout.bottom_sheet_beneficiary_options, null);
            bottomSheetDialog.setContentView(bottomSheetView);

            // Initialize views
            TextView tvBeneficiaryName = bottomSheetView.findViewById(R.id.tvBeneficiaryName);
            TextView tvBeneficiaryRC = bottomSheetView.findViewById(R.id.tvBeneficiaryRC);
            ImageView btnCloseSheet = bottomSheetView.findViewById(R.id.btnCloseSheet);

            LinearLayout optionViewDetails = bottomSheetView.findViewById(R.id.optionViewDetails);
            LinearLayout optionEditBeneficiary = bottomSheetView.findViewById(R.id.optionEditBeneficiary);
            LinearLayout optionDeleteBeneficiary = bottomSheetView.findViewById(R.id.optionDeleteBeneficiary);

            // Set beneficiary info
            tvBeneficiaryName.setText(beneficiary.getName());
            tvBeneficiaryRC.setText("RC - " + beneficiary.getRCNumber());

            // Close button
            btnCloseSheet.setOnClickListener(v -> bottomSheetDialog.dismiss());

            // View Details
            optionViewDetails.setOnClickListener(v -> {
                bottomSheetDialog.dismiss();
                openBeneficiaryDetails(beneficiary);
            });

            // Edit Beneficiary
            optionEditBeneficiary.setOnClickListener(v -> {
                bottomSheetDialog.dismiss();
                openEditBeneficiary(beneficiary);
            });



            // Delete Beneficiary
            optionDeleteBeneficiary.setOnClickListener(v -> {
                bottomSheetDialog.dismiss();
                showDeleteConfirmationDialog(beneficiary, position);
            });

            // Show bottom sheet
            bottomSheetDialog.show();



        } catch (Exception e) {
            Log.e(TAG, "Error showing options menu: " + e.getMessage(), e);
            Toast.makeText(requireContext(), "Error opening options", Toast.LENGTH_SHORT).show();
        }
    }

    /**
     * Show confirmation dialog before deleting beneficiary
     */
    private void showDeleteConfirmationDialog(Beneficiary beneficiary, int position) {
        new AlertDialog.Builder(requireContext())
                .setTitle("Delete Beneficiary?")
                .setMessage("Are you sure you want to delete " + beneficiary.getName() +
                        "?\n\nRC Number: " + beneficiary.getRCNumber() +
                        "\n\nThis action cannot be undone.")
                .setPositiveButton("Delete", (dialog, which) -> deleteBeneficiary(beneficiary, position))
                .setNegativeButton("Cancel", null)
                .setIcon(R.drawable.ic_warning)
                .show();
    }

    /**
     * Delete beneficiary from database
     */
    private void deleteBeneficiary(Beneficiary beneficiary, int position) {
        try {
            // Get customer ID from RC number
            Cursor cursor = dbHandler.getCustomerByRC(beneficiary.getRCNumber());

            if (cursor != null && cursor.moveToFirst()) {
                int customerIdIndex = cursor.getColumnIndex(DBHandler.customerId);
                int customerId = customerIdIndex != -1 ? cursor.getInt(customerIdIndex) : 0;
                cursor.close();

                // Delete from database
                int result = dbHandler.deleteCustomer(customerId);

                if (result > 0) {
                    // Remove from lists
                    beneficiaryList.remove(beneficiary);
                    filteredList.remove(position);

                    // Update UI
                    adapter.notifyItemRemoved(position);
                    updateEmptyState();

                    Toast.makeText(requireContext(),
                            beneficiary.getName() + " deleted successfully",
                            Toast.LENGTH_SHORT).show();

                } else {
                    Toast.makeText(requireContext(),
                            "Failed to delete beneficiary",
                            Toast.LENGTH_SHORT).show();
                }
            } else {
                Toast.makeText(requireContext(),
                        "Beneficiary not found",
                        Toast.LENGTH_SHORT).show();
            }

        } catch (Exception e) {
            Log.e(TAG, "Error deleting beneficiary: " + e.getMessage(), e);
            Toast.makeText(requireContext(),
                    "Error: " + e.getMessage(),
                    Toast.LENGTH_SHORT).show();
        }
    }

    private void openAddBeneficiary() {
        Intent intent = new Intent(getActivity(), AddCustomer.class);
        startActivityForResult(intent, 100);
    }

    private void openBeneficiaryDetails(Beneficiary beneficiary) {
        try {
            Intent intent = new Intent(getActivity(), customer_profile.class);
            intent.putExtra("RC_NUMBER", beneficiary.getRCNumber());
            intent.putExtra("NAME", beneficiary.getName());
            intent.putExtra("STATUS", beneficiary.getStatus());
            startActivity(intent);
        } catch (Exception e) {
            Log.e(TAG, "Error opening beneficiary details: " + e.getMessage(), e);
            Toast.makeText(requireContext(), "Error opening details", Toast.LENGTH_SHORT).show();
        }
    }

    private void openEditBeneficiary(Beneficiary beneficiary) {
        try {
            // TODO: Create EditCustomer activity
            Intent intent = new Intent(getActivity(), EditCustomer.class);
            intent.putExtra("RC_NUMBER", beneficiary.getRCNumber());
            startActivity(intent);
        } catch (Exception e) {
            Log.e(TAG, "EditCustomer activity not found: " + e.getMessage(), e);
            Toast.makeText(requireContext(), "Edit feature coming soon", Toast.LENGTH_SHORT).show();
        }
    }



    private void loadBeneficiariesFromDB() {
        try {
            showLoading(true);

            beneficiaryList.clear();
            filteredList.clear();

            Cursor cursor = dbHandler.getAllCustomers();

            if (cursor != null && cursor.moveToFirst()) {
                do {
                    int rcNumberIndex = cursor.getColumnIndex(DBHandler.rcNumber);
                    int nameIndex = cursor.getColumnIndex(DBHandler.customerName);
                    int customerIdIndex = cursor.getColumnIndex(DBHandler.customerId);

                    String rcNumber = rcNumberIndex != -1 ? cursor.getString(rcNumberIndex) : "";
                    String name = nameIndex != -1 ? cursor.getString(nameIndex) : "";
                    int customerId = customerIdIndex != -1 ? cursor.getInt(customerIdIndex) : 0;

                    int status = dbHandler.getTransactionStatus(customerId);

                    Beneficiary beneficiary = new Beneficiary(rcNumber, name, status);
                    beneficiaryList.add(beneficiary);

                } while (cursor.moveToNext());

                cursor.close();
            }

            applyFilters();
            showLoading(false);

        } catch (Exception e) {
            Log.e(TAG, "Error loading beneficiaries: " + e.getMessage(), e);
            showLoading(false);
            Toast.makeText(requireContext(), "Error loading beneficiaries", Toast.LENGTH_SHORT).show();
        }
    }

    private void applyFilters() {
        filteredList.clear();

        ArrayList<Beneficiary> tempList = new ArrayList<>(beneficiaryList);

        if (!currentSearchQuery.isEmpty()) {
            tempList = filterBySearch(tempList, currentSearchQuery);
        }

        switch (currentFilterOption) {
            case 0: filteredList.addAll(tempList); break;
            case 1: filteredList.addAll(filterByStatus(tempList, 1)); break;
            case 2: filteredList.addAll(filterByStatus(tempList, 0)); break;
            case 3: filteredList.addAll(tempList); sortByName(filteredList, true); break;
            case 4: filteredList.addAll(tempList); sortByName(filteredList, false); break;
            case 5: filteredList.addAll(tempList); sortByRCNumber(filteredList, false); break;
            case 6: filteredList.addAll(tempList); sortByRCNumber(filteredList, true); break;
        }

        if (adapter != null) {
            adapter.notifyDataSetChanged();
        }
        updateEmptyState();
    }

    private ArrayList<Beneficiary> filterBySearch(ArrayList<Beneficiary> list, String query) {
        ArrayList<Beneficiary> result = new ArrayList<>();
        String lowerQuery = query.toLowerCase().trim();

        for (Beneficiary beneficiary : list) {
            if (beneficiary.getName().toLowerCase().contains(lowerQuery) ||
                    beneficiary.getRCNumber().toLowerCase().contains(lowerQuery)) {
                result.add(beneficiary);
            }
        }

        return result;
    }

    private ArrayList<Beneficiary> filterByStatus(ArrayList<Beneficiary> list, int status) {
        ArrayList<Beneficiary> result = new ArrayList<>();
        for (Beneficiary beneficiary : list) {
            if (beneficiary.getStatus() == status) {
                result.add(beneficiary);
            }
        }
        return result;
    }

    private void sortByName(ArrayList<Beneficiary> list, boolean ascending) {
        Collections.sort(list, (b1, b2) -> {
            int comparison = b1.getName().compareToIgnoreCase(b2.getName());
            return ascending ? comparison : -comparison;
        });
    }

    private void sortByRCNumber(ArrayList<Beneficiary> list, boolean ascending) {
        Collections.sort(list, (b1, b2) -> {
            int comparison = b1.getRCNumber().compareToIgnoreCase(b2.getRCNumber());
            return ascending ? comparison : -comparison;
        });
    }

    private void updateEmptyState() {
        if (filteredList.isEmpty()) {
            recyclerViewBeneficiaries.setVisibility(View.GONE);
            emptyStateBeneficiary.setVisibility(View.VISIBLE);
        } else {
            recyclerViewBeneficiaries.setVisibility(View.VISIBLE);
            emptyStateBeneficiary.setVisibility(View.GONE);
        }
    }

    private void showLoading(boolean show) {
        if (show) {
            loadingContainer.setVisibility(View.VISIBLE);
            recyclerViewBeneficiaries.setVisibility(View.GONE);
            emptyStateBeneficiary.setVisibility(View.GONE);
        } else {
            loadingContainer.setVisibility(View.GONE);
        }
    }

    @Override
    public void onResume() {
        super.onResume();
        loadBeneficiariesFromDB();
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
        if (dbHandler != null) {
            dbHandler.close();
        }
    }

    @Override
    public void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == 100 && resultCode == -1) {
            loadBeneficiariesFromDB();
        }
    }
}