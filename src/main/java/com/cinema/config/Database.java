package com.cinema.config;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class Database {
    // Параметры подключения (лучше вынести в properties, но для начала сойдет так)
    private static final String URL = "jdbc:postgresql://localhost:5432/cinema_db";
    private static final String USER = "postgres";
    private static final String PASSWORD = "2d3d4d5d"; // Укажи свой пароль

    private static Connection connection;

    // Приватный конструктор, чтобы нельзя было создать объект извне
    private Database() {}

    public static Connection getConnection() {
        try {
            if (connection == null || connection.isClosed()) {
                // Загрузка драйвера
                Class.forName("org.postgresql.Driver");
                connection = DriverManager.getConnection(URL, USER, PASSWORD);
                System.out.println("Connected to PostgreSQL successfully!");
            }
        } catch (SQLException | ClassNotFoundException e) {
            System.err.println("Database connection failed: " + e.getMessage());
            // В консольном приложении критическая ошибка БД должна останавливать работу
            System.exit(1);
        }
        return connection;
    }

    // Метод для закрытия (вызывать при выходе из приложения)
    public static void closeConnection() {
        try {
            if (connection != null && !connection.isClosed()) {
                connection.close();
                System.out.println("Connection closed.");
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}