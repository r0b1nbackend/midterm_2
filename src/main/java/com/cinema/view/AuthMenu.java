package com.cinema.view;

import com.cinema.entity.User;
import com.cinema.service.AuthService;
import com.cinema.util.SecurityUtil;

import java.util.Scanner;

public class AuthMenu {

    private final AuthService authService = new AuthService();
    private final Scanner scanner;

    public AuthMenu(Scanner scanner) {
        this.scanner = scanner;
    }

    public void show() {
        while (true) {
            System.out.println("\n=== ДОБРО ПОЖАЛОВАТЬ В КИНОТЕАТР ===");
            System.out.println("1. Войти (Login)");
            System.out.println("2. Регистрация");
            System.out.println("0. Выход");
            System.out.print("Выберите действие: ");

            String choice = scanner.nextLine();

            switch (choice) {
                case "1":
                    handleLogin();
                    break;
                case "2":
                    handleRegister();
                    break;
                case "0":
                    System.out.println("Завершение работы...");
                    System.exit(0); // Полная остановка программы
                    break;
                default:
                    System.out.println("Неверный ввод.");
            }
        }
    }

    private void handleLogin() {
        System.out.print("Введите логин: ");
        String username = scanner.nextLine();

        System.out.print("Введите пароль: ");
        String password = scanner.nextLine();

        // Попытка входа через сервис
        boolean success = authService.login(username, password);

        if (success) {
            User user = authService.getCurrentUser();

            // МАРШРУТИЗАЦИЯ ПО РОЛЯМ
            if (user.getRole() == User.Role.ADMIN) {
                // Если админ — запускаем меню админа
                new AdminMenu(scanner).show();
            } else {
                // Если обычный юзер — запускаем меню пользователя
                // (Этот класс мы создадим следующим шагом)
                new UserMenu(scanner, authService.getCurrentUser()).show();
            }
        }
    }

    private void handleRegister() {
        System.out.println("\n--- РЕГИСТРАЦИЯ ---");
        System.out.print("Придумайте логин: ");
        String username = scanner.nextLine();

        // Проверка на простой пароль (используем наш SecurityUtil)
        String password;
        while (true) {
            System.out.print("Придумайте пароль (мин. 4 символа): ");
            password = scanner.nextLine();
            if (SecurityUtil.isStrongPassword(password)) {
                break;
            }
            System.out.println("Пароль слишком простой!");
        }

        authService.register(username, password);
    }
}