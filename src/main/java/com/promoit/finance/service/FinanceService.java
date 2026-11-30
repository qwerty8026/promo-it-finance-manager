package com.promoit.finance.service;

import com.promoit.finance.model.Transaction;
import com.promoit.finance.model.TransactionType;
import com.promoit.finance.model.Wallet;
import com.promoit.finance.repository.WalletRepository;

import java.math.BigDecimal;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Главный сервис для работы с финансами.
 */
public class FinanceService {

    private final WalletRepository walletRepository;
    private final NotificationService notificationService;

    private final Map<String, Wallet> activeWallets = new HashMap<>();

    public FinanceService(WalletRepository walletRepository, NotificationService notificationService) {
        this.walletRepository = walletRepository;
        this.notificationService = notificationService;
    }

    /**
     * Получает кошелёк пользователя. Сначала ищет в памяти, потом в файле,
     * если нет - создает новый.
     */
    public Wallet getOrLoadWallet(String login) {
        if (!activeWallets.containsKey(login)) {
            Wallet wallet = walletRepository.load(login).orElse(new Wallet(login));
            activeWallets.put(login, wallet);
        }
        return activeWallets.get(login);
    }

    public void saveAllWallets() {
        activeWallets.values().forEach(walletRepository::save);
        System.out.println("💾 Все данные успешно сохранены на диск.");
    }

    /**
     * Добавление дохода или расхода.
     */
    public void addTransaction(Wallet wallet, TransactionType type, String category, BigDecimal amount, String description) {
        if (amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Сумма операции должна быть больше нуля.");
        }

        String id = UUID.randomUUID().toString();
        Transaction transaction = new Transaction(id, type, amount, category, description);

        wallet.addTransaction(transaction);

        if (type == TransactionType.EXPENSE) {
            notificationService.checkBudgetWarnings(wallet, category);
        }
        notificationService.checkOverallBalance(wallet);
    }

    public void setBudget(Wallet wallet, String category, BigDecimal limit) {
        if (limit.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("Лимит бюджета не может быть отрицательным.");
        }
        wallet.setBudget(category, limit);
    }

    /**
     * Перевод средств между пользователями.
     */
    public void transfer(Wallet sender, String receiverLogin, BigDecimal amount) {
        if (amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Сумма перевода должна быть больше нуля.");
        }
        if (sender.getBalance().compareTo(amount) < 0) {
            throw new IllegalArgumentException("Недостаточно средств для перевода.");
        }

        Wallet receiver = getOrLoadWallet(receiverLogin);

        addTransaction(sender, TransactionType.EXPENSE, "Перевод пользователю " + receiverLogin, amount, "Перевод");

        addTransaction(receiver, TransactionType.INCOME, "Перевод от " + sender.getOwnerLogin(), amount, "Перевод");
    }

    /**
     * Подсчет статистики по категориям с возможностью фильтрации.
     */
    public Map<String, BigDecimal> getStatsByCategories(Wallet wallet, TransactionType type, List<String> filterCategories) {
        return wallet.getTransactions().stream()
                .filter(t -> t.getType() == type)
                // Если список категорий для фильтра пуст, берем все. Иначе фильтруем.
                .filter(t -> filterCategories == null || filterCategories.isEmpty() ||
                        filterCategories.stream().anyMatch(c -> c.equalsIgnoreCase(t.getCategory())))
                .collect(Collectors.groupingBy(
                        Transaction::getCategory,
                        Collectors.reducing(BigDecimal.ZERO, Transaction::getAmount, BigDecimal::add)
                ));
    }
}