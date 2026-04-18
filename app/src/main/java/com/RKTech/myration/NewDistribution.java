package com.RKTech.myration;

import android.content.Intent;
import android.database.Cursor;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;

import com.RKTech.myration.Database.DBHandler;
import com.google.android.material.button.MaterialButton;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class NewDistribution extends AppCompatActivity {

    private static final String TAG = "NewDistribution";

    // Views
    private ImageView btnBack;
    private TextView tvRCNumber, tvCustomerName, tvCustomerDetails;
    private TextView tvRiceQuota, tvWheatQuota, tvSugarQuota;
    private LinearLayout layoutDistributionItems;
    private CardView btnSubmitDistribution;

    // Database
    private DBHandler dbHandler;

    // Customer data
    private int customerId;
    private String rationCardNumber;
    private String customerName;
    private int familyMembers;
    private String category;

    // Distribution items
    private List<DistributionItemView> distributionItemViews;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_new_distribution);

        // Initialize database
        dbHandler = new DBHandler(this);
        distributionItemViews = new ArrayList<>();

        // Initialize views
        initializeViews();

        // Get customer data from intent
        getCustomerDataFromIntent();

        // Load customer details
        loadCustomerDetails();

        // Setup distribution items
        setupDistributionItems();

        // Setup listeners
        setupListeners();
    }

    private void initializeViews() {
        try {
            btnBack = findViewById(R.id.btnBack);
            tvRCNumber = findViewById(R.id.tvRCNumber);
            tvCustomerName = findViewById(R.id.tvCustomerName);
            tvCustomerDetails = findViewById(R.id.tvCustomerDetails);
            tvRiceQuota = findViewById(R.id.tvRiceQuota);
            tvWheatQuota = findViewById(R.id.tvWheatQuota);
            tvSugarQuota = findViewById(R.id.tvSugarQuota);
            layoutDistributionItems = findViewById(R.id.layoutDistributionItems);
            btnSubmitDistribution = findViewById(R.id.btnSubmitDistribution);

        } catch (Exception e) {
            Log.e(TAG, "Error initializing views: " + e.getMessage(), e);
            Toast.makeText(this, "Error initializing screen", Toast.LENGTH_SHORT).show();
        }
    }

    private void getCustomerDataFromIntent() {
        try {
            Intent intent = getIntent();
            if (intent != null) {
                customerId = intent.getIntExtra("CUSTOMER_ID", 0);
                rationCardNumber = intent.getStringExtra("RC_NUMBER");
                customerName = intent.getStringExtra("CUSTOMER_NAME");
                familyMembers = intent.getIntExtra("FAMILY_COUNT", 0);
                category = intent.getStringExtra("CATEGORY");

                Log.d(TAG, "Customer ID: " + customerId);
                Log.d(TAG, "RC Number: " + rationCardNumber);
                Log.d(TAG, "Name: " + customerName);
                Log.d(TAG, "Family: " + familyMembers);
                Log.d(TAG, "Category: " + category);

                if (customerId == 0 || rationCardNumber == null) {
                    Toast.makeText(this, "Error: Invalid customer data", Toast.LENGTH_SHORT).show();
                    finish();
                }
            }
        } catch (Exception e) {
            Log.e(TAG, "Error getting intent data: " + e.getMessage(), e);
            Toast.makeText(this, "Error loading customer data", Toast.LENGTH_SHORT).show();
            finish();
        }
    }

    private void loadCustomerDetails() {
        try {
            // Display RC number (shortened for display)
            if (tvRCNumber != null && rationCardNumber != null) {
                String displayRC = rationCardNumber.length() > 7 ?
                        rationCardNumber.substring(rationCardNumber.length() - 7) : rationCardNumber;
                tvRCNumber.setText(displayRC);
            }

            // Display customer name
            if (tvCustomerName != null) {
                tvCustomerName.setText("Customer: " + customerName);
            }

            // Display customer details
            if (tvCustomerDetails != null) {
                String details = "RC No: " + rationCardNumber + ", Category: " + category +
                        ", Members: " + familyMembers;
                tvCustomerDetails.setText(details);
            }

            // Calculate and display monthly quota
            calculateMonthlyQuota();

        } catch (Exception e) {
            Log.e(TAG, "Error loading customer details: " + e.getMessage(), e);
        }
    }

    private void calculateMonthlyQuota() {
        try {
            int ricePerPerson = 0;
            int wheatPerPerson = 0;
            int sugarPerPerson = 1; // Fixed 1kg per family

            // Calculate per person ration based on category
            if (category != null) {
                switch (category.toUpperCase()) {
                    case "PHH":
                    case "PRIORITY HOUSEHOLD":
                        ricePerPerson = 5;
                        wheatPerPerson = 0;
                        break;
                    case "AAY":
                    case "ANTYODAYA ANNA YOJANA":
                        ricePerPerson = 35;
                        wheatPerPerson = 0;
                        break;
                    case "BPL":
                    case "BELOW POVERTY LINE":
                        ricePerPerson = 3;
                        wheatPerPerson = 2;
                        break;
                    default:
                        ricePerPerson = 2;
                        wheatPerPerson = 2;
                        break;
                }
            }

            // Calculate total quota
            int totalRice = ricePerPerson * familyMembers;
            int totalWheat = wheatPerPerson * familyMembers;
            int totalSugar = sugarPerPerson; // Fixed per family

            // Display quota
            if (tvRiceQuota != null) {
                tvRiceQuota.setText(totalRice + "kg");
            }
            if (tvWheatQuota != null) {
                tvWheatQuota.setText(totalWheat + "kg");
            }
            if (tvSugarQuota != null) {
                tvSugarQuota.setText(totalSugar + "kg");
            }

            Log.d(TAG, "Quota - Rice: " + totalRice + "kg, Wheat: " + totalWheat +
                    "kg, Sugar: " + totalSugar + "kg");

        } catch (Exception e) {
            Log.e(TAG, "Error calculating quota: " + e.getMessage(), e);
        }
    }

    private void setupDistributionItems() {
        try {
            layoutDistributionItems.removeAllViews();
            distributionItemViews.clear();

            // Get ration items from database
            Cursor rationCursor = dbHandler.getAllRationItems();

            if (rationCursor != null && rationCursor.moveToFirst()) {
                do {
                    int rationIdIndex = rationCursor.getColumnIndex(DBHandler.rationId);
                    int rationNameIndex = rationCursor.getColumnIndex(DBHandler.rationName);
                    int rationUnitIndex = rationCursor.getColumnIndex(DBHandler.rationUnit);

                    int rationId = rationIdIndex != -1 ? rationCursor.getInt(rationIdIndex) : 0;
                    String rationName = rationNameIndex != -1 ? rationCursor.getString(rationNameIndex) : "";
                    String rationUnit = rationUnitIndex != -1 ? rationCursor.getString(rationUnitIndex) : "kg";

                    // Calculate default quantity based on quota
                    int defaultQty = getDefaultQuantity(rationName);

                    // Create distribution item view
                    View itemView = getLayoutInflater().inflate(R.layout.item_distribution, null);

                    TextView tvItemName = itemView.findViewById(R.id.tvItemName);
                    EditText etQuantity = itemView.findViewById(R.id.etQuantity);
                    TextView tvUnit = itemView.findViewById(R.id.tvUnit);

                    tvItemName.setText(rationName);
                    etQuantity.setText(String.valueOf(defaultQty));
                    tvUnit.setText(rationUnit);

                    // Store reference
                    distributionItemViews.add(new DistributionItemView(
                            rationId, rationName, etQuantity, rationUnit
                    ));

                    // Add to layout
                    layoutDistributionItems.addView(itemView);

                } while (rationCursor.moveToNext());

                rationCursor.close();
            } else {
                Toast.makeText(this, "No ration items found", Toast.LENGTH_SHORT).show();
            }

        } catch (Exception e) {
            Log.e(TAG, "Error setting up distribution items: " + e.getMessage(), e);
            Toast.makeText(this, "Error loading items", Toast.LENGTH_SHORT).show();
        }
    }

    private int getDefaultQuantity(String rationName) {
        int ricePerPerson = 0;
        int wheatPerPerson = 0;
        int sugarPerFamily = 1;

        // Calculate per person ration based on category
        if (category != null) {
            switch (category.toUpperCase()) {
                case "PHH":
                case "PRIORITY HOUSEHOLD":
                    ricePerPerson = 5;
                    wheatPerPerson = 0;
                    break;
                case "AAY":
                case "ANTYODAYA ANNA YOJANA":
                    ricePerPerson = 35;
                    wheatPerPerson = 0;
                    break;
                case "BPL":
                case "BELOW POVERTY LINE":
                    ricePerPerson = 3;
                    wheatPerPerson = 2;
                    break;
                default:
                    ricePerPerson = 2;
                    wheatPerPerson = 2;
                    break;
            }
        }

        // Return quantity based on item name
        if (rationName != null) {
            switch (rationName.toLowerCase()) {
                case "rice":
                    return ricePerPerson * familyMembers;
                case "wheat":
                    return wheatPerPerson * familyMembers;
                case "sugar":
                    return sugarPerFamily;
                default:
                    return 0;
            }
        }
        return 0;
    }

    private void setupListeners() {
        try {
            if (btnBack != null) {
                btnBack.setOnClickListener(v -> finish());
            }

            if (btnSubmitDistribution != null) {
                btnSubmitDistribution.setOnClickListener(v -> submitDistribution());
            }
        } catch (Exception e) {
            Log.e(TAG, "Error setting up listeners: " + e.getMessage(), e);
        }
    }

    private void submitDistribution() {
        try {

            Log.d("Distribution Button", "Distribution Button Clicked Now");
            // Validate quantities
            if (!validateQuantities()) {
                return;
            }

            // Get current date and time
            SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault());
            SimpleDateFormat monthFormat = new SimpleDateFormat("MM", Locale.getDefault());
            SimpleDateFormat yearFormat = new SimpleDateFormat("yyyy", Locale.getDefault());

            String currentDate = dateFormat.format(new Date());
            String currentMonth = monthFormat.format(new Date());
            String currentYear = yearFormat.format(new Date());

            // Create transaction
            long transactionId = dbHandler.addTransaction(
                    customerId,
                    currentDate,
                    currentMonth,
                    currentYear,
                    "Admin",
                    ""

            );

            if (transactionId == -1) {
                Toast.makeText(this, "Error creating transaction", Toast.LENGTH_SHORT).show();
                return;
            }

            Log.d(TAG, "Transaction created with ID: " + transactionId);

            // Add transaction items and update stock
            boolean allItemsAdded = true;
            for (DistributionItemView itemView : distributionItemViews) {
                try {
                    String qtyStr = itemView.quantityEditText.getText().toString().trim();
                    if (!qtyStr.isEmpty()) {
                        double quantity = Double.parseDouble(qtyStr);

                        if (quantity > 0) {
                            // Get ration price
                            double price = getRationPrice(itemView.rationId);
                            double total = quantity * price;

                            // Add transaction item
                            long itemResult = dbHandler.addTransactionItem(
                                    (int) transactionId,
                                    itemView.rationId,
                                    quantity,
                                    price,
                                    total
                            );

                            if (itemResult == -1) {
                                allItemsAdded = false;
                                Log.e(TAG, "Error adding item: " + itemView.rationName);
                            }

                            // Update stock
                            updateStock(itemView.rationId, quantity, currentMonth, currentYear);
                        }
                    }
                } catch (NumberFormatException e) {
                    Log.e(TAG, "Invalid quantity for " + itemView.rationName);
                    allItemsAdded = false;
                }
            }

            if (allItemsAdded) {
                Toast.makeText(this, "Distribution submitted successfully", Toast.LENGTH_SHORT).show();

                // Navigate to confirmation screen
                Intent intent = new Intent(NewDistribution.this, DistributionConfirmation.class);
                intent.putExtra("TRANSACTION_ID", (int) transactionId);
                intent.putExtra("CUSTOMER_ID", customerId);
                intent.putExtra("RC_NUMBER", rationCardNumber);
                intent.putExtra("CUSTOMER_NAME", customerName);
                intent.putExtra("FAMILY_COUNT", familyMembers);
                intent.putExtra("CATEGORY", category);
                intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
                startActivity(intent);
                finish();
            } else {
                Toast.makeText(this, "Some items could not be added", Toast.LENGTH_SHORT).show();
            }

        } catch (Exception e) {
            Log.e(TAG, "Error submitting distribution: " + e.getMessage(), e);
            Toast.makeText(this, "Error: " + e.getMessage(), Toast.LENGTH_LONG).show();
        }
    }

    private boolean validateQuantities() {
        try {
            boolean hasValidItem = false;

            for (DistributionItemView itemView : distributionItemViews) {
                String qtyStr = itemView.quantityEditText.getText().toString().trim();

                if (!qtyStr.isEmpty()) {
                    try {
                        double quantity = Double.parseDouble(qtyStr);
                        if (quantity > 0) {
                            hasValidItem = true;
                        } else if (quantity < 0) {
                            Toast.makeText(this, "Quantity cannot be negative for " +
                                    itemView.rationName, Toast.LENGTH_SHORT).show();
                            return false;
                        }
                    } catch (NumberFormatException e) {
                        Toast.makeText(this, "Invalid quantity for " + itemView.rationName,
                                Toast.LENGTH_SHORT).show();
                        return false;
                    }
                }
            }

            if (!hasValidItem) {
                Toast.makeText(this, "Please enter at least one item quantity",
                        Toast.LENGTH_SHORT).show();
                return false;
            }

            return true;

        } catch (Exception e) {
            Log.e(TAG, "Error validating quantities: " + e.getMessage(), e);
            return false;
        }
    }

    private double getRationPrice(int rationId) {
        double price = 0.0;
        Cursor cursor = null;
        try {
            cursor = dbHandler.getRationById(rationId);
            if (cursor != null && cursor.moveToFirst()) {
                int priceIndex = cursor.getColumnIndex(DBHandler.rationPrice);
                if (priceIndex != -1) {
                    price = cursor.getDouble(priceIndex);
                }
            }
        } catch (Exception e) {
            Log.e(TAG, "Error getting ration price: " + e.getMessage(), e);
        } finally {
            if (cursor != null) {
                cursor.close();
            }
        }
        return price;
    }

    private void updateStock(int rationId, double soldQuantity, String month, String year) {
        try {
            // Get current stock
            Cursor stockCursor = dbHandler.getStock(rationId, month, year);

            double currentOpening = 0;
            double currentReceived = 0;
            double currentSold = 0;
            double currentAvailable = 0;

            if (stockCursor != null && stockCursor.moveToFirst()) {
                int openingIndex = stockCursor.getColumnIndex(DBHandler.openingStock);
                int receivedIndex = stockCursor.getColumnIndex(DBHandler.receivedStock);
                int soldIndex = stockCursor.getColumnIndex(DBHandler.sold_stock);
                int availableIndex = stockCursor.getColumnIndex(DBHandler.availableStock);

                currentOpening = openingIndex != -1 ? stockCursor.getDouble(openingIndex) : 0;
                currentReceived = receivedIndex != -1 ? stockCursor.getDouble(receivedIndex) : 0;
                currentSold = soldIndex != -1 ? stockCursor.getDouble(soldIndex) : 0;
                currentAvailable = availableIndex != -1 ? stockCursor.getDouble(availableIndex) : 0;

                stockCursor.close();
            }

            // Update stock
            double newSold = currentSold + soldQuantity;
            double newAvailable = currentAvailable - soldQuantity;

            dbHandler.addOrUpdateStock(
                    rationId,
                    currentOpening,
                    currentReceived,
                    newSold,
                    newAvailable,
                    month,
                    year
            );

            Log.d(TAG, "Stock updated for ration ID: " + rationId);

        } catch (Exception e) {
            Log.e(TAG, "Error updating stock: " + e.getMessage(), e);
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (dbHandler != null) {
            dbHandler.close();
        }
    }

    // Inner class to hold distribution item view references
    private static class DistributionItemView {
        int rationId;
        String rationName;
        EditText quantityEditText;
        String unit;

        DistributionItemView(int rationId, String rationName, EditText quantityEditText, String unit) {
            this.rationId = rationId;
            this.rationName = rationName;
            this.quantityEditText = quantityEditText;
            this.unit = unit;
        }
    }



}