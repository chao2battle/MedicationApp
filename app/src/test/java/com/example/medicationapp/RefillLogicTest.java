package com.example.medicationapp;

import static org.junit.Assert.assertEquals;

import org.junit.Test;

public class RefillLogicTest {

    @Test
    public void refillAddsToCurrentAmount() {
        assertEquals(35, RefillLogic.applyRefill(5, 30));
    }

    @Test
    public void refillFromEmpty() {
        assertEquals(30, RefillLogic.applyRefill(0, 30));
    }

    @Test
    public void negativeStoredAmountIsTreatedAsZero() {
        assertEquals(30, RefillLogic.applyRefill(-4, 30));
    }

    @Test
    public void refillThatWouldOverflowIsRejected() {
        assertEquals(RefillLogic.INVALID, RefillLogic.applyRefill(Integer.MAX_VALUE, 1));
    }

    @Test
    public void refillAmountMustBePositiveWholeNumber() {
        assertEquals(30, RefillLogic.parseRefillAmount("30"));
        assertEquals(30, RefillLogic.parseRefillAmount(" 30 "));
        assertEquals(RefillLogic.INVALID, RefillLogic.parseRefillAmount("0"));
        assertEquals(RefillLogic.INVALID, RefillLogic.parseRefillAmount("-5"));
        assertEquals(RefillLogic.INVALID, RefillLogic.parseRefillAmount(""));
        assertEquals(RefillLogic.INVALID, RefillLogic.parseRefillAmount("abc"));
        assertEquals(RefillLogic.INVALID, RefillLogic.parseRefillAmount("2.5"));
        assertEquals(RefillLogic.INVALID, RefillLogic.parseRefillAmount(null));
    }

    @Test
    public void blankNotificationDaysKeepsCurrentValue() {
        assertEquals(7, RefillLogic.parseNotificationDays("", 7));
        assertEquals(7, RefillLogic.parseNotificationDays("   ", 7));
        assertEquals(7, RefillLogic.parseNotificationDays(null, 7));
    }

    @Test
    public void notificationDaysAcceptsZeroOrMore() {
        assertEquals(0, RefillLogic.parseNotificationDays("0", 7));
        assertEquals(10, RefillLogic.parseNotificationDays("10", 7));
        assertEquals(RefillLogic.INVALID, RefillLogic.parseNotificationDays("-1", 7));
        assertEquals(RefillLogic.INVALID, RefillLogic.parseNotificationDays("x", 7));
    }
}
