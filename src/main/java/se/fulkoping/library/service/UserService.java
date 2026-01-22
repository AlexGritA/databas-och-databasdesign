package se.fulkoping.library.service;

import org.hibernate.Session;
import org.hibernate.query.Query;
import se.fulkoping.library.model.User;
import java.time.LocalDateTime;
import se.fulkoping.library.service.AuthContext;

public class UserService {

    public static void registerUser(Session session, String username, String password, String fullName, String email) {
        // Hasha lösenordet
        String hashed = SecurityService.hashPassword(password);

        // Skapa User-objekt
        User newUser = new User(username, hashed, fullName, email);
        newUser.setCreatedAt(LocalDateTime.now());

        // Spara i databasen
        session.beginTransaction();
        session.save(newUser);
        session.getTransaction().commit();

        System.out.println("Användare registrerad: " + username);
    }

    // Login-metod
    public static User login(Session session, String username, String password) {
        // Hämta användare från DB
        Query<User> query = session.createQuery("FROM User WHERE username = :uname", User.class);
        query.setParameter("uname", username);
        User user = query.uniqueResult();

        if (user == null) {
            System.out.println("Fel: Användare finns inte.");
            return null;
        }

        // Verifiera lösenord med BCrypt
        if (SecurityService.verifyPassword(password, user.getPasswordHash())) {
            AuthContext.login(user);
            System.out.println("Inloggning lyckades! Välkommen " + user.getFullName());
            return user; // Returnerar den inloggade användaren
        } else {
            System.out.println("Fel: Lösenordet är fel.");
            return null;
        }
    }

    public static void updateUser(Session session, User user, String newName, String newEmail, String newPassword) {
        user.setFullName(newName);
        user.setEmail(newEmail);
        if (newPassword != null && !newPassword.isEmpty()) {
            user.setPasswordHash(SecurityService.hashPassword(newPassword));
        }
        session.update(user);
    }
}