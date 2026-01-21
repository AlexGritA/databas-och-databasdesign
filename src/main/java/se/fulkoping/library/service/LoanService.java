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
    public static Loan borrowBook(Session session, int userId, int bookId) {

        // Kolla om användaren redan har ett aktivt lån
        Query<Loan> query = session.createQuery(
                "FROM Loan l WHERE l.user.id = :uid AND l.returnDate IS NULL", Loan.class);
        query.setParameter("uid", userId);
        List<Loan> activeLoans = query.list();

        if (!activeLoans.isEmpty()) {
            System.out.println("Användaren har redan ett aktivt lån.");
            return null;
        }

        // Hämta bok
        Book book = session.get(Book.class, bookId);
        if (book == null || !book.isAvailable()) {
            System.out.println("Boken är inte tillgänglig.");
            return null;
        }

        // Skapa lån
        Loan loan = new Loan();
        loan.setUser(session.get(se.fulkoping.library.model.User.class, userId));
        loan.setBook(book);
        loan.setLoanDate(LocalDate.now());
        loan.setDueDate(LocalDate.now().plusDays(book.getMediaType().getLoanDays()));
        loan.setReturnDate(null);

        // Sätt boken som ej tillgänglig
        book.setAvailable(false);

        // Spara lån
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
    }

    //Aktiva lån
    public static List<Loan> getActiveLoans(Session session, int userId) {
        Query<Loan> query = session.createQuery(
                "FROM Loan l WHERE l.user.id = :uid AND l.returnDate IS NULL", Loan.class);
        query.setParameter("uid", userId);
        return query.list();
    }
    //Kontroll av lån
    public static boolean canLoan(Session session, User user, Book book) {
        String hql = "FROM Reservation r WHERE r.book = :book AND r.active = true";
        Query<Reservation> query = session.createQuery(hql, Reservation.class);
        query.setParameter("book", book);
        List<Reservation> active = query.list();

        if (active.isEmpty()) return true; // ingen reservation, fritt att låna
        return active.get(0).getUser().equals(user); // endast reserverande användare kan låna
    }
    //Automatisk utgång av reservation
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

    //Historik
    public static List<Loan> getLoanHistory(Session session, int userId) {
        Query<Loan> query = session.createQuery(
                "FROM Loan l WHERE l.user.id = :uid ORDER BY l.loanDate DESC", Loan.class);
        query.setParameter("uid", userId);
        return query.list();
    }
}