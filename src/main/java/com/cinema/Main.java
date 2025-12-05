package com.cinema;

import com.cinema.config.Database;
import com.cinema.view.AuthMenu;

import java.util.Scanner;

public class Main {

    public static void main(String[] args) {
        System.out.println("=== ЗАПУСК СИСТЕМЫ CINEMA ===");

        // 1. Проверяем подключение к базе данных
        // Если база не ответит, приложение упадет с ошибкой здесь, что правильно
        if (Database.getConnection() == null) {
            System.out.println("Критическая ошибка: Нет соединения с БД.");
            return;
        }

        // 2. Создаем сканер (один на всё приложение)
        // Важно: не закрывать System.in внутри других классов
        Scanner scanner = new Scanner(System.in);

        // 3. Запускаем меню авторизации
        AuthMenu authMenu = new AuthMenu(scanner);

        // Этот метод будет крутиться в бесконечном цикле, пока пользователь не выйдет
        authMenu.show();

        // 4. Закрываем ресурсы (если выход произошел через return, а не System.exit)
        Database.closeConnection();
        scanner.close();
        System.out.println("Приложение остановлено.");
    }
}