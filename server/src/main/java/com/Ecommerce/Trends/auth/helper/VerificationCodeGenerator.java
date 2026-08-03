package com.Ecommerce.Trends.auth.helper;

import java.util.Random;

/**
 * Utility class to generate 6-digit numeric verification codes
 * used for email-based user verification.
 */
public class VerificationCodeGenerator {

    private static final int CODE_LOWER_BOUND = 100000;
    private static final int CODE_UPPER_BOUND = 900000;

    public static String generateCode() {
        Random randomGenerator = new Random();
        int numericCode = CODE_LOWER_BOUND + randomGenerator.nextInt(CODE_UPPER_BOUND);
        return String.valueOf(numericCode);
    }
}
