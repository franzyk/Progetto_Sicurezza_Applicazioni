package security.utils;

import org.mindrot.jbcrypt.BCrypt;

public class PasswordUtils {

    // Cost factor 12 is a good balance between security and performance
    private static final int WORKLOAD = 12;

    public static String hashPassword(String password_plaintext) {
        String salt = BCrypt.gensalt(WORKLOAD);
        return BCrypt.hashpw(password_plaintext, salt);
    }

    public static boolean checkPassword(String password_plaintext, String stored_hash) {
        if (stored_hash == null || !stored_hash.startsWith("$2a$"))
            throw new IllegalArgumentException("Invalid hash provided for comparison");

        return BCrypt.checkpw(password_plaintext, stored_hash);
    }
}

