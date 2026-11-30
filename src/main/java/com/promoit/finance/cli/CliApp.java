package com.promoit.finance.cli;

import com.promoit.finance.model.TransactionType;
import com.promoit.finance.model.User;
import com.promoit.finance.model.Wallet;
import com.promoit.finance.service.AuthService;
import com.promoit.finance.service.FinanceService;

import java.math.BigDecimal;
import java.util.*;

/**
 * Консольный интерфейс приложения.
 * Читает команды пользователя и вызывает соответствующие сервисы.
 */
public class CliApp {

    private final AuthService authService;
    private final FinanceService financeService;

    private User currentUser;

    private final Scanner scanner = new Scanner(System.in);

    public CliApp(AuthService authService, FinanceService financeService) {
        this.authService = authService;
        this.financeService = financeService;
    }

    /**
     * Главный метод запуска приложения.
     * Запускает бесконечный цикл чтения команд.
     */
    public void run() {
        System.out.println("╔═══════════════════════════════════════════════════════════╗");
        System.out.println("║       Добро пожаловать в Promo IT Finance Manager!        ║");
        System.out.println("╚═══════════════════════════════════════════════════════════╝");
        printHelp();

        while (true) {
            System.out.print("\n> ");
            String input = scanner.nextLine().trim();

            if (input.isEmpty()) {
                continue;
            }

            String[] parts = input.split("\\s+");
            String command = parts[0].toLowerCase();

            try {
                if (!handleCommand(command, parts)) {
                    break;
                }
            } catch (Exception e) {
                System.out.println(" Ошибка: " + e.getMessage());
            }
        }
    }

    /**
     * Обрабатывает одну команду пользователя.
     * @return true если нужно продолжить работу, false если нужно выйти
     */
    private boolean handleCommand(String command, String[] parts) {
        switch (command) {
            case "exit":
            case "quit":
                return handleExit();

            case "help":
                printHelp();
                return true;

            case "register":
                handleRegister(parts);
                return true;

            case "login":
                handleLogin(parts);
                return true;

            case "logout":
                handleLogout();
                return true;

            case "add_income":
                handleAddTransaction(parts, TransactionType.INCOME);
                return true;

            case "add_expense":
                handleAddTransaction(parts, TransactionType.EXPENSE);
                return true;

            case "set_budget":
            case "edit_budget":
                handleSetBudget(parts);
                return true;

            case "stats":
                handleStats(parts);
                return true;

            case "transfer":
                handleTransfer(parts);
                return true;

            default:
                System.out.println(" Неизвестная команда. Введите 'help' для списка команд.");
                return true;
        }
    }

    /**
     * Обработчик команды exit/quit.
     */
    private boolean handleExit() {
        if (currentUser != null) {
            financeService.saveAllWallets();
            System.out.println(" Данные сохранены. До свидания, " + currentUser.getLogin() + "!");
        } else {
            System.out.println(" До свидания!");
        }
        return false;
    }

    /**
     * Обработчик команды register.
     * Формат: register <login> <password>
     */
    private void handleRegister(String[] parts) {
        if (parts.length < 3) {
            throw new IllegalArgumentException("Формат: register <login> <password>");
        }

        String login = parts[1];
        String password = parts[2];

        authService.register(login, password);
        System.out.println(" Пользователь '" + login + "' успешно зарегистрирован.");
    }

    /**
     * Обработчик команды login.
     * Формат: login <login> <password>
     */
    private void handleLogin(String[] parts) {
        if (parts.length < 3) {
            throw new IllegalArgumentException("Формат: login <login> <password>");
        }

        String login = parts[1];
        String password = parts[2];

        currentUser = authService.login(login, password);

        financeService.getOrLoadWallet(currentUser.getLogin());

        System.out.println(" Вход выполнен. Добро пожаловать, " + currentUser.getLogin() + "!");
    }

    /**
     * Обработчик команды logout.
     */
    private void handleLogout() {
        if (currentUser == null) {
            System.out.println("Вы не авторизованы.");
            return;
        }

        // Сохраняем данные при выходе
        financeService.saveAllWallets();

        System.out.println("Вы вышли из аккаунта " + currentUser.getLogin() + ".");
        currentUser = null;
    }

    /**
     * Обработчик команд add_income и add_expense.
     * Формат: add_income <category> <amount> [description]
     * Формат: add_expense <category> <amount> [description]
     */
    private void handleAddTransaction(String[] parts, TransactionType type) {
        checkAuth(); // Проверяем, что пользователь авторизован

        if (parts.length < 3) {
            throw new IllegalArgumentException(
                    "Формат: add_" + type.name().toLowerCase() + " <category> <amount> [description]"
            );
        }

        String category = parts[1];
        BigDecimal amount;

        try {
            amount = new BigDecimal(parts[2]);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Сумма должна быть числом. Пример: 500 или 1500.50");
        }

        if (amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Сумма должна быть больше нуля.");
        }

        String description = "";
        if (parts.length > 3) {
            description = String.join(" ", Arrays.copyOfRange(parts, 3, parts.length));
        }

        Wallet wallet = financeService.getOrLoadWallet(currentUser.getLogin());
        financeService.addTransaction(wallet, type, category, amount, description);

        String typeName = type == TransactionType.INCOME ? "Доход" : "Расход";
        System.out.println(" " + typeName + " добавлен: " + category + " — " + amount);
        System.out.println(" Текущий баланс: " + wallet.getBalance());
    }

    /**
     * Обработчик команды set_budget.
     * Формат: set_budget <category> <amount>
     */
    private void handleSetBudget(String[] parts) {
        checkAuth();

        if (parts.length < 3) {
            throw new IllegalArgumentException("Формат: set_budget <category> <amount>");
        }

        String category = parts[1];
        BigDecimal limit;

        try {
            limit = new BigDecimal(parts[2]);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Сумма должна быть числом.");
        }

        Wallet wallet = financeService.getOrLoadWallet(currentUser.getLogin());
        financeService.setBudget(wallet, category, limit);

        System.out.println("Бюджет для категории '" + category + "' установлен: " + limit);
    }

    /**
     * Обработчик команды stats.
     * Формат: stats [category1] [category2] ...
     * Можно передать несколько категорий для фильтрации.
     */
    private void handleStats(String[] parts) {
        checkAuth();

        Wallet wallet = financeService.getOrLoadWallet(currentUser.getLogin());

        List<String> filterCategories = null;
        if (parts.length > 1) {
            filterCategories = Arrays.asList(Arrays.copyOfRange(parts, 1, parts.length));
        }


        String login = currentUser.getLogin().toUpperCase();
        System.out.println("║           СТАТИСТИКА ДЛЯ " + login + " ║");

        System.out.println("\n Общий баланс: " + wallet.getBalance());
        System.out.println(" Общий доход: " + wallet.getTotalIncome());
        System.out.println(" Общий расход: " + wallet.getTotalExpense());

        System.out.println("\n── Доходы по категориям ──");
        Map<String, BigDecimal> incomeStats = financeService.getStatsByCategories(
                wallet, TransactionType.INCOME, filterCategories
        );
        printCategoryStats(incomeStats);

        System.out.println("\n── Расходы по категориям ──");
        Map<String, BigDecimal> expenseStats = financeService.getStatsByCategories(
                wallet, TransactionType.EXPENSE, filterCategories
        );
        printCategoryStats(expenseStats);

        System.out.println("\n── Бюджеты по категориям ──");
        if (wallet.getBudgets().isEmpty()) {
            System.out.println("  Бюджеты не установлены.");
        } else {
            wallet.getBudgets().forEach((category, limit) -> {
                BigDecimal spent = expenseStats.getOrDefault(category, BigDecimal.ZERO);
                BigDecimal remaining = limit.subtract(spent);

                String status = "";
                if (remaining.compareTo(BigDecimal.ZERO) < 0) {
                    status = " 🚨 ПРЕВЫШЕН";
                } else if (remaining.compareTo(limit.multiply(new BigDecimal("0.2"))) <= 0) {
                    status = " ⚠️ МАЛО";
                }

                System.out.printf("  %-20s Лимит: %10s | Потрачено: %10s | Остаток: %10s%s%n",
                        category, limit, spent, remaining, status);
            });
        }

        System.out.println("\n═══════════════════════════════════════════════════════════");
    }

    /**
     * Выводит статистику по категориям в красивом формате.
     */
    private void printCategoryStats(Map<String, BigDecimal> stats) {
        if (stats.isEmpty()) {
            System.out.println("  Нет данных.");
            return;
        }

        stats.forEach((category, amount) ->
                System.out.printf("  %-20s %s%n", category + ":", amount)
        );
    }

    /**
     * Обработчик команды transfer.
     * Формат: transfer <to_login> <amount>
     */
    private void handleTransfer(String[] parts) {
        checkAuth();

        if (parts.length < 3) {
            throw new IllegalArgumentException("Формат: transfer <to_login> <amount>");
        }

        String receiverLogin = parts[1];
        BigDecimal amount;

        try {
            amount = new BigDecimal(parts[2]);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Сумма должна быть числом.");
        }

        if (receiverLogin.equals(currentUser.getLogin())) {
            throw new IllegalArgumentException("Нельзя перевести деньги самому себе.");
        }

        Wallet senderWallet = financeService.getOrLoadWallet(currentUser.getLogin());
        financeService.transfer(senderWallet, receiverLogin, amount);

        System.out.println("Перевод выполнен: " + amount + " → " + receiverLogin);
        System.out.println("Ваш текущий баланс: " + senderWallet.getBalance());
    }

    /**
     * Проверяет, что пользователь авторизован.
     * Если нет — выбрасывает исключение.
     */
    private void checkAuth() {
        if (currentUser == null) {
            throw new IllegalStateException("Сначала выполните команду 'login'.");
        }
    }

    /**
     * Выводит справку по всем командам.
     */
    private void printHelp() {
        System.out.println("\n╔═══════════════════════════════════════════════════════════╗");
        System.out.println("║                    СПИСОК КОМАНД                          ║");
        System.out.println("╚═══════════════════════════════════════════════════════════╝");
        System.out.println("  register <login> <pass>   — Регистрация нового пользователя");
        System.out.println("  login <login> <pass>      — Вход в систему");
        System.out.println("  logout                    — Выход из аккаунта");
        System.out.println("  add_income <cat> <amt>    — Добавить доход");
        System.out.println("  add_expense <cat> <amt>   — Добавить расход");
        System.out.println("  set_budget <cat> <amt>    — Установить бюджет на категорию");
        System.out.println("  stats [cat1] [cat2]       — Показать статистику");
        System.out.println("  transfer <login> <amt>    — Перевод другому пользователю");
        System.out.println("  help                      — Показать эту справку");
        System.out.println("  exit                      — Сохранить и выйти");
        System.out.println("═══════════════════════════════════════════════════════════");
    }
}