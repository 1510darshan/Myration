package com.RKTech.myration;

import android.content.Intent;
import android.database.Cursor;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.RKTech.myration.Adapter.InventoryRecyclerViewAdapter;
import com.RKTech.myration.Database.DBHandler;
import com.RKTech.myration.Models.Inventory;
import com.google.android.material.bottomsheet.BottomSheetDialog;
import com.google.android.material.floatingactionbutton.FloatingActionButton;

import java.util.ArrayList;
import java.util.List;

public class InventoryFragment extends Fragment {

    private static final String TAG = "InventoryFragment";

    // Views
    private RecyclerView recyclerViewInventory;
    private FloatingActionButton fabAddStock;
    private View btnAddStock;
    private View btnEmptyStateAddStock;
    private EditText etSearchInventory;
    private TextView tvTotalItems, tvLowStock, tvOutOfStock;
    private LinearLayout emptyStateInventory;
    private ProgressBar progressBar;
    private View loadingContainer;

    // Database
    private DBHandler dbHandler;

    // Adapter and Data
    private InventoryRecyclerViewAdapter inventoryAdapter;
    private List<Inventory> inventoryList;
    private List<Inventory> inventoryListFull; // For search filtering

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_inventory, container, false);

        // Initialize database
        dbHandler = new DBHandler(requireContext());
        inventoryList = new ArrayList<>();
        inventoryListFull = new ArrayList<>();

        // Initialize views
        initializeViews(view);

        // Setup click listeners
        setupClickListeners();

        // Setup search
        setupSearch();

        // Setup RecyclerView
        setupRecyclerView();

        // Load inventory data
        loadInventoryData();

        return view;
    }

    private void initializeViews(View view) {
        try {
            recyclerViewInventory = view.findViewById(R.id.recyclerViewInventory);
            fabAddStock = view.findViewById(R.id.fabAddStock);
            btnAddStock = view.findViewById(R.id.btnAddStock);
            btnEmptyStateAddStock = view.findViewById(R.id.btnEmptyStateAddStock);
            etSearchInventory = view.findViewById(R.id.etSearchInventory);
            tvTotalItems = view.findViewById(R.id.tvTotalItems);
            tvLowStock = view.findViewById(R.id.tvLowStock);
            tvOutOfStock = view.findViewById(R.id.tvOutOfStock);
            emptyStateInventory = view.findViewById(R.id.emptyStateInventory);
            progressBar = view.findViewById(R.id.progressBar);
            loadingContainer = view.findViewById(R.id.loadingContainer);

        } catch (Exception e) {
            Log.e(TAG, "Error initializing views: " + e.getMessage(), e);
        }
    }

    private void setupClickListeners() {
        try {
            // FAB click listener
            if (fabAddStock != null) {
                fabAddStock.setOnClickListener(v -> openAddRationActivity());
            }

            // Add Stock button in search bar
            if (btnAddStock != null) {
                btnAddStock.setOnClickListener(v -> openAddRationActivity());
            }

            // Empty state add button
            if (btnEmptyStateAddStock != null) {
                btnEmptyStateAddStock.setOnClickListener(v -> openAddRationActivity());
            }

        } catch (Exception e) {
            Log.e(TAG, "Error setting up click listeners: " + e.getMessage(), e);
        }
    }

    private void setupSearch() {
        try {
            if (etSearchInventory != null) {
                etSearchInventory.addTextChangedListener(new TextWatcher() {
                    @Override
                    public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

                    @Override
                    public void onTextChanged(CharSequence s, int start, int before, int count) {
                        filterInventory(s.toString());
                    }

                    @Override
                    public void afterTextChanged(Editable s) {}
                });
            }
        } catch (Exception e) {
            Log.e(TAG, "Error setting up search: " + e.getMessage(), e);
        }
    }

    private void setupRecyclerView() {
        try {
            if (recyclerViewInventory != null) {
                recyclerViewInventory.setLayoutManager(new LinearLayoutManager(requireContext()));
                inventoryAdapter = new InventoryRecyclerViewAdapter(requireContext(), inventoryList);
                recyclerViewInventory.setAdapter(inventoryAdapter);

                // ✅ Set item click listener (short press - opens update stock)
                inventoryAdapter.setOnItemClickListener((item, position) -> {
                    openInventoryDetails(item);
                });

                // ✅ NEW: Set item long click listener (shows bottom sheet menu)
                inventoryAdapter.setOnItemLongClickListener((item, position, view) -> {
                    showInventoryOptionsMenu(item, position);
                });
            }
        } catch (Exception e) {
            Log.e(TAG, "Error setting up RecyclerView: " + e.getMessage(), e);
        }
    }

    /**
     * ✅ NEW: Show bottom sheet with inventory item options
     */
    private void showInventoryOptionsMenu(Inventory inventory, int position) {
        try {
            // Create bottom sheet dialog
            BottomSheetDialog bottomSheetDialog = new BottomSheetDialog(requireContext());
            View bottomSheetView = getLayoutInflater().inflate(
                    R.layout.bottom_sheet_inventory_options, null);
            bottomSheetDialog.setContentView(bottomSheetView);

            // Initialize views
            TextView tvInventoryName = bottomSheetView.findViewById(R.id.tvInventoryName);
            TextView tvInventoryStock = bottomSheetView.findViewById(R.id.tvInventoryStock);
            ImageView btnCloseSheet = bottomSheetView.findViewById(R.id.btnCloseInventorySheet);

            LinearLayout optionViewStockDetails = bottomSheetView.findViewById(R.id.optionViewStockDetails);
            LinearLayout optionUpdateStock = bottomSheetView.findViewById(R.id.optionUpdateStock);
            LinearLayout optionStockHistory = bottomSheetView.findViewById(R.id.optionStockHistory);
            LinearLayout optionDeleteStock = bottomSheetView.findViewById(R.id.optionDeleteStock);

            // Set inventory info
            tvInventoryName.setText(inventory.getStockName());
            tvInventoryStock.setText("Available: " + inventory.getAvailable() + " kg");

            // Close button
            btnCloseSheet.setOnClickListener(v -> bottomSheetDialog.dismiss());

            // View Stock Details (same as short press - opens UpdateStock)
            optionViewStockDetails.setOnClickListener(v -> {
                bottomSheetDialog.dismiss();
                openInventoryDetails(inventory);
            });

            // Update Stock
            optionUpdateStock.setOnClickListener(v -> {
                bottomSheetDialog.dismiss();
                openUpdateStock(inventory);
            });

            // Stock History
            optionStockHistory.setOnClickListener(v -> {
                bottomSheetDialog.dismiss();
                showStockHistory(inventory);
            });

            // Delete Stock Item
            optionDeleteStock.setOnClickListener(v -> {
                bottomSheetDialog.dismiss();
                showDeleteConfirmationDialog(inventory, position);
            });

            // Show bottom sheet
            bottomSheetDialog.show();

            Log.d(TAG, "Showing options for: " + inventory.getStockName());

        } catch (Exception e) {
            Log.e(TAG, "Error showing options menu: " + e.getMessage(), e);
            Toast.makeText(requireContext(), "Error opening options", Toast.LENGTH_SHORT).show();
        }
    }

    /**
     * ✅ NEW: Show confirmation dialog before deleting stock item
     */
    private void showDeleteConfirmationDialog(Inventory inventory, int position) {
        new AlertDialog.Builder(requireContext())
                .setTitle("Delete Stock Item?")
                .setMessage("Are you sure you want to delete " + inventory.getStockName() +
                        "?\n\nAvailable Stock: " + inventory.getAvailable() + " kg" +
                        "\n\nThis will delete all stock records for this item.")
                .setPositiveButton("Delete", (dialog, which) -> deleteStockItem(inventory, position))
                .setNegativeButton("Cancel", null)
                .setIcon(R.drawable.ic_warning)
                .show();
    }

    /**
     * ✅ NEW: Delete stock item from database
     */
    private void deleteStockItem(Inventory inventory, int position) {
        try {
            // Get ration item by name
            Cursor cursor = dbHandler.getRationItemByName(inventory.getStockName());

            if (cursor != null && cursor.moveToFirst()) {
                int rationIdIndex = cursor.getColumnIndex(DBHandler.rationId);
                int rationId = rationIdIndex != -1 ? cursor.getInt(rationIdIndex) : 0;
                cursor.close();

                // Delete from database
                int result = dbHandler.deleteRationItem(rationId);

                if (result > 0) {
                    // Remove from lists
                    inventoryList.remove(position);
                    inventoryListFull.remove(inventory);

                    // Update UI
                    inventoryAdapter.notifyItemRemoved(position);
                    updateSummaryStats();
                    updateEmptyState();

                    Toast.makeText(requireContext(),
                            inventory.getStockName() + " deleted successfully",
                            Toast.LENGTH_SHORT).show();

                    Log.d(TAG, "Deleted stock item: " + inventory.getStockName());
                } else {
                    Toast.makeText(requireContext(),
                            "Failed to delete stock item",
                            Toast.LENGTH_SHORT).show();
                }
            } else {
                Toast.makeText(requireContext(),
                        "Stock item not found",
                        Toast.LENGTH_SHORT).show();
            }

        } catch (Exception e) {
            Log.e(TAG, "Error deleting stock item: " + e.getMessage(), e);
            Toast.makeText(requireContext(),
                    "Error: " + e.getMessage(),
                    Toast.LENGTH_SHORT).show();
        }
    }

    /**
     * ✅ NEW: Show stock history
     */
    private void showStockHistory(Inventory inventory) {
        // TODO: Implement stock history activity/dialog
        Toast.makeText(requireContext(),
                "Stock history for " + inventory.getStockName() + " - Coming soon!",
                Toast.LENGTH_SHORT).show();

        Log.d(TAG, "Stock history requested for: " + inventory.getStockName());
    }

    /**
     * Open UpdateStock activity with selected item (short press or from menu)
     */
    private void openInventoryDetails(Inventory inventory) {
        try {
            // Navigate to UpdateStock activity with selected item
            Intent intent = new Intent(getActivity(), UpdateStock.class);
            intent.putExtra("STOCK_NAME", inventory.getStockName());
            startActivity(intent);
        } catch (Exception e) {
            Log.e(TAG, "Error opening inventory details: " + e.getMessage(), e);
        }
    }

    /**
     * Open UpdateStock activity (from menu)
     */
    private void openUpdateStock(Inventory inventory) {
        try {
            Intent intent = new Intent(getActivity(), UpdateStock.class);
            intent.putExtra("STOCK_NAME", inventory.getStockName());
            startActivity(intent);
        } catch (Exception e) {
            Log.e(TAG, "Error opening update stock: " + e.getMessage(), e);
        }
    }

    private void loadInventoryData() {
        try {
            showLoading(true);
            inventoryList.clear();
            inventoryListFull.clear();

            String currentMonth = dbHandler.getCurrentMonth();
            String currentYear = dbHandler.getCurrentYear();

            Log.d(TAG, "Loading inventory for: " + currentMonth + "/" + currentYear);

            // Use the getTodayStockSummary method from DBHandler
            Cursor cursor = dbHandler.getTodayStockSummary(currentMonth, currentYear);

            if (cursor != null && cursor.moveToFirst()) {
                do {
                    // Get column indices
                    int itemNameIndex = cursor.getColumnIndex("ItemName");
                    int openingIndex = cursor.getColumnIndex("OpeningStock");
                    int receivedIndex = cursor.getColumnIndex("ReceivedStock");
                    int soldIndex = cursor.getColumnIndex("SoldStock");
                    int availableIndex = cursor.getColumnIndex("AvailableStock");
                    int distributedIndex = cursor.getColumnIndex("DistributedQuantity");

                    // Extract data
                    String itemName = itemNameIndex != -1 ? cursor.getString(itemNameIndex) : "";
                    int openingStock = openingIndex != -1 ? (int) cursor.getDouble(openingIndex) : 0;
                    int receivedStock = receivedIndex != -1 ? (int) cursor.getDouble(receivedIndex) : 0;
                    int soldStock = soldIndex != -1 ? (int) cursor.getDouble(soldIndex) : 0;
                    int availableStock = availableIndex != -1 ? (int) cursor.getDouble(availableIndex) : 0;
                    int distributedToday = distributedIndex != -1 ? (int) cursor.getDouble(distributedIndex) : 0;

                    // Calculate stock level percentage
                    String stockLevel = calculateStockLevel(availableStock, openingStock + receivedStock);

                    // Create Inventory object
                    Inventory inventory = new Inventory(
                            itemName,                       // StockName
                            String.valueOf(openingStock),   // Quantity (opening stock)
                            String.valueOf(availableStock), // Available
                            String.valueOf(distributedToday), // Distributed (today only)
                            String.valueOf(receivedStock),  // Received
                            stockLevel                      // StockLevel (percentage)
                    );

                    inventoryList.add(inventory);

                    Log.d(TAG, "Loaded: " + itemName + " - Available: " + availableStock);

                } while (cursor.moveToNext());

                cursor.close();
            } else {
                Log.d(TAG, "No inventory data found");
            }

            // Store full list for filtering
            inventoryListFull.addAll(inventoryList);

            // Update UI
            updateSummaryStats();
            updateEmptyState();

            if (inventoryAdapter != null) {
                inventoryAdapter.notifyDataSetChanged();
            }

            showLoading(false);

            Log.d(TAG, "Loaded " + inventoryList.size() + " inventory items");

        } catch (Exception e) {
            Log.e(TAG, "Error loading inventory data: " + e.getMessage(), e);
            showLoading(false);
            Toast.makeText(requireContext(), "Error loading inventory", Toast.LENGTH_SHORT).show();
        }
    }

    private String calculateStockLevel(int available, int total) {
        if (total == 0) return "0";
        int percentage = (int) ((available * 100.0) / total);
        return String.valueOf(percentage);
    }

    private void updateSummaryStats() {
        try {
            int totalItems = inventoryList.size();
            int lowStockCount = 0;
            int outOfStockCount = 0;

            for (Inventory item : inventoryList) {
                int available = Integer.parseInt(item.getAvailable());

                if (available == 0) {
                    outOfStockCount++;
                } else if (available < 100) {
                    lowStockCount++;
                }
            }

            if (tvTotalItems != null) {
                tvTotalItems.setText(String.valueOf(totalItems));
            }
            if (tvLowStock != null) {
                tvLowStock.setText(String.valueOf(lowStockCount));
            }
            if (tvOutOfStock != null) {
                tvOutOfStock.setText(String.valueOf(outOfStockCount));
            }

            Log.d(TAG, "Stats - Total: " + totalItems + ", Low: " + lowStockCount +
                    ", Out: " + outOfStockCount);

        } catch (Exception e) {
            Log.e(TAG, "Error updating summary stats: " + e.getMessage(), e);
        }
    }

    private void updateEmptyState() {
        try {
            if (inventoryList.isEmpty()) {
                if (recyclerViewInventory != null) {
                    recyclerViewInventory.setVisibility(View.GONE);
                }
                if (emptyStateInventory != null) {
                    emptyStateInventory.setVisibility(View.VISIBLE);
                }
            } else {
                if (recyclerViewInventory != null) {
                    recyclerViewInventory.setVisibility(View.VISIBLE);
                }
                if (emptyStateInventory != null) {
                    emptyStateInventory.setVisibility(View.GONE);
                }
            }
        } catch (Exception e) {
            Log.e(TAG, "Error updating empty state: " + e.getMessage(), e);
        }
    }

    private void showLoading(boolean show) {
        try {
            if (loadingContainer != null) {
                loadingContainer.setVisibility(show ? View.VISIBLE : View.GONE);
            }
            if (recyclerViewInventory != null) {
                recyclerViewInventory.setVisibility(show ? View.GONE : View.VISIBLE);
            }
        } catch (Exception e) {
            Log.e(TAG, "Error showing loading: " + e.getMessage(), e);
        }
    }

    private void filterInventory(String query) {
        try {
            inventoryList.clear();

            if (query.isEmpty()) {
                inventoryList.addAll(inventoryListFull);
            } else {
                String lowerCaseQuery = query.toLowerCase();
                for (Inventory item : inventoryListFull) {
                    if (item.getStockName().toLowerCase().contains(lowerCaseQuery)) {
                        inventoryList.add(item);
                    }
                }
            }

            if (inventoryAdapter != null) {
                inventoryAdapter.notifyDataSetChanged();
            }

            updateEmptyState();

        } catch (Exception e) {
            Log.e(TAG, "Error filtering inventory: " + e.getMessage(), e);
        }
    }

    private void openAddRationActivity() {
        try {
            Intent intent = new Intent(requireActivity(), AddRationItem.class);
            startActivity(intent);
        } catch (Exception e) {
            Log.e(TAG, "Error opening AddRationItem: " + e.getMessage(), e);
            Toast.makeText(requireContext(), "Error opening add ration", Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    public void onResume() {
        super.onResume();
        // Reload data when returning to fragment
        loadInventoryData();
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
        if (dbHandler != null) {
            dbHandler.close();
        }
    }
}