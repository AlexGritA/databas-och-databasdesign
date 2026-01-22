package se.fulkoping.library.app;

import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.cfg.Configuration;
import se.fulkoping.library.model.*;
import se.fulkoping.library.service.ReservationService;
import se.fulkoping.library.service.LoanService;
import se.fulkoping.library.service.SecurityService;

import java.time.LocalDateTime;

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

        int userId1 = 0, userId2 = 0;
        int bookId1 = 0, bookId2 = 0;

        try {
            // ===== Skapa användare, böcker och mediatyper =====
            try (Session session = factory.openSession()) {
                session.beginTransaction();

                MediaType bokType = new MediaType("Bok", 30);
                session.save(bokType);

                User user1 = new User("alice",
                        SecurityService.hashPassword("password123"),
                        "Alice Andersson",
                        "alice@example.com");
                user1.setCreatedAt(LocalDateTime.now());
                session.save(user1);

                User user2 = new User("bob",
                        SecurityService.hashPassword("password123"),
                        "Bob Berg",
                        "bob@example.com");
                user2.setCreatedAt(LocalDateTime.now());
                session.save(user2);

                Book book1 = new Book("Harry Potter", "J.K. Rowling", "9780747532740", true, bokType);
                session.save(book1);

                Book book2 = new Book("Lord of the Rings", "J.R.R. Tolkien", "9780261103573", true, bokType);
                session.save(book2);

                session.getTransaction().commit();

                // Spara ID:n för senare sessioner
                userId1 = user1.getId();
                userId2 = user2.getId();
                bookId1 = book1.getId();
                bookId2 = book2.getId();
            }

            // ===== Testa reservationer =====
            try (Session session = factory.openSession()) {
                session.beginTransaction();

                User user1 = session.get(User.class, userId1);
                User user2 = session.get(User.class, userId2);
                Book book1 = session.get(Book.class, bookId1);
                Book book2 = session.get(Book.class, bookId2);

                Reservation res1 = ReservationService.reserveBook(session, user1, book1, 7);
                System.out.println("RESERVERA klart: " + book1.getTitle() + " reserverad av " + user1.getUsername() +
                        ", slutar: " + res1.getEndDate());

                Reservation res2 = ReservationService.reserveBook(session, user2, book2, 14);
                System.out.println("RESERVERA klart: " + book2.getTitle() + " reserverad av " + user2.getUsername() +
                        ", slutar: " + res2.getEndDate());

                session.getTransaction().commit();
            }

            // ===== Testa lån =====
            try (Session session = factory.openSession()) {
                session.beginTransaction();

                // OBS: borrowBook tar IDs, inte objekt
                Loan loan1 = LoanService.borrowBook(session, userId1, bookId2);
                System.out.println("LÅN klart: " + session.get(Book.class, bookId2).getTitle() +
                        " lånat av " + session.get(User.class, userId1).getUsername() +
                        ", ska återlämnas: " + loan1.getDueDate());

                session.getTransaction().commit();
            }

            // ===== Testa återlämning =====
            try (Session session = factory.openSession()) {
                session.beginTransaction();

                Loan loan = session.createQuery("from Loan", Loan.class)
                        .setMaxResults(1)
                        .uniqueResult();

                if (loan != null) {
                    LoanService.returnBook(session, loan.getId());
                    System.out.println("BOK ÅTERLÄMNAD: " + loan.getBook().getTitle());
                }

                session.getTransaction().commit();
            }

        } finally {
            factory.close();
        }
    }
}