package se.fulkoping.library.app;

import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.cfg.Configuration;
import se.fulkoping.library.model.*;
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

        User user;
        Book book;
        Loan loan;
        MediaType bokType;

        // ===== CREATE =====
        Session session = factory.openSession();
        try {
            session.beginTransaction();

            // MediaType
            bokType = new MediaType("Bok", 30);
            session.save(bokType);

            // Dynamiskt användarnamn för att undvika duplicate key
            String uname = "testuser" + System.currentTimeMillis();
            user = new User(uname,
                    SecurityService.hashPassword("password123"),
                    "Test User",
                    uname + "@example.com");
            user.setCreatedAt(LocalDateTime.now());
            session.save(user);

            // Bok
            book = new Book("Harry Potter2", "J.K. Rowling", "9780747532723", true, bokType);
            session.save(book);

            session.getTransaction().commit();
            System.out.println("CREATE klart");
        } finally {
            session.close();
        }

        // ===== LÅNA =====
        session = factory.openSession();
        try {
            session.beginTransaction();

            loan = LoanService.borrowBook(session, user.getId(), book.getId());
            if (loan != null) {
                System.out.println("LÅNA klart: " + book.getTitle() + " lånat av " + user.getUsername());
            }

            session.getTransaction().commit();
        } finally {
            session.close();
        }

        // ===== AKTIVA LÅN =====
        session = factory.openSession();
        try {
            session.beginTransaction();

            List<Loan> activeLoans = LoanService.getActiveLoans(session, user.getId());
            System.out.println("\nAKTIVA LÅN:");
            for (Loan l : activeLoans) {
                System.out.println("- " + l.getBook().getTitle() + ", förfaller: " + l.getDueDate());
            }

            session.getTransaction().commit();
        } finally {
            session.close();
        }

        // ===== LÄMNA =====
        session = factory.openSession();
        try {
            session.beginTransaction();

            LoanService.returnBook(session, loan.getId());
            System.out.println("\nLÄMNA klart: " + book.getTitle() + " återlämnad");

            session.getTransaction().commit();
        } finally {
            session.close();
        }

        // ===== HISTORIK =====
        session = factory.openSession();
        try {
            session.beginTransaction();

            List<Loan> history = LoanService.getLoanHistory(session, user.getId());
            System.out.println("\nHISTORIK:");
            for (Loan l : history) {
                System.out.println("- " + l.getBook().getTitle() + ", lånad: " + l.getLoanDate() +
                        ", återlämnad: " + l.getReturnDate());
            }

            session.getTransaction().commit();
        } finally {
            session.close();
        }

        factory.close();
        System.out.println("\nAllt färdigt utan connection leaks ✅");
    }
}