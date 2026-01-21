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

    public static Reservation reserveBook(Session session, User user, Book book, int daysValid) {
        // Kontrollera befintlig reservation
        String hql = "FROM Reservation r WHERE r.user = :user AND r.book = :book AND r.active = true";
        Query<Reservation> query = session.createQuery(hql, Reservation.class);
        query.setParameter("user", user);
        query.setParameter("book", book);
        List<Reservation> existing = query.list();

        if (!existing.isEmpty()) {
            throw new IllegalStateException("Boken är redan reserverad av användaren");
        }

        Reservation res = new Reservation();
        res.setUser(user);
        res.setBook(book);
        res.setActive(true);
        res.setStartDate(LocalDateTime.now());
        res.setEndDate(LocalDate.now().plusDays(daysValid));

        session.save(res);
        return res;
    }
}
