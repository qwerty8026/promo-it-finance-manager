package com.promoit.finance.repository;

import com.promoit.finance.model.User;
import java.util.Optional;

/**
 * Интерфейс (контракт) для работы с пользователями.
 * Описывает, ЧТО мы можем делать с пользователями, но не КАК.
 */
public interface UserRepository {

    void save(User user);

    Optional<User> findByLogin(String login);

    boolean exists(String login);
}