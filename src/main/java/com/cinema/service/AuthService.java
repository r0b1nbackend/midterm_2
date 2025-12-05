package com.cinema.service;

import com.cinema.dao.UserDAO;
import com.cinema.entity.User;

import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.Optional;
import com.cinema.util.SecurityUtil;

public class AuthService {

    private final UserDAO userDAO = new UserDAO();

    // Поле для хранения текущего авторизованного пользователя
    // Если null — значит, никто не вошел в систему
    private User currentUser;

    /**
     * Регистрация нового пользователя
     */
    public boolean register(String username, String password) {
        // 1. Проверяем, не занят ли логин
        if (userDAO.findByUsername(username).isPresent()) {
            System.out.println("Ошибка: Пользователь с таким именем уже существует.");
            return false;
        }

        // 2. Хэшируем пароль (для безопасности)
        String passwordHash = SecurityUtil.hashPassword(password);

        // 3. Создаем пользователя (по умолчанию роль USER)
        User newUser = new User(username, passwordHash, User.Role.USER);

        boolean isSaved = userDAO.save(newUser);
        if (isSaved) {
            System.out.println("Регистрация успешна! Теперь вы можете войти.");
        }
        return isSaved;
    }

    /**
     * Вход в систему
     */
    public boolean login(String username, String password) {
        Optional<User> userOpt = userDAO.findByUsername(username);

        if (userOpt.isEmpty()) {
            System.out.println("Ошибка: Пользователь не найден.");
            return false;
        }

        User user = userOpt.get();
        String inputHash = hashPassword(password);

        // Сравниваем хэш введенного пароля с хэшем в базе
        if (user.getPassword().equals(inputHash)) {
            this.currentUser = user; // Запоминаем пользователя в сессии
            System.out.println("Добро пожаловать, " + user.getUsername() + "!");
            return true;
        } else {
            System.out.println("Ошибка: Неверный пароль.");
            return false;
        }
    }

    /**
     * Выход из системы
     */
    public void logout() {
        if (currentUser != null) {
            System.out.println("До свидания, " + currentUser.getUsername());
            currentUser = null;
        }
    }

    /**
     * Получить текущего пользователя (чтобы узнать роль или ID в других меню)
     */
    public User getCurrentUser() {
        return currentUser;
    }

    // Проверка, является ли текущий пользователь Админом
    public boolean isAdmin() {
        return currentUser != null && currentUser.getRole() == User.Role.ADMIN;
    }

    // --- Private Helper: Хэширование пароля (SHA-256) ---
    private String hashPassword(String password) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] hashedBytes = md.digest(password.getBytes());

            // Конвертируем байты в красивую hex-строку
            StringBuilder sb = new StringBuilder();
            for (byte b : hashedBytes) {
                sb.append(String.format("%02x", b));
            }
            return sb.toString();
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException("Ошибка алгоритма хэширования", e);
        }
    }
}