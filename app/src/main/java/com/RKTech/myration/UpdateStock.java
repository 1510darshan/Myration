package com.RKTech.myration;

import android.app.DatePickerDialog;
import android.database.Cursor;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.util.Log;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.ImageView;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.RKTech.myration.Database.DBHandler;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;
import java.util.Locale;

public class UpdateStock extends AppCompatActivity {

    private static final String TAG = "UpdateStock";

    // Views
    private ImageView btnBack;
    private TextView tvHeaderDate;
    private TextView tvCurrentItemName;
    private TextView tvCurrentStock;
    private View statusIndicator;
    private TextView tvStockStatus;
    private Spinner spinnerRationItem;
    private TextView tvOpeningStock;
    private TextInputEditText etReceivedStock;
    private TextView tvUpdatedStock;
    private TextView tvSelectedDate;
    private View layoutDatePicker;
    private TextInputEditText etOperator;
    private TextInputEditText etRemarks;
    private MaterialButton btnCancel;
    private MaterialButton btnUpdateStock;

    // Database
    private DBHandler dbHandler;

    // Data
    private Calendar selectedCalendar;
    private List<RationItem> rationItems;
    private int selectedRationId = 0;
    private String selectedUnit = "kg";
    private double currentOpeningStock = 0;
    private double currentReceivedStock = 0;
    private double currentSoldStock = 0;
    private double currentAvailableStock = 0;
    private String currentMonth;
    private String currentYear;
    private boolean isUpdateMode = false;

    // ✅ NEW: To track if we're loading from intent
    private String selectedStockName = null;
    private boolean isInitialLoad = true;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_update_stock);

        // Initialize database
        dbHandler = new DBHandler(this);
        rationItems = new ArrayList<>();

        // ✅ Get selected stock name from intent FIRST
        getIntentData();

        // Initialize views
        initializeViews();

        // Load ration items from database
        loadRationItems();

        // Setup listeners
        setupListeners();

        // Set current date and month
        setCurrentDate();

        // ✅ Select the item passed from intent (if any)
        selectStockFromIntent();
    }

    // ✅ NEW: Get data from intent
    private void getIntentData() {
        try {
            if (getIntent() != null) {
                selectedStockName = getIntent().getStringExtra("STOCK_NAME");

                if (selectedStockName != null && !selectedStockName.isEmpty()) {
                    Log.d(TAG, "Received selected stock: " + selectedStockName);
                }
            }
        } catch (Exception e) {
            Log.e(TAG, "Error getting intent data: " + e.getMessage(), e);
        }
    }

    private void initializeViews() {
        try {
            btnBack = findViewById(R.id.btnBack);
            tvHeaderDate = findViewById(R.id.tvHeaderDate);
            tvCurrentItemName = findViewById(R.id.tvCurrentItemName);
            tvCurrentStock = findViewById(R.id.tvCurrentStock);
            statusIndicator = findViewById(R.id.statusIndicator);
            tvStockStatus = findViewById(R.id.tvStockStatus);
            spinnerRationItem = findViewById(R.id.spinnerRationItem);
            tvOpeningStock = findViewById(R.id.tvOpeningStock);
            etReceivedStock = findViewById(R.id.etReceivedStock);
            tvUpdatedStock = findViewById(R.id.tvUpdatedStock);
            tvSelectedDate = findViewById(R.id.tvSelectedDate);
            layoutDatePicker = findViewById(R.id.layoutDatePicker);
            etOperator = findViewById(R.id.etOperator);
            etRemarks = findViewById(R.id.etRemarks);
            btnCancel = findViewById(R.id.btnCancel);
            btnUpdateStock = findViewById(R.id.btnUpdateStock);

        } catch (Exception e) {
            Log.e(TAG, "Error initializing views: " + e.getMessage(), e);
            Toast.makeText(this, "Error initializing screen", Toast.LENGTH_SHORT).show();
        }
    }

    private void loadRationItems() {
        try {
            rationItems.clear();
            Cursor cursor = dbHandler.getAllRationItems();

            List<String> itemNames = new ArrayList<>();

            if (cursor != null && cursor.moveToFirst()) {
                do {
                    int idIndex = cursor.getColumnIndex(DBHandler.rationId);
                    int nameIndex = cursor.getColumnIndex(DBHandler.rationName);
                    int unitIndex = cursor.getColumnIndex(DBHandler.rationUnit);

                    int id = idIndex != -1 ? cursor.getInt(idIndex) : 0;
                    String name = nameIndex != -1 ? cursor.getString(nameIndex) : "";
                    String unit = unitIndex != -1 ? cursor.getString(unitIndex) : "kg";

                    rationItems.add(new RationItem(id, name, unit));
                    itemNames.add(name);

                } while (cursor.moveToNext());

                cursor.close();
            }

            // ✅ Setup spinner with custom layouts for black text
            ArrayAdapter<String> adapter = new ArrayAdapter<>(
                    this,
                    R.layout.spinner_item,  // Use custom layout
                    itemNames
            );
            adapter.setDropDownViewResource(R.layout.spinner_dropdown_item);  // Use custom dropdown layout
            spinnerRationItem.setAdapter(adapter);

            // Don't select first item by default here - wait for selectStockFromIntent()
            Log.d(TAG, "Loaded " + rationItems.size() + " ration items");

        } catch (Exception e) {
            Log.e(TAG, "Error loading ration items: " + e.getMessage(), e);
            Toast.makeText(this, "Error loading items", Toast.LENGTH_SHORT).show();
        }
    }

    // ✅ NEW: Select the stock item that was passed from intent
    private void selectStockFromIntent() {
        try {
            if (selectedStockName != null && !selectedStockName.isEmpty()) {
                // Find the position of the selected item
                int position = -1;
                for (int i = 0; i < rationItems.size(); i++) {
                    if (rationItems.get(i).name.equalsIgnoreCase(selectedStockName)) {
                        position = i;
                        break;
                    }
                }

                if (position != -1) {
                    // Set spinner to this position
                    spinnerRationItem.setSelection(position);

                    // Get item details
                    RationItem item = rationItems.get(position);
                    selectedRationId = item.id;
                    selectedUnit = item.unit;

                    Log.d(TAG, "Selected item from intent: " + selectedStockName +
                            " (ID: " + selectedRationId + ", Position: " + position + ")");

                    // Load stock data for this item
                    loadStockForItem();
                    updateCurrentItemDisplay();
                } else {
                    Log.w(TAG, "Selected stock name not found: " + selectedStockName);
                    // Fall back to first item
                    selectDefaultItem();
                }
            } else {
                // No item selected from intent, use first item
                selectDefaultItem();
            }

            // Mark initial load as complete
            isInitialLoad = false;

        } catch (Exception e) {
            Log.e(TAG, "Error selecting stock from intent: " + e.getMessage(), e);
            selectDefaultItem();
        }
    }

    // ✅ NEW: Select first item as default
    private void selectDefaultItem() {
        if (!rationItems.isEmpty()) {
            selectedRationId = rationItems.get(0).id;
            selectedUnit = rationItems.get(0).unit;
            spinnerRationItem.setSelection(0);
            loadStockForItem();
            updateCurrentItemDisplay();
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

            // Date picker
            if (layoutDatePicker != null) {
                layoutDatePicker.setOnClickListener(v -> showDatePicker());
            }

            // Spinner item selection
            if (spinnerRationItem != null) {
                spinnerRationItem.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
                    @Override
                    public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                        // ✅ FIXED: Only process if not initial load
                        if (!isInitialLoad && position < rationItems.size()) {
                            RationItem item = rationItems.get(position);
                            selectedRationId = item.id;
                            selectedUnit = item.unit;

                            Log.d(TAG, "User selected: " + item.name + " (ID: " + selectedRationId + ")");

                            // Load stock for this item
                            loadStockForItem();

                            // Update current item display
                            updateCurrentItemDisplay();
                        }
                    }

                    @Override
                    public void onNothingSelected(AdapterView<?> parent) {}
                });
            }

            // Received stock text watcher for auto-calculation
            if (etReceivedStock != null) {
                etReceivedStock.addTextChangedListener(new TextWatcher() {
                    @Override
                    public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

                    @Override
                    public void onTextChanged(CharSequence s, int start, int before, int count) {
                        calculateUpdatedStock();
                    }

                    @Override
                    public void afterTextChanged(Editable s) {}
                });
            }

            // Update Stock button
            if (btnUpdateStock != null) {
                btnUpdateStock.setOnClickListener(v -> updateStock());
            }

        } catch (Exception e) {
            Log.e(TAG, "Error setting up listeners: " + e.getMessage(), e);
        }
    }

    private void setCurrentDate() {
        try {
            selectedCalendar = Calendar.getInstance();

            // Get current month and year
            currentMonth = String.format(Locale.US, "%02d", selectedCalendar.get(Calendar.MONTH) + 1);
            currentYear = String.valueOf(selectedCalendar.get(Calendar.YEAR));

            // Update date display
            updateDateDisplay();

            // Set header date (current month and year)
            SimpleDateFormat headerFormat = new SimpleDateFormat("MMMM yyyy", Locale.getDefault());
            if (tvHeaderDate != null) {
                tvHeaderDate.setText(headerFormat.format(selectedCalendar.getTime()));
            }

        } catch (Exception e) {
            Log.e(TAG, "Error setting current date: " + e.getMessage(), e);
        }
    }

    private void showDatePicker() {
        try {
            Calendar calendar = selectedCalendar != null ? selectedCalendar : Calendar.getInstance();

            DatePickerDialog datePickerDialog = new DatePickerDialog(
                    this,
                    (view, year, month, dayOfMonth) -> {
                        selectedCalendar = Calendar.getInstance();
                        selectedCalendar.set(year, month, dayOfMonth);
                        updateDateDisplay();
                    },
                    calendar.get(Calendar.YEAR),
                    calendar.get(Calendar.MONTH),
                    calendar.get(Calendar.DAY_OF_MONTH)
            );

            datePickerDialog.show();

        } catch (Exception e) {
            Log.e(TAG, "Error showing date picker: " + e.getMessage(), e);
        }
    }

    private void updateDateDisplay() {
        try {
            if (selectedCalendar != null && tvSelectedDate != null) {
                SimpleDateFormat dateFormat = new SimpleDateFormat("dd-MM-yyyy", Locale.getDefault());
                tvSelectedDate.setText(dateFormat.format(selectedCalendar.getTime()));
            }
        } catch (Exception e) {
            Log.e(TAG, "Error updating date display: " + e.getMessage(), e);
        }
    }

    private void loadStockForItem() {
        try {
            if (selectedRationId == 0) {
                Log.w(TAG, "Cannot load stock - selectedRationId is 0");
                return;
            }

            Log.d(TAG, "Loading stock for item ID: " + selectedRationId +
                    " (Month: " + currentMonth + "/" + currentYear + ")");

            Cursor cursor = dbHandler.getStock(selectedRationId, currentMonth, currentYear);

            if (cursor != null && cursor.moveToFirst()) {
                // Stock exists for this item in current month - UPDATE MODE
                int openingIndex = cursor.getColumnIndex(DBHandler.openingStock);
                int receivedIndex = cursor.getColumnIndex(DBHandler.receivedStock);
                int soldIndex = cursor.getColumnIndex(DBHandler.sold_stock);
                int availableIndex = cursor.getColumnIndex(DBHandler.availableStock);

                currentOpeningStock = openingIndex != -1 ? cursor.getDouble(openingIndex) : 0;
                currentReceivedStock = receivedIndex != -1 ? cursor.getDouble(receivedIndex) : 0;
                currentSoldStock = soldIndex != -1 ? cursor.getDouble(soldIndex) : 0;
                currentAvailableStock = availableIndex != -1 ? cursor.getDouble(availableIndex) : 0;

                isUpdateMode = true;

                cursor.close();

                Log.d(TAG, "Existing stock found - Opening: " + currentOpeningStock +
                        ", Available: " + currentAvailableStock);

            } else {
                // No stock for this item in current month - NEW ENTRY MODE
                loadPreviousMonthStock();
                isUpdateMode = false;
                Log.d(TAG, "No existing stock - New entry mode");
            }

            // Update UI with loaded data
            updateStockDisplay();

        } catch (Exception e) {
            Log.e(TAG, "Error loading stock for item: " + e.getMessage(), e);
        }
    }

    private void loadPreviousMonthStock() {
        try {
            // Get previous month's closing stock to use as opening stock
            Calendar prevMonth = Calendar.getInstance();
            prevMonth.add(Calendar.MONTH, -1);

            String prevMonthStr = String.format(Locale.US, "%02d", prevMonth.get(Calendar.MONTH) + 1);
            String prevYearStr = String.valueOf(prevMonth.get(Calendar.YEAR));

            Cursor cursor = dbHandler.getStock(selectedRationId, prevMonthStr, prevYearStr);

            if (cursor != null && cursor.moveToFirst()) {
                int availableIndex = cursor.getColumnIndex(DBHandler.availableStock);
                currentOpeningStock = availableIndex != -1 ? cursor.getDouble(availableIndex) : 0;
                cursor.close();

                Log.d(TAG, "Using previous month's closing stock: " + currentOpeningStock);
            } else {
                // No previous month stock, start with 0
                currentOpeningStock = 0;
                Log.d(TAG, "No previous month stock, starting with 0");
            }

            currentReceivedStock = 0;
            currentSoldStock = 0;
            currentAvailableStock = currentOpeningStock;

        } catch (Exception e) {
            Log.e(TAG, "Error loading previous month stock: " + e.getMessage(), e);
            currentOpeningStock = 0;
            currentReceivedStock = 0;
            currentSoldStock = 0;
            currentAvailableStock = 0;
        }
    }

    private void updateStockDisplay() {
        try {
            // Update opening stock display
            if (tvOpeningStock != null) {
                tvOpeningStock.setText(String.format(Locale.getDefault(), "%.0f %s",
                        currentOpeningStock, selectedUnit));
            }

            // Update current stock display
            if (tvCurrentStock != null) {
                tvCurrentStock.setText(String.format(Locale.getDefault(), "%.0f %s",
                        currentAvailableStock, selectedUnit));
            }

            // Clear received stock field for new entry
            if (etReceivedStock != null) {
                etReceivedStock.setText("");
            }

            // Update stock status indicator
            updateStockStatus();

            // Calculate updated stock
            calculateUpdatedStock();

            Log.d(TAG, "Stock display updated - Available: " + currentAvailableStock + " " + selectedUnit);

        } catch (Exception e) {
            Log.e(TAG, "Error updating stock display: " + e.getMessage(), e);
        }
    }

    private void updateCurrentItemDisplay() {
        try {
            if (tvCurrentItemName != null && selectedRationId > 0) {
                for (RationItem item : rationItems) {
                    if (item.id == selectedRationId) {
                        tvCurrentItemName.setText(item.name);
                        Log.d(TAG, "Current item display updated: " + item.name);
                        break;
                    }
                }
            }
        } catch (Exception e) {
            Log.e(TAG, "Error updating current item display: " + e.getMessage(), e);
        }
    }

    private void updateStockStatus() {
        try {
            // Define threshold for low stock (e.g., less than 100 units)
            double lowStockThreshold = 100.0;

            if (currentAvailableStock == 0) {
                // Out of stock
                if (tvStockStatus != null) tvStockStatus.setText("Out of Stock");
                if (tvStockStatus != null) tvStockStatus.setTextColor(getColor(R.color.error));
                if (statusIndicator != null) statusIndicator.setBackgroundResource(R.drawable.circle_red);
            } else if (currentAvailableStock < lowStockThreshold) {
                // Low stock
                if (tvStockStatus != null) tvStockStatus.setText("Low Stock");
                if (tvStockStatus != null) tvStockStatus.setTextColor(getColor(R.color.warning));
                if (statusIndicator != null) statusIndicator.setBackgroundResource(R.drawable.circle_yellow);
            } else {
                // Sufficient stock
                if (tvStockStatus != null) tvStockStatus.setText("Sufficient");
                if (tvStockStatus != null) tvStockStatus.setTextColor(getColor(R.color.success));
                if (statusIndicator != null) statusIndicator.setBackgroundResource(R.drawable.circle_green);
            }

        } catch (Exception e) {
            Log.e(TAG, "Error updating stock status: " + e.getMessage(), e);
        }
    }

    private void calculateUpdatedStock() {
        try {
            String receivedText = etReceivedStock != null ? etReceivedStock.getText().toString().trim() : "0";
            double receivedStock = receivedText.isEmpty() ? 0 : Double.parseDouble(receivedText);

            double updatedStock = currentAvailableStock + receivedStock;

            if (tvUpdatedStock != null) {
                tvUpdatedStock.setText(String.format(Locale.getDefault(), "%.0f %s",
                        updatedStock, selectedUnit));
            }

        } catch (NumberFormatException e) {
            if (tvUpdatedStock != null) {
                tvUpdatedStock.setText(String.format(Locale.getDefault(), "%.0f %s",
                        currentAvailableStock, selectedUnit));
            }
        } catch (Exception e) {
            Log.e(TAG, "Error calculating updated stock: " + e.getMessage(), e);
        }
    }

    private void updateStock() {
        try {
            // Validate inputs
            String receivedStockText = etReceivedStock != null ? etReceivedStock.getText().toString().trim() : "";
            String operator = etOperator != null ? etOperator.getText().toString().trim() : "";
            String remarks = etRemarks != null ? etRemarks.getText().toString().trim() : "";

            if (receivedStockText.isEmpty()) {
                Toast.makeText(this, "Please enter received stock quantity", Toast.LENGTH_SHORT).show();
                if (etReceivedStock != null) etReceivedStock.requestFocus();
                return;
            }

            double receivedStock = Double.parseDouble(receivedStockText);

            if (receivedStock <= 0) {
                Toast.makeText(this, "Received stock must be greater than 0", Toast.LENGTH_SHORT).show();
                if (etReceivedStock != null) etReceivedStock.requestFocus();
                return;
            }

            if (operator.isEmpty()) {
                Toast.makeText(this, "Please enter operator name", Toast.LENGTH_SHORT).show();
                if (etOperator != null) etOperator.requestFocus();
                return;
            }

            // Calculate new values
            double newReceivedStock = currentReceivedStock + receivedStock;
            double newAvailableStock = currentOpeningStock + newReceivedStock - currentSoldStock;

            // Save to database
            long result = dbHandler.addOrUpdateStock(
                    selectedRationId,
                    currentOpeningStock,
                    newReceivedStock,
                    currentSoldStock,
                    newAvailableStock,
                    currentMonth,
                    currentYear
            );

            if (result > 0) {
                String itemName = "";
                for (RationItem item : rationItems) {
                    if (item.id == selectedRationId) {
                        itemName = item.name;
                        break;
                    }
                }

                String message = isUpdateMode ?
                        "Stock updated successfully!\n" + itemName + ": +" + String.format("%.0f", receivedStock) + " " + selectedUnit :
                        "New stock entry created!\n" + itemName + ": +" + String.format("%.0f", receivedStock) + " " + selectedUnit;

                Toast.makeText(this, message, Toast.LENGTH_LONG).show();

                Log.d(TAG, "Stock saved - ID: " + selectedRationId +
                        ", Opening: " + currentOpeningStock +
                        ", Received: " + newReceivedStock +
                        ", Available: " + newAvailableStock);

                // Close activity
                finish();
            } else {
                Toast.makeText(this, "Error updating stock", Toast.LENGTH_SHORT).show();
            }

        } catch (NumberFormatException e) {
            Toast.makeText(this, "Invalid stock quantity", Toast.LENGTH_SHORT).show();
            Log.e(TAG, "Number format error: " + e.getMessage(), e);
        } catch (Exception e) {
            Log.e(TAG, "Error updating stock: " + e.getMessage(), e);
            Toast.makeText(this, "Error: " + e.getMessage(), Toast.LENGTH_LONG).show();
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (dbHandler != null) {
            dbHandler.close();
        }
    }

    // Inner class for ration items
    private static class RationItem {
        int id;
        String name;
        String unit;

        RationItem(int id, String name, String unit) {
            this.id = id;
            this.name = name;
            this.unit = unit;
        }
    }
}