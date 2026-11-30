package com.promoit.finance.service;

import com.promoit.finance.model.TransactionType;
import com.promoit.finance.model.Wallet;

import java.math.BigDecimal;

/**
 * Сервис для проверки лимитов и отправки уведомлений пользователю.
 */
public class NotificationService {

    /**
     * Проверяет, не превышен ли бюджет по конкретной категории.
     */
    public void checkBudgetWarnings(Wallet wallet, String category) {
        BigDecimal budgetLimit = wallet.getBudgets().get(category);
        if (budgetLimit == null) {
            return;
        }

        BigDecimal spent = calculateSpent(wallet, category);

        if (spent.compareTo(budgetLimit) > 0) {
            BigDecimal overage = spent.subtract(budgetLimit);
            System.out.println(" ВНИМАНИЕ: Бюджет категории '" + category + "' ПРЕВЫШЕН на " + overage + "!");
        } else if (spent.compareTo(budgetLimit.multiply(new BigDecimal("0.8"))) > 0) {
            System.out.println(" ПРЕДУПРЕЖДЕНИЕ: Вы использовали более 80% бюджета категории '" + category + "'.");
        }
    }

    /**
     * Проверяет, не ушел ли общий баланс в минус.
     */
    public void checkOverallBalance(Wallet wallet) {
        if (wallet.getBalance().compareTo(BigDecimal.ZERO) < 0) {
            System.out.println(" КРИТИЧНО: Ваши общие расходы превысили доходы! Баланс ушел в минус.");
        }
    }

    // Вспомогательный метод для подсчета трат по категории
    private BigDecimal calculateSpent(Wallet wallet, String category) {
        return wallet.getTransactions().stream()
                .filter(t -> t.getType() == TransactionType.EXPENSE)
                .filter(t -> t.getCategory().equalsIgnoreCase(category))
                .map(t -> t.getAmount())
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }
}