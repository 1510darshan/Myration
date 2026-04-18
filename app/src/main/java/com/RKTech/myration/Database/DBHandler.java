package com.RKTech.myration.Database;
import com.RKTech.myration.Models.TransactionHelperModel;
import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import android.util.Log;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class DBHandler extends SQLiteOpenHelper {

    public static final String DB_NAME = "MyRation.db";
    public static final int DB_VERSION = 1;

    //    ================ Customer Table ======================
    public static final String Customer_TABLE_NAME = "Customer";
    public static final String customerId = "customer_id";
    public static final String rcNumber = "RC_NUMBER";
    public static final String customerName = "CUSTOMER_NAME";
    public static final String familyCount = "FAMILY_COUNT";
    public static final String category = "CATEGORY";
    public static final String mobileNumber = "MOBILE_NUMBER";
    public static final String createdAt = "CREATED_AT";
    public static final String updatedAt = "UPDATED_AT";

    //    ================ Transaction Table ======================
    // NOTE: Transaction is a reserved keyword in SQL, so we use backticks
    public static final String Transaction_TABLE_NAME = "`Transaction`";
    public static final String transactionId = "transaction_id";
    public static final String trans_customerId = "customer_id";
    public static final String transactionDate = "transaction_date";
    public static final String transactionMonth = "transaction_month";
    public static final String transactionYear = "transaction_year";
    public static final String Operator_name = "Operator_name";
    public static final String Remarks = "Remarks";

    //    ================ Ration Table ======================
    public static final String RATION_TABLE_NAME = "Ration";
    public static final String rationId = "ration_id";
    public static final String rationName = "ration_name";
    public static final String rationUnit = "ration_unit";
    public static final String rationPrice = "ration_price";

    //    ================ Stock Table ======================
    public static final String STOCK_TABLE_NAME = "Stock";
    public static final String stockId = "stock_id";
    public static final String stock_rationId = "ration_id";
    public static final String openingStock = "opening_stock";
    public static final String receivedStock = "received_stock";
    public static final String sold_stock = "sold_stock";
    public static final String availableStock = "available_stock";
    public static final String month = "month";
    public static final String year = "year";

    //    ================ Transaction Item Table ======================
    public static final String Transaction_Item_TABLE_NAME = "Transaction_Item";
    public static final String transaction_itemId = "transaction_item_id";
    public static final String trans_item_transactionId = "transaction_id";
    public static final String trans_item_rationId = "ration_id";
    public static final String trans_item_quantity = "quantity";
    public static final String trans_item_price = "price";
    public static final String trans_item_total = "total";

    public DBHandler(Context context) {
        super(context, DB_NAME, null, DB_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        // Create Customer Table
        String createCustomerTable = "CREATE TABLE " + Customer_TABLE_NAME + " ("
                + customerId + " INTEGER PRIMARY KEY AUTOINCREMENT, "
                + rcNumber + " TEXT UNIQUE NOT NULL, "
                + customerName + " TEXT NOT NULL, "
                + familyCount + " INTEGER NOT NULL, "
                + category + " TEXT NOT NULL, "
                + mobileNumber + " TEXT, "
                + createdAt + " TEXT NOT NULL, "
                + updatedAt + " TEXT NOT NULL"
                + ")";
        db.execSQL(createCustomerTable);

        // Create Transaction Table (with backticks because Transaction is reserved keyword)
        String createTransactionTable = "CREATE TABLE " + Transaction_TABLE_NAME + " ("
                + transactionId + " INTEGER PRIMARY KEY AUTOINCREMENT, "
                + trans_customerId + " INTEGER NOT NULL, "
                + transactionDate + " TEXT NOT NULL, "
                + transactionMonth + " TEXT NOT NULL, "
                + transactionYear + " TEXT NOT NULL, "
                + Operator_name + " TEXT NOT NULL, "
                + Remarks + " TEXT, "
                + "FOREIGN KEY(" + trans_customerId + ") REFERENCES "
                + Customer_TABLE_NAME + "(" + customerId + ")"
                + ")";
        db.execSQL(createTransactionTable);

        // Create Ration Table
        String createRationTable = "CREATE TABLE " + RATION_TABLE_NAME + " ("
                + rationId + " INTEGER PRIMARY KEY AUTOINCREMENT, "
                + rationName + " TEXT UNIQUE NOT NULL, "
                + rationUnit + " TEXT NOT NULL, "
                + rationPrice + " REAL NOT NULL DEFAULT 0"
                + ")";
        db.execSQL(createRationTable);

        // Create Stock Table
        String createStockTable = "CREATE TABLE " + STOCK_TABLE_NAME + " ("
                + stockId + " INTEGER PRIMARY KEY AUTOINCREMENT, "
                + stock_rationId + " INTEGER NOT NULL, "
                + openingStock + " REAL NOT NULL DEFAULT 0, "
                + receivedStock + " REAL NOT NULL DEFAULT 0, "
                + sold_stock + " REAL NOT NULL DEFAULT 0, "
                + availableStock + " REAL NOT NULL DEFAULT 0, "
                + month + " TEXT NOT NULL, "
                + year + " TEXT NOT NULL, "
                + "FOREIGN KEY(" + stock_rationId + ") REFERENCES "
                + RATION_TABLE_NAME + "(" + rationId + "), "
                + "UNIQUE(" + stock_rationId + ", " + month + ", " + year + ")"
                + ")";
        db.execSQL(createStockTable);

        // Create Transaction Item Table
        String createTransactionItemTable = "CREATE TABLE " + Transaction_Item_TABLE_NAME + " ("
                + transaction_itemId + " INTEGER PRIMARY KEY AUTOINCREMENT, "
                + trans_item_transactionId + " INTEGER NOT NULL, "
                + trans_item_rationId + " INTEGER NOT NULL, "
                + trans_item_quantity + " REAL NOT NULL, "
                + trans_item_price + " REAL NOT NULL, "
                + trans_item_total + " REAL NOT NULL, "
                + "FOREIGN KEY(" + trans_item_transactionId + ") REFERENCES "
                + Transaction_TABLE_NAME + "(" + transactionId + "), "
                + "FOREIGN KEY(" + trans_item_rationId + ") REFERENCES "
                + RATION_TABLE_NAME + "(" + rationId + ")"
                + ")";
        db.execSQL(createTransactionItemTable);

        // Insert default ration items
//        insertDefaultRationItems(db);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        // Drop older tables if exist
        db.execSQL("DROP TABLE IF EXISTS " + Transaction_Item_TABLE_NAME);
        db.execSQL("DROP TABLE IF EXISTS " + STOCK_TABLE_NAME);
        db.execSQL("DROP TABLE IF EXISTS " + Transaction_TABLE_NAME);
        db.execSQL("DROP TABLE IF EXISTS " + RATION_TABLE_NAME);
        db.execSQL("DROP TABLE IF EXISTS " + Customer_TABLE_NAME);

        // Create tables again
        onCreate(db);
    }



    // ==================== CUSTOMER CRUD OPERATIONS ====================

    // Add new customer
    public long addCustomer(String rc, String name, int familycount, String cat, String mobile) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();

        String timestamp = getCurrentTimestamp();

        values.put(rcNumber, rc);
        values.put(customerName, name);
        values.put(familyCount, familycount);
        values.put(category, cat);
        values.put(mobileNumber, mobile);
        values.put(createdAt, timestamp);
        values.put(updatedAt, timestamp);

        long result = db.insert(Customer_TABLE_NAME, null, values);
        db.close();
        return result;
    }

    // Update customer
    public int updateCustomer(int id, String name, int family, String cat, String mobile) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();

        values.put(customerName, name);
        values.put(familyCount, family);
        values.put(category, cat);
        values.put(mobileNumber, mobile);
        values.put(updatedAt, getCurrentTimestamp());

        int result = db.update(Customer_TABLE_NAME, values,
                customerId + " = ?", new String[]{String.valueOf(id)});
        db.close();
        return result;
    }

    // Delete customer
    public int deleteCustomer(int id) {
        SQLiteDatabase db = this.getWritableDatabase();
        int result = db.delete(Customer_TABLE_NAME, customerId + " = ?",
                new String[]{String.valueOf(id)});
        db.close();
        return result;
    }

    // Get all customers
    public Cursor getAllCustomers() {
        SQLiteDatabase db = this.getReadableDatabase();
        return db.rawQuery("SELECT * FROM " + Customer_TABLE_NAME +
                " ORDER BY " + customerName + " ASC", null);
    }


    // Get customer by ID
    public Cursor getCustomerById(int id) {
        SQLiteDatabase db = this.getReadableDatabase();
        return db.rawQuery("SELECT * FROM " + Customer_TABLE_NAME +
                " WHERE " + customerId + " = ?", new String[]{String.valueOf(id)});
    }

    // Get customer by RC Number
    public Cursor getCustomerByRC(String rc) {
        SQLiteDatabase db = this.getReadableDatabase();
        return db.rawQuery("SELECT * FROM " + Customer_TABLE_NAME +
                " WHERE " + rcNumber + " = ?", new String[]{rc});
    }

    // Search customers
    public Cursor searchCustomers(String query) {
        SQLiteDatabase db = this.getReadableDatabase();
        return db.rawQuery("SELECT * FROM " + Customer_TABLE_NAME +
                        " WHERE " + customerName + " LIKE ? OR " + rcNumber + " LIKE ? " +
                        "ORDER BY " + customerName + " ASC",
                new String[]{"%" + query + "%", "%" + query + "%"});
    }

    // check status of Transaction in current month
    public int getTransactionStatus(int custId) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT * FROM " + Transaction_TABLE_NAME +
                        " WHERE " + trans_customerId + " = ? AND " + transactionMonth + " = ? AND "
                        + transactionYear + " = ?",
                new String[]{String.valueOf(custId), getCurrentMonth(), getCurrentYear()});

        int status = 0;
        if (cursor.moveToFirst()) {
            status = 1;
        }
        cursor.close();
        db.close();
        return status;
    }


    // ==================== RATION CRUD OPERATIONS ====================

    // Get all ration items
    public Cursor getAllRationItems() {
        SQLiteDatabase db = this.getReadableDatabase();
        return db.rawQuery("SELECT * FROM " + RATION_TABLE_NAME +
                " ORDER BY " + rationName + " ASC", null);
    }

    // Get ration by ID
    public Cursor getRationById(int id) {
        SQLiteDatabase db = this.getReadableDatabase();
        return db.rawQuery("SELECT * FROM " + RATION_TABLE_NAME +
                " WHERE " + rationId + " = ?", new String[]{String.valueOf(id)});
    }

    // Add to DBHandler.java
    public Cursor getRationItemByName(String name) {
        SQLiteDatabase db = this.getReadableDatabase();
        return db.rawQuery("SELECT * FROM " + RATION_TABLE_NAME +
                " WHERE " + rationName + " = ?", new String[]{name});
    }





    // ==================== RATION CRUD OPERATIONS - ADD THIS TO DBHandler.java ====================

    // Add new ration item
    public long addRationItem(String name, String unit, double price) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();

        values.put(rationName, name);
        values.put(rationUnit, unit);
        values.put(rationPrice, price);

        long result = db.insert(RATION_TABLE_NAME, null, values);
        db.close();
        return result;
    }

    // Update ration item
    public int updateRationItem(int id, String name, String unit, double price) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();

        values.put(rationName, name);
        values.put(rationUnit, unit);
        values.put(rationPrice, price);

        int result = db.update(RATION_TABLE_NAME, values,
                rationId + " = ?", new String[]{String.valueOf(id)});
        db.close();
        return result;
    }

    // Delete ration item
    public int deleteRationItem(int id) {
        SQLiteDatabase db = this.getWritableDatabase();
        int result = db.delete(RATION_TABLE_NAME, rationId + " = ?",
                new String[]{String.valueOf(id)});
        db.close();
        return result;
    }



    // ==================== STOCK CRUD OPERATIONS ====================

    // Add or update stock
    public long addOrUpdateStock(int rationItemId, double opening, double received,
                                 double sold, double available, String mon, String yr) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();

        values.put(stock_rationId, rationItemId);
        values.put(openingStock, opening);
        values.put(receivedStock, received);
        values.put(sold_stock, sold);
        values.put(availableStock, available);
        values.put(month, mon);
        values.put(year, yr);

        // Try to update first
        int rowsAffected = db.update(STOCK_TABLE_NAME, values,
                stock_rationId + " = ? AND " + month + " = ? AND " + year + " = ?",
                new String[]{String.valueOf(rationItemId), mon, yr});

        long result;
        if (rowsAffected == 0) {
            // If no rows updated, insert new
            result = db.insert(STOCK_TABLE_NAME, null, values);
        } else {
            result = rowsAffected;
        }

        db.close();
        return result;
    }

    // Get stock for a specific item and month/year
    public Cursor getStock(int rationItemId, String mon, String yr) {
        SQLiteDatabase db = this.getReadableDatabase();
        return db.rawQuery("SELECT * FROM " + STOCK_TABLE_NAME +
                        " WHERE " + stock_rationId + " = ? AND " + month + " = ? AND " + year + " = ?",
                new String[]{String.valueOf(rationItemId), mon, yr});
    }

    // Get all stocks for current month
    public Cursor getCurrentMonthStock() {
        SimpleDateFormat monthFormat = new SimpleDateFormat("MM", Locale.getDefault());
        SimpleDateFormat yearFormat = new SimpleDateFormat("yyyy", Locale.getDefault());
        String currentMonth = monthFormat.format(new Date());
        String currentYear = yearFormat.format(new Date());

        SQLiteDatabase db = this.getReadableDatabase();
        return db.rawQuery("SELECT s.*, r." + rationName + ", r." + rationUnit +
                        " FROM " + STOCK_TABLE_NAME + " s " +
                        "INNER JOIN " + RATION_TABLE_NAME + " r ON s." + stock_rationId + " = r." + rationId +
                        " WHERE s." + month + " = ? AND s." + year + " = ?",
                new String[]{currentMonth, currentYear});
    }



    // ==================== ENHANCED STOCK OPERATIONS ====================

    /**
     * Updates stock after distribution to customer
     * Decrements available stock and increments sold stock
     */
    public boolean updateStockAfterDistribution(int rationItemId, double distributedQuantity,
                                                String mon, String yr) {
        SQLiteDatabase db = this.getWritableDatabase();

        try {
            // Get current stock
            Cursor cursor = getStock(rationItemId, mon, yr);

            if (cursor != null && cursor.moveToFirst()) {
                int availableIndex = cursor.getColumnIndex(availableStock);
                int soldIndex = cursor.getColumnIndex(sold_stock);
                int openingIndex = cursor.getColumnIndex(openingStock);
                int receivedIndex = cursor.getColumnIndex(receivedStock);

                double currentAvailable = availableIndex != -1 ? cursor.getDouble(availableIndex) : 0;
                double currentSold = soldIndex != -1 ? cursor.getDouble(soldIndex) : 0;
                double opening = openingIndex != -1 ? cursor.getDouble(openingIndex) : 0;
                double received = receivedIndex != -1 ? cursor.getDouble(receivedIndex) : 0;

                cursor.close();

                // Check if enough stock available
                if (currentAvailable < distributedQuantity) {
                    Log.e("DBHandler", "Insufficient stock for distribution");
                    db.close();
                    return false;
                }

                // Calculate new values
                double newAvailable = currentAvailable - distributedQuantity;
                double newSold = currentSold + distributedQuantity;

                // Update stock
                ContentValues values = new ContentValues();
                values.put(stock_rationId, rationItemId);
                values.put(openingStock, opening);
                values.put(receivedStock, received);
                values.put(sold_stock, newSold);
                values.put(availableStock, newAvailable);
                values.put(month, mon);
                values.put(year, yr);

                int rowsAffected = db.update(STOCK_TABLE_NAME, values,
                        stock_rationId + " = ? AND " + month + " = ? AND " + year + " = ?",
                        new String[]{String.valueOf(rationItemId), mon, yr});

                db.close();

                Log.d("DBHandler", "Stock updated after distribution - Available: " + newAvailable +
                        ", Sold: " + newSold);

                return rowsAffected > 0;

            } else {
                // No stock entry exists - create new one with negative available
                // This should ideally not happen, but handle gracefully
                Log.e("DBHandler", "No stock entry found for distribution");
                if (cursor != null) cursor.close();
                db.close();
                return false;
            }

        } catch (Exception e) {
            Log.e("DBHandler", "Error updating stock after distribution: " + e.getMessage(), e);
            db.close();
            return false;
        }
    }

    /**
     * Complete transaction with automatic stock update
     * Creates transaction, adds items, and updates stock for each item
     */
    public long addTransactionWithStockUpdate(int custId, String date, String mon, String yr,
                                              String operator, String remarks,
                                              List<TransactionHelperModel> items) {
        SQLiteDatabase db = this.getWritableDatabase();
        long transactionId = -1;

        try {
            // Start transaction for atomic operation
            db.beginTransaction();

            // 1. Create transaction
            ContentValues transValues = new ContentValues();
            transValues.put(trans_customerId, custId);
            transValues.put(transactionDate, date);
            transValues.put(transactionMonth, mon);
            transValues.put(transactionYear, yr);
            transValues.put(Operator_name, operator);
            transValues.put(Remarks, remarks);

            transactionId = db.insert(Transaction_TABLE_NAME, null, transValues);

            if (transactionId == -1) {
                throw new Exception("Failed to create transaction");
            }

            // 2. Add transaction items and update stock for each
            for (TransactionHelperModel item : items) {
                // Add transaction item
                ContentValues itemValues = new ContentValues();
                itemValues.put(trans_item_transactionId, transactionId);
                itemValues.put(trans_item_rationId, item.rationId);
                itemValues.put(trans_item_quantity, item.quantity);
                itemValues.put(trans_item_price, item.price);
                itemValues.put(trans_item_total, item.total);

                long itemResult = db.insert(Transaction_Item_TABLE_NAME, null, itemValues);

                if (itemResult == -1) {
                    throw new Exception("Failed to add transaction item");
                }

                // 3. Update stock - decrement available, increment sold
                Cursor stockCursor = db.rawQuery("SELECT * FROM " + STOCK_TABLE_NAME +
                                " WHERE " + stock_rationId + " = ? AND " + month + " = ? AND " + year + " = ?",
                        new String[]{String.valueOf(item.rationId), mon, yr});

                if (stockCursor != null && stockCursor.moveToFirst()) {
                    int availableIndex = stockCursor.getColumnIndex(availableStock);
                    int soldIndex = stockCursor.getColumnIndex(sold_stock);
                    int openingIndex = stockCursor.getColumnIndex(openingStock);
                    int receivedIndex = stockCursor.getColumnIndex(receivedStock);

                    double currentAvailable = availableIndex != -1 ? stockCursor.getDouble(availableIndex) : 0;
                    double currentSold = soldIndex != -1 ? stockCursor.getDouble(soldIndex) : 0;
                    double opening = openingIndex != -1 ? stockCursor.getDouble(openingIndex) : 0;
                    double received = receivedIndex != -1 ? stockCursor.getDouble(receivedIndex) : 0;

                    stockCursor.close();

                    // Check sufficient stock
                    if (currentAvailable < item.quantity) {
                        throw new Exception("Insufficient stock for item ID: " + item.rationId);
                    }

                    // Update stock
                    double newAvailable = currentAvailable - item.quantity;
                    double newSold = currentSold + item.quantity;

                    ContentValues stockValues = new ContentValues();
                    stockValues.put(stock_rationId, item.rationId);
                    stockValues.put(openingStock, opening);
                    stockValues.put(receivedStock, received);
                    stockValues.put(sold_stock, newSold);
                    stockValues.put(availableStock, newAvailable);
                    stockValues.put(month, mon);
                    stockValues.put(year, yr);

                    int stockUpdate = db.update(STOCK_TABLE_NAME, stockValues,
                            stock_rationId + " = ? AND " + month + " = ? AND " + year + " = ?",
                            new String[]{String.valueOf(item.rationId), mon, yr});

                    if (stockUpdate == 0) {
                        throw new Exception("Failed to update stock for item ID: " + item.rationId);
                    }

                    Log.d("DBHandler", "Stock updated - Item: " + item.rationId +
                            ", Sold: " + newSold + ", Available: " + newAvailable);

                } else {
                    if (stockCursor != null) stockCursor.close();
                    throw new Exception("No stock entry found for item ID: " + item.rationId);
                }
            }

            // All operations successful - commit
            db.setTransactionSuccessful();
            Log.d("DBHandler", "Transaction completed with stock updates - ID: " + transactionId);

        } catch (Exception e) {
            Log.e("DBHandler", "Error in transaction with stock update: " + e.getMessage(), e);
            transactionId = -1;
        } finally {
            db.endTransaction();
            db.close();
        }

        return transactionId;
    }

    /**
     * Check if sufficient stock is available for distribution
     */
    public boolean checkStockAvailability(int rationItemId, double quantity, String mon, String yr) {
        Cursor cursor = getStock(rationItemId, mon, yr);

        if (cursor != null && cursor.moveToFirst()) {
            int availableIndex = cursor.getColumnIndex(availableStock);
            double currentAvailable = availableIndex != -1 ? cursor.getDouble(availableIndex) : 0;
            cursor.close();

            return currentAvailable >= quantity;
        }

        if (cursor != null) cursor.close();
        return false;
    }

    /**
     * Get available stock for a specific item
     */
    public double getAvailableStock(int rationItemId, String mon, String yr) {
        Cursor cursor = getStock(rationItemId, mon, yr);

        if (cursor != null && cursor.moveToFirst()) {
            int availableIndex = cursor.getColumnIndex(availableStock);
            double available = availableIndex != -1 ? cursor.getDouble(availableIndex) : 0;
            cursor.close();
            return available;
        }

        if (cursor != null) cursor.close();
        return 0;
    }




    // ==================== TRANSACTION CRUD OPERATIONS ====================

    // Add new transaction
    public long addTransaction(int custId, String date, String mon, String yr,
                               String operator, String remarks) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();

        values.put(trans_customerId, custId);
        values.put(transactionDate, date);
        values.put(transactionMonth, mon);
        values.put(transactionYear, yr);
        values.put(Operator_name, operator);
        values.put(Remarks, remarks);

        long result = db.insert(Transaction_TABLE_NAME, null, values);
        db.close();
        return result;
    }


    // Get Today's Stock Transaction Details
// Get Today's Distributed Quantity per Ration
    // ==================== FIXED getTodaysTransaction() METHOD ====================
// Replace the existing method in DBHandler.java with this:

    /**
     * Get today's distributed quantities per ration item
     * Returns all items distributed today with their total quantities
     */
    public Cursor getTodaysTransaction() {
        SQLiteDatabase db = this.getReadableDatabase();

        // Get today's date in the same format as stored in database
        SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());
        String todayDate = dateFormat.format(new Date());

        Log.d("DBHandler", "Getting transactions for date: " + todayDate);

        String query =
                "SELECT " +
                        "R." + rationName + " AS RationName, " +
                        "SUM(TI." + trans_item_quantity + ") AS TodaysDistributedQuantity " +
                        "FROM " + Transaction_Item_TABLE_NAME + " TI " +
                        "INNER JOIN " + RATION_TABLE_NAME + " R " +
                        "ON TI." + trans_item_rationId + " = R." + rationId + " " +
                        "INNER JOIN " + Transaction_TABLE_NAME + " T " +
                        "ON TI." + trans_item_transactionId + " = T." + transactionId + " " +
                        "WHERE DATE(T." + transactionDate + ") = ? " +  // Use parameter
                        "GROUP BY R." + rationName;

        Cursor cursor = db.rawQuery(query, new String[]{todayDate});

        // Debug: Log the count
        if (cursor != null) {
            Log.d("DBHandler", "Today's transactions found: " + cursor.getCount());
        }

        return cursor;
    }


// ==================== ALTERNATIVE METHOD (More Flexible) ====================
// If the above still doesn't work, use this method instead:

    /**
     * Get distributed quantities for a specific date
     * More flexible - can get any date, not just today
     */
    public Cursor getTransactionsByDate(String date) {
        SQLiteDatabase db = this.getReadableDatabase();

        Log.d("DBHandler", "Getting transactions for date: " + date);

        String query =
                "SELECT " +
                        "R." + rationName + " AS RationName, " +
                        "R." + rationUnit + " AS RationUnit, " +
                        "SUM(TI." + trans_item_quantity + ") AS TodaysDistributedQuantity " +
                        "FROM " + Transaction_Item_TABLE_NAME + " TI " +
                        "INNER JOIN " + RATION_TABLE_NAME + " R " +
                        "ON TI." + trans_item_rationId + " = R." + rationId + " " +
                        "INNER JOIN " + Transaction_TABLE_NAME + " T " +
                        "ON TI." + trans_item_transactionId + " = T." + transactionId + " " +
                        "WHERE T." + transactionDate + " LIKE ? " +  // LIKE for partial match
                        "GROUP BY R." + rationId;

        return db.rawQuery(query, new String[]{date + "%"});  // Matches any time on that date
    }

    /**
     * Get today's transactions using the flexible method
     */
    public Cursor getTodaysTransactionV2() {
        SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());
        String todayDate = dateFormat.format(new Date());
        return getTransactionsByDate(todayDate);
    }


// ==================== DEBUGGING METHOD ====================
// Add this method to test your transactions

    /**
     * Debug method - Get ALL transactions to see what's in database
     */
    public Cursor getAllTransactionsDebug() {
        SQLiteDatabase db = this.getReadableDatabase();

        String query =
                "SELECT " +
                        "T." + transactionId + " AS TransactionID, " +
                        "T." + transactionDate + " AS TransactionDate, " +
                        "C." + customerName + " AS CustomerName, " +
                        "R." + rationName + " AS RationName, " +
                        "TI." + trans_item_quantity + " AS Quantity " +
                        "FROM " + Transaction_TABLE_NAME + " T " +
                        "INNER JOIN " + Customer_TABLE_NAME + " C " +
                        "ON T." + trans_customerId + " = C." + customerId + " " +
                        "INNER JOIN " + Transaction_Item_TABLE_NAME + " TI " +
                        "ON TI." + trans_item_transactionId + " = T." + transactionId + " " +
                        "INNER JOIN " + RATION_TABLE_NAME + " R " +
                        "ON TI." + trans_item_rationId + " = R." + rationId + " " +
                        "ORDER BY T." + transactionDate + " DESC";

        Cursor cursor = db.rawQuery(query, null);

        // Log all results for debugging
        if (cursor != null && cursor.moveToFirst()) {
            Log.d("DBHandler", "=== ALL TRANSACTIONS ===");
            do {
                String date = cursor.getString(cursor.getColumnIndexOrThrow("TransactionDate"));
                String customer = cursor.getString(cursor.getColumnIndexOrThrow("CustomerName"));
                String ration = cursor.getString(cursor.getColumnIndexOrThrow("RationName"));
                String qty = cursor.getString(cursor.getColumnIndexOrThrow("Quantity"));

                Log.d("DBHandler", date + " | " + customer + " | " + ration + " | " + qty + " kg");
            } while (cursor.moveToNext());

            cursor.moveToFirst(); // Reset to first
        } else {
            Log.d("DBHandler", "No transactions found in database");
        }

        return cursor;
    }




    /**
     * Get transactions for a customer
     * FIXED: Added DISTINCT to prevent duplicates
     */
    public Cursor getCustomerTransactions(int custId) {
        SQLiteDatabase db = this.getReadableDatabase();

        // Use DISTINCT to avoid duplicate transactions
        String query = "SELECT DISTINCT * FROM " + Transaction_TABLE_NAME +
                " WHERE " + trans_customerId + " = ? " +
                "ORDER BY " + transactionDate + " DESC";

        return db.rawQuery(query, new String[]{String.valueOf(custId)});
    }




    // Get transaction with items (for distribution history)
    public Cursor getTransactionWithItems(int transId) {
        SQLiteDatabase db = this.getReadableDatabase();
        return db.rawQuery("SELECT ti.*, r." + rationName + ", r." + rationUnit +
                        " FROM " + Transaction_Item_TABLE_NAME + " ti " +
                        "INNER JOIN " + RATION_TABLE_NAME + " r ON ti." + trans_item_rationId + " = r." + rationId +
                        " WHERE ti." + trans_item_transactionId + " = ?",
                new String[]{String.valueOf(transId)});
    }

    // ==================== TRANSACTION ITEM CRUD OPERATIONS ====================

    // Add transaction item
    public long addTransactionItem(int transId, int rationItemId, double qty,
                                   double price, double total) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();

        values.put(trans_item_transactionId, transId);
        values.put(trans_item_rationId, rationItemId);
        values.put(trans_item_quantity, qty);
        values.put(trans_item_price, price);
        values.put(trans_item_total, total);

        long result = db.insert(Transaction_Item_TABLE_NAME, null, values);
        db.close();
        return result;
    }

    // ==================== UTILITY METHODS ====================

    // Get current timestamp
    private String getCurrentTimestamp() {
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault());
        return sdf.format(new Date());
    }

    // Get current month
    public String getCurrentMonth() {
        SimpleDateFormat sdf = new SimpleDateFormat("MM", Locale.getDefault());
        return sdf.format(new Date());
    }

    // Get current year
    public String getCurrentYear() {
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy", Locale.getDefault());
        return sdf.format(new Date());
    }

    // Get month name
    public String getMonthName(String monthNum) {
        String[] months = {"Jan", "Feb", "Mar", "Apr", "May", "Jun",
                "Jul", "Aug", "Sep", "Oct", "Nov", "Dec"};
        try {
            int index = Integer.parseInt(monthNum) - 1;
            return months[index];
        } catch (Exception e) {
            return monthNum;
        }
    }

    // Get total customers count
    public int getTotalCustomers() {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT COUNT(*) FROM " + Customer_TABLE_NAME, null);
        int count = 0;
        if (cursor.moveToFirst()) {
            count = cursor.getInt(0);
        }
        cursor.close();
        db.close();
        return count;
    }

    // Get Total Stock Item Count
    public int getTotalStockItem() {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT COUNT(*) FROM"+ STOCK_TABLE_NAME, null);
        int StockCount = 0;
        if (cursor.moveToFirst()){
            StockCount = cursor.getInt(0);
        }
        cursor.close();
        db.close();
        return StockCount;
    }

    // get Stock report for inventory card
    public Cursor getTodayStockSummary(String monthParam, String yearParam) {

        SQLiteDatabase db = this.getReadableDatabase();

        String query =
                "SELECT " +
                        "R." + rationName + " AS ItemName, " +
                        "S." + openingStock + " AS OpeningStock, " +
                        "S." + receivedStock + " AS ReceivedStock, " +
                        "S." + sold_stock + " AS SoldStock, " +
                        "S." + availableStock + " AS AvailableStock, " +
                        "IFNULL(SUM(TI." + trans_item_quantity + "), 0) AS DistributedQuantity " +
                        "FROM " + STOCK_TABLE_NAME + " S " +
                        "INNER JOIN " + RATION_TABLE_NAME + " R " +
                        "ON S." + stock_rationId + " = R." + rationId + " " +
                        "LEFT JOIN " + Transaction_Item_TABLE_NAME + " TI " +
                        "ON TI." + trans_item_rationId + " = R." + rationId + " " +
                        "LEFT JOIN " + Transaction_TABLE_NAME + " T " +
                        "ON TI." + trans_item_transactionId + " = T." + transactionId + " " +
                        "AND DATE(T." + transactionDate + ") = DATE('now') " +
                        "WHERE S." + month + " = ? AND S." + year + " = ? " +  // Fixed: using column constants
                        "GROUP BY R." + rationId;

        return db.rawQuery(query, new String[]{monthParam, yearParam});
    }


    // Get transactions count for current month
    public int getCurrentMonthTransactions() {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT COUNT(*) FROM " + Transaction_TABLE_NAME +
                        " WHERE " + transactionMonth + " = ? AND " + transactionYear + " = ?",
                new String[]{getCurrentMonth(), getCurrentYear()});
        int count = 0;
        if (cursor.moveToFirst()) {
            count = cursor.getInt(0);
        }
        cursor.close();
        db.close();
        return count;
    }



}