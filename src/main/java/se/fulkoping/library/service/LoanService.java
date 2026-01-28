package se.fulkoping.library.service;

import org.hibernate.Session;
import org.hibernate.query.Query;
import se.fulkoping.library.model.Book;
import se.fulkoping.library.model.Loan;
import se.fulkoping.library.model.Reservation;
import se.fulkoping.library.model.User;

import java.time.LocalDate;
import java.util.List;

public class LoanService {

    // ===== Låna bok =====
    public static Loan borrowBook(Session session, User user, Book book) {

        // Kontrollera om boken är reserverad av någon annan
        String hqlCheckReservation = "FROM Reservation r WHERE r.book = :book AND r.active = true";
        Query<Reservation> queryReservation = session.createQuery(hqlCheckReservation, Reservation.class);
        queryReservation.setParameter("book", book);
        List<Reservation> activeReservations = queryReservation.list();

        if (!activeReservations.isEmpty() && !activeReservations.get(0).getUser().equals(user)) {
            System.out.println("Boken är reserverad av annan användare.");
            return null;
        }

        // Kontrollera om användaren redan har ett aktivt lån
        Query<Loan> loanQuery = session.createQuery(
                "FROM Loan l WHERE l.user = :user AND l.returnDate IS NULL", Loan.class);
        loanQuery.setParameter("user", user);
        if (!loanQuery.list().isEmpty()) {
            System.out.println("Du har redan ett aktivt lån.");
            return null;
        }

        // Kontrollera om boken är tillgänglig
        if (!book.isAvailable()) {
            if (!canLoan(session, user, book)) {
                System.out.println("Boken är reserverad av annan användare.");
                return null;
            }
        }

        // Skapa nytt lån
        Loan loan = new Loan();
        loan.setUser(user);
        loan.setBook(book);
        loan.setLoanDate(LocalDate.now());
        loan.setDueDate(LocalDate.now().plusDays(book.getMediaType().getLoanDays()));
        loan.setReturnDate(null);

        // Sätt boken som utlånad
        book.setAvailable(false);

        // Avsluta användarens egen reservation (om den finns)
        expireUserReservation(session, user, book);

        // Spara lån och uppdatera bok
        session.save(loan);
        session.update(book);

        return loan;
    }

    // ===== Återlämna bok =====
    public static void returnBook(Session session, int loanId) {
        Loan loan = session.get(Loan.class, loanId);
        if (loan == null) {
            System.out.println("Lånet finns inte.");
            return;
        }

        if (loan.getReturnDate() != null) {
            System.out.println("Boken är redan återlämnad.");
            return;
        }

        loan.setReturnDate(LocalDate.now());
        loan.getBook().setAvailable(true);

        session.update(loan);
        session.update(loan.getBook());

        System.out.println("Boken har återlämnats.");
    }

    // ===== Aktiva lån =====
    public static List<Loan> getActiveLoans(Session session, User user) {
        Query<Loan> query = session.createQuery(
                "FROM Loan l WHERE l.user = :user AND l.returnDate IS NULL", Loan.class);
        query.setParameter("user", user);
        return query.list();
    }

    // ===== Lånehistorik =====
    public static List<Loan> getLoanHistory(Session session, User user) {
        Query<Loan> query = session.createQuery(
                "FROM Loan l WHERE l.user = :user ORDER BY l.loanDate DESC", Loan.class);
        query.setParameter("user", user);
        return query.list();
    }

    // ===== Kontrollera reservationer =====
    public static boolean canLoan(Session session, User user, Book book) {
        // Kolla om boken är reserverad av någon annan än användaren
        String hql = "FROM Reservation r WHERE r.book = :book AND r.active = true AND r.user != :user";
        Query<Reservation> query = session.createQuery(hql, Reservation.class);
        query.setParameter("book", book);
        query.setParameter("user", user);

        List<Reservation> reservedByOthers = query.list();
        return reservedByOthers.isEmpty(); // true = kan lånas
    }

    // ===== Automatisk utgång av reservationer =====
    public static void expireReservations(Session session) {
        String hql = "FROM Reservation r WHERE r.active = true AND r.endDate < :today";
        Query<Reservation> query = session.createQuery(hql, Reservation.class);
        query.setParameter("today", LocalDate.now());
        List<Reservation> expired = query.list();

        for (Reservation r : expired) {
            r.setActive(false);
            session.update(r);
        }
    }

    // ===== Avsluta användarens egen reservation på boken =====
    private static void expireUserReservation(Session session, User user, Book book) {
        String hql = "FROM Reservation r WHERE r.book = :book AND r.user = :user AND r.active = true";
        Query<Reservation> query = session.createQuery(hql, Reservation.class);
        query.setParameter("book", book);
        query.setParameter("user", user);

        List<Reservation> reservations = query.list();
        for (Reservation r : reservations) {
            r.setActive(false);
            session.update(r);
        }
    }
}