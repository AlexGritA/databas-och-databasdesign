package se.fulkoping.library.app;

import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.cfg.Configuration;
import se.fulkoping.library.model.*;
import se.fulkoping.library.service.*;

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

        try {
            // ===== Skapa användare, böcker och mediatyper =====
            try (Session session = factory.openSession()) {
                session.beginTransaction();

                MediaType bokType = new MediaType("Bok", 30);
                session.save(bokType);

                User alice = new User("alice", SecurityService.hashPassword("pass1"), "Alice Andersson", "alice@example.com");
                alice.setCreatedAt(LocalDateTime.now());
                session.save(alice);

                User bob = new User("bob", SecurityService.hashPassword("pass2"), "Bob Berg", "bob@example.com");
                bob.setCreatedAt(LocalDateTime.now());
                session.save(bob);

                Book harryPotter = new Book("Harry Potter", "J.K. Rowling", "9780747532740", true, bokType);
                session.save(harryPotter);

                Book lotr = new Book("Lord of the Rings", "J.R.R. Tolkien", "9780261103573", true, bokType);
                session.save(lotr);

                session.getTransaction().commit();
            }

            // ===== Testa lån =====
            try (Session session = factory.openSession()) {
                session.beginTransaction();

                User alice = session.createQuery("from User u where u.username='alice'", User.class).uniqueResult();
                User bob = session.createQuery("from User u where u.username='bob'", User.class).uniqueResult();

                Book harryPotter = session.createQuery("from Book b where b.title='Harry Potter'", Book.class).uniqueResult();
                Book lotr = session.createQuery("from Book b where b.title='Lord of the Rings'", Book.class).uniqueResult();

                System.out.println("\n--- Låna böcker ---");

                // Alice lånar Harry Potter (ingen reservation) → OK
                Loan loan1 = LoanService.borrowBook(session, alice, harryPotter);
                System.out.println("Alice lånade: " + loan1.getBook().getTitle() + ", ska återlämnas: " + loan1.getDueDate());

                // Bob försöker låna Harry Potter (utlånad) → Blockerad
                Loan loan2 = LoanService.borrowBook(session, bob, harryPotter);
                System.out.println("Bob försökte låna Harry Potter: " + (loan2 == null ? "Misslyckades" : "Lyckades"));

                // Bob lånar LOTR (ingen reservation) → OK
                Loan loan3 = LoanService.borrowBook(session, bob, lotr);
                System.out.println("Bob lånade: " + loan3.getBook().getTitle() + ", ska återlämnas: " + loan3.getDueDate());

                session.getTransaction().commit();
            }

            // ===== Testa reservationer =====
            try (Session session = factory.openSession()) {
                session.beginTransaction();

                User alice = session.createQuery("from User u where u.username='alice'", User.class).uniqueResult();
                User bob = session.createQuery("from User u where u.username='bob'", User.class).uniqueResult();

                Book harryPotter = session.createQuery("from Book b where b.title='Harry Potter'", Book.class).uniqueResult();
                Book lotr = session.createQuery("from Book b where b.title='Lord of the Rings'", Book.class).uniqueResult();

                System.out.println("\n--- Reservera böcker ---");

                // Alice försöker reservera LOTR (lånad av Bob) → OK
                Reservation res1 = ReservationService.reserveBook(session, alice, lotr, 7);
                System.out.println("Alice reserverade LOTR: " + (res1 != null ? "Ja, slutar: " + res1.getEndDate() : "Misslyckades"));

                // Bob försöker reservera Harry Potter (lånad av Alice) → OK
                Reservation res2 = ReservationService.reserveBook(session, bob, harryPotter, 7);
                System.out.println("Bob reserverade Harry Potter: " + (res2 != null ? "Ja, slutar: " + res2.getEndDate() : "Misslyckades"));

                // Alice försöker reservera Harry Potter (lånad av Alice själv) → Blockerad / onödig
                Reservation res3 = ReservationService.reserveBook(session, alice, harryPotter, 7);
                System.out.println("Alice reserverade Harry Potter: " + (res3 != null ? "Ja" : "Misslyckades / behövs inte"));

                session.getTransaction().commit();
            }

            // ===== Testa återlämning =====
            try (Session session = factory.openSession()) {
                session.beginTransaction();

                Loan loan = session.createQuery("from Loan l", Loan.class).setMaxResults(1).uniqueResult();
                if (loan != null) {
                    LoanService.returnBook(session, loan.getId());
                    System.out.println("\nBok återlämnad: " + loan.getBook().getTitle());
                }

                session.getTransaction().commit();
            }

        } finally {
            factory.close();
        }
    }
}