package com.example.eventease;

import android.content.ActivityNotFoundException;
import android.content.Context;
import android.content.Intent;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.pdf.PdfDocument;
import android.net.Uri;
import android.os.Environment;
import android.util.Log;
import android.widget.Toast;

import androidx.core.content.FileProvider;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.io.OutputStream;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

/**
 * Real PDF Generator and WhatsApp Sharing Helper for EventEase Receipts.
 * Generates formatted A4 PDF invoices natively using android.graphics.pdf.PdfDocument,
 * saves them safely to external files storage without permission crashes on Android 10+,
 * and opens them directly in the device PDF viewer.
 */
public class ReceiptPdfHelper {

    private static final String TAG = "ReceiptPdfHelper";

    public static File generateReceiptPdf(
            Context context,
            String eventTitle,
            String eventDateTime,
            String eventLocation,
            String eventGuests,
            int totalBudget,
            String receiptNo
    ) {
        if (context == null) return null;

        try {
            PdfDocument document = new PdfDocument();
            PdfDocument.PageInfo pageInfo = new PdfDocument.PageInfo.Builder(595, 842, 1).create(); // A4
            PdfDocument.Page page = document.startPage(pageInfo);
            Canvas canvas = page.getCanvas();

            Paint titlePaint = new Paint();
            titlePaint.setColor(Color.parseColor("#6A35E8"));
            titlePaint.setTextSize(24f);
            titlePaint.setFakeBoldText(true);

            Paint textPaint = new Paint();
            textPaint.setColor(Color.parseColor("#181826"));
            textPaint.setTextSize(14f);

            Paint subTextPaint = new Paint();
            subTextPaint.setColor(Color.parseColor("#807F94"));
            subTextPaint.setTextSize(12f);

            Paint linePaint = new Paint();
            linePaint.setColor(Color.parseColor("#6A35E8"));
            linePaint.setStrokeWidth(2f);

            // Draw Header
            canvas.drawText("EventEase", 40, 50, titlePaint);
            canvas.drawText("Event Receipt", 40, 70, subTextPaint);

            String dateStr = new SimpleDateFormat("dd MMM yyyy", Locale.US).format(new Date());
            canvas.drawText("No. " + receiptNo, 400, 50, textPaint);
            canvas.drawText("Date: " + dateStr, 400, 70, subTextPaint);

            canvas.drawLine(40, 85, 555, 85, linePaint);

            // Event Details
            int y = 110;
            textPaint.setFakeBoldText(true);
            canvas.drawText("Event: " + eventTitle, 40, y, textPaint);
            y += 20;
            canvas.drawText("Date & Time: " + eventDateTime, 40, y, textPaint);
            y += 20;
            canvas.drawText("Guests: " + eventGuests + "  |  Location: " + eventLocation, 40, y, textPaint);

            y += 30;
            canvas.drawLine(40, y, 555, y, linePaint);

            // Itemized Table Header
            y += 25;
            canvas.drawText("Item", 40, y, textPaint);
            canvas.drawText("Amount", 420, y, textPaint);
            y += 10;

            // Expenses
            List<ExpenseItem> expenses = BudgetStore.getEventExpenses(context, eventTitle, totalBudget);
            int totalSpent = BudgetStore.calculateTotalSpent(expenses);
            int advancePaid = (int) Math.round(totalSpent * 0.60);
            int balanceDue = Math.max(0, totalSpent - advancePaid);

            textPaint.setFakeBoldText(false);
            for (ExpenseItem item : expenses) {
                y += 22;
                String name = item.category != null ? item.category.replace(" Expenses", "") : item.title;
                canvas.drawText(name, 40, y, textPaint);
                canvas.drawText(String.format(Locale.US, "Rs. %,d", item.amount), 420, y, textPaint);
            }

            y += 20;
            canvas.drawLine(40, y, 555, y, linePaint);

            // Totals
            y += 25;
            textPaint.setFakeBoldText(true);
            canvas.drawText("Total:", 40, y, textPaint);
            canvas.drawText(String.format(Locale.US, "Rs. %,d", totalSpent), 420, y, textPaint);

            y += 20;
            canvas.drawText("Advance Paid (60%):", 40, y, textPaint);
            canvas.drawText(String.format(Locale.US, "Rs. %,d", advancePaid), 420, y, textPaint);

            y += 20;
            canvas.drawText("Balance Due:", 40, y, textPaint);
            canvas.drawText(String.format(Locale.US, "Rs. %,d", balanceDue), 420, y, textPaint);

            // Footer
            y += 50;
            canvas.drawText("Payment Method: Cash", 40, y, subTextPaint);
            y += 30;
            canvas.drawText("Thank you for choosing EventEase!", 180, y, subTextPaint);

            document.finishPage(page);

            // Primary save: App External Files Directory (100% permission-safe on Android 10-15+)
            String cleanNo = receiptNo != null ? receiptNo.replaceAll("[^a-zA-Z0-9]", "") : "001";
            String fileName = "EventEase_Receipt_" + cleanNo + ".pdf";

            File appDir = context.getExternalFilesDir(Environment.DIRECTORY_DOWNLOADS);
            if (appDir == null) {
                appDir = context.getExternalFilesDir(null);
            }
            if (appDir == null) {
                appDir = context.getFilesDir();
            }
            if (!appDir.exists()) {
                boolean ignored = appDir.mkdirs();
            }

            File pdfFile = new File(appDir, fileName);
            FileOutputStream fos = new FileOutputStream(pdfFile);
            document.writeTo(fos);
            document.close();
            fos.close();

            // Optional secondary copy attempt to public Downloads folder if writable
            try {
                File downloadsDir = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS);
                if (downloadsDir != null && downloadsDir.exists()) {
                    File publicFile = new File(downloadsDir, fileName);
                    copyFile(pdfFile, publicFile);
                }
            } catch (Exception ignored) {
            }

            return pdfFile;
        } catch (Exception e) {
            Log.e(TAG, "Error generating PDF: " + e.getMessage(), e);
            return null;
        }
    }

    private static void copyFile(File src, File dst) throws Exception {
        try (InputStream in = new FileInputStream(src);
             OutputStream out = new FileOutputStream(dst)) {
            byte[] buf = new byte[1024];
            int len;
            while ((len = in.read(buf)) > 0) {
                out.write(buf, 0, len);
            }
        }
    }

    public static void downloadReceiptPdf(
            Context context,
            String eventTitle,
            String eventDateTime,
            String eventLocation,
            String eventGuests,
            int totalBudget,
            String receiptNo
    ) {
        if (context == null) return;

        File file = generateReceiptPdf(context, eventTitle, eventDateTime, eventLocation, eventGuests, totalBudget, receiptNo);
        if (file != null && file.exists()) {
            Toast.makeText(context, "📄 PDF Saved: " + file.getName(), Toast.LENGTH_LONG).show();

            // Automatically open the downloaded PDF in PDF viewer app
            try {
                Uri pdfUri = FileProvider.getUriForFile(context, context.getPackageName() + ".provider", file);
                Intent viewIntent = new Intent(Intent.ACTION_VIEW);
                viewIntent.setDataAndType(pdfUri, "application/pdf");
                viewIntent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
                viewIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                context.startActivity(viewIntent);
            } catch (Exception e) {
                Log.w(TAG, "Could not open PDF viewer automatically", e);
            }
        } else {
            Toast.makeText(context, "Could not generate PDF receipt", Toast.LENGTH_SHORT).show();
        }
    }

    public static void shareReceiptViaWhatsApp(
            Context context,
            String eventTitle,
            String eventDateTime,
            String eventLocation,
            String eventGuests,
            int totalBudget,
            String receiptNo
    ) {
        if (context == null) return;

        File pdfFile = generateReceiptPdf(context, eventTitle, eventDateTime, eventLocation, eventGuests, totalBudget, receiptNo);

        String message = "📄 *EventEase Receipt*\n" +
                "Event: " + eventTitle + "\n" +
                "Date: " + eventDateTime + "\n" +
                "Receipt No: " + receiptNo + "\n\n" +
                "Thank you for choosing EventEase!";

        Intent whatsappIntent = new Intent(Intent.ACTION_SEND);

        if (pdfFile != null && pdfFile.exists()) {
            Uri fileUri = FileProvider.getUriForFile(context, context.getPackageName() + ".provider", pdfFile);
            whatsappIntent.setType("application/pdf");
            whatsappIntent.putExtra(Intent.EXTRA_STREAM, fileUri);
            whatsappIntent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
        } else {
            whatsappIntent.setType("text/plain");
        }

        whatsappIntent.putExtra(Intent.EXTRA_TEXT, message);

        try {
            whatsappIntent.setPackage("com.whatsapp");
            context.startActivity(whatsappIntent);
        } catch (ActivityNotFoundException e) {
            try {
                whatsappIntent.setPackage("com.whatsapp.w4b");
                context.startActivity(whatsappIntent);
            } catch (ActivityNotFoundException e2) {
                whatsappIntent.setPackage(null);
                Intent chooser = Intent.createChooser(whatsappIntent, "Share Receipt via");
                context.startActivity(chooser);
            }
        }
    }
}
