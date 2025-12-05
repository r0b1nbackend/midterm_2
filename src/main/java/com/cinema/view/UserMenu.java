package com.cinema.view;

import com.cinema.entity.Session;
import com.cinema.entity.User;
import com.cinema.service.BookingService;

import java.util.List;
import java.util.Scanner;

public class UserMenu {

    private final Scanner scanner;
    private final User user; // Мы должны знать, КТО именно сейчас пользуется меню
    private final BookingService bookingService = new BookingService();

    // ВОТ ЭТОТ КОНСТРУКТОР исправит ошибку в AuthMenu:
    public UserMenu(Scanner scanner, User user) {
        this.scanner = scanner;
        this.user = user;
    }

    public void show() {
        while (true) {
            System.out.println("\n=== МЕНЮ ПОЛЬЗОВАТЕЛЯ (" + user.getUsername() + ") ===");
            System.out.println("1. Афиша (Список сеансов)");
            System.out.println("2. Купить билет");
            System.out.println("3. Мои билеты (История)");
            System.out.println("0. Выход");
            System.out.print("Выберите действие: ");

            String choice = scanner.nextLine();

            switch (choice) {
                case "1":
                    showSchedule();
                    break;
                case "2":
                    buyTicketMenu();
                    break;
                case "3":
                    bookingService.printUserHistory(user);
                    break;
                case "0":
                    return; // Возврат в AuthMenu
                default:
                    System.out.println("Неверный ввод.");
            }
        }
    }

    private void showSchedule() {
        List<Session> sessions = bookingService.getAllSessions();
        if (sessions.isEmpty()) {
            System.out.println("К сожалению, сеансов пока нет.");
        } else {
            System.out.println("\n--- АФИША ---");
            // Используем Stream API или foreach для красивого вывода
            for (Session s : sessions) {
                // Выводим: ID | Время | Фильм | Цена
                System.out.printf("[%d] %s | %s | %.2f ТГ\n",
                        s.getId(),
                        s.getStartTime().toString().replace("T", " "),
                        s.getMovie().getTitle(),
                        s.getPrice());
            }
        }
    }

    private void buyTicketMenu() {
        System.out.println("\n--- ПОКУПКА БИЛЕТА ---");
        // Сначала показываем список, чтобы пользователь знал ID
        showSchedule();

        try {
            System.out.print("Введите ID сеанса: ");
            Long sessionId = Long.parseLong(scanner.nextLine());

            System.out.print("Выберите ряд (1-10): ");
            int row = Integer.parseInt(scanner.nextLine());

            System.out.print("Выберите место (1-15): ");
            int seat = Integer.parseInt(scanner.nextLine());

            // Вызываем сервис бронирования
            bookingService.buyTicket(user, sessionId, row, seat);

        } catch (NumberFormatException e) {
            System.out.println("Ошибка: Вводите только цифры!");
        }
    }
}