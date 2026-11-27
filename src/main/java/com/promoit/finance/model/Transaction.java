package com.promoit.finance.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Класс представляет одну финансовую операцию (доход или расход).
 * Пример: "Купил кофе за 300 рублей в категории 'Еда'"
 */
public class Transaction {

    // Уникальный идентификатор транзакции (генерируется автоматически)
    private String id;

    // Тип операции: доход или расход
    private TransactionType type;

    // Сумма операции (используем BigDecimal для точных расчётов с деньгами!)
    private BigDecimal amount;

    // Категория операции (например, "Еда", "Зарплата", "Развлечения")
    private String category;

    // Описание операции (необязательное поле)
    private String description;

    // Дата и время создания транзакции
    private LocalDateTime dateTime;

    /**
     * Конструктор для создания новой транзакции.
     * @param id уникальный идентификатор
     * @param type тип операции (INCOME или EXPENSE)
     * @param amount сумма операции
     * @param category категория операции
     * @param description описание (может быть пустым)
     */
    public Transaction(String id, TransactionType type, BigDecimal amount,
                       String category, String description) {
        this.id = id;
        this.type = type;
        this.amount = amount;
        this.category = category;
        this.description = description;
        this.dateTime = LocalDateTime.now(); // Автоматически ставим текущее время
    }

    // Геттеры (методы для получения значений полей)

    public String getId() {
        return id;
    }

    public TransactionType getType() {
        return type;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public String getCategory() {
        return category;
    }

    public String getDescription() {
        return description;
    }

    public LocalDateTime getDateTime() {
        return dateTime;
    }

    // Сеттеры (методы для изменения значений полей)

    public void setId(String id) {
        this.id = id;
    }

    public void setType(TransactionType type) {
        this.type = type;
    }

    public void setAmount(BigDecimal amount) {
        this.amount = amount;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public void setDateTime(LocalDateTime dateTime) {
        this.dateTime = dateTime;
    }

    /**
     * Метод для красивого вывода транзакции в консоль.
     * Пример: "2024-01-15 14:30 | РАСХОД | Еда | 300.00 | Кофе"
     */
    @Override
    public String toString() {
        return String.format("%s | %-7s | %-15s | %10.2f | %s",
                dateTime.toString().substring(0, 16), // Обрезаем секунды
                type == TransactionType.INCOME ? "ДОХОД" : "РАСХОД",
                category,
                amount,
                description != null ? description : "");
    }
}