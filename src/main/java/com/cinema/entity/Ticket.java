package com.cinema.entity;

import java.time.LocalDateTime;

public class Ticket {

    public enum TicketStatus {
        PAID,       // Оплачен
        CANCELLED   // Отменен (возврат средств)
    }

    private Long id;
    private User user;          // Кто купил (объект User)
    private Session session;    // На что купил (объект Session)
    private Integer rowNumber;  // Ряд
    private Integer seatNumber; // Место
    private TicketStatus status;
    private LocalDateTime purchaseTime; // Время покупки

    // 1. Пустой конструктор
    public Ticket() {
    }

    // 2. Конструктор для ПОКУПКИ (новый билет)
    public Ticket(User user, Session session, Integer rowNumber, Integer seatNumber) {
        this.user = user;
        this.session = session;
        this.rowNumber = rowNumber;
        this.seatNumber = seatNumber;
        this.status = TicketStatus.PAID; // По умолчанию билет считается оплаченным
        this.purchaseTime = LocalDateTime.now();
    }

    // 3. Полный конструктор (чтение из БД)
    public Ticket(Long id, User user, Session session, Integer rowNumber, Integer seatNumber, TicketStatus status, LocalDateTime purchaseTime) {
        this.id = id;
        this.user = user;
        this.session = session;
        this.rowNumber = rowNumber;
        this.seatNumber = seatNumber;
        this.status = status;
        this.purchaseTime = purchaseTime;
    }

    // --- Геттеры и Сеттеры ---

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public User getUser() {
        return user;
    }

    public void setUser(User user) {
        this.user = user;
    }

    public Session getSession() {
        return session;
    }

    public void setSession(Session session) {
        this.session = session;
    }

    public Integer getRowNumber() {
        return rowNumber;
    }

    public void setRowNumber(Integer rowNumber) {
        this.rowNumber = rowNumber;
    }

    public Integer getSeatNumber() {
        return seatNumber;
    }

    public void setSeatNumber(Integer seatNumber) {
        this.seatNumber = seatNumber;
    }

    public TicketStatus getStatus() {
        return status;
    }

    public void setStatus(TicketStatus status) {
        this.status = status;
    }

    public LocalDateTime getPurchaseTime() {
        return purchaseTime;
    }

    public void setPurchaseTime(LocalDateTime purchaseTime) {
        this.purchaseTime = purchaseTime;
    }

    @Override
    public String toString() {
        // Выводим краткую инфу, чтобы не засорять консоль
        String movieTitle = (session != null && session.getMovie() != null)
                ? session.getMovie().getTitle()
                : "Unknown Movie";

        return String.format("Ticket #%d | %s | Row: %d, Seat: %d | Status: %s",
                id, movieTitle, rowNumber, seatNumber, status);
    }
}