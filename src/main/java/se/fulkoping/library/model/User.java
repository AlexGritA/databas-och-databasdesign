package se.fulkoping.library.model;

import jakarta.persistence.*;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "user") // Mappas mot tabellen "user" i databasen
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY) // Auto-increment primärnyckel
    private int id;

    @Column(nullable = false, unique = true) // Unikt användarnamn, får inte vara null
    private String username;

    @Column(name = "password_hash", nullable = false) // Lösenord (hashat)
    private String passwordHash;

    @Column(name = "full_name", nullable = false) // Fullständigt namn
    private String fullName;

    @Column(nullable = false) // Email, måste anges
    private String email;

    @Column(name = "created_at") // När kontot skapades
    private LocalDateTime createdAt;

    // Tom konstruktor krävs av Hibernate för att skapa objekt via reflection
    public User() {
    }

    // Konstruktor med alla fält utom id
    public User(String username, String passwordHash, String fullName, String email) {
        this.username = username;
        this.passwordHash = passwordHash;
        this.fullName = fullName;
        this.email = email;
    }

    // Getters och setters
    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getPasswordHash() {
        return passwordHash;
    }

    public void setPasswordHash(String passwordHash) {
        this.passwordHash = passwordHash;
    }

    public String getFullName() {
        return fullName;
    }

    public void setFullName(String fullName) {
        this.fullName = fullName;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
}
