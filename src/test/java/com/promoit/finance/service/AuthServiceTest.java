package com.promoit.finance.service;

import com.promoit.finance.model.User;
import com.promoit.finance.repository.InMemoryUserRepository;
import com.promoit.finance.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Тесты для AuthService.
 * Проверяем регистрацию, логин и валидацию данных.
 */
class AuthServiceTest {

    private AuthService authService;
    private UserRepository userRepository;

    @BeforeEach
    void setUp() {
        userRepository = new InMemoryUserRepository();
        authService = new AuthService(userRepository);
    }

    @Test
    void testSuccessfulRegistration() {
        authService.register("ivan", "password123");

        assertTrue(userRepository.exists("ivan"));
        User user = userRepository.findByLogin("ivan").orElse(null);
        assertNotNull(user);
        assertEquals("password123", user.getPassword());
    }

    @Test
    void testRegistrationWithEmptyLogin() {
        assertThrows(IllegalArgumentException.class, () -> {
            authService.register("", "password123");
        });
    }

    @Test
    void testRegistrationWithEmptyPassword() {
        assertThrows(IllegalArgumentException.class, () -> {
            authService.register("ivan", "");
        });
    }

    @Test
    void testRegistrationWithDuplicateLogin() {
        authService.register("ivan", "password123");

        assertThrows(IllegalArgumentException.class, () -> {
            authService.register("ivan", "anotherPassword");
        });
    }

    @Test
    void testSuccessfulLogin() {
        authService.register("ivan", "password123");

        User user = authService.login("ivan", "password123");

        assertNotNull(user);
        assertEquals("ivan", user.getLogin());
    }

    @Test
    void testLoginWithWrongPassword() {
        authService.register("ivan", "password123");

        assertThrows(IllegalArgumentException.class, () -> {
            authService.login("ivan", "wrongPassword");
        });
    }

    @Test
    void testLoginWithNonExistentUser() {
        assertThrows(IllegalArgumentException.class, () -> {
            authService.login("nonexistent", "password123");
        });
    }
}