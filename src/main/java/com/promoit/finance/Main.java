package com.promoit.finance;

import com.promoit.finance.cli.CliApp;
import com.promoit.finance.repository.InMemoryUserRepository;
import com.promoit.finance.repository.JsonFileWalletRepository;
import com.promoit.finance.repository.UserRepository;
import com.promoit.finance.repository.WalletRepository;
import com.promoit.finance.service.AuthService;
import com.promoit.finance.service.FinanceService;
import com.promoit.finance.service.NotificationService;

/**
 * Точка входа в приложение.
 * Здесь создаются все зависимости и запускается CLI.
 */
public class Main {

    public static void main(String[] args) {
        System.out.println(" Запуск Promo IT Finance Manager...\n");

        // 1. Создаём репозитории (слой данных)
        UserRepository userRepository = new InMemoryUserRepository();
        WalletRepository walletRepository = new JsonFileWalletRepository();

        // 2. Создаём сервисы (бизнес-логика)
        NotificationService notificationService = new NotificationService();
        AuthService authService = new AuthService(userRepository);
        FinanceService financeService = new FinanceService(walletRepository, notificationService);

        // 3. Создаём CLI (пользовательский интерфейс)
        CliApp cliApp = new CliApp(authService, financeService);

        // 4. Запускаем приложение
        cliApp.run();
    }
}