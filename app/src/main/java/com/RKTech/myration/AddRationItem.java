package com.RKTech.myration;

import android.database.Cursor;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.Log;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;
import android.widget.ImageView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.RKTech.myration.Database.DBHandler;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;

public class AddRationItem extends AppCompatActivity {

    private static final String TAG = "AddRationItem";

    // Views
    private ImageView btnBack;
    private TextInputEditText etItemName;
    private AutoCompleteTextView actvUnit;
    private TextInputEditText etPrice;
    private MaterialButton btnCancel;
    private MaterialButton btnSaveItem;

    // Database
    private DBHandler dbHandler;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_ration_item);

        // Initialize database
        dbHandler = new DBHandler(this);

        // Initialize views
        initializeViews();

        // Setup unit dropdown
        setupUnitDropdown();

        // Setup listeners
        setupListeners();
    }

    private void initializeViews() {
        try {
            btnBack = findViewById(R.id.btnBack);
            etItemName = findViewById(R.id.etItemName);
            actvUnit = findViewById(R.id.actvUnit);
            etPrice = findViewById(R.id.etPrice);
            btnCancel = findViewById(R.id.btnCancel);
            btnSaveItem = findViewById(R.id.btnSaveItem);

        } catch (Exception e) {
            Log.e(TAG, "Error initializing views: " + e.getMessage(), e);
            Toast.makeText(this, "Error initializing screen", Toast.LENGTH_SHORT).show();
        }
    }

    private void setupUnitDropdown() {
        try {
            String[] units = {"kg", "L", "piece", "packet", "gram"};

            ArrayAdapter<String> adapter = new ArrayAdapter<>(
                    this,
                    android.R.layout.simple_dropdown_item_1line,
                    units
            );

            if (actvUnit != null) {
                actvUnit.setAdapter(adapter);
                actvUnit.setText("kg", false); // Set default
            }

        } catch (Exception e) {
            Log.e(TAG, "Error setting up unit dropdown: " + e.getMessage(), e);
        }
    }

    private void setupListeners() {
        try {
            // Back button
            if (btnBack != null) {
                btnBack.setOnClickListener(v -> finish());
            }

            // Cancel button
            if (btnCancel != null) {
                btnCancel.setOnClickListener(v -> finish());
            }

            // Save button
            if (btnSaveItem != null) {
                btnSaveItem.setOnClickListener(v -> saveRationItem());
            }

        } catch (Exception e) {
            Log.e(TAG, "Error setting up listeners: " + e.getMessage(), e);
        }
    }

    private void saveRationItem() {
        try {
            // Get input values
            String itemName = etItemName != null ? etItemName.getText().toString().trim() : "";
            String unit = actvUnit != null ? actvUnit.getText().toString().trim() : "kg";
            String priceText = etPrice != null ? etPrice.getText().toString().trim() : "0";

            // Validate inputs
            if (TextUtils.isEmpty(itemName)) {
                Toast.makeText(this, "Please enter item name", Toast.LENGTH_SHORT).show();
                if (etItemName != null) etItemName.requestFocus();
                return;
            }

            if (TextUtils.isEmpty(unit)) {
                Toast.makeText(this, "Please select unit", Toast.LENGTH_SHORT).show();
                if (actvUnit != null) actvUnit.requestFocus();
                return;
            }

            double price = 0;
            try {
                price = Double.parseDouble(priceText);
                if (price < 0) {
                    Toast.makeText(this, "Price cannot be negative", Toast.LENGTH_SHORT).show();
                    if (etPrice != null) etPrice.requestFocus();
                    return;
                }
            } catch (NumberFormatException e) {
                Toast.makeText(this, "Invalid price format", Toast.LENGTH_SHORT).show();
                if (etPrice != null) etPrice.requestFocus();
                return;
            }

            // Save to database
            long result = dbHandler.addRationItem(itemName, unit, price);

            if (result > 0) {
                // Successfully added ration item

                // Get the ID of the newly added ration item
                int rationId = getRationItemIdByName(itemName);

                if (rationId > 0) {
                    // Create initial stock entry with zero values for current month
                    createInitialStockEntry(rationId);

                    Toast.makeText(this, "Ration item added successfully!", Toast.LENGTH_LONG).show();

                    // Set result and finish
                    setResult(RESULT_OK);
                    finish();
                } else {
                    Log.e(TAG, "Error: Could not retrieve ration item ID");
                    Toast.makeText(this, "Item added but stock entry failed", Toast.LENGTH_SHORT).show();
                }

            } else {
                Toast.makeText(this, "Error: Item might already exist", Toast.LENGTH_LONG).show();
            }

        } catch (Exception e) {
            Log.e(TAG, "Error saving ration item: " + e.getMessage(), e);
            Toast.makeText(this, "Error: " + e.getMessage(), Toast.LENGTH_LONG).show();
        }
    }

    /**
     * Get ration item ID by name
     */
    private int getRationItemIdByName(String itemName) {
        int rationId = -1;
        Cursor cursor = null;

        try {
            cursor = dbHandler.getRationItemByName(itemName);

            if (cursor != null && cursor.moveToFirst()) {
                int idIndex = cursor.getColumnIndex(DBHandler.rationId);
                if (idIndex != -1) {
                    rationId = cursor.getInt(idIndex);
                }
            }
        } catch (Exception e) {
            Log.e(TAG, "Error getting ration ID: " + e.getMessage(), e);
        } finally {
            if (cursor != null) {
                cursor.close();
            }
        }

        return rationId;
    }

    /**
     * Create initial stock entry for new ration item
     * Sets all values to 0 for current month/year
     */
    private void createInitialStockEntry(int rationId) {
        try {
            String currentMonth = dbHandler.getCurrentMonth();
            String currentYear = dbHandler.getCurrentYear();

            long stockResult = dbHandler.addOrUpdateStock(
                    rationId,
                    0,    // Opening stock
                    0,    // Received stock
                    0,    // Sold stock
                    0,    // Available stock
                    currentMonth,
                    currentYear
            );

            if (stockResult > 0) {
                Log.d(TAG, "Initial stock entry created for ration ID: " + rationId);
            } else {
                Log.e(TAG, "Failed to create initial stock entry for ration ID: " + rationId);
            }

        } catch (Exception e) {
            Log.e(TAG, "Error creating initial stock entry: " + e.getMessage(), e);
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (dbHandler != null) {
            dbHandler.close();
        }
    }
}