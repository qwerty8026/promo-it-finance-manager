package com.promoit.finance.repository;

import com.promoit.finance.model.User;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

/**
 * Реализация UserRepository, которая хранит данные в оперативной памяти (HashMap).
 */
public class InMemoryUserRepository implements UserRepository {

    // База данных в памяти: ключ = логин, значение = объект User
    private final Map<String, User> users = new HashMap<>();

    @Override
    public void save(User user) {
        users.put(user.getLogin(), user);
    }

    @Override
    public Optional<User> findByLogin(String login) {
        return Optional.ofNullable(users.get(login));
    }

    @Override
    public boolean exists(String login) {
        return users.containsKey(login);
    }
}