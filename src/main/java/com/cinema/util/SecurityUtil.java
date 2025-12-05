package com.cinema.util;

import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

public class SecurityUtil {


    private SecurityUtil() {
    }


    // алгоритм SHA-256 для шифрования пароля пользователя
    // return возвращает хэша-пароля
    public static String hashPassword(String password) {
        if (password == null || password.isEmpty()) {
            return null;
        }

        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] hashedBytes = md.digest(password.getBytes());

            // Преобразуем байты в шестнадцатеричную строку (Hex String)
            StringBuilder sb = new StringBuilder();
            for (byte b : hashedBytes) {
                sb.append(String.format("%02x", b));
            }
            return sb.toString();

        } catch (NoSuchAlgorithmException e) {
            // В стандартной Java SHA-256 есть всегда, но обработать ошибку нужно
            throw new RuntimeException("Algorithm SHA-256 not found", e);
        }
    }

    // Можно добавить метод валидации, чтобы не пускать слишком простые пароли
    public static boolean isStrongPassword(String password) {
        // Например: минимум 4 символа
        return password != null && password.length() >= 4;
    }
}