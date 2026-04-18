package com.RKTech.myration;

import android.database.Cursor;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.RKTech.myration.Adapter.DashboardInventroyItemRecyclerViewAdapter;
import com.RKTech.myration.Database.DBHandler;
import com.RKTech.myration.Models.DashboardInventory;

import java.util.ArrayList;

public class DashboardFragment extends Fragment {

    private static final String TAG = "DashboardFragment";

    DBHandler dbHandler;

    TextView tvTotalBeneficiaries, tvPendingCollection, tvTotalStockItems;
    RecyclerView recyclerViewInventory;
    View emptyStateView;
    ArrayList<DashboardInventory> dashboardInventoryArrayList;
    ArrayList<DashboardInventory> filterInventoryArrayList;
    DashboardInventroyItemRecyclerViewAdapter dashboardInventroyItemRecyclerViewAdapter;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_dashboard, container, false);

        // Initialize database
        dbHandler = new DBHandler(requireContext());

        // Initialize views
        initializeViews(view);

        // Setup RecyclerView
        setupRecyclerView();

        // Setup card status
        setupCardStatus();

        // Load inventory data
        loadDashboardInventoryFromDB();

        return view;
    }

    private void initializeViews(View view) {
        try {
            tvTotalStockItems = view.findViewById(R.id.tvTotalStockItems);
            tvPendingCollection = view.findViewById(R.id.tvPendingCollection);
            tvTotalBeneficiaries = view.findViewById(R.id.tvTotalBeneficiaries);
            recyclerViewInventory = view.findViewById(R.id.recyclerViewInventory);
            emptyStateView = view.findViewById(R.id.emptyStateView);

            // Setup refresh button
            View btnRefresh = view.findViewById(R.id.btnRefreshDashboard);
            if (btnRefresh != null) {
                btnRefresh.setOnClickListener(v -> refreshDashboard());
            }

            Log.d(TAG, "Views initialized successfully");

        } catch (Exception e) {
            Log.e(TAG, "Error initializing views: " + e.getMessage(), e);
        }
    }

    private void setupRecyclerView() {
        try {
            if (recyclerViewInventory != null) {
                recyclerViewInventory.setLayoutManager(new LinearLayoutManager(requireContext()));
                dashboardInventoryArrayList = new ArrayList<>();
                filterInventoryArrayList = new ArrayList<>();

                dashboardInventroyItemRecyclerViewAdapter = new DashboardInventroyItemRecyclerViewAdapter(
                        requireContext(),
                        filterInventoryArrayList
                );

                recyclerViewInventory.setAdapter(dashboardInventroyItemRecyclerViewAdapter);

                Log.d(TAG, "RecyclerView setup complete");
            } else {
                Log.e(TAG, "RecyclerView is null!");
            }
        } catch (Exception e) {
            Log.e(TAG, "Error setting up RecyclerView: " + e.getMessage(), e);
        }
    }

    private void setupCardStatus() {
        try {
            int totalStockItems = dbHandler.getTotalStockItem();
            int totalBeneficiaries = dbHandler.getTotalCustomers();
            int currentMonthTransactions = dbHandler.getCurrentMonthTransactions();
            int pendingCollection = totalBeneficiaries - currentMonthTransactions;

            if (tvPendingCollection != null) {
                if(pendingCollection < 0)
                    tvPendingCollection.setText("0");
                else
                    tvPendingCollection.setText(String.valueOf(pendingCollection));
            }
            if (tvTotalStockItems != null) {
                if(totalStockItems < 0)
                    tvTotalStockItems.setText("0");
                else
                    tvTotalStockItems.setText(String.valueOf(totalStockItems));
            }
            if (tvTotalBeneficiaries != null) {
                if(totalBeneficiaries < 0)
                    tvTotalBeneficiaries.setText("0");
                else
                    tvTotalBeneficiaries.setText(String.valueOf(totalBeneficiaries));
            }

            Log.d(TAG, "Card status updated - Beneficiaries: " + totalBeneficiaries +
                    ", Stock Items: " + totalStockItems +
                    ", Pending: " + pendingCollection);

        } catch (Exception e) {
            Log.e(TAG, "Error setting up card status: " + e.getMessage(), e);
        }
    }

    private void loadDashboardInventoryFromDB() {
        try {
            Log.d(TAG, "Loading dashboard inventory...");

            dashboardInventoryArrayList.clear();
            filterInventoryArrayList.clear();

            Cursor cursor = dbHandler.getTodaysTransaction();

            if (cursor != null && cursor.moveToFirst()) {
                int count = 0;
                do {
                    int rationNameIndex = cursor.getColumnIndex("RationName");
                    int quantityIndex = cursor.getColumnIndex("TodaysDistributedQuantity");

                    String itemName = rationNameIndex != -1 ? cursor.getString(rationNameIndex) : "Unknown";
                    String todayQty = quantityIndex != -1 ? cursor.getString(quantityIndex) : "0";

                    DashboardInventory dashboardInventory = new DashboardInventory(itemName, todayQty);
                    dashboardInventoryArrayList.add(dashboardInventory);

                    count++;
                    Log.d(TAG, "Loaded item " + count + ": " + itemName + " = " + todayQty + " kg");

                } while (cursor.moveToNext());

                cursor.close();

                Log.d(TAG, "Total items loaded: " + count);

            } else {
                Log.d(TAG, "No transactions found for today");
            }

            // Update filtered list
            filterInventoryArrayList.clear();
            filterInventoryArrayList.addAll(dashboardInventoryArrayList);

            // Notify adapter
            if (dashboardInventroyItemRecyclerViewAdapter != null) {
                dashboardInventroyItemRecyclerViewAdapter.notifyDataSetChanged();
                Log.d(TAG, "Adapter notified - Items: " + filterInventoryArrayList.size());
            } else {
                Log.e(TAG, "Adapter is null!");
            }

            // Update empty state
            updateEmptyState();

        } catch (Exception e) {
            Log.e(TAG, "Error loading dashboard inventory: " + e.getMessage(), e);
        }
    }

    private void updateEmptyState() {
        try {
            if (emptyStateView != null && recyclerViewInventory != null) {
                if (filterInventoryArrayList.isEmpty()) {
                    Log.d(TAG, "Showing empty state - No items to display");
                    recyclerViewInventory.setVisibility(View.GONE);
                    emptyStateView.setVisibility(View.VISIBLE);
                } else {
                    Log.d(TAG, "Showing RecyclerView - " + filterInventoryArrayList.size() + " items");
                    recyclerViewInventory.setVisibility(View.VISIBLE);
                    emptyStateView.setVisibility(View.GONE);
                }
            } else {
                Log.e(TAG, "Empty state view or RecyclerView is null!");
            }
        } catch (Exception e) {
            Log.e(TAG, "Error updating empty state: " + e.getMessage(), e);
        }
    }

    private void refreshDashboard() {
        Log.d(TAG, "Refreshing dashboard...");
        setupCardStatus();
        loadDashboardInventoryFromDB();
    }

    @Override
    public void onResume() {
        super.onResume();
        Log.d(TAG, "onResume - Refreshing data");
        refreshDashboard();
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
        if (dbHandler != null) {
            dbHandler.close();
        }
    }
}