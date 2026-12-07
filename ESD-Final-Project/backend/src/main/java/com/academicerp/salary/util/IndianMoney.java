package com.academicerp.salary.util;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * Indian-style money text for salary slips:
 * format(107200)  -> "1,07,200.00"
 * inWords(107200) -> "One Lakh Seven Thousand Two Hundred Rupees Only"
 */
public final class IndianMoney {

    private static final String[] ONES = {"", "One", "Two", "Three", "Four", "Five", "Six", "Seven",
            "Eight", "Nine", "Ten", "Eleven", "Twelve", "Thirteen", "Fourteen", "Fifteen", "Sixteen",
            "Seventeen", "Eighteen", "Nineteen"};
    private static final String[] TENS = {"", "", "Twenty", "Thirty", "Forty", "Fifty", "Sixty",
            "Seventy", "Eighty", "Ninety"};

    private IndianMoney() {
    }

    public static String format(BigDecimal amount) {
        BigDecimal value = amount.setScale(2, RoundingMode.HALF_UP);
        boolean negative = value.signum() < 0;
        String plain = value.abs().toPlainString();
        String whole = plain.substring(0, plain.indexOf('.'));
        String fraction = plain.substring(plain.indexOf('.'));

        StringBuilder grouped = new StringBuilder();
        if (whole.length() <= 3) {
            grouped.append(whole);
        } else {
            String lastThree = whole.substring(whole.length() - 3);
            String rest = whole.substring(0, whole.length() - 3);
            // the rest is grouped in twos: 12,34,567
            int firstGroup = rest.length() % 2 == 0 ? 2 : 1;
            grouped.append(rest, 0, firstGroup);
            for (int i = firstGroup; i < rest.length(); i += 2) {
                grouped.append(',').append(rest, i, i + 2);
            }
            grouped.append(',').append(lastThree);
        }
        return (negative ? "-" : "") + grouped + fraction;
    }

    public static String inWords(BigDecimal amount) {
        BigDecimal value = amount.setScale(2, RoundingMode.HALF_UP).abs();
        long rupees = value.longValue();
        int paise = value.remainder(BigDecimal.ONE).movePointRight(2).intValue();

        StringBuilder sb = new StringBuilder();
        sb.append(rupees == 0 ? "Zero" : words(rupees)).append(" Rupees");
        if (paise > 0) {
            sb.append(" and ").append(words(paise)).append(" Paise");
        }
        return sb.append(" Only").toString();
    }

    private static String words(long n) {
        StringBuilder sb = new StringBuilder();
        n = part(sb, n, 10_000_000L, "Crore");
        n = part(sb, n, 100_000L, "Lakh");
        n = part(sb, n, 1_000L, "Thousand");
        n = part(sb, n, 100L, "Hundred");
        if (n > 0) {
            append(sb, belowHundred((int) n));
        }
        return sb.toString();
    }

    private static long part(StringBuilder sb, long n, long unit, String name) {
        if (n >= unit) {
            long count = n / unit;
            // crores can exceed 99, so spell them recursively
            append(sb, (count >= 100 ? words(count) : belowHundred((int) count)) + " " + name);
            return n % unit;
        }
        return n;
    }

    private static String belowHundred(int n) {
        if (n < 20) {
            return ONES[n];
        }
        return TENS[n / 10] + (n % 10 == 0 ? "" : " " + ONES[n % 10]);
    }

    private static void append(StringBuilder sb, String text) {
        if (!sb.isEmpty()) {
            sb.append(' ');
        }
        sb.append(text);
    }
}
