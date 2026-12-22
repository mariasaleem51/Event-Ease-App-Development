package com.example.eventease;

import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.widget.Toast;

/**
 * Robust WhatsApp Helper for direct chat launching with clean international phone formatting,
 * support for standard WhatsApp, WhatsApp Business, native whatsapp:// URIs, wa.me web links,
 * and Android 11+ Package Visibility query handling.
 */
public class WhatsAppHelper {

    private WhatsAppHelper() {
    }

    public static String cleanPhoneNumber(String rawPhone) {
        if (rawPhone == null || rawPhone.trim().isEmpty()) {
            return "";
        }
        String clean = rawPhone.replaceAll("[^0-9]", "").trim();
        if (clean.isEmpty()) {
            return "";
        }
        if (clean.startsWith("0") && clean.length() == 11) {
            clean = "92" + clean.substring(1);
        }
        return clean;
    }

    public static void openWhatsAppChat(Context context, String rawPhone, String message) {
        if (context == null) return;

        String cleanPhone = cleanPhoneNumber(rawPhone);
        String textToShare = message != null ? message : "";
        String encodedMsg = Uri.encode(textToShare);
        boolean launched = false;

        if (!cleanPhone.isEmpty()) {
            // Option 1: Native whatsapp:// URI scheme (Directly opens WhatsApp app chat window)
            try {
                Uri nativeUri = Uri.parse("whatsapp://send?phone=" + cleanPhone + "&text=" + encodedMsg);
                Intent intent = new Intent(Intent.ACTION_VIEW, nativeUri);
                context.startActivity(intent);
                launched = true;
            } catch (Exception e1) {
                // Option 2: https://api.whatsapp.com with com.whatsapp package
                try {
                    Uri webUri = Uri.parse("https://api.whatsapp.com/send?phone=" + cleanPhone + "&text=" + encodedMsg);
                    Intent intent = new Intent(Intent.ACTION_VIEW, webUri);
                    intent.setPackage("com.whatsapp");
                    context.startActivity(intent);
                    launched = true;
                } catch (Exception e2) {
                    // Option 3: https://api.whatsapp.com with com.whatsapp.w4b (WhatsApp Business) package
                    try {
                        Uri webUri = Uri.parse("https://api.whatsapp.com/send?phone=" + cleanPhone + "&text=" + encodedMsg);
                        Intent intent = new Intent(Intent.ACTION_VIEW, webUri);
                        intent.setPackage("com.whatsapp.w4b");
                        context.startActivity(intent);
                        launched = true;
                    } catch (Exception e3) {
                        // Option 4: https://wa.me link without package restriction
                        try {
                            Uri waMeUri = Uri.parse("https://wa.me/" + cleanPhone + "?text=" + encodedMsg);
                            Intent intent = new Intent(Intent.ACTION_VIEW, waMeUri);
                            context.startActivity(intent);
                            launched = true;
                        } catch (Exception ignored) {
                        }
                    }
                }
            }
        }

        if (!launched) {
            // Fallback: Intent chooser with pre-filled text
            try {
                Intent shareIntent = new Intent(Intent.ACTION_SEND);
                shareIntent.setType("text/plain");
                shareIntent.putExtra(Intent.EXTRA_TEXT, textToShare);
                context.startActivity(Intent.createChooser(shareIntent, "Share via WhatsApp"));
            } catch (Exception e) {
                Toast.makeText(context, "WhatsApp is not installed on this device", Toast.LENGTH_SHORT).show();
            }
        }
    }
}
