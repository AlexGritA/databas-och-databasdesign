package se.fulkoping.library.service;

import org.hibernate.Session;
import org.hibernate.query.Query;
import se.fulkoping.library.model.Book;

import java.util.List;

public class BookService {

    /**
     * Sök i alla fält: titel, författare, ISBN
     */
    public static List<Book> searchAll(Session session, String keyword) {
        String hql = """
            FROM Book b
            WHERE lower(b.title) LIKE :kw
               OR lower(b.author) LIKE :kw
               OR lower(b.isbn) LIKE :kw
        """;

        Query<Book> query = session.createQuery(hql, Book.class);
        query.setParameter("kw", "%" + keyword.toLowerCase() + "%");

        return query.list();
    }

    /**
     * Sök bara på titel eller författare
     */
    public static List<Book> searchByTitleOrAuthor(Session session, String keyword) {
        String hql = """
            FROM Book b
            WHERE lower(b.title) LIKE :kw
               OR lower(b.author) LIKE :kw
        """;

        Query<Book> query = session.createQuery(hql, Book.class);
        query.setParameter("kw", "%" + keyword.toLowerCase() + "%");

        return query.list();
    }

    /**
     * Sök och sortera snyggt efter titel (ORDER BY)
     */
    public static List<Book> searchByTitleOrAuthorSorted(Session session, String keyword) {
        String hql = """
            FROM Book b
            WHERE lower(b.title) LIKE :kw
               OR lower(b.author) LIKE :kw
            ORDER BY b.title ASC
        """;

        Query<Book> query = session.createQuery(hql, Book.class);
        query.setParameter("kw", "%" + keyword.toLowerCase() + "%");

        return query.list();
    }
}