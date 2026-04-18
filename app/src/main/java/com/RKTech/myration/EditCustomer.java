package com.RKTech.myration;

import android.content.Intent;
import android.database.Cursor;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.util.Log;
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
import java.util.Date;
import java.util.Locale;

public class EditCustomer extends AppCompatActivity {

    private static final String TAG = "EditCustomer";

    // Views
    private ImageView btnBack;
    private TextView tvHeaderDate;
    private TextInputEditText etRCNumber, etCustomerName, etFamilyMembers, etMobileNumber;
    private Spinner spinnerCategory;
    private MaterialButton btnCancel, btnUpdateDetails;

    // Database
    private DBHandler dbHandler;

    // Data
    private int customerId;
    private String rcNumber;
    private String originalName;
    private int originalFamilyCount;
    private String originalCategory;
    private String originalMobile;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_edit_customer);

        // Initialize database
        dbHandler = new DBHandler(this);

        // Get data from intent
        getDataFromIntent();

        // Initialize views
        initializeViews();

        // Setup listeners
        setupListeners();

        // Setup spinner
        setupCategorySpinner();

        // Load customer data
        loadCustomerData();
    }



    private void getDataFromIntent() {
        rcNumber = getIntent().getStringExtra("RC_NUMBER");

        if (rcNumber == null || rcNumber.isEmpty()) {
            Toast.makeText(this, "Error: No RC number provided", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        Log.d(TAG, "Editing customer with RC: " + rcNumber);
    }

    private void initializeViews() {
        btnBack = findViewById(R.id.btnBack);
        tvHeaderDate = findViewById(R.id.tvHeaderDate);
        etRCNumber = findViewById(R.id.etRCNumber);
        etCustomerName = findViewById(R.id.etCustomerName);
        etFamilyMembers = findViewById(R.id.etFamilyMembersCount);
        etMobileNumber = findViewById(R.id.etMobileNumber);
        spinnerCategory = findViewById(R.id.spinnerCategory);
        btnCancel = findViewById(R.id.btnCancel);
        btnUpdateDetails = findViewById(R.id.btnUpdateDetails);

        // Set current date
        SimpleDateFormat dateFormat = new SimpleDateFormat("MMMM yyyy", Locale.getDefault());
        tvHeaderDate.setText(dateFormat.format(new Date()));

        // RC Number should be read-only
        etRCNumber.setEnabled(false);
        etRCNumber.setFocusable(false);
    }

    private void setupListeners() {
        btnBack.setOnClickListener(v -> finish());

        btnCancel.setOnClickListener(v -> finish());

        btnUpdateDetails.setOnClickListener(v -> updateCustomer());
    }

    private void setupCategorySpinner() {
        ArrayAdapter<CharSequence> adapter = ArrayAdapter.createFromResource(
                this,
                R.array.category_options,
                android.R.layout.simple_spinner_item
        );
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerCategory.setAdapter(adapter);
    }

    private void loadCustomerData() {
        try {
            Log.d(TAG, "Loading customer with RC: " + rcNumber);

            // ✅ Pass RC number directly - no conversion needed!
            Cursor cursor = dbHandler.getCustomerByRC(rcNumber);

            if (cursor != null && cursor.moveToFirst()) {
                // Get column indices
                int customerIdIndex = cursor.getColumnIndex(DBHandler.customerId);
                int nameIndex = cursor.getColumnIndex(DBHandler.customerName);
                int familyCountIndex = cursor.getColumnIndex(DBHandler.familyCount);
                int categoryIndex = cursor.getColumnIndex(DBHandler.category);
                int mobileIndex = cursor.getColumnIndex(DBHandler.mobileNumber);

                // Extract data
                customerId = customerIdIndex != -1 ? cursor.getInt(customerIdIndex) : 0;
                originalName = nameIndex != -1 ? cursor.getString(nameIndex) : "";
                originalFamilyCount = familyCountIndex != -1 ? cursor.getInt(familyCountIndex) : 0;
                originalCategory = categoryIndex != -1 ? cursor.getString(categoryIndex) : "";
                originalMobile = mobileIndex != -1 ? cursor.getString(mobileIndex) : "";

                cursor.close();

                // Set data to views
                etRCNumber.setText(rcNumber);
                etCustomerName.setText(originalName);
                etFamilyMembers.setText(String.valueOf(originalFamilyCount));
                etMobileNumber.setText(originalMobile);

                // Set category spinner
                setCategorySpinner(originalCategory);

                Log.d(TAG, "Successfully loaded: " + originalName + " (Customer ID: " + customerId + ")");

            } else {
                Log.e(TAG, "Customer not found with RC: " + rcNumber);
                Toast.makeText(this, "Customer not found", Toast.LENGTH_SHORT).show();
                finish();
            }

        } catch (Exception e) {
            Log.e(TAG, "Error loading customer: " + e.getMessage(), e);
            e.printStackTrace();
            Toast.makeText(this, "Error loading customer data", Toast.LENGTH_SHORT).show();
            finish();
        }
    }



    private void setCategorySpinner(String category) {
        // Get the category options array
        String[] categories = getResources().getStringArray(R.array.category_options);

        // Find the position of the current category
        for (int i = 0; i < categories.length; i++) {
            if (categories[i].startsWith(category)) {
                spinnerCategory.setSelection(i);
                break;
            }
        }
    }

    private void updateCustomer() {
        try {
            // Get input values
            String updatedName = etCustomerName.getText().toString().trim();
            String updatedFamilyStr = etFamilyMembers.getText().toString().trim();
            String updatedMobile = etMobileNumber.getText().toString().trim();
            String selectedCategory = spinnerCategory.getSelectedItem().toString();

            // Validate inputs
            if (updatedName.isEmpty()) {
                etCustomerName.setError("Customer name is required");
                etCustomerName.requestFocus();
                return;
            }

            if (updatedFamilyStr.isEmpty()) {
                etFamilyMembers.setError("Family members count is required");
                etFamilyMembers.requestFocus();
                return;
            }

            // Validate family members is a number
            int updatedFamilyCount;
            try {
                updatedFamilyCount = Integer.parseInt(updatedFamilyStr);
                if (updatedFamilyCount <= 0) {
                    etFamilyMembers.setError("Family members must be greater than 0");
                    etFamilyMembers.requestFocus();
                    return;
                }
            } catch (NumberFormatException e) {
                etFamilyMembers.setError("Please enter a valid number");
                etFamilyMembers.requestFocus();
                return;
            }

            // Validate mobile number if provided
            if (!updatedMobile.isEmpty() && updatedMobile.length() != 10) {
                etMobileNumber.setError("Mobile number must be 10 digits");
                etMobileNumber.requestFocus();
                return;
            }

            // Extract category code
            String updatedCategory = extractCategoryCode(selectedCategory);

            // Check if anything changed
            if (updatedName.equals(originalName) &&
                    updatedFamilyCount == originalFamilyCount &&
                    updatedCategory.equals(originalCategory) &&
                    updatedMobile.equals(originalMobile)) {

                Toast.makeText(this, "No changes made", Toast.LENGTH_SHORT).show();
                finish();
                return;
            }

            // Update in database
            int result = dbHandler.updateCustomer(
                    customerId,
                    updatedName,
                    updatedFamilyCount,
                    updatedCategory,
                    updatedMobile
            );

            if (result > 0) {
                Toast.makeText(this,
                        "Customer updated successfully!\n" + updatedName,
                        Toast.LENGTH_LONG).show();

                Log.d(TAG, "Updated customer: " + updatedName);

                // Return success result
                setResult(RESULT_OK);
                finish();
            } else {
                Toast.makeText(this,
                        "Failed to update customer",
                        Toast.LENGTH_SHORT).show();
            }

        } catch (Exception e) {
            Log.e(TAG, "Error updating customer: " + e.getMessage(), e);
            Toast.makeText(this,
                    "Error: " + e.getMessage(),
                    Toast.LENGTH_SHORT).show();
        }
    }

    /**
     * Extract category code from full category text
     * E.g., "PHH (Priority Household)" -> "PHH"
     */
    private String extractCategoryCode(String fullCategory) {
        if (fullCategory == null || fullCategory.isEmpty()) {
            return "";
        }

        if (fullCategory.contains("(")) {
            return fullCategory.substring(0, fullCategory.indexOf("(")).trim();
        }
        return fullCategory.trim();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (dbHandler != null) {
            dbHandler.close();
        }
    }
}