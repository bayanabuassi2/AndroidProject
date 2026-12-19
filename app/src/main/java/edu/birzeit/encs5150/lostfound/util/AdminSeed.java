package edu.birzeit.encs5150.lostfound.util;

/**
 * The pre-created administrator account.
 *
 * Never write the real password here. Your instructor gives you the login;
 * make its hash on your laptop with:
 *
 *     java tools/HashAdminPassword.java "the-password"
 *
 * and paste the printed line into ADMIN_PASSWORD_HASH (and the email into
 * ADMIN_EMAIL). On the next start the app creates or updates the account.
 */
public final class AdminSeed {

    public static final String ADMIN_EMAIL = "admin@birzeit.edu";

    // PBKDF2 hash of a temporary development password (not a real password)
    public static final String ADMIN_PASSWORD_HASH = "pbkdf2$10000$8b874df9551ff99cc92336e6a621a0c2$1fbd3cbe99994933e720f3272408ade23c4c5968eff22460446f5f4999b95191";

    public static final String ADMIN_FIRST_NAME = "Campus";
    public static final String ADMIN_LAST_NAME = "Administrator";

    private AdminSeed() {
    }
}
