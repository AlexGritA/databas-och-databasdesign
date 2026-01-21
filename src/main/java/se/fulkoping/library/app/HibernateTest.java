package se.fulkoping.library.app;

import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.cfg.Configuration;
import se.fulkoping.library.model.*;
import se.fulkoping.library.service.ReservationService;
import se.fulkoping.library.service.SecurityService;
import se.fulkoping.library.service.LoanService;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

public class HibernateTest {

    public static void main(String[] args) {

        SessionFactory factory = new Configuration()
                .configure("hibernate.cfg.xml")
                .addAnnotatedClass(User.class)
                .addAnnotatedClass(MediaType.class)
                .addAnnotatedClass(Book.class)
                .addAnnotatedClass(Loan.class)
                .addAnnotatedClass(Reservation.class)
                .buildSessionFactory();

        Session session = factory.openSession();
        User user;
        Book book;
        MediaType bokType;
        try {
            session.beginTransaction();

            // MediaType
            bokType = new MediaType("Bok", 30);
            session.save(bokType);

            // User
            String uname = "testuser" + System.currentTimeMillis();
            user = new User(uname,
                    SecurityService.hashPassword("password123"),
                    "Test User",
                    uname + "@example.com");
            user.setCreatedAt(LocalDateTime.now());
            session.save(user);

            // Book
            book = new Book("Harry Potter2", "J.K. Rowling", "9780747532723", true, bokType);
            session.save(book);

            session.getTransaction().commit();
        } finally {
            session.close();
        }

        // ===== RESERVATION =====
        session = factory.openSession();
        try {
            session.beginTransaction();

            // Reservera boken i 7 dagar
            Reservation res = ReservationService.reserveBook(session, user, book, 7);

            if (res != null) {
                System.out.println("RESERVERA klart: " + book.getTitle() +
                        " reserverad av " + user.getUsername() +
                        ", slutar: " + res.getEndDate());
            } else {
                System.out.println("Boken är redan reserverad av användaren.");
            }

            session.getTransaction().commit();
        } finally {
            session.close();
        }
        factory.close();
    }
}