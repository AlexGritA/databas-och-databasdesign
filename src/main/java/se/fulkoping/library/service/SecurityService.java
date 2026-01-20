package se.fulkoping.library.service;

import org.mindrot.jbcrypt.BCrypt;

public class SecurityService {

    // Hasha ett lösenord
    public static String hashPassword(String plainPassword) {
        return BCrypt.hashpw(plainPassword, BCrypt.gensalt());
    }

    // Verifiera lösenord
    public static boolean verifyPassword(String plainPassword, String hashedPassword) {
        return BCrypt.checkpw(plainPassword, hashedPassword);
    }
}