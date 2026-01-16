package se.fulkoping.library.model;

import jakarta.persistence.*;
import java.time.LocalDate;

@Entity
@Table(name = "loan") // Tabell för utlån
public class Loan {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY) // Auto-increment primärnyckel
    private int id;

    @ManyToOne
    @JoinColumn(name = "user_id", nullable = false) // FK till User
    private User user;

    @ManyToOne
    @JoinColumn(name = "book_id", nullable = false) // FK till Book
    private Book book;

    @Column(name = "loan_date") // När lånet startade
    private LocalDate loanDate;

    @Column(name = "due_date") // När lånet ska återlämnas
    private LocalDate dueDate;

    @Column(name = "return_date") // När boken återlämnades, NULL = fortfarande utlånad
    private LocalDate returnDate;

    public Loan() {}

    public Loan(User user, Book book, LocalDate loanDate, LocalDate dueDate, LocalDate returnDate) {
        this.user = user;
        this.book = book;
        this.loanDate = loanDate;
        this.dueDate = dueDate;
        this.returnDate = returnDate;
    }

    // Getters och setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public User getUser() { return user; }
    public void setUser(User user) { this.user = user; }

    public Book getBook() { return book; }
    public void setBook(Book book) { this.book = book; }

    public LocalDate getLoanDate() { return loanDate; }
    public void setLoanDate(LocalDate loanDate) { this.loanDate = loanDate; }

    public LocalDate getDueDate() { return dueDate; }
    public void setDueDate(LocalDate dueDate) { this.dueDate = dueDate; }

    public LocalDate getReturnDate() { return returnDate; }
    public void setReturnDate(LocalDate returnDate) { this.returnDate = returnDate; }
}