package com.cinema.entity;

import java.time.LocalDateTime;

public class User {

    // Перечисление ролей (соответствует ENUM в базе данных)
    public enum Role {
        USER, ADMIN
    }

    private Long id;
    private String username;
    private String password; // В реальном проекте здесь должен быть хэш, но пока храним строку
    private Role role;
    private LocalDateTime createdAt;

    // 1. Пустой конструктор (обязателен для многих фреймворков и удобства)
    public User() {
    }

    // 2. Конструктор для СОЗДАНИЯ нового пользователя (id еще нет, его выдаст БД)
    public User(String username, String password, Role role) {
        this.username = username;
        this.password = password;
        this.role = role;
        this.createdAt = LocalDateTime.now(); // Время создания ставим текущее
    }

    // 3. Конструктор для ЧТЕНИЯ из базы (когда у нас уже есть id и дата)
    public User(Long id, String username, String password, Role role, LocalDateTime createdAt) {
        this.id = id;
        this.username = username;
        this.password = password;
        this.role = role;
        this.createdAt = createdAt;
    }


    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public Role getRole() {
        return role;
    }

    public void setRole(Role role) {
        this.role = role;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    // Переопределяем toString для удобной отладки в консоли
    // ВАЖНО: Пароль в toString лучше не выводить в целях безопасности
    @Override
    public String toString() {
        return "User{" +
                "id=" + id +
                ", username='" + username + '\'' +
                ", role=" + role +
                ", createdAt=" + createdAt +
                '}';
    }
}