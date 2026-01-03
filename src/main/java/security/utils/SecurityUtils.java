package security.utils;

import java.util.regex.Pattern;

public class SecurityUtils {

    // OWASP Validation Regex for Email
    private static final String EMAIL_PATTERN = "^[a-zA-Z0-9_+&*-]+(?:\\.[a-zA-Z0-9_+&*-]+)*@(?:[a-zA-Z0-9-]+\\.)+[a-zA-Z]{2,7}$";

    // Password Policy: At least 8 chars, 1 digit, 1 lower, 1 upper, 1 special char
    private static final String PASSWORD_PATTERN = "^(?=.*[0-9])(?=.*[a-z])(?=.*[A-Z])(?=.*[@#$%^&+=!])(?=\\S+$).{8,}$";

    private static final Pattern emailPattern = Pattern.compile(EMAIL_PATTERN);
    private static final Pattern passwordPattern = Pattern.compile(PASSWORD_PATTERN);

    public static boolean isValidEmail(String email) {
        if (email == null)
            return false;
        return emailPattern.matcher(email).matches();
    }

    public static boolean isValidPassword(String password) {
        if (password == null)
            return false;
        return passwordPattern.matcher(password).matches();
    }

    public static String sanitizeInput(String input) {
        if (input == null)
            return null;
        return input.replace("<", "&lt;")
                .replace(">", "&gt;")
                .replace("&", "&amp;")
                .replace("\"", "&quot;")
                .replace("'", "&#x27;");
    }
}

