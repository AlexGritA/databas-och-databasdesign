package se.fulkoping.library.model;

import jakarta.persistence.*;

@Entity
@Table(name = "book") // Tabell för böcker i biblioteket
public class Book {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY) // Auto-increment primärnyckel
    private int id;

    @Column(nullable = false) // Boktitel, får inte vara null
    private String title;

    @Column(nullable = false) // Författare, får inte vara null
    private String author;

    @Column(length = 13) // ISBN-nummer, max 13 tecken
    private String isbn;

    @Column(nullable = false) // Om boken är tillgänglig för lån
    private boolean available = true;

    @ManyToOne
    @JoinColumn(name = "media_type_id", nullable = false) // FK till MediaType
    private MediaType mediaType;

    public Book() {}

    public Book(String title, String author, String isbn, boolean available, MediaType mediaType) {
        this.title = title;
        this.author = author;
        this.isbn = isbn;
        this.available = available;
        this.mediaType = mediaType;
    }

    // Getters och setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getAuthor() { return author; }
    public void setAuthor(String author) { this.author = author; }

    public String getIsbn() { return isbn; }
    public void setIsbn(String isbn) { this.isbn = isbn; }

    public boolean isAvailable() { return available; }
    public void setAvailable(boolean available) { this.available = available; }

    public MediaType getMediaType() { return mediaType; }
    public void setMediaType(MediaType mediaType) { this.mediaType = mediaType; }
}