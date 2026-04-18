package com.RKTech.myration;

import com.RKTech.myration.Database.DBHandler;
import android.os.Bundle;
import android.util.Log;
import android.widget.ArrayAdapter;
import android.widget.ImageView;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class AddCustomer extends AppCompatActivity {

    // Views
    private ImageView btnBack;
    private TextView tvHeaderDate;
    private TextInputEditText etRationNumber, etCustomerName;
    private TextInputEditText etFamilyMembers, etMobileNumber;
    private Spinner spinnerCategory;
    private MaterialButton btnCancel, btnSaveCustomer;

    // Database
    private DBHandler dbHandler;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_customer);

        // Initialize database
        dbHandler = new DBHandler(this);

        // Initialize views
        initializeViews();

        // Setup listeners
        setupListeners();

        // Setup spinner
        setupCategorySpinner();
    }

    private void initializeViews() {
        btnBack = findViewById(R.id.btnBack);
        tvHeaderDate = findViewById(R.id.tvHeaderDate);
        etRationNumber = findViewById(R.id.etRationNumber);
        etCustomerName = findViewById(R.id.etCustomerName);
        etFamilyMembers = findViewById(R.id.etFamilyMembersCount);
        etMobileNumber = findViewById(R.id.etMobileNumber);
        spinnerCategory = findViewById(R.id.spinnerCategory);
        btnCancel = findViewById(R.id.btnCancel);
        btnSaveCustomer = findViewById(R.id.btnSaveCustomer);

        // Set current date
        SimpleDateFormat dateFormat = new SimpleDateFormat("MMMM yyyy", Locale.getDefault());
        tvHeaderDate.setText(dateFormat.format(new Date()));
    }

    private void setupListeners() {
        btnBack.setOnClickListener(v -> finish());
        btnCancel.setOnClickListener(v -> finish());
        btnSaveCustomer.setOnClickListener(v -> saveCustomer());
    }

    private void setupCategorySpinner() {
        ArrayAdapter<CharSequence> adapter = ArrayAdapter.createFromResource(
                this,
                R.array.category_options,
                R.layout.spinner_item  // Use custom layout instead of android default
        );
        adapter.setDropDownViewResource(R.layout.spinner_dropdown_item);  // Use custom dropdown layout
        spinnerCategory.setAdapter(adapter);

        // Set default selection to first item (index 0)
        spinnerCategory.setSelection(0);
    }

    private void saveCustomer() {
        // Get input values
        String rationNumber = etRationNumber.getText().toString().trim();
        String customerName = etCustomerName.getText().toString().trim();
        String familyMembers = etFamilyMembers.getText().toString().trim();
        String mobileNumber = etMobileNumber.getText().toString().trim();

        // Validate inputs
        if (rationNumber.isEmpty()) {
            etRationNumber.setError("Ration number is required");
            etRationNumber.requestFocus();
            return;
        }

        if (customerName.isEmpty()) {
            etCustomerName.setError("Customer name is required");
            etCustomerName.requestFocus();
            return;
        }

        if (familyMembers.isEmpty()) {
            etFamilyMembers.setError("Family members count is required");
            etFamilyMembers.requestFocus();
            return;
        }

        // Validate family members is a number
        int familyCount;
        try {
            familyCount = Integer.parseInt(familyMembers);
            if (familyCount <= 0) {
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
        if (!mobileNumber.isEmpty() && mobileNumber.length() != 10) {
            etMobileNumber.setError("Mobile number must be 10 digits");
            etMobileNumber.requestFocus();
            return;
        }

        // Get selected category - spinner selection is always valid since we set default
        String category = spinnerCategory.getSelectedItem().toString();

        // Extract category code (e.g., "PHH" from "PHH (Priority Household)")
        String categoryCode = extractCategoryCode(category);

        // Validate that we have a valid category code
        if (categoryCode.isEmpty()) {
            Toast.makeText(this, "Please select a category", Toast.LENGTH_SHORT).show();
            return;
        }

        // Save to database
        try {
            long result = dbHandler.addCustomer(
                    rationNumber,
                    customerName,
                    familyCount,
                    categoryCode,
                    mobileNumber
            );

            if (result > 0) {
                Toast.makeText(this,
                        "Customer added successfully!\n" + customerName + " - " + categoryCode,
                        Toast.LENGTH_LONG).show();


                // Close activity and return success
                setResult(RESULT_OK);
                finish();
            } else {
                Toast.makeText(this,
                        "Failed to add customer. RC number may already exist.",
                        Toast.LENGTH_LONG).show();
            }
        } catch (Exception e) {
            Log.e("AddCustomer", "Error saving customer: " + e.getMessage());
            Toast.makeText(this,
                    "Error: " + e.getMessage(),
                    Toast.LENGTH_LONG).show();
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