package com.example.medicationapp;

/**
 * Pure refill rules, kept separate from the screen so they can be unit tested
 * (see app/src/test/.../RefillLogicTest.java).
 *
 * Team decision: a refill ADDS the entered amount to what is left
 * (5 left + 30 refilled = 35).
 */
public final class RefillLogic {

    /** Returned by the parse methods when the input is not acceptable. */
    public static final int INVALID = -1;

    private RefillLogic() {
    }

    /** Refill amount must be a whole number greater than 0. */
    public static int parseRefillAmount(String text) {
        int value = parseNonNegative(text);
        return value > 0 ? value : INVALID;
    }

    /** Notification days: blank keeps the current value; otherwise a whole number 0 or more. */
    public static int parseNotificationDays(String text, int currentDays) {
        if (text == null || text.trim().isEmpty()) {
            return currentDays;
        }
        return parseNonNegative(text);
    }

    /** New total after a refill, or INVALID if it would overflow. */
    public static int applyRefill(int currentAmount, int refillAmount) {
        try {
            return Math.addExact(Math.max(currentAmount, 0), refillAmount);
        } catch (ArithmeticException e) {
            return INVALID;
        }
    }

    private static int parseNonNegative(String text) {
        if (text == null) {
            return INVALID;
        }
        try {
            int value = Integer.parseInt(text.trim());
            return value >= 0 ? value : INVALID;
        } catch (NumberFormatException e) {
            return INVALID;
        }
    }
}
