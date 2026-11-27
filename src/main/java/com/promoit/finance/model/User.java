package com.promoit.finance.model;

import java.util.Objects;

/**
 * Класс представляет пользователя системы.
 * Каждый пользователь имеет уникальный логин и пароль.
 */
public class User {

    // Логин пользователя (уникальный идентификатор)
    private String login;

    // Пароль пользователя
    // В реальном проекте здесь был бы хэш пароля, но для учебного проекта оставим строку
    private String password;

    /**
     * Конструктор для создания нового пользователя.
     * @param login логин пользователя
     * @param password пароль пользователя
     */
    public User(String login, String password) {
        this.login = login;
        this.password = password;
    }

    // Геттеры

    public String getLogin() {
        return login;
    }

    public String getPassword() {
        return password;
    }

    // Сеттеры

    public void setLogin(String login) {
        this.login = login;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    /**
     * Метод equals для сравнения пользователей по логину.
     * Нужен для корректной работы коллекций (HashMap, HashSet).
     */
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        User user = (User) o;
        return Objects.equals(login, user.login);
    }

    /**
     * Метод hashCode для корректной работы с HashMap.
     * Должен быть переопределён вместе с equals.
     */
    @Override
    public int hashCode() {
        return Objects.hash(login);
    }

    /**
     * Метод для красивого вывода пользователя.
     */
    @Override
    public String toString() {
        return "User{login='" + login + "'}";
    }
}