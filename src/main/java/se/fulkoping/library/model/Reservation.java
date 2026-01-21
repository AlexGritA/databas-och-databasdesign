package se.fulkoping.library.model;

import jakarta.persistence.*;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "reservation") // Tabell för bokreservationer
public class Reservation {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY) // Auto-increment primärnyckel
    private int id;

    @ManyToOne
    @JoinColumn(name = "user_id", nullable = false) // FK till User
    private User user;

    @ManyToOne
    @JoinColumn(name = "book_id", nullable = false) // FK till Book
    private Book book;

    @Column(name = "reservation_date") // När reservationen skapades
    private LocalDateTime reservationDate;

    @Column(name = "expiry_date") // När reservationen går ut
    private LocalDate expiryDate;

    @Column(nullable = false) // Om reservationen är aktiv
    private boolean active = true;

    @Column(name = "start_date", nullable = false)
    private LocalDateTime startDate;

    @Column(name = "end_date", nullable = false)
    private LocalDate endDate;

    public Reservation() {}

    public Reservation(User user, Book book, LocalDateTime reservationDate, LocalDate expiryDate, boolean active) {
        this.user = user;
        this.book = book;
        this.reservationDate = reservationDate;
        this.expiryDate = expiryDate;
        this.active = active;
    }

    // Getters och setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public User getUser() { return user; }
    public void setUser(User user) { this.user = user; }

    public Book getBook() { return book; }
    public void setBook(Book book) { this.book = book; }

    public LocalDateTime getReservationDate() { return reservationDate; }
    public void setReservationDate(LocalDateTime reservationDate) { this.reservationDate = reservationDate; }

    public LocalDate getExpiryDate() { return expiryDate; }
    public void setExpiryDate(LocalDate expiryDate) { this.expiryDate = expiryDate; }

    public boolean isActive() { return active; }
    public void setActive(boolean active) { this.active = active; }

    public LocalDateTime getStartDate() {return startDate; }
    public void setStartDate(LocalDateTime startDate) { this.startDate = startDate; }

    public LocalDate getEndDate() {return endDate; }
    public void setEndDate(LocalDate endDate) {this.endDate = endDate; }
}