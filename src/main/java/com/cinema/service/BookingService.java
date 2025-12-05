package com.cinema.service;

import com.cinema.dao.SessionDAO;
import com.cinema.dao.TicketDAO;
import com.cinema.entity.Session;
import com.cinema.entity.Ticket;
import com.cinema.entity.User;

import java.util.List;
import java.util.Optional;

public class BookingService {

    private final SessionDAO sessionDAO = new SessionDAO();
    private final TicketDAO ticketDAO = new TicketDAO();

    // Константы размеров зала (для простоты считаем, что зал один и фиксированный)
    private static final int MAX_ROWS = 10;
    private static final int MAX_SEATS_PER_ROW = 15;

    /**
     * Получить список всех будущих сеансов
     */
    public List<Session> getAllSessions() {
        // В идеале здесь нужно фильтровать прошедшие сеансы,
        // но пока вернем все, что есть в базе.
        return sessionDAO.findAll();
    }

    /**
     * Покупка билета
     */
    public boolean buyTicket(User user, Long sessionId, int row, int seat) {
        // 1. Валидация входных данных
        if (user == null) {
            System.out.println("Ошибка: Пользователь не авторизован.");
            return false;
        }

        // Проверка границ зала
        if (row < 1 || row > MAX_ROWS || seat < 1 || seat > MAX_SEATS_PER_ROW) {
            System.out.println("Ошибка: Неверный номер места. (Ряды 1-" + MAX_ROWS + ", Места 1-" + MAX_SEATS_PER_ROW + ")");
            return false;
        }

        // 2. Проверяем, существует ли сеанс
        Optional<Session> sessionOpt = sessionDAO.findById(sessionId);
        if (sessionOpt.isEmpty()) {
            System.out.println("Ошибка: Сеанс не найден.");
            return false;
        }
        Session session = sessionOpt.get();

        // 3. Проверяем, свободно ли место
        if (ticketDAO.isSeatOccupied(sessionId, row, seat)) {
            System.out.println("Ошибка: Место " + row + "-" + seat + " уже занято.");
            return false;
        }

        // 4. Создаем билет и сохраняем
        Ticket ticket = new Ticket(user, session, row, seat);

        boolean success = ticketDAO.save(ticket);
        if (success) {
            System.out.println("Успешно! Билет куплен. С вас " + session.getPrice() + " RUB.");
        } else {
            System.out.println("Ошибка при сохранении билета.");
        }
        return success;
    }

    /**
     * Просмотр истории покупок пользователя
     */
    public void printUserHistory(User user) {
        if (user == null) return;

        List<Ticket> tickets = ticketDAO.findAllByUserId(user.getId());

        if (tickets.isEmpty()) {
            System.out.println("История покупок пуста.");
        } else {
            System.out.println("=== Ваши билеты ===");
            for (Ticket t : tickets) {
                // Красивый вывод
                String movieTitle = t.getSession().getMovie().getTitle();
                String time = t.getSession().getStartTime().toString().replace("T", " ");
                System.out.printf("Билет #%d | Фильм: %s | Дата: %s | Ряд: %d Место: %d\n",
                        t.getId(), movieTitle, time, t.getRowNumber(), t.getSeatNumber());
            }
        }
    }
}