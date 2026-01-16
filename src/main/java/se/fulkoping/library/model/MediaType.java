package se.fulkoping.library.model;

import jakarta.persistence.*;

@Entity
@Table(name = "media_type") // Tabell för olika typer av media (bok, tidskrift, etc.)
public class MediaType {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY) // Auto-increment primärnyckel
    private int id;

    @Column(nullable = false) // Namn på mediatypen, t.ex. "Bok"
    private String name;

    @Column(name = "loan_days", nullable = false) // Hur många dagar man får låna
    private int loanDays;

    public MediaType() {}

    public MediaType(String name, int loanDays) {
        this.name = name;
        this.loanDays = loanDays;
    }

    // Getters och setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public int getLoanDays() { return loanDays; }
    public void setLoanDays(int loanDays) { this.loanDays = loanDays; }
}