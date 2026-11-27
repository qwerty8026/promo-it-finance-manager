package com.promoit.finance.model;

/**
 * Перечисление типов финансовых операций.
 * Может принимать только два значения: INCOME (доход) или EXPENSE (расход).
 */
public enum TransactionType {
    INCOME,   // Доход (зарплата, бонус, подарок)
    EXPENSE   // Расход (еда, развлечения, транспорт)
}