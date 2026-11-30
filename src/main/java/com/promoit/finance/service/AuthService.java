package com.promoit.finance.service;

import com.promoit.finance.model.User;
import com.promoit.finance.repository.UserRepository;

/**
 * Сервис для управления пользователями (регистрация и вход).
 */
public class AuthService {

    private final UserRepository userRepository;

    public AuthService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    /**
     * Регистрация нового пользователя.
     */
    public void register(String login, String password) {
        if (login == null || login.trim().isEmpty()) {
            throw new IllegalArgumentException("Логин не может быть пустым.");
        }
        if (password == null || password.trim().isEmpty()) {
            throw new IllegalArgumentException("Пароль не может быть пустым.");
        }
        if (userRepository.exists(login)) {
            throw new IllegalArgumentException("Пользователь с логином '" + login + "' уже существует.");
        }

        User newUser = new User(login, password);
        userRepository.save(newUser);
    }

    /**
     * Вход в систему. Возвращает пользователя, если данные верны.
     */
    public User login(String login, String password) {
        User user = userRepository.findByLogin(login)
                .orElseThrow(() -> new IllegalArgumentException("Пользователь с логином '" + login + "' не найден."));

        if (!user.getPassword().equals(password)) {
            throw new IllegalArgumentException("Неверный пароль.");
        }

        return user;
    }
}