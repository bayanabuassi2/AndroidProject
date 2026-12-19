package edu.birzeit.encs5150.lostfound.util;

import android.util.Patterns;

/** Input checks used by the registration, login, profile and report forms. */
public class Validator {

    private Validator() {
    }

    public static boolean isEmpty(String s) {
        return s == null || s.trim().isEmpty();
    }

    /** A valid email that belongs to Birzeit University (…@birzeit.edu or …@student.birzeit.edu). */
    public static boolean isUniversityEmail(String email) {
        if (isEmpty(email)) {
            return false;
        }
        String e = email.trim().toLowerCase();
        return Patterns.EMAIL_ADDRESS.matcher(e).matches()
                && (e.endsWith("@birzeit.edu") || e.endsWith(".birzeit.edu"));
    }

    public static boolean isEmailFormat(String email) {
        return !isEmpty(email) && Patterns.EMAIL_ADDRESS.matcher(email.trim()).matches();
    }

    /** Birzeit student numbers have 7 digits, for example 1220226. */
    public static boolean isStudentNumber(String number) {
        return number != null && number.trim().matches("\\d{7}");
    }

    /** Palestinian mobile number: 10 digits starting with 05, for example 0599123456. */
    public static boolean isPhone(String phone) {
        return phone != null && phone.trim().matches("05\\d{8}");
    }

    /** Letters (Arabic or English), spaces, ' and -, 2 to 30 characters. */
    public static boolean isName(String name) {
        return name != null && name.trim().matches("[\\p{L} '\\-]{2,30}");
    }

    /**
     * Returns null when the password is strong enough, otherwise the reason.
     * Rule: at least 8 characters with an upper-case letter, a lower-case letter and a digit.
     */
    public static String passwordProblem(String password) {
        if (password == null || password.length() < 8) {
            return "Use at least 8 characters";
        }
        if (!password.matches(".*[A-Z].*")) {
            return "Add an upper-case letter";
        }
        if (!password.matches(".*[a-z].*")) {
            return "Add a lower-case letter";
        }
        if (!password.matches(".*\\d.*")) {
            return "Add a digit";
        }
        return null;
    }

    /**
     * True if the text looks like it contains private data: a long number
     * (phone, ID or card number) or an email address.
     */
    public static boolean looksPrivate(String text) {
        if (text == null) {
            return false;
        }
        String compact = text.replaceAll("[\\s\\-]", "");
        return compact.matches(".*\\d{6,}.*") || text.matches("(?s).*\\S+@\\S+\\.\\S+.*");
    }
}
