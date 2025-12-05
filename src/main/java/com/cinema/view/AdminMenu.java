package com.cinema.view;

import com.cinema.entity.Session;
import com.cinema.service.AdminService;
import com.cinema.service.BookingService;

import java.math.BigDecimal;
import java.util.List;
import java.util.Scanner;

public class AdminMenu {

    private final AdminService adminService = new AdminService();
    private final BookingService bookingService = new BookingService(); // Чтобы показывать списки
    private final Scanner scanner;

    public AdminMenu(Scanner scanner) {
        this.scanner = scanner;
    }

    public void show() {
        while (true) {
            System.out.println("\n=== МЕНЮ АДМИНИСТРАТОРА ===");
            System.out.println("1. Добавить новый фильм");
            System.out.println("2. Удалить фильм");
            System.out.println("3. Добавить сеанс");
            System.out.println("4. Удалить сеанс");
            System.out.println("5. Показать список всех сеансов");
            System.out.println("0. Выйти из админки");
            System.out.print("Выберите действие: ");

            String choice = scanner.nextLine();

            switch (choice) {
                case "1":
                    createMovieMenu();
                    break;
                case "2":
                    deleteMovieMenu();
                    break;
                case "3":
                    createSessionMenu();
                    break;
                case "4":
                    deleteSessionMenu();
                    break;
                case "5":
                    showAllSessions();
                    break;
                case "0":
                    return; // Выход из метода show() обратно в Main/Auth
                default:
                    System.out.println("Неверный ввод, попробуйте еще раз.");
            }
        }
    }

    // --- Меню создания фильма ---
    private void createMovieMenu() {
        System.out.println("\n--- Добавление фильма ---");
        try {
            System.out.print("Введите название (RU): ");
            String title = scanner.nextLine();

            System.out.print("Введите оригинальное название (EN): ");
            String originalTitle = scanner.nextLine();

            System.out.print("Введите описание: ");
            String desc = scanner.nextLine();

            System.out.print("Год выхода: ");
            int year = Integer.parseInt(scanner.nextLine());

            System.out.print("Длительность (мин): ");
            int duration = Integer.parseInt(scanner.nextLine());

            adminService.createMovie(title, originalTitle, desc, year, duration);

        } catch (NumberFormatException e) {
            System.out.println("Ошибка: Вводите корректные числа для года и длительности!");
        }
    }

    // --- Меню удаления фильма ---
    private void deleteMovieMenu() {
        System.out.print("Введите ID фильма для удаления: ");
        try {
            Long id = Long.parseLong(scanner.nextLine());
            adminService.deleteMovie(id);
        } catch (NumberFormatException e) {
            System.out.println("Ошибка: ID должен быть числом.");
        }
    }

    // --- Меню создания сеанса ---
    private void createSessionMenu() {
        System.out.println("\n--- Добавление сеанса ---");
        try {
            System.out.print("Введите ID фильма: ");
            Long movieId = Long.parseLong(scanner.nextLine());

            System.out.print("Введите дату и время (dd-MM-yyyy HH:mm): ");
            String dateStr = scanner.nextLine();

            System.out.print("Введите цену билета (напр. 350.00): ");
            BigDecimal price = new BigDecimal(scanner.nextLine());

            System.out.print("Введите название зала: ");
            String hallName = scanner.nextLine();

            adminService.createSession(movieId, dateStr, price, hallName);

        } catch (Exception e) {
            System.out.println("Ошибка ввода данных: " + e.getMessage());
        }
    }

    // --- Меню удаления сеанса ---
    private void deleteSessionMenu() {
        System.out.print("Введите ID сеанса для отмены: ");
        try {
            Long id = Long.parseLong(scanner.nextLine());
            adminService.deleteSession(id);
        } catch (NumberFormatException e) {
            System.out.println("Ошибка: ID должен быть числом.");
        }
    }

    // --- Вспомогательный вывод ---
    private void showAllSessions() {
        List<Session> sessions = bookingService.getAllSessions();
        if (sessions.isEmpty()) {
            System.out.println("Расписание пусто.");
        } else {
            sessions.forEach(System.out::println);
        }
    }
}