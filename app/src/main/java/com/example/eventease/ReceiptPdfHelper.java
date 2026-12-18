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
import java.io.FileOutputStream;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

/**
 * Real PDF Generator and WhatsApp Sharing Helper for EventEase Receipts.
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

            // Save PDF File to public Downloads or app external files
            File pdfFile = null;
            try {
                File downloadsDir = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS);
                if (downloadsDir != null) {
                    if (!downloadsDir.exists()) {
                        downloadsDir.mkdirs();
                    }
                    String cleanNo = receiptNo.replaceAll("[^a-zA-Z0-9]", "");
                    pdfFile = new File(downloadsDir, "EventEase_Receipt_" + cleanNo + ".pdf");
                }
            } catch (Exception ignored) {
            }

            if (pdfFile == null || !pdfFile.getParentFile().exists()) {
                File appDir = context.getExternalFilesDir(Environment.DIRECTORY_DOWNLOADS);
                if (appDir == null) appDir = context.getFilesDir();
                String cleanNo = receiptNo.replaceAll("[^a-zA-Z0-9]", "");
                pdfFile = new File(appDir, "EventEase_Receipt_" + cleanNo + ".pdf");
            }

            FileOutputStream fos = new FileOutputStream(pdfFile);
            document.writeTo(fos);
            document.close();
            fos.close();

            return pdfFile;
        } catch (Exception e) {
            Log.e(TAG, "Error generating PDF: " + e.getMessage(), e);
            return null;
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
        File file = generateReceiptPdf(context, eventTitle, eventDateTime, eventLocation, eventGuests, totalBudget, receiptNo);
        if (file != null && file.exists()) {
            Toast.makeText(context, "PDF downloaded: " + file.getName(), Toast.LENGTH_LONG).show();
        } else {
            Toast.makeText(context, "Could not generate PDF", Toast.LENGTH_SHORT).show();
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
        whatsappIntent.setPackage("com.whatsapp");

        try {
            context.startActivity(whatsappIntent);
        } catch (ActivityNotFoundException e) {
            Intent chooser = Intent.createChooser(whatsappIntent, "Share Receipt via");
            context.startActivity(chooser);
        }
    }
}