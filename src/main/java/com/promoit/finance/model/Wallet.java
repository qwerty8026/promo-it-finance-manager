package com.promoit.finance.model;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Класс представляет кошелёк пользователя.
 * Хранит все транзакции и бюджеты по категориям.
 */
public class Wallet {


    private String ownerLogin;

    private List<Transaction> transactions;

    private Map<String, BigDecimal> budgets;

    public Wallet() {
        this.ownerLogin = "";
        this.transactions = new ArrayList<>();
        this.budgets = new HashMap<>();
    }

    public Wallet(String ownerLogin) {
        this.ownerLogin = ownerLogin;
        this.transactions = new ArrayList<>();
        this.budgets = new HashMap<>();
    }

    // Геттеры

    public String getOwnerLogin() {
        return ownerLogin;
    }

    public List<Transaction> getTransactions() {
        return transactions;
    }

    public Map<String, BigDecimal> getBudgets() {
        return budgets;
    }

    // Сеттеры

    public void setOwnerLogin(String ownerLogin) {
        this.ownerLogin = ownerLogin;
    }

    public void setTransactions(List<Transaction> transactions) {
        this.transactions = transactions;
    }

    public void setBudgets(Map<String, BigDecimal> budgets) {
        this.budgets = budgets;
    }


    public void addTransaction(Transaction transaction) {
        transactions.add(transaction);
    }


    public void setBudget(String category, BigDecimal limit) {
        budgets.put(category, limit);
    }

    public BigDecimal getBalance() {
        return transactions.stream()
                .map(transaction -> {
                    if (transaction.getType() == TransactionType.INCOME) {
                        return transaction.getAmount(); // Доход прибавляем
                    } else {
                        return transaction.getAmount().negate(); // Расход вычитаем
                    }
                })
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    /**
     * Получить общую сумму доходов.
     * @return сумма всех доходов
     */
    public BigDecimal getTotalIncome() {
        return transactions.stream()
                .filter(t -> t.getType() == TransactionType.INCOME)
                .map(Transaction::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    /**
     * Получить общую сумму расходов.
     * @return сумма всех расходов
     */
    public BigDecimal getTotalExpense() {
        return transactions.stream()
                .filter(t -> t.getType() == TransactionType.EXPENSE)
                .map(Transaction::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    /**
     * Метод для красивого вывода информации о кошельке.
     */
    @Override
    public String toString() {
        return String.format("Wallet{owner='%s', balance=%s, transactions=%d, budgets=%d}",
                ownerLogin, getBalance(), transactions.size(), budgets.size());
    }
}