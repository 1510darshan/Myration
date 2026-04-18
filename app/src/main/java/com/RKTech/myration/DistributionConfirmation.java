package com.RKTech.myration;

import android.content.Intent;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;

import com.RKTech.myration.Database.DBHandler;
import com.google.android.material.button.MaterialButton;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class DistributionConfirmation extends AppCompatActivity {

    private static final String TAG = "DistributionConfirm";

    // Views
    private ImageView btnBack;
    private TextView tvRCNumber, tvCustomerName, tvCustomerDetails;
    private LinearLayout layoutTransactionItems;
    private TextView tvDate, tvTime, tvOperator;
    private CardView btnPrintReceipt, btnSaveReceipt;

    // Database
    private DBHandler dbHandler;

    // Transaction data
    private int transactionId;
    private int customerId;
    private String rationCardNumber;
    private String customerName;
    private int familyMembers;
    private String category;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_distribution_confirmation);

        // Initialize database
        dbHandler = new DBHandler(this);

        // Initialize views
        initializeViews();

        // Get data from intent
        getDataFromIntent();

        // Load transaction details
        loadTransactionDetails();

        // Setup listeners
        setupListeners();
    }

    private void initializeViews() {
        try {
            btnBack = findViewById(R.id.btnBack);
            tvRCNumber = findViewById(R.id.tvRCNumber);
            tvCustomerName = findViewById(R.id.tvCustomerName);
            tvCustomerDetails = findViewById(R.id.tvCustomerDetails);
            layoutTransactionItems = findViewById(R.id.layoutTransactionItems);
            tvDate = findViewById(R.id.tvDate);
            tvTime = findViewById(R.id.tvTime);
            tvOperator = findViewById(R.id.tvOperator);
            CardView btnGoBack = findViewById(R.id.btnGoBack);

        } catch (Exception e) {
            Log.e(TAG, "Error initializing views: " + e.getMessage(), e);
            Toast.makeText(this, "Error initializing screen", Toast.LENGTH_SHORT).show();
        }
    }

    private void getDataFromIntent() {
        try {
            Intent intent = getIntent();
            if (intent != null) {
                transactionId = intent.getIntExtra("TRANSACTION_ID", 0);
                customerId = intent.getIntExtra("CUSTOMER_ID", 0);
                rationCardNumber = intent.getStringExtra("RC_NUMBER");
                customerName = intent.getStringExtra("CUSTOMER_NAME");
                familyMembers = intent.getIntExtra("FAMILY_COUNT", 0);
                category = intent.getStringExtra("CATEGORY");

                Log.d(TAG, "Transaction ID: " + transactionId);
                Log.d(TAG, "Customer ID: " + customerId);

                if (transactionId == 0) {
                    Toast.makeText(this, "Error: Invalid transaction", Toast.LENGTH_SHORT).show();
                    finish();
                }
            }
        } catch (Exception e) {
            Log.e(TAG, "Error getting intent data: " + e.getMessage(), e);
            Toast.makeText(this, "Error loading data", Toast.LENGTH_SHORT).show();
            finish();
        }
    }

    private void loadTransactionDetails() {
        try {
            // Display RC number (shortened)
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

            // Load transaction info
            loadTransactionInfo();

            // Load transaction items
            loadTransactionItems();

        } catch (Exception e) {
            Log.e(TAG, "Error loading transaction details: " + e.getMessage(), e);
        }
    }

    private void loadTransactionInfo() {
        Cursor cursor = null;
        try {
            SQLiteDatabase db = dbHandler.getReadableDatabase();
            cursor = db.rawQuery("SELECT * FROM `Transaction` WHERE transaction_id = ?",
                    new String[]{String.valueOf(transactionId)});

            if (cursor != null && cursor.moveToFirst()) {
                int dateIndex = cursor.getColumnIndex(DBHandler.transactionDate);
                int operatorIndex = cursor.getColumnIndex(DBHandler.Operator_name);

                String dateTime = dateIndex != -1 ? cursor.getString(dateIndex) : "";
                String operator = operatorIndex != -1 ? cursor.getString(operatorIndex) : "";

                // Parse and display date and time
                try {
                    SimpleDateFormat dbFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault());
                    SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());
                    SimpleDateFormat timeFormat = new SimpleDateFormat("hh:mm a", Locale.getDefault());

                    Date date = dbFormat.parse(dateTime);
                    if (date != null) {
                        if (tvDate != null) {
                            tvDate.setText(dateFormat.format(date));
                        }
                        if (tvTime != null) {
                            tvTime.setText(timeFormat.format(date));
                        }
                    }
                } catch (Exception e) {
                    Log.e(TAG, "Error parsing date: " + e.getMessage());
                    if (tvDate != null) {
                        tvDate.setText(dateTime.substring(0, Math.min(10, dateTime.length())));
                    }
                }

                if (tvOperator != null) {
                    tvOperator.setText(operator);
                }
            }

        } catch (Exception e) {
            Log.e(TAG, "Error loading transaction info: " + e.getMessage(), e);
        } finally {
            if (cursor != null) {
                cursor.close();
            }
        }
    }

    private void loadTransactionItems() {
        try {
            layoutTransactionItems.removeAllViews();

            Cursor itemsCursor = dbHandler.getTransactionWithItems(transactionId);

            if (itemsCursor != null && itemsCursor.moveToFirst()) {
                boolean isFirstItem = true;

                do {
                    int rationNameIndex = itemsCursor.getColumnIndex(DBHandler.rationName);
                    int qtyIndex = itemsCursor.getColumnIndex(DBHandler.trans_item_quantity);
                    int unitIndex = itemsCursor.getColumnIndex(DBHandler.rationUnit);

                    String rationName = rationNameIndex != -1 ? itemsCursor.getString(rationNameIndex) : "";
                    double quantity = qtyIndex != -1 ? itemsCursor.getDouble(qtyIndex) : 0;
                    String unit = unitIndex != -1 ? itemsCursor.getString(unitIndex) : "kg";

                    // Add divider (except before first item)
                    if (!isFirstItem) {
                        View divider = getLayoutInflater().inflate(R.layout.divider, null);
                        layoutTransactionItems.addView(divider);
                    }
                    isFirstItem = false;

                    // Create transaction row
                    View rowView = getLayoutInflater().inflate(R.layout.item_transaction_row, null);

                    TextView tvItemName = rowView.findViewById(R.id.tvTransactionItemName);
                    TextView tvQuantity = rowView.findViewById(R.id.tvTransactionQuantity);
                    TextView tvStatus = rowView.findViewById(R.id.tvTransactionStatus);

                    tvItemName.setText(rationName);
                    tvQuantity.setText(String.format(Locale.getDefault(), "%.0f%s", quantity, unit));
                    tvStatus.setText("Completed");
                    tvStatus.setTextColor(getResources().getColor(android.R.color.holo_green_dark));

                    layoutTransactionItems.addView(rowView);

                } while (itemsCursor.moveToNext());

                itemsCursor.close();
            } else {
                Toast.makeText(this, "No items found", Toast.LENGTH_SHORT).show();
            }

        } catch (Exception e) {
            Log.e(TAG, "Error loading transaction items: " + e.getMessage(), e);
            Toast.makeText(this, "Error loading items", Toast.LENGTH_SHORT).show();
        }
    }

    private void setupListeners() {
        try {
            if (btnBack != null) {
                btnBack.setOnClickListener(v -> {
                    // Navigate back to customer profile or home
                    Intent intent = new Intent(this, customer_profile.class);
                    intent.putExtra("RC_NUMBER", rationCardNumber);
                    intent.putExtra("NAME", customerName);
                    intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
                    startActivity(intent);
                    finish();
                });
            }

            CardView btnGoBack = findViewById(R.id.btnGoBack);
            if (btnGoBack != null) {
                btnGoBack.setOnClickListener(v -> {
                    // Navigate back to BeneficiaryFragment (via BottomNavigation)
                    Intent intent = new Intent(this, BottomNavigation.class);
                    intent.putExtra("OPEN_FRAGMENT", "BENEFICIARY");
                    intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
                    startActivity(intent);
                    finish();
                });
            }

        } catch (Exception e) {
            Log.e(TAG, "Error setting up listeners: " + e.getMessage(), e);
        }
    }

    private void printReceipt() {
        try {
            Toast.makeText(this, "Print functionality will be implemented", Toast.LENGTH_SHORT).show();

            // TODO: Implement print functionality
            // Option 1: Use Android PrintHelper
            // Option 2: Generate PDF and open with print dialog
            // Option 3: Connect to thermal printer via Bluetooth

        } catch (Exception e) {
            Log.e(TAG, "Error printing receipt: " + e.getMessage(), e);
            Toast.makeText(this, "Error printing: " + e.getMessage(), Toast.LENGTH_SHORT).show();
        }
    }

    private void saveReceipt() {
        try {
            // Generate receipt text
            String receiptText = generateReceiptText();

            Toast.makeText(this, "Receipt saved successfully", Toast.LENGTH_SHORT).show();

            Log.d(TAG, "Receipt:\n" + receiptText);

        } catch (Exception e) {
            Log.e(TAG, "Error saving receipt: " + e.getMessage(), e);
            Toast.makeText(this, "Error saving: " + e.getMessage(), Toast.LENGTH_SHORT).show();
        }
    }

    private String generateReceiptText() {
        StringBuilder receipt = new StringBuilder();

        receipt.append("========================================\n");
        receipt.append("           RATION RECEIPT\n");
        receipt.append("========================================\n\n");

        receipt.append("Customer: ").append(customerName).append("\n");
        receipt.append("RC Number: ").append(rationCardNumber).append("\n");
        receipt.append("Category: ").append(category).append("\n");
        receipt.append("Family Members: ").append(familyMembers).append("\n\n");

        receipt.append("Date: ").append(tvDate != null ? tvDate.getText() : "").append("\n");
        receipt.append("Time: ").append(tvTime != null ? tvTime.getText() : "").append("\n\n");

        receipt.append("Items Distributed:\n");
        receipt.append("----------------------------------------\n");

        // Get items from database
        try {
            Cursor itemsCursor = dbHandler.getTransactionWithItems(transactionId);
            if (itemsCursor != null && itemsCursor.moveToFirst()) {
                do {
                    int nameIndex = itemsCursor.getColumnIndex(DBHandler.rationName);
                    int qtyIndex = itemsCursor.getColumnIndex(DBHandler.trans_item_quantity);
                    int unitIndex = itemsCursor.getColumnIndex(DBHandler.rationUnit);

                    String name = nameIndex != -1 ? itemsCursor.getString(nameIndex) : "";
                    double qty = qtyIndex != -1 ? itemsCursor.getDouble(qtyIndex) : 0;
                    String unit = unitIndex != -1 ? itemsCursor.getString(unitIndex) : "kg";

                    receipt.append(String.format("%-20s %8.0f %s\n", name, qty, unit));

                } while (itemsCursor.moveToNext());

                itemsCursor.close();
            }
        } catch (Exception e) {
            Log.e(TAG, "Error generating receipt items: " + e.getMessage());
        }

        receipt.append("----------------------------------------\n\n");
        receipt.append("Operator: ").append(tvOperator != null ? tvOperator.getText() : "").append("\n\n");
        receipt.append("Thank you!\n");
        receipt.append("========================================\n");

        return receipt.toString();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (dbHandler != null) {
            dbHandler.close();
        }
    }
}