package se.fulkoping.library.app;

import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.cfg.Configuration;
import se.fulkoping.library.model.*;
import se.fulkoping.library.service.*;

import java.util.List;
import java.util.Scanner;

import static se.fulkoping.library.service.UserService.registerUser;

public class LibraryApp {

    public static void main(String[] args) {

        SessionFactory factory = new Configuration()
                .configure("hibernate.cfg.xml")
                .addAnnotatedClass(User.class)
                .addAnnotatedClass(Book.class)
                .addAnnotatedClass(MediaType.class)
                .addAnnotatedClass(Loan.class)
                .addAnnotatedClass(Reservation.class)
                .buildSessionFactory();

        Scanner sc = new Scanner(System.in);

        User currentUser = null;

        while (true) {
            System.out.println("===== Fulköpings bibliotek =====");
            System.out.println("1. Logga in");
            System.out.println("2. Registrera ny användare");
            System.out.println("0. Avsluta");
            System.out.print("Val: ");

            String choice = sc.nextLine();

            if (choice.equals("1")) {
                currentUser = login(sc, factory);
                if (currentUser != null) break;
            }
            else if (choice.equals("2")) {
                registerUser(sc, factory);
            }
            else if (choice.equals("0")) {
                factory.close();
                System.out.println("Program avslutat.");
                return;
            }
            else {
                System.out.println("Ogiltigt val.");
            }
        }

        boolean running = true;

        while (running) {
            System.out.println("\n===== MENY =====");
            System.out.println("1. Sök bok");
            System.out.println("2. Låna bok");
            System.out.println("3. Mina aktiva lån");
            System.out.println("4. Historik");
            System.out.println("5. Reservera bok");
            System.out.println("6. Uppdatera profil");
            System.out.println("7. Registrera ny användare");
            System.out.println("0. Avsluta");
            System.out.print("Val: ");

            int choice = -1;
            try {
                choice = Integer.parseInt(sc.nextLine());
            } catch (NumberFormatException ignored) {}

            switch (choice) {
                case 1 -> searchBooks(sc, factory);
                case 2 -> borrowBook(sc, factory, currentUser);
                case 3 -> showActiveLoans(factory, currentUser);
                case 4 -> showLoanHistory(factory, currentUser);
                case 5 -> reserveBook(sc, factory, currentUser);
                case 6 -> updateProfile(sc, factory, currentUser);
                case 7 -> registerUser(sc, factory);
                case 0 -> running = false;
                default -> System.out.println("Ogiltigt val, försök igen.");
            }
        }

        factory.close();
        System.out.println("Program avslutat.");
    }

    // ===== METODER =====

    private static User login(Scanner sc, SessionFactory factory) {
        System.out.print("Användarnamn: ");
        String username = sc.nextLine();
        System.out.print("Lösenord: ");
        String password = sc.nextLine();

        try (Session session = factory.openSession()) {
            User user = UserService.login(session, username, password);
            if (user == null) {
                System.out.println("Fel användarnamn eller lösenord.\n");
            }
            return user;
        }
    }

    private static void searchBooks(Scanner sc, SessionFactory factory) {
        System.out.print("Sökord (titel, författare, ISBN): ");
        String keyword = sc.nextLine();

        try (Session session = factory.openSession()) {
            List<Book> results = BookService.searchAll(session, keyword);
            if (results.isEmpty()) {
                System.out.println("Inga böcker hittades.");
            } else {
                System.out.println("Böcker:");
                for (Book b : results) {
                    System.out.printf("%d: %s av %s [%s]\n",
                            b.getId(),
                            b.getTitle(),
                            b.getAuthor(),
                            b.isAvailable() ? "Tillgänglig" : "Utlånad");
                }
            }
        }
    }

    private static void borrowBook(Scanner sc, SessionFactory factory, User user) {
        System.out.print("Ange bok-id att låna: ");
        int bookId = Integer.parseInt(sc.nextLine());

        try (Session session = factory.openSession()) {
            session.beginTransaction();

            // Ta bort utgångna reservationer
            LoanService.expireReservations(session);

            Book book = session.get(Book.class, bookId);

            if (book == null) {
                System.out.println("Bok hittades inte.");
            } else {
                Loan loan = LoanService.borrowBook(session, user, book);
                if (loan != null) {
                    System.out.println("Bok lånad: " + book.getTitle() +
                            ", återlämnas: " + loan.getDueDate());
                }
            }

            session.getTransaction().commit();
        }
    }

    private static void showActiveLoans(SessionFactory factory, User user) {
        try (Session session = factory.openSession()) {
            List<Loan> loans = LoanService.getActiveLoans(session, user);
            if (loans.isEmpty()) {
                System.out.println("Inga aktiva lån.");
            } else {
                System.out.println("Aktiva lån:");
                for (Loan l : loans) {
                    System.out.printf("%s - ska återlämnas: %s\n", l.getBook().getTitle(), l.getDueDate());
                }
            }
        }
    }

    private static void showLoanHistory(SessionFactory factory, User user) {
        try (Session session = factory.openSession()) {
            List<Loan> history = LoanService.getLoanHistory(session, user);
            if (history.isEmpty()) {
                System.out.println("Ingen lånehistorik.");
            } else {
                System.out.println("Lånehistorik:");
                for (Loan l : history) {
                    String returned = (l.getReturnDate() == null) ? "Ej återlämnad" : l.getReturnDate().toString();
                    System.out.printf("%s - lån: %s, återlämnad: %s\n",
                            l.getBook().getTitle(), l.getLoanDate(), returned);
                }
            }
        }
    }

    private static void reserveBook(Scanner sc, SessionFactory factory, User user) {
        System.out.print("Ange bok-id att reservera: ");
        int bookId = Integer.parseInt(sc.nextLine());

        try (Session session = factory.openSession()) {
            session.beginTransaction();
            Book book = session.get(Book.class, bookId);

            if (book == null) {
                System.out.println("Bok hittades inte.");
            } else {
                Reservation res = ReservationService.reserveBook(session, user, book, 30);
                if (res != null) {
                    System.out.println("Bok reserverad: " + book.getTitle() + ", reservation slutar: " + res.getEndDate());
                } else {
                    System.out.println("Du har redan reserverat denna bok.");
                }
            }

            session.getTransaction().commit();
        }
    }

    private static void updateProfile(Scanner sc, SessionFactory factory, User user) {
        System.out.print("Nytt namn (" + user.getFullName() + "): ");
        String newName = sc.nextLine();
        System.out.print("Ny e-post (" + user.getEmail() + "): ");
        String newEmail = sc.nextLine();
        System.out.print("Nytt lösenord (lämna tomt för att behålla): ");
        String newPassword = sc.nextLine();

        try (Session session = factory.openSession()) {
            session.beginTransaction();
            UserService.updateUser(session, user,
                    newName.isEmpty() ? user.getFullName() : newName,
                    newEmail.isEmpty() ? user.getEmail() : newEmail,
                    newPassword.isEmpty() ? null : newPassword);
            session.getTransaction().commit();
        }

        System.out.println("Profil uppdaterad!");
    }

    private static void registerUser(Scanner sc, SessionFactory factory) {
        System.out.println("=== Registrera ny användare ===");

        System.out.print("Användarnamn: ");
        String username = sc.nextLine();

        System.out.print("Lösenord: ");
        String password = sc.nextLine();

        System.out.print("Fullständigt namn: ");
        String fullName = sc.nextLine();

        System.out.print("E-post: ");
        String email = sc.nextLine();

        try (Session session = factory.openSession()) {
            UserService.registerUser(session, username, password, fullName, email);
        }

        System.out.println("Användare skapad! Du kan nu logga in.");
    }
}