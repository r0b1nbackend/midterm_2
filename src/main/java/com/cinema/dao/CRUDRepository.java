package com.cinema.dao;

import java.util.List;
import java.util.Optional;


public interface CRUDRepository<T> {

    // 1. Сохранить новую сущность в БД (Create)
    // Возвращает true, если успешно, иначе false
    boolean save(T entity);

    // 2. Найти сущность по ID (Read)
    // Используем Optional, чтобы избежать NullPointerException, если объект не найден
    Optional<T> findById(Long id);

    // 3. Получить список всех сущностей (Read All)
    List<T> findAll();

    // 4. Обновить существующую сущность (Update)
    boolean update(T entity);

    // 5. Удалить сущность по ID (Delete)
    boolean delete(Long id);
}