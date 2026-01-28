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

    // ===== Reservera bok =====
        public static Reservation reserveBook (Session session, User user, Book book,int days){
            // 1. Kolla om användaren redan reserverat boken
            String hql = "FROM Reservation r WHERE r.book = :book AND r.user = :user AND r.active = true";
            List<Reservation> existing = session.createQuery(hql, Reservation.class)
                    .setParameter("book", book)
                    .setParameter("user", user)
                    .list();

            if (!existing.isEmpty()) {
                System.out.println("Du har redan reserverat denna bok.");
                return existing.get(0);
            }

            // 2. Kolla om boken är tillgänglig
            if (book.isAvailable()) {
                System.out.println("Boken är tillgänglig, behöver inte reserveras.");
                return null;
            }

            // 3. Skapa reservation
            Reservation reservation = new Reservation();
            reservation.setBook(book);
            reservation.setUser(user);
            reservation.setStartDate(LocalDateTime.now());
            reservation.setEndDate(LocalDate.now().plusDays(days));
            reservation.setActive(true);

            session.save(reservation);

            return reservation;
        }
}