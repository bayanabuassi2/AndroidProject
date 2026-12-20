package edu.birzeit.encs5150.lostfound.ui.auth;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import edu.birzeit.encs5150.lostfound.R;
import edu.birzeit.encs5150.lostfound.data.AuthService;
import edu.birzeit.encs5150.lostfound.data.OperationResult;
import edu.birzeit.encs5150.lostfound.model.User;
import edu.birzeit.encs5150.lostfound.ui.admin.AdminHomeActivity;
import edu.birzeit.encs5150.lostfound.ui.home.StudentHomeActivity;
import edu.birzeit.encs5150.lostfound.util.Session;
import edu.birzeit.encs5150.lostfound.util.SharedPrefManager;
import edu.birzeit.encs5150.lostfound.util.Validator;

/**
 * Login. "Remember Me" saves only the email in SharedPreferences (Exp 6),
 * never the password.
 */
public class LoginActivity extends AppCompatActivity {

    public static final String EXTRA_EMAIL = "email";

    private EditText editEmail;
    private EditText editPassword;
    private CheckBox checkRemember;
    private TextView textError;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        editEmail = findViewById(R.id.editEmail);
        editPassword = findViewById(R.id.editPassword);
        checkRemember = findViewById(R.id.checkRemember);
        textError = findViewById(R.id.textLoginError);

        String remembered = SharedPrefManager.getInstance(this).readString(SharedPrefManager.KEY_REMEMBER_EMAIL, null);
        if (remembered != null) {
            editEmail.setText(remembered);
            checkRemember.setChecked(true);
            editPassword.requestFocus();
        }
        fillFromIntent(getIntent());

        findViewById(R.id.buttonLogin).setOnClickListener(v -> attemptLogin());
        findViewById(R.id.textGoRegister).setOnClickListener(v ->
                startActivity(new Intent(this, RegisterActivity.class)));
    }

    @Override
    protected void onNewIntent(Intent intent) {
        super.onNewIntent(intent);
        fillFromIntent(intent);
    }

    /** After registration the new email is filled in for the user. */
    private void fillFromIntent(Intent intent) {
        String email = intent.getStringExtra(EXTRA_EMAIL);
        if (email != null) {
            editEmail.setText(email);
            editPassword.setText("");
            editPassword.requestFocus();
            textError.setVisibility(View.VISIBLE);
            textError.setTextColor(getColor(R.color.primary));
            textError.setText(R.string.account_created);
        }
    }

    private void attemptLogin() {
        String email = editEmail.getText().toString().trim();
        String password = editPassword.getText().toString();
        boolean ok = true;
        if (!Validator.isEmailFormat(email)) {
            editEmail.setError("Enter a valid email");
            ok = false;
        }
        if (password.isEmpty()) {
            editPassword.setError("Enter your password");
            ok = false;
        }
        if (!ok) {
            return;
        }
        OperationResult result = AuthService.login(this, email, password);
        if (!result.ok) {
            textError.setVisibility(View.VISIBLE);
            textError.setTextColor(getColor(R.color.error));
            textError.setText(result.message);
            return;
        }
        SharedPrefManager prefs = SharedPrefManager.getInstance(this);
        if (checkRemember.isChecked()) {
            prefs.writeString(SharedPrefManager.KEY_REMEMBER_EMAIL, email.toLowerCase());
        } else {
            prefs.remove(SharedPrefManager.KEY_REMEMBER_EMAIL);
        }
        User user = Session.getUser(this);
        if (user == null) {
            return;
        }
        Intent intent = new Intent(this, user.isAdmin() ? AdminHomeActivity.class : StudentHomeActivity.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }
}
