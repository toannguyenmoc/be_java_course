package com.course.util;

import java.security.SecureRandom;
import java.text.SimpleDateFormat;
import java.util.Date;

public class TransactionCodeGenerator {
    private static final String CHAR_POOL = "ABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789";
    private static final SecureRandom RANDOM = new SecureRandom();

    public static String generateRandomCode(int length) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < length; i++) {
            int idx = RANDOM.nextInt(CHAR_POOL.length());
            sb.append(CHAR_POOL.charAt(idx));
        }
        return sb.toString();
    }

    public static String generateTransactionCode() {
        String date = new SimpleDateFormat("yyyyMMdd").format(new Date());
        String randomPart = generateRandomCode(5);
        return String.format("WSC-%s-%s", date, randomPart);
    }
}

