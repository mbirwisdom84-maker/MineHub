package com.minehaul.common.util;

import java.util.regex.Pattern;

public class PhoneUtil {

    private static final Pattern GHANA_PHONE_PATTERN = Pattern.compile("^(\\+233|0)\\d{9}$");
    private static final Pattern INTERNATIONAL_PATTERN = Pattern.compile("^\\+233\\d{9}$");

    public static boolean isValidGhanaPhone(String phone) {
        if (phone == null) return false;
        return GHANA_PHONE_PATTERN.matcher(phone.trim()).matches();
    }

    public static String normalizePhone(String phone) {
        if (phone == null) return null;
        String cleaned = phone.trim().replaceAll("\\s+", "");
        if (cleaned.startsWith("0")) {
            return "+233" + cleaned.substring(1);
        }
        if (cleaned.startsWith("+233")) {
            return cleaned;
        }
        return cleaned;
    }

    public static String maskPhone(String phone) {
        String normalized = normalizePhone(phone);
        if (normalized == null) return null;
        return normalized.substring(0, 5) + "****" + normalized.substring(9);
    }
}

