package com.promoit.finance.service;

import com.promoit.finance.model.TransactionType;
import com.promoit.finance.model.Wallet;
import com.promoit.finance.repository.JsonFileWalletRepository;
import com.promoit.finance.repository.WalletRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Тесты для FinanceService.
 * Проверяем транзакции, бюджеты, переводы и статистику.
 */
class FinanceServiceTest {

    private FinanceService financeService;
    private WalletRepository walletRepository;
    private NotificationService notificationService;

    @BeforeEach
    void setUp() {
        walletRepository = new JsonFileWalletRepository();
        notificationService = new NotificationService();
        financeService = new FinanceService(walletRepository, notificationService);
    }

    @Test
    void testAddIncomeIncreasesBalance() {
        Wallet wallet = financeService.getOrLoadWallet("testUser");

        financeService.addTransaction(wallet, TransactionType.INCOME, "Зарплата", new BigDecimal("50000"), "");

        assertEquals(new BigDecimal("50000"), wallet.getBalance());
    }

    @Test
    void testAddExpenseDecreasesBalance() {
        Wallet wallet = financeService.getOrLoadWallet("testUser");

        financeService.addTransaction(wallet, TransactionType.INCOME, "Зарплата", new BigDecimal("50000"), "");
        financeService.addTransaction(wallet, TransactionType.EXPENSE, "Еда", new BigDecimal("300"), "");

        assertEquals(new BigDecimal("49700"), wallet.getBalance());
    }

    @Test
    void testAddTransactionWithZeroAmount() {
        Wallet wallet = financeService.getOrLoadWallet("testUser");

        assertThrows(IllegalArgumentException.class, () -> {
            financeService.addTransaction(wallet, TransactionType.INCOME, "Зарплата", BigDecimal.ZERO, "");
        });
    }

    @Test
    void testAddTransactionWithNegativeAmount() {
        Wallet wallet = financeService.getOrLoadWallet("testUser");

        assertThrows(IllegalArgumentException.class, () -> {
            financeService.addTransaction(wallet, TransactionType.EXPENSE, "Еда", new BigDecimal("-100"), "");
        });
    }

    @Test
    void testSetBudget() {
        Wallet wallet = financeService.getOrLoadWallet("testUser");

        financeService.setBudget(wallet, "Еда", new BigDecimal("5000"));

        assertEquals(new BigDecimal("5000"), wallet.getBudgets().get("Еда"));
    }

    @Test
    void testSetBudgetWithNegativeLimit() {
        Wallet wallet = financeService.getOrLoadWallet("testUser");

        assertThrows(IllegalArgumentException.class, () -> {
            financeService.setBudget(wallet, "Еда", new BigDecimal("-100"));
        });
    }

    @Test
    void testTransferBetweenUsers() {
        Wallet sender = financeService.getOrLoadWallet("sender");
        Wallet receiver = financeService.getOrLoadWallet("receiver");

        financeService.addTransaction(sender, TransactionType.INCOME, "Зарплата", new BigDecimal("10000"), "");

        financeService.transfer(sender, "receiver", new BigDecimal("3000"));

        assertEquals(new BigDecimal("7000"), sender.getBalance());
        assertEquals(new BigDecimal("3000"), receiver.getBalance());
    }

    @Test
    void testTransferWithInsufficientFunds() {
        Wallet sender = financeService.getOrLoadWallet("sender");
        Wallet receiver = financeService.getOrLoadWallet("receiver");

        assertThrows(IllegalArgumentException.class, () -> {
            financeService.transfer(sender, "receiver", new BigDecimal("1000"));
        });
    }

    @Test
    void testTransferToSelf() {
        Wallet sender = financeService.getOrLoadWallet("sender");

        assertThrows(IllegalArgumentException.class, () -> {
            financeService.transfer(sender, "sender", new BigDecimal("100"));
        });
    }

    @Test
    void testGetStatsByCategories() {
        Wallet wallet = financeService.getOrLoadWallet("testUser");

        financeService.addTransaction(wallet, TransactionType.INCOME, "Зарплата", new BigDecimal("50000"), "");
        financeService.addTransaction(wallet, TransactionType.INCOME, "Бонус", new BigDecimal("10000"), "");
        financeService.addTransaction(wallet, TransactionType.EXPENSE, "Еда", new BigDecimal("3000"), "");
        financeService.addTransaction(wallet, TransactionType.EXPENSE, "Еда", new BigDecimal("2000"), "");
        financeService.addTransaction(wallet, TransactionType.EXPENSE, "Развлечения", new BigDecimal("5000"), "");

        Map<String, BigDecimal> expenseStats = financeService.getStatsByCategories(
                wallet, TransactionType.EXPENSE, null
        );

        assertEquals(new BigDecimal("5000"), expenseStats.get("Еда"));
        assertEquals(new BigDecimal("5000"), expenseStats.get("Развлечения"));
    }

    @Test
    void testGetStatsByCategoriesWithFilter() {
        Wallet wallet = financeService.getOrLoadWallet("testUser");

        financeService.addTransaction(wallet, TransactionType.EXPENSE, "Еда", new BigDecimal("3000"), "");
        financeService.addTransaction(wallet, TransactionType.EXPENSE, "Развлечения", new BigDecimal("5000"), "");
        financeService.addTransaction(wallet, TransactionType.EXPENSE, "Транспорт", new BigDecimal("1000"), "");

        Map<String, BigDecimal> stats = financeService.getStatsByCategories(
                wallet, TransactionType.EXPENSE, List.of("Еда", "Транспорт")
        );

        assertEquals(2, stats.size());
        assertEquals(new BigDecimal("3000"), stats.get("Еда"));
        assertEquals(new BigDecimal("1000"), stats.get("Транспорт"));
        assertNull(stats.get("Развлечения"));
    }
}