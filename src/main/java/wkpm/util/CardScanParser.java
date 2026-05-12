package wkpm.util;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;

public class CardScanParser {

    private static final SimpleDateFormat EXPIRY_INPUT = new SimpleDateFormat("yyyyddMM");

    static {
        EXPIRY_INPUT.setLenient(false);
    }

    /**
     * Extracts the service number from an MD58 mag stripe string.
     * Format: fields delimited by \^ — service number is at index 3, last char trimmed.
     * Returns the raw input unchanged if it doesn't match the mag stripe format.
     */
    public static String convertToServiceNo(String input) {
        if (input == null) return null;
        String[] parts = input.split("\\^");
        if (parts.length < 4) return input;
        String serviceNo = parts[3];
        if (serviceNo.isEmpty()) return input;
        return serviceNo.substring(0, serviceNo.length() - 1);
    }

    /**
     * Extracts the expiry date from an MD58 mag stripe string.
     * Returns null if the input doesn't contain expiry data.
     */
    public static Date extractExpiryDate(String input) {
        if (input == null) return null;
        String[] parts = input.split("\\^");
        if (parts.length < 6) return null;
        String dateStr = parts[5];
        if (dateStr.isEmpty()) return null;
        dateStr = dateStr.substring(0, dateStr.length() - 1);
        try {
            return EXPIRY_INPUT.parse(dateStr);
        } catch (ParseException e) {
            return null;
        }
    }

    /** Returns true if the input string looks like an MD58 mag stripe scan. */
    public static boolean isMagStripe(String input) {
        return input != null && input.split("\\^").length >= 4;
    }
}
