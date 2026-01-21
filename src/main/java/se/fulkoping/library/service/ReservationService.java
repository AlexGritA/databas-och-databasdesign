package se.fulkoping.library.service;

import org.hibernate.Session;
import org.hibernate.query.Query;
import se.fulkoping.library.model.Book;
import se.fulkoping.library.model.Reservation;
import se.fulkoping.library.model.User;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

public class ReservationService {

    /**
     * Reservera en bok för en användare i x dagar.
     */
    public static Reservation reserveBook(Session session, User user, Book book, int daysValid) {
        // Kontrollera om användaren redan reserverat boken
        String hql = "FROM Reservation r WHERE r.user = :user AND r.book = :book AND r.active = true";
        Query<Reservation> query = session.createQuery(hql, Reservation.class);
        query.setParameter("user", user);
        query.setParameter("book", book);
        List<Reservation> existing = query.list();

        if (!existing.isEmpty()) {
            return null; // redan reserverad
        }

        // Skapa reservation
        Reservation res = new Reservation();
        res.setUser(user);
        res.setBook(book);
        res.setActive(true);
        res.setStartDate(LocalDateTime.now()); // nu
        res.setEndDate(LocalDate.now().plusDays(daysValid)); // x dagar framåt

        session.save(res); // spara i DB
        return res;
    }
}