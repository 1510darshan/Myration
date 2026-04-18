package com.RKTech.myration;

import android.content.Intent;
import android.database.Cursor;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.RKTech.myration.Adapter.DistributionHistoryAdapter;
import com.RKTech.myration.Database.DBHandler;
import com.RKTech.myration.Models.DistributionHistoryItem;
import com.google.android.material.button.MaterialButton;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;

public class customer_profile extends AppCompatActivity {

    private static final String TAG = "CustomerProfile";

    // Views
    private ImageView btnBack, btnEdit;
    private TextView tvHeaderDate;
    private TextView tvRationCardNumber, tvCustomerName;
    private TextView tvFamilyMembers, tvCategoryType;
    private TextView tvPHH, tvRice, tvWheat;
    private RecyclerView recyclerViewHistory;
    private LinearLayout emptyHistoryState;
    private MaterialButton btnDistributeRation;

    // Database
    private DBHandler dbHandler;

    // Adapters
    private DistributionHistoryAdapter historyAdapter;

    // Data
    private String rationCardNumber;
    private String customerName;
    private int customerId, status;
    private int familyMembers;
    private String category;
    private String mobileNumber;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_customer_profile);

        // Initialize database
        dbHandler = new DBHandler(this);

        // Initialize views
        initializeViews();

        // Get data from intent
        getIntentData();

        // Setup listeners
        setupListeners();

        // Load customer data from database
        loadCustomerDataFromDB();

        // ✅ Setup RecyclerView ONCE in onCreate
        setupHistoryRecyclerView();
    }

    private void initializeViews() {
        try {
            btnBack = findViewById(R.id.btnBack);
            btnEdit = findViewById(R.id.btnEdit);
            tvHeaderDate = findViewById(R.id.tvHeaderDate);
            tvRationCardNumber = findViewById(R.id.tvRationCardNumber);
            tvCustomerName = findViewById(R.id.tvCustomerName);
            tvFamilyMembers = findViewById(R.id.tvFamilyMembers);
            tvCategoryType = findViewById(R.id.tvCategoryType);
            tvPHH = findViewById(R.id.tvPHH);
            tvRice = findViewById(R.id.tvRice);
            tvWheat = findViewById(R.id.tvWheat);
            recyclerViewHistory = findViewById(R.id.recyclerViewHistory);
            emptyHistoryState = findViewById(R.id.emptyHistoryState);
            btnDistributeRation = findViewById(R.id.btnDistributeRation);

            // Set current date
            if (tvHeaderDate != null) {
                SimpleDateFormat dateFormat = new SimpleDateFormat("d/M/yyyy", Locale.getDefault());
                tvHeaderDate.setText(dateFormat.format(new Date()));
            }
        } catch (Exception e) {
            Log.e(TAG, "Error in initializeViews: " + e.getMessage(), e);
            Toast.makeText(this, "Error initializing views", Toast.LENGTH_SHORT).show();
        }
    }

    private void getIntentData() {
        try {
            Intent intent = getIntent();
            if (intent != null) {
                rationCardNumber = intent.getStringExtra("RC_NUMBER");
                customerName = intent.getStringExtra("NAME");
                status = intent.getIntExtra("STATUS", 0);

                Log.d(TAG, "Received RC_NUMBER: " + rationCardNumber);
                Log.d(TAG, "Received NAME: " + customerName);

                // Show error if data is missing
                if (rationCardNumber == null || rationCardNumber.isEmpty()) {
                    Toast.makeText(this, "Error: No customer data received", Toast.LENGTH_SHORT).show();
                    finish();
                }
            }
        } catch (Exception e) {
            Log.e(TAG, "Error in getIntentData: " + e.getMessage(), e);
            Toast.makeText(this, "Error getting intent data", Toast.LENGTH_SHORT).show();
        }
    }

    private void loadCustomerDataFromDB() {
        if (rationCardNumber == null || rationCardNumber.isEmpty()) {
            Toast.makeText(this, "Invalid Ration Card Number", Toast.LENGTH_SHORT).show();
            return;
        }

        Cursor cursor = null;
        try {
            cursor = dbHandler.getCustomerByRC(rationCardNumber);

            if (cursor != null && cursor.moveToFirst()) {
                int idIndex = cursor.getColumnIndex(DBHandler.customerId);
                int nameIndex = cursor.getColumnIndex(DBHandler.customerName);
                int familyIndex = cursor.getColumnIndex(DBHandler.familyCount);
                int categoryIndex = cursor.getColumnIndex(DBHandler.category);
                int mobileIndex = cursor.getColumnIndex(DBHandler.mobileNumber);

                customerId = idIndex != -1 ? cursor.getInt(idIndex) : 0;
                customerName = nameIndex != -1 ? cursor.getString(nameIndex) : "N/A";
                familyMembers = familyIndex != -1 ? cursor.getInt(familyIndex) : 0;
                category = categoryIndex != -1 ? cursor.getString(categoryIndex) : "N/A";
                mobileNumber = mobileIndex != -1 ? cursor.getString(mobileIndex) : "";

                Log.d(TAG, "Customer loaded - ID: " + customerId + ", Name: " + customerName);

                displayCustomerData();

            } else {
                Toast.makeText(this, "Customer not found in database", Toast.LENGTH_SHORT).show();
                Log.e(TAG, "No customer found with RC: " + rationCardNumber);
            }
        } catch (Exception e) {
            Log.e(TAG, "Error loading customer data: " + e.getMessage(), e);
            Toast.makeText(this, "Error loading customer data: " + e.getMessage(),
                    Toast.LENGTH_SHORT).show();
        } finally {
            if (cursor != null) {
                cursor.close();
            }
        }
    }

    private void displayCustomerData() {
        try {
            if (tvRationCardNumber != null) {
                tvRationCardNumber.setText(rationCardNumber != null ? rationCardNumber : "N/A");
            }

            if (tvCustomerName != null) {
                tvCustomerName.setText(customerName != null ? customerName : "N/A");
            }

            if (tvFamilyMembers != null) {
                tvFamilyMembers.setText(String.valueOf(familyMembers));
            }

            if (tvCategoryType != null) {
                tvCategoryType.setText(category != null ? category : "N/A");
            }

            calculateAndDisplayRation();

            Log.d(TAG, "Customer data displayed successfully");
        } catch (Exception e) {
            Log.e(TAG, "Error in displayCustomerData: " + e.getMessage(), e);
            Toast.makeText(this, "Error displaying data", Toast.LENGTH_SHORT).show();
        }
    }

    private void calculateAndDisplayRation() {
        try {
            int ricePerPerson = 0;
            int wheatPerPerson = 0;
            boolean isPHH = false;

            if (category != null) {
                switch (category.toUpperCase()) {
                    case "PHH":
                    case "PRIORITY HOUSEHOLD":
                        ricePerPerson = 5;
                        wheatPerPerson = 0;
                        isPHH = true;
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

            int totalRice = ricePerPerson * familyMembers;
            int totalWheat = wheatPerPerson * familyMembers;

            if (tvPHH != null) {
                tvPHH.setText(isPHH ? "Yes" : "No");
            }

            if (tvRice != null) {
                tvRice.setText(totalRice + " kg");
            }

            if (tvWheat != null) {
                tvWheat.setText(totalWheat + " kg");
            }

            Log.d(TAG, "Ration calculated - Rice: " + totalRice + "kg, Wheat: " + totalWheat + "kg");
        } catch (Exception e) {
            Log.e(TAG, "Error in calculateAndDisplayRation: " + e.getMessage(), e);
        }
    }

    private void setupListeners() {
        try {
            if (btnBack != null) {
                btnBack.setOnClickListener(v -> finish());
            }

            if (btnEdit != null) {
                btnEdit.setOnClickListener(v -> {
                    Intent intent = new Intent(customer_profile.this, EditCustomer.class);
                    intent.putExtra("RC_NUMBER", rationCardNumber);
                    startActivityForResult(intent, 101);  // ✅ Use result code to refresh
                });
            }

            if (status == 1) {
                btnDistributeRation.setVisibility(View.GONE);
            } else if (btnDistributeRation != null) {
                btnDistributeRation.setOnClickListener(v -> {
                    Intent intent = new Intent(customer_profile.this, NewDistribution.class);
                    intent.putExtra("CUSTOMER_ID", customerId);
                    intent.putExtra("RC_NUMBER", rationCardNumber);
                    intent.putExtra("CUSTOMER_NAME", customerName);
                    intent.putExtra("FAMILY_COUNT", familyMembers);
                    intent.putExtra("CATEGORY", category);
                    startActivityForResult(intent, 102);  // ✅ Use result code to refresh
                });
            }
        } catch (Exception e) {
            Log.e(TAG, "Error in setupListeners: " + e.getMessage(), e);
        }
    }

    private void setupHistoryRecyclerView() {
        try {
            if (recyclerViewHistory != null) {
                recyclerViewHistory.setLayoutManager(new LinearLayoutManager(this));
                recyclerViewHistory.setNestedScrollingEnabled(false);

                // ✅ Clear existing adapter first
                recyclerViewHistory.setAdapter(null);

                // Load distribution history
                List<DistributionHistoryItem> historyList = loadDistributionHistory();


                if (historyList.isEmpty()) {
                    // Show empty state
                    recyclerViewHistory.setVisibility(View.GONE);
                    if (emptyHistoryState != null) {
                        emptyHistoryState.setVisibility(View.VISIBLE);
                    }
                } else {
                    // Show history list
                    recyclerViewHistory.setVisibility(View.VISIBLE);
                    if (emptyHistoryState != null) {
                        emptyHistoryState.setVisibility(View.GONE);
                    }

                    historyAdapter = new DistributionHistoryAdapter(this, historyList);
                    recyclerViewHistory.setAdapter(historyAdapter);

                }
            }
        } catch (Exception e) {
            Log.e(TAG, "Error in setupHistoryRecyclerView: " + e.getMessage(), e);
        }
    }

    private List<DistributionHistoryItem> loadDistributionHistory() {
        List<DistributionHistoryItem> history = new ArrayList<>();
        Cursor transactionCursor = null;

        try {
            if (customerId > 0) {

                transactionCursor = dbHandler.getCustomerTransactions(customerId);

                if (transactionCursor != null && transactionCursor.moveToFirst()) {
                    Log.d(TAG, "Found " + transactionCursor.getCount() + " transactions in cursor");

                    // ✅ Track processed transaction IDs to prevent duplicates
                    HashSet<Integer> processedTransIds = new HashSet<>();

                    do {
                        int transIdIndex = transactionCursor.getColumnIndex(DBHandler.transactionId);
                        int monthIndex = transactionCursor.getColumnIndex(DBHandler.transactionMonth);
                        int yearIndex = transactionCursor.getColumnIndex(DBHandler.transactionYear);
                        int operatorIndex = transactionCursor.getColumnIndex(DBHandler.Operator_name);
                        int dateIndex = transactionCursor.getColumnIndex(DBHandler.transactionDate);

                        int transId = transIdIndex != -1 ? transactionCursor.getInt(transIdIndex) : 0;

                        // ✅ SKIP if already processed (prevents duplicates)
                        if (processedTransIds.contains(transId)) {
                            Log.d(TAG, "Skipping duplicate transaction ID: " + transId);
                            continue;
                        }
                        processedTransIds.add(transId);

                        String month = monthIndex != -1 ? transactionCursor.getString(monthIndex) : "";
                        String year = yearIndex != -1 ? transactionCursor.getString(yearIndex) : "";
                        String operator = operatorIndex != -1 ? transactionCursor.getString(operatorIndex) : "";
                        String transDate = dateIndex != -1 ? transactionCursor.getString(dateIndex) : "";

                        String monthYear = dbHandler.getMonthName(month) + " " + year;
                        String distributionTime = extractTime(transDate);


                        // Get transaction items
                        Cursor itemsCursor = null;
                        try {
                            itemsCursor = dbHandler.getTransactionWithItems(transId);
                            List<DistributionHistoryAdapter.DistributedRationItem> distributedItems = new ArrayList<>();
                            double totalQty = 0;

                            if (itemsCursor != null && itemsCursor.moveToFirst()) {
                                do {
                                    int rationNameIndex = itemsCursor.getColumnIndex(DBHandler.rationName);
                                    int unitIndex = itemsCursor.getColumnIndex(DBHandler.rationUnit);
                                    int qtyIndex = itemsCursor.getColumnIndex(DBHandler.trans_item_quantity);

                                    String rationName = rationNameIndex != -1 ? itemsCursor.getString(rationNameIndex) : "";
                                    String unit = unitIndex != -1 ? itemsCursor.getString(unitIndex) : "kg";
                                    double qty = qtyIndex != -1 ? itemsCursor.getDouble(qtyIndex) : 0;
                                    totalQty += qty;

                                    distributedItems.add(new DistributionHistoryAdapter.DistributedRationItem(
                                            rationName,
                                            String.format(Locale.getDefault(), "%.0f", qty),
                                            unit
                                    ));

                                } while (itemsCursor.moveToNext());
                            }

                            String totalQuantity = String.format(Locale.getDefault(), "%.0f kg", totalQty);

                            history.add(new DistributionHistoryItem(
                                    monthYear,
                                    totalQuantity,
                                    operator,
                                    distributionTime,
                                    distributedItems
                            ));


                        } finally {
                            if (itemsCursor != null) {
                                itemsCursor.close();
                            }
                        }

                    } while (transactionCursor.moveToNext());

                }
            }
        } catch (Exception e) {
            Log.e(TAG, "Error loading distribution history: " + e.getMessage(), e);
        } finally {
            if (transactionCursor != null) {
                transactionCursor.close();
            }
        }

        return history;
    }

    private String extractTime(String dateTimeString) {
        try {
            if (dateTimeString != null && dateTimeString.contains(" ")) {
                String timePart = dateTimeString.split(" ")[1];
                String[] timeParts = timePart.split(":");
                int hour = Integer.parseInt(timeParts[0]);
                int minute = Integer.parseInt(timeParts[1]);

                String amPm = hour >= 12 ? "PM" : "AM";
                hour = hour % 12;
                if (hour == 0) hour = 12;

                return String.format(Locale.getDefault(), "%d:%02d %s", hour, minute, amPm);
            }
        } catch (Exception e) {
            Log.e(TAG, "Error extracting time: " + e.getMessage(), e);
        }
        return "";
    }

    // ✅ Handle results from edit or new distribution
    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        if (resultCode == RESULT_OK) {
            Log.d(TAG, "Activity result received, refreshing data");

            // Reload customer data
            loadCustomerDataFromDB();

            // Refresh history
            setupHistoryRecyclerView();
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        try {
            if (rationCardNumber != null) {
                loadCustomerDataFromDB();
                // ❌ DON'T call setupHistoryRecyclerView() here - it's already called in onCreate()
                // This was causing duplicates!
            }
        } catch (Exception e) {
            Log.e(TAG, "Error in onResume: " + e.getMessage(), e);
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