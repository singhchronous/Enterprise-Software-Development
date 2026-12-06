package com.academicerp.salary.util;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.math.BigDecimal;

import org.junit.jupiter.api.Test;

class IndianMoneyTest {

    @Test
    void formatsWithIndianGrouping() {
        assertEquals("999.00", IndianMoney.format(new BigDecimal("999")));
        assertEquals("1,07,200.00", IndianMoney.format(new BigDecimal("107200")));
        assertEquals("1,23,45,678.09", IndianMoney.format(new BigDecimal("12345678.09")));
    }

    @Test
    void spellsAmountsInLakhAndCrore() {
        assertEquals("One Lakh Seven Thousand Two Hundred Rupees Only",
                IndianMoney.inWords(new BigDecimal("107200")));
        assertEquals("Ninety Six Thousand Three Hundred Rupees and Fifty Paise Only",
                IndianMoney.inWords(new BigDecimal("96300.50")));
        assertEquals("Ten Crore Rupees Only", IndianMoney.inWords(new BigDecimal("100000000")));
    }
}
