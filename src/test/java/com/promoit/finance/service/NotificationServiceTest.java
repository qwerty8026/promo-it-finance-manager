package com.promoit.finance.service;

import com.promoit.finance.model.TransactionType;
import com.promoit.finance.model.Wallet;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Тесты для NotificationService.
 * Проверяем уведомления о бюджетах и балансе.
 */
class NotificationServiceTest {

    private NotificationService notificationService;
    private ByteArrayOutputStream outputStream;
    private PrintStream originalOut;

    @BeforeEach
    void setUp() {
        notificationService = new NotificationService();

        outputStream = new ByteArrayOutputStream();
        originalOut = System.out;
        System.setOut(new PrintStream(outputStream));
    }

    @Test
    void testCheckBudgetWarningsNoBudget() {
        Wallet wallet = new Wallet("testUser");
        wallet.addTransaction(new com.promoit.finance.model.Transaction(
                "1", TransactionType.EXPENSE, new BigDecimal("100"), "Еда", ""
        ));

        notificationService.checkBudgetWarnings(wallet, "Еда");

        String output = outputStream.toString();
        assertFalse(output.contains("ПРЕВЫШЕН"));
        assertFalse(output.contains("ПРЕДУПРЕЖДЕНИЕ"));
    }

    @Test
    void testCheckBudgetWarningsWithinLimit() {
        Wallet wallet = new Wallet("testUser");
        wallet.setBudget("Еда", new BigDecimal("5000"));
        wallet.addTransaction(new com.promoit.finance.model.Transaction(
                "1", TransactionType.EXPENSE, new BigDecimal("1000"), "Еда", ""
        ));

        notificationService.checkBudgetWarnings(wallet, "Еда");

        String output = outputStream.toString();
        assertFalse(output.contains("ПРЕВЫШЕН"));
        assertFalse(output.contains("ПРЕДУПРЕЖДЕНИЕ"));
    }

    @Test
    void testCheckBudgetWarningsAt80Percent() {
        Wallet wallet = new Wallet("testUser");
        wallet.setBudget("Еда", new BigDecimal("5000"));
        wallet.addTransaction(new com.promoit.finance.model.Transaction(
                "1", TransactionType.EXPENSE, new BigDecimal("4100"), "Еда", ""
        ));

        notificationService.checkBudgetWarnings(wallet, "Еда");

        String output = outputStream.toString();
        assertTrue(output.contains("ПРЕДУПРЕЖДЕНИЕ"));
        assertTrue(output.contains("80%"));
    }

    @Test
    void testCheckBudgetWarningsOverLimit() {
        Wallet wallet = new Wallet("testUser");
        wallet.setBudget("Еда", new BigDecimal("5000"));
        wallet.addTransaction(new com.promoit.finance.model.Transaction(
                "1", TransactionType.EXPENSE, new BigDecimal("6000"), "Еда", ""
        ));

        notificationService.checkBudgetWarnings(wallet, "Еда");

        String output = outputStream.toString();
        assertTrue(output.contains("ПРЕВЫШЕН"));
    }

    @Test
    void testCheckOverallBalancePositive() {
        Wallet wallet = new Wallet("testUser");
        wallet.addTransaction(new com.promoit.finance.model.Transaction(
                "1", TransactionType.INCOME, new BigDecimal("10000"), "Зарплата", ""
        ));
        wallet.addTransaction(new com.promoit.finance.model.Transaction(
                "2", TransactionType.EXPENSE, new BigDecimal("3000"), "Еда", ""
        ));

        notificationService.checkOverallBalance(wallet);

        String output = outputStream.toString();
        assertFalse(output.contains("КРИТИЧНО"));
    }

    @Test
    void testCheckOverallBalanceNegative() {
        Wallet wallet = new Wallet("testUser");
        wallet.addTransaction(new com.promoit.finance.model.Transaction(
                "1", TransactionType.EXPENSE, new BigDecimal("10000"), "Еда", ""
        ));

        notificationService.checkOverallBalance(wallet);

        String output = outputStream.toString();
        assertTrue(output.contains("КРИТИЧНО"));
        assertTrue(output.contains("превысили доходы"));
    }

    @org.junit.jupiter.api.AfterEach
    void tearDown() {
        System.setOut(originalOut);
    }
}