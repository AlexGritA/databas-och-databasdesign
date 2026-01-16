package se.fulkoping.library.app;

import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.cfg.Configuration;
import se.fulkoping.library.model.*;

import java.time.LocalDate;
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

        Session session = factory.openSession();
        try {
            // ===== CREATE =====
            session.beginTransaction();

            // Skapa MediaType
            MediaType bokType = new MediaType("Bok", 30);
            session.save(bokType);

            // Skapa User
            User user = new User("alex4", "hashedpassword123", "Alex Grit", "alex4@example.com");
            session.save(user);

            // Skapa Book
            Book book = new Book("Harry Potter2", "J.K. Rowling", "9780747532723", true, bokType);
            session.save(book);

            session.getTransaction().commit();
            System.out.println("CREATE: MediaType, User och Book sparade!");

            // ===== READ =====
            session = factory.openSession();
            session.beginTransaction();

            User readUser = session.get(User.class, user.getId());
            Book readBook = session.get(Book.class, book.getId());

            System.out.println("READ: Användare: " + readUser.getUsername() + ", Bok: " + readBook.getTitle());

            session.getTransaction().commit();

            // ===== UPDATE =====
            session = factory.openSession();
            session.beginTransaction();

            readBook = session.get(Book.class, book.getId());
            readBook.setTitle("Harry Potter och Hemligheternas Kammare");

            session.getTransaction().commit();
            System.out.println("UPDATE: Boktitel ändrad!");

            // ===== DELETE =====
            session = factory.openSession();
            session.beginTransaction();

            readUser = session.get(User.class, user.getId());
            session.delete(readUser);

            session.getTransaction().commit();
            System.out.println("DELETE: Testuser raderad!");

        } finally {
            factory.close();
        }
    }
}