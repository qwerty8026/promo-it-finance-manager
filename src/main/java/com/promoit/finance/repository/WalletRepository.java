package com.promoit.finance.repository;

import com.promoit.finance.model.Wallet;
import java.util.Optional;

/**
 * Интерфейс для работы с кошельками (сохранение и загрузка).
 */
public interface WalletRepository {

    void save(Wallet wallet);

    Optional<Wallet> load(String ownerLogin);
}