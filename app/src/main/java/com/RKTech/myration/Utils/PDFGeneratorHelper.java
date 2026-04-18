package com.RKTech.myration.Utils;

import android.content.ContentResolver;
import android.content.ContentValues;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.pdf.PdfDocument;
import android.net.Uri;
import android.os.Build;
import android.provider.MediaStore;
import android.util.Log;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import java.io.OutputStream;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

/**
 * FIXED: Production-ready PDF Generator using MediaStore API
 * ✅ Proper IS_PENDING handling (write first, then mark complete)
 * ✅ Android 10+ compatible
 * ✅ Play Store compliant (no permissions needed)
 */
public class PDFGeneratorHelper {

    private static final String TAG = "PDFGeneratorHelper";

    // PDF Constants
    private static final int PAGE_WIDTH = 595;
    private static final int PAGE_HEIGHT = 842;
    private static final int MARGIN = 30;

    /**
     * Beneficiary data model
     */
    public static class BeneficiaryData {
        public final String rcNumber;
        public final String name;
        public final String category;
        public final int familyCount;
        public final List<RationItem> rationItems;

        public BeneficiaryData(@NonNull String rcNumber, @NonNull String name,
                               @NonNull String category, int familyCount,
                               @NonNull List<RationItem> rationItems) {
            this.rcNumber = rcNumber;
            this.name = name;
            this.category = category;
            this.familyCount = familyCount;
            this.rationItems = new ArrayList<>(rationItems);
        }
    }

    public static class RationItem {
        public final String itemName;
        public final double quantity;
        public final String unit;

        public RationItem(@NonNull String itemName, double quantity, @NonNull String unit) {
            this.itemName = itemName;
            this.quantity = Math.max(0, quantity);
            this.unit = unit;
        }
    }

    public static class StockReportData {
        public final String itemName;
        public final String month;
        public final String year;
        public final double openingStock;
        public final double receivedStock;
        public final double distributedStock;
        public final double closingStock;

        public StockReportData(@NonNull String itemName, @NonNull String month,
                               @NonNull String year, double openingStock,
                               double receivedStock, double distributedStock,
                               double closingStock) {
            this.itemName = itemName;
            this.month = month;
            this.year = year;
            this.openingStock = Math.max(0, openingStock);
            this.receivedStock = Math.max(0, receivedStock);
            this.distributedStock = Math.max(0, distributedStock);
            this.closingStock = Math.max(0, closingStock);
        }
    }

    public interface GenerationCallback {
        void onSuccess(@NonNull Uri pdfUri, @NonNull String fileName);
        void onError(@NonNull Exception error);
        void onProgress(int current, int total);
    }

    /**
     * ✅ FIXED: Generate Beneficiary Report with proper IS_PENDING handling
     */
    @Nullable
    public static Uri generateBeneficiaryReport(@NonNull Context context,
                                                @NonNull List<BeneficiaryData> beneficiaries,
                                                @Nullable GenerationCallback callback) {
        if (beneficiaries.isEmpty()) {
            if (callback != null) {
                callback.onError(new IllegalArgumentException("No beneficiaries to generate report"));
            }
            return null;
        }

        PdfDocument document = null;
        Uri pdfUri = null;
        OutputStream outputStream = null;

        try {
            document = new PdfDocument();
            String fileName = "Beneficiary_Report_" +
                    new SimpleDateFormat("yyyyMMdd_HHmmss", Locale.US).format(new Date()) + ".pdf";

            // ✅ Create URI with IS_PENDING = 1 (keeps file locked during write)
            pdfUri = createPdfInMediaStore(context, fileName);
            if (pdfUri == null) {
                throw new Exception("Failed to create PDF file in MediaStore");
            }

            Log.d(TAG, "PDF URI created: " + pdfUri);

            // ✅ Open output stream while IS_PENDING = 1
            ContentResolver resolver = context.getContentResolver();
            outputStream = resolver.openOutputStream(pdfUri);
            if (outputStream == null) {
                throw new Exception("Failed to open output stream for URI: " + pdfUri);
            }

            // Generate PDF content
            generateBeneficiaryPdfContent(document, beneficiaries, callback);

            // Write to stream
            document.writeTo(outputStream);
            outputStream.flush();
            outputStream.close(); // ✅ CRITICAL: Close stream before marking complete
            outputStream = null;

            // ✅ NOW mark as complete (IS_PENDING = 0) - file is fully written
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                ContentValues values = new ContentValues();
                values.put(MediaStore.MediaColumns.IS_PENDING, 0);
                resolver.update(pdfUri, values, null, null);
            }

            Log.i(TAG, "Beneficiary report generated successfully: " + fileName);

            if (callback != null) {
                callback.onSuccess(pdfUri, fileName);
            }

            return pdfUri;

        } catch (Exception e) {
            Log.e(TAG, "Error generating beneficiary report", e);

            // Clean up failed file
            if (pdfUri != null) {
                try {
                    context.getContentResolver().delete(pdfUri, null, null);
                } catch (Exception ignored) {}
            }

            if (callback != null) {
                callback.onError(e);
            }
            return null;

        } finally {
            if (outputStream != null) {
                try {
                    outputStream.close();
                } catch (Exception e) {
                    Log.e(TAG, "Error closing output stream", e);
                }
            }
            if (document != null) {
                try {
                    document.close();
                } catch (Exception e) {
                    Log.e(TAG, "Error closing document", e);
                }
            }
        }
    }

    /**
     * ✅ FIXED: Generate Stock Report with proper IS_PENDING handling
     */
    @Nullable
    public static Uri generateStockReport(@NonNull Context context,
                                          @NonNull List<StockReportData> stockData,
                                          @NonNull String reportType,
                                          @NonNull String period,
                                          @Nullable GenerationCallback callback) {
        if (stockData.isEmpty()) {
            if (callback != null) {
                callback.onError(new IllegalArgumentException("No stock data to generate report"));
            }
            return null;
        }

        PdfDocument document = null;
        Uri pdfUri = null;
        OutputStream outputStream = null;

        try {
            document = new PdfDocument();
            String fileName = "Stock_Report_" + reportType + "_" +
                    new SimpleDateFormat("yyyyMMdd_HHmmss", Locale.US).format(new Date()) + ".pdf";

            // ✅ Create URI with IS_PENDING = 1
            pdfUri = createPdfInMediaStore(context, fileName);
            if (pdfUri == null) {
                throw new Exception("Failed to create PDF file in MediaStore");
            }

            ContentResolver resolver = context.getContentResolver();
            outputStream = resolver.openOutputStream(pdfUri);
            if (outputStream == null) {
                throw new Exception("Failed to open output stream");
            }

            generateStockPdfContent(document, stockData, reportType, period, callback);
            document.writeTo(outputStream);
            outputStream.flush();
            outputStream.close(); // ✅ CRITICAL: Close before marking complete
            outputStream = null;

            // ✅ NOW mark as complete (IS_PENDING = 0)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                ContentValues values = new ContentValues();
                values.put(MediaStore.MediaColumns.IS_PENDING, 0);
                resolver.update(pdfUri, values, null, null);
            }

            Log.i(TAG, "Stock report generated successfully: " + fileName);

            if (callback != null) {
                callback.onSuccess(pdfUri, fileName);
            }

            return pdfUri;

        } catch (Exception e) {
            Log.e(TAG, "Error generating stock report", e);

            if (pdfUri != null) {
                try {
                    context.getContentResolver().delete(pdfUri, null, null);
                } catch (Exception ignored) {}
            }

            if (callback != null) {
                callback.onError(e);
            }
            return null;

        } finally {
            if (outputStream != null) {
                try { outputStream.close(); } catch (Exception ignored) {}
            }
            if (document != null) {
                try { document.close(); } catch (Exception ignored) {}
            }
        }
    }

    /**
     * ✅ FIXED: Create PDF file in MediaStore - keeps IS_PENDING = 1 until caller finishes writing
     */
    @Nullable
    private static Uri createPdfInMediaStore(@NonNull Context context, @NonNull String fileName) {
        ContentValues values = new ContentValues();
        values.put(MediaStore.MediaColumns.DISPLAY_NAME, fileName);
        values.put(MediaStore.MediaColumns.MIME_TYPE, "application/pdf");

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            values.put(MediaStore.MediaColumns.RELATIVE_PATH, "Download/MyRation");
            values.put(MediaStore.MediaColumns.IS_PENDING, 1); // ✅ Keep pending during write
        }

        ContentResolver resolver = context.getContentResolver();

        Uri collection;
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            collection = MediaStore.Downloads.EXTERNAL_CONTENT_URI;
        } else {
            collection = MediaStore.Files.getContentUri("external");
        }

        try {
            Uri uri = resolver.insert(collection, values);

            if (uri == null) {
                Log.e(TAG, "Failed to insert into MediaStore");
                return null;
            }

            // ✅ DO NOT set IS_PENDING = 0 here - caller will do it after writing content
            Log.d(TAG, "MediaStore URI created successfully: " + uri);
            return uri;

        } catch (Exception e) {
            Log.e(TAG, "Failed to create file in MediaStore", e);
            return null;
        }
    }

    /**
     * Generate beneficiary PDF content
     */
    private static void generateBeneficiaryPdfContent(@NonNull PdfDocument document,
                                                      @NonNull List<BeneficiaryData> beneficiaries,
                                                      @Nullable GenerationCallback callback) {
        Paint paint = new Paint();
        Paint titlePaint = new Paint();
        paint.setAntiAlias(true);
        titlePaint.setAntiAlias(true);

        int pageNumber = 1;
        int yPosition = MARGIN;
        int rowNumber = 1;

        PdfDocument.PageInfo pageInfo = new PdfDocument.PageInfo.Builder(
                PAGE_WIDTH, PAGE_HEIGHT, pageNumber).create();
        PdfDocument.Page page = document.startPage(pageInfo);
        Canvas canvas = page.getCanvas();

        yPosition = drawBeneficiaryTableHeader(canvas, paint, titlePaint);
        yPosition = drawBeneficiaryColumnHeaders(canvas, paint, yPosition);

        int totalBeneficiaries = beneficiaries.size();
        for (int i = 0; i < totalBeneficiaries; i++) {
            BeneficiaryData beneficiary = beneficiaries.get(i);

            if (callback != null && i % 10 == 0) {
                callback.onProgress(i + 1, totalBeneficiaries);
            }

            if (yPosition + 35 > PAGE_HEIGHT - MARGIN - 30) {
                document.finishPage(page);
                pageNumber++;

                pageInfo = new PdfDocument.PageInfo.Builder(
                        PAGE_WIDTH, PAGE_HEIGHT, pageNumber).create();
                page = document.startPage(pageInfo);
                canvas = page.getCanvas();

                yPosition = MARGIN;
                yPosition = drawBeneficiaryColumnHeaders(canvas, paint, yPosition);
            }

            yPosition = drawBeneficiaryTableRow(canvas, paint, beneficiary,
                    yPosition, rowNumber, rowNumber % 2 == 0);
            rowNumber++;
        }

        drawFooter(canvas, paint, pageNumber, totalBeneficiaries);
        document.finishPage(page);
    }

    /**
     * Generate stock PDF content
     */
    private static void generateStockPdfContent(@NonNull PdfDocument document,
                                                @NonNull List<StockReportData> stockData,
                                                @NonNull String reportType,
                                                @NonNull String period,
                                                @Nullable GenerationCallback callback) {
        Paint paint = new Paint();
        Paint titlePaint = new Paint();
        paint.setAntiAlias(true);
        titlePaint.setAntiAlias(true);

        int pageNumber = 1;
        int yPosition = MARGIN;

        PdfDocument.PageInfo pageInfo = new PdfDocument.PageInfo.Builder(
                PAGE_WIDTH, PAGE_HEIGHT, pageNumber).create();
        PdfDocument.Page page = document.startPage(pageInfo);
        Canvas canvas = page.getCanvas();

        yPosition = drawStockReportHeader(canvas, paint, titlePaint, reportType, period);
        yPosition = drawStockTableHeader(canvas, paint, yPosition);

        int totalRows = stockData.size();
        for (int i = 0; i < totalRows; i++) {
            if (callback != null && i % 5 == 0) {
                callback.onProgress(i + 1, totalRows);
            }

            if (yPosition + 40 > PAGE_HEIGHT - MARGIN - 60) {
                document.finishPage(page);
                pageNumber++;

                pageInfo = new PdfDocument.PageInfo.Builder(
                        PAGE_WIDTH, PAGE_HEIGHT, pageNumber).create();
                page = document.startPage(pageInfo);
                canvas = page.getCanvas();

                yPosition = MARGIN;
                yPosition = drawStockTableHeader(canvas, paint, yPosition);
            }

            yPosition = drawStockTableRow(canvas, paint, stockData.get(i),
                    yPosition, i % 2 == 0);
        }

        yPosition = drawStockTotals(canvas, paint, titlePaint, stockData, yPosition);
        drawFooter(canvas, paint, pageNumber, totalRows);
        document.finishPage(page);
    }

    // Drawing methods

    private static int drawBeneficiaryTableHeader(Canvas canvas, Paint paint, Paint titlePaint) {
        int yPos = MARGIN;
        titlePaint.setColor(Color.BLACK);
        titlePaint.setTextSize(22);
        titlePaint.setFakeBoldText(true);
        canvas.drawText("BENEFICIARY REPORT", MARGIN, yPos, titlePaint);
        yPos += 25;

        paint.setColor(Color.GRAY);
        paint.setTextSize(11);
        paint.setFakeBoldText(false);
        String date = new SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.US).format(new Date());
        canvas.drawText("Generated on: " + date, MARGIN, yPos, paint);
        yPos += 20;

        paint.setColor(Color.BLACK);
        paint.setStrokeWidth(2);
        canvas.drawLine(MARGIN, yPos, PAGE_WIDTH - MARGIN, yPos, paint);
        yPos += 25;

        return yPos;
    }

    private static int drawBeneficiaryColumnHeaders(Canvas canvas, Paint paint, int yPos) {
        paint.setColor(Color.parseColor("#2196F3"));
        canvas.drawRect(MARGIN, yPos - 5, PAGE_WIDTH - MARGIN, yPos + 22, paint);

        paint.setColor(Color.WHITE);
        paint.setTextSize(9);
        paint.setFakeBoldText(true);

        int col1 = MARGIN + 8;
        int col2 = col1 + 35;
        int col3 = col2 + 100;
        int col4 = col3 + 100;
        int col5 = col4 + 65;
        int col6 = col5 + 55;

        canvas.drawText("S.No", col1, yPos + 12, paint);
        canvas.drawText("RC Number", col2, yPos + 12, paint);
        canvas.drawText("Beneficiary Name", col3, yPos + 12, paint);
        canvas.drawText("Category", col4, yPos + 12, paint);
        canvas.drawText("Members", col5, yPos + 12, paint);
        canvas.drawText("Allocated Ration", col6, yPos + 12, paint);

        yPos += 27;
        paint.setColor(Color.GRAY);
        paint.setStrokeWidth(1);
        canvas.drawLine(MARGIN, yPos, PAGE_WIDTH - MARGIN, yPos, paint);
        yPos += 3;

        return yPos;
    }

    private static int drawBeneficiaryTableRow(Canvas canvas, Paint paint,
                                               BeneficiaryData data, int yPos,
                                               int serialNo, boolean alternate) {
        if (alternate) {
            paint.setColor(Color.parseColor("#F5F5F5"));
            canvas.drawRect(MARGIN, yPos - 2, PAGE_WIDTH - MARGIN, yPos + 30, paint);
        }

        paint.setColor(Color.BLACK);
        paint.setTextSize(8);
        paint.setFakeBoldText(false);

        int col1 = MARGIN + 8;
        int col2 = col1 + 35;
        int col3 = col2 + 100;
        int col4 = col3 + 100;
        int col5 = col4 + 65;
        int col6 = col5 + 55;

        canvas.drawText(String.valueOf(serialNo), col1, yPos + 12, paint);
        canvas.drawText(truncateText(data.rcNumber, 14), col2, yPos + 12, paint);
        canvas.drawText(truncateText(data.name, 15), col3, yPos + 12, paint);
        canvas.drawText(data.category, col4, yPos + 12, paint);
        canvas.drawText(String.valueOf(data.familyCount), col5 + 10, yPos + 12, paint);

        StringBuilder rationText = new StringBuilder();
        for (int i = 0; i < data.rationItems.size() && i < 3; i++) {
            RationItem item = data.rationItems.get(i);
            if (i > 0) rationText.append(", ");
            rationText.append(item.itemName)
                    .append(": ")
                    .append(String.format(Locale.US, "%.0f", item.quantity))
                    .append(item.unit);
        }
        if (data.rationItems.size() > 3) {
            rationText.append("...");
        }

        paint.setTextSize(7);
        canvas.drawText(truncateText(rationText.toString(), 30), col6, yPos + 12, paint);

        yPos += 32;
        paint.setColor(Color.LTGRAY);
        paint.setStrokeWidth(0.5f);
        canvas.drawLine(MARGIN, yPos, PAGE_WIDTH - MARGIN, yPos, paint);

        return yPos;
    }

    private static String truncateText(String text, int maxLength) {
        if (text == null) return "";
        if (text.length() <= maxLength) return text;
        return text.substring(0, maxLength - 2) + "..";
    }

    private static int drawStockReportHeader(Canvas canvas, Paint paint, Paint titlePaint,
                                             String reportType, String period) {
        int yPos = MARGIN;
        titlePaint.setColor(Color.BLACK);
        titlePaint.setTextSize(22);
        titlePaint.setFakeBoldText(true);
        canvas.drawText("STOCK REPORT - " + reportType.toUpperCase(), MARGIN, yPos, titlePaint);
        yPos += 25;

        paint.setColor(Color.BLACK);
        paint.setTextSize(13);
        paint.setFakeBoldText(false);
        canvas.drawText("Period: " + period, MARGIN, yPos, paint);
        yPos += 20;

        paint.setColor(Color.GRAY);
        paint.setTextSize(11);
        String date = new SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.US).format(new Date());
        canvas.drawText("Generated on: " + date, MARGIN, yPos, paint);
        yPos += 20;

        paint.setColor(Color.BLACK);
        paint.setStrokeWidth(2);
        canvas.drawLine(MARGIN, yPos, PAGE_WIDTH - MARGIN, yPos, paint);
        yPos += 25;

        return yPos;
    }

    private static int drawStockTableHeader(Canvas canvas, Paint paint, int yPos) {
        paint.setColor(Color.parseColor("#E3F2FD"));
        canvas.drawRect(MARGIN, yPos - 5, PAGE_WIDTH - MARGIN, yPos + 20, paint);

        paint.setColor(Color.BLACK);
        paint.setTextSize(10);
        paint.setFakeBoldText(true);

        int col1 = MARGIN + 10;
        int col2 = col1 + 100;
        int col3 = col2 + 60;
        int col4 = col3 + 80;
        int col5 = col4 + 80;
        int col6 = col5 + 80;

        canvas.drawText("Item", col1, yPos + 12, paint);
        canvas.drawText("Month", col2, yPos + 12, paint);
        canvas.drawText("Opening", col3, yPos + 12, paint);
        canvas.drawText("Received", col4, yPos + 12, paint);
        canvas.drawText("Distributed", col5, yPos + 12, paint);
        canvas.drawText("Closing", col6, yPos + 12, paint);

        yPos += 25;
        paint.setColor(Color.GRAY);
        paint.setStrokeWidth(1);
        canvas.drawLine(MARGIN, yPos, PAGE_WIDTH - MARGIN, yPos, paint);
        yPos += 5;

        return yPos;
    }

    private static int drawStockTableRow(Canvas canvas, Paint paint, StockReportData data,
                                         int yPos, boolean alternate) {
        if (alternate) {
            paint.setColor(Color.parseColor("#F5F5F5"));
            canvas.drawRect(MARGIN, yPos - 2, PAGE_WIDTH - MARGIN, yPos + 20, paint);
        }

        paint.setColor(Color.BLACK);
        paint.setTextSize(9);
        paint.setFakeBoldText(false);

        int col1 = MARGIN + 10;
        int col2 = col1 + 100;
        int col3 = col2 + 60;
        int col4 = col3 + 80;
        int col5 = col4 + 80;
        int col6 = col5 + 80;

        canvas.drawText(data.itemName, col1, yPos + 12, paint);
        canvas.drawText(data.month + "/" + data.year, col2, yPos + 12, paint);
        canvas.drawText(String.format(Locale.US, "%.0f kg", data.openingStock), col3, yPos + 12, paint);
        canvas.drawText(String.format(Locale.US, "%.0f kg", data.receivedStock), col4, yPos + 12, paint);
        canvas.drawText(String.format(Locale.US, "%.0f kg", data.distributedStock), col5, yPos + 12, paint);
        canvas.drawText(String.format(Locale.US, "%.0f kg", data.closingStock), col6, yPos + 12, paint);

        yPos += 25;
        paint.setColor(Color.LTGRAY);
        paint.setStrokeWidth(0.5f);
        canvas.drawLine(MARGIN, yPos, PAGE_WIDTH - MARGIN, yPos, paint);

        return yPos;
    }

    private static int drawStockTotals(Canvas canvas, Paint paint, Paint titlePaint,
                                       List<StockReportData> stockData, int yPos) {
        yPos += 10;

        double totalOpening = 0, totalReceived = 0, totalDistributed = 0, totalClosing = 0;
        for (StockReportData data : stockData) {
            totalOpening += data.openingStock;
            totalReceived += data.receivedStock;
            totalDistributed += data.distributedStock;
            totalClosing += data.closingStock;
        }

        paint.setColor(Color.parseColor("#FFF3E0"));
        canvas.drawRect(MARGIN, yPos, PAGE_WIDTH - MARGIN, yPos + 25, paint);

        titlePaint.setColor(Color.BLACK);
        titlePaint.setTextSize(10);
        titlePaint.setFakeBoldText(true);

        int col1 = MARGIN + 10;
        int col3 = col1 + 160;
        int col4 = col3 + 80;
        int col5 = col4 + 80;
        int col6 = col5 + 80;

        canvas.drawText("TOTALS:", col1, yPos + 15, titlePaint);
        canvas.drawText(String.format(Locale.US, "%.0f kg", totalOpening), col3, yPos + 15, titlePaint);
        canvas.drawText(String.format(Locale.US, "%.0f kg", totalReceived), col4, yPos + 15, titlePaint);
        canvas.drawText(String.format(Locale.US, "%.0f kg", totalDistributed), col5, yPos + 15, titlePaint);
        canvas.drawText(String.format(Locale.US, "%.0f kg", totalClosing), col6, yPos + 15, titlePaint);

        yPos += 30;
        return yPos;
    }

    private static void drawFooter(Canvas canvas, Paint paint, int pageNumber, int totalRecords) {
        paint.setColor(Color.GRAY);
        paint.setTextSize(9);
        paint.setFakeBoldText(false);

        String footer = "MyRation App - Page " + pageNumber + " | Total Records: " + totalRecords;
        canvas.drawText(footer, MARGIN, PAGE_HEIGHT - 20, paint);

        String dateFooter = new SimpleDateFormat("dd MMM yyyy", Locale.US).format(new Date());
        float textWidth = paint.measureText(dateFooter);
        canvas.drawText(dateFooter, PAGE_WIDTH - MARGIN - textWidth, PAGE_HEIGHT - 20, paint);
    }
}