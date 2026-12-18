package com.example.eventease;

import android.content.Context;
import android.content.SharedPreferences;

import java.text.NumberFormat;
import java.util.Locale;

/**
 * Helper class managing Multi-Currency Support (PKR, USD, AED, SAR).
 * Allows dynamic conversion of PKR amounts across the app.
 */
public class EventEaseCurrencyHelper {

    public static final String PREF_NAME = "EventEaseCurrencyPrefs";
    public static final String KEY_CURRENCY = "selected_currency_code";

    public static final String CURRENCY_PKR = "PKR";
    public static final String CURRENCY_USD = "USD";
    public static final String CURRENCY_AED = "AED";
    public static final String CURRENCY_SAR = "SAR";

    public static final String[] SUPPORTED_CURRENCIES = new String[]{
            CURRENCY_PKR,
            CURRENCY_USD,
            CURRENCY_AED,
            CURRENCY_SAR
    };

    public static final String[] CURRENCY_LABELS = new String[]{
            "🇵🇰  PKR (Pakistani Rupee)",
            "🇺🇸  USD (US Dollar - $)",
            "🇦🇪  AED (UAE Dirham)",
            "🇸🇦  SAR (Saudi Riyal)"
    };

    // Conversion rates relative to 1 PKR
    private static final double RATE_PKR = 1.0;
    private static final double RATE_USD = 0.0036;  // ~278 PKR/USD
    private static final double RATE_AED = 0.0132;  // ~75.8 PKR/AED
    private static final double RATE_SAR = 0.0135;  // ~74.1 PKR/SAR

    private EventEaseCurrencyHelper() {
    }

    public static String getSavedCurrency(Context context) {
        if (context == null) return CURRENCY_PKR;
        try {
            SharedPreferences prefs = context.getApplicationContext()
                    .getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
            return prefs.getString(KEY_CURRENCY, CURRENCY_PKR);
        } catch (Exception e) {
            return CURRENCY_PKR;
        }
    }

    public static void setSavedCurrency(Context context, String currencyCode) {
        if (context == null || currencyCode == null) return;
        try {
            SharedPreferences.Editor editor = context.getApplicationContext()
                    .getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE).edit();
            editor.putString(KEY_CURRENCY, currencyCode);
            editor.apply();
        } catch (Exception ignored) {
        }
    }

    public static double getConversionRate(String currencyCode) {
        if (CURRENCY_USD.equalsIgnoreCase(currencyCode)) return RATE_USD;
        if (CURRENCY_AED.equalsIgnoreCase(currencyCode)) return RATE_AED;
        if (CURRENCY_SAR.equalsIgnoreCase(currencyCode)) return RATE_SAR;
        return RATE_PKR;
    }

    public static String getCurrencySymbol(String currencyCode) {
        if (CURRENCY_USD.equalsIgnoreCase(currencyCode)) return "$";
        if (CURRENCY_AED.equalsIgnoreCase(currencyCode)) return "AED ";
        if (CURRENCY_SAR.equalsIgnoreCase(currencyCode)) return "SAR ";
        return "Rs. ";
    }

    public static String formatAmount(Context context, double pkrAmount) {
        String code = getSavedCurrency(context);
        double rate = getConversionRate(code);
        double converted = pkrAmount * rate;
        String symbol = getCurrencySymbol(code);

        NumberFormat formatter = NumberFormat.getNumberInstance(Locale.US);
        if (CURRENCY_USD.equalsIgnoreCase(code)) {
            formatter.setMaximumFractionDigits(2);
            formatter.setMinimumFractionDigits(0);
            return symbol + formatter.format(converted);
        } else if (CURRENCY_PKR.equalsIgnoreCase(code)) {
            formatter.setMaximumFractionDigits(0);
            return symbol + formatter.format((long) converted);
        } else {
            formatter.setMaximumFractionDigits(1);
            return symbol + formatter.format(converted);
        }
    }

    public static String formatAmount(Context context, String rawAmountStr) {
        if (rawAmountStr == null || rawAmountStr.trim().isEmpty()) {
            return formatAmount(context, 0);
        }
        try {
            String cleaned = rawAmountStr.replaceAll("[^0-9.]", "").trim();
            if (cleaned.isEmpty()) return rawAmountStr;
            double amount = Double.parseDouble(cleaned);
            return formatAmount(context, amount);
        } catch (Exception e) {
            return rawAmountStr;
        }
    }
}
