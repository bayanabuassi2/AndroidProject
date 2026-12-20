package edu.birzeit.encs5150.lostfound.ui.auth;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import edu.birzeit.encs5150.lostfound.R;
import edu.birzeit.encs5150.lostfound.data.AuthService;
import edu.birzeit.encs5150.lostfound.data.OperationResult;
import edu.birzeit.encs5150.lostfound.model.User;
import edu.birzeit.encs5150.lostfound.ui.common.Departments;
import edu.birzeit.encs5150.lostfound.ui.common.UiUtils;
import edu.birzeit.encs5150.lostfound.util.Validator;

/** Student registration with field validation. Email and student number must be unique. */
public class RegisterActivity extends AppCompatActivity {

    private EditText editEmail, editFirst, editLast, editNumber, editPhone, editPassword, editConfirm;
    private Spinner spinnerDepartment;
    private TextView textError;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register);
        UiUtils.setupTopBar(this, getString(R.string.create_account));

        editEmail = findViewById(R.id.editRegEmail);
        editFirst = findViewById(R.id.editRegFirstName);
        editLast = findViewById(R.id.editRegLastName);
        editNumber = findViewById(R.id.editRegStudentNumber);
        editPhone = findViewById(R.id.editRegPhone);
        editPassword = findViewById(R.id.editRegPassword);
        editConfirm = findViewById(R.id.editRegConfirm);
        spinnerDepartment = findViewById(R.id.spinnerRegDepartment);
        textError = findViewById(R.id.textRegError);
        Departments.fill(this, spinnerDepartment, null);

        findViewById(R.id.buttonRegister).setOnClickListener(v -> register());
    }

    private void register() {
        textError.setVisibility(View.GONE);
        String email = text(editEmail).toLowerCase();
        String first = text(editFirst);
        String last = text(editLast);
        String number = text(editNumber);
        String phone = text(editPhone);
        String password = editPassword.getText().toString();
        String confirm = editConfirm.getText().toString();
        String department = Departments.selected(spinnerDepartment);

        boolean ok = true;
        if (!Validator.isUniversityEmail(email)) {
            editEmail.setError("Use your Birzeit email, e.g. 1220000@student.birzeit.edu");
            ok = false;
        }
        if (!Validator.isName(first)) {
            editFirst.setError("Letters only, 2-30 characters");
            ok = false;
        }
        if (!Validator.isName(last)) {
            editLast.setError("Letters only, 2-30 characters");
            ok = false;
        }
        if (!Validator.isStudentNumber(number)) {
            editNumber.setError("Student number has 7 digits");
            ok = false;
        }
        if (!Validator.isPhone(phone)) {
            editPhone.setError("10 digits starting with 05");
            ok = false;
        }
        String passwordProblem = Validator.passwordProblem(password);
        if (passwordProblem != null) {
            editPassword.setError(passwordProblem);
            ok = false;
        }
        if (!password.equals(confirm)) {
            editConfirm.setError("Passwords do not match");
            ok = false;
        }
        if (department == null) {
            showError("Choose your college or department.");
            ok = false;
        }
        if (!ok) {
            return;
        }

        User user = new User();
        user.setEmail(email);
        user.setFirstName(first);
        user.setLastName(last);
        user.setStudentNumber(number);
        user.setPhone(phone);
        user.setDepartment(department);
        OperationResult result = AuthService.register(this, user, password);
        if (!result.ok) {
            showError(result.message);
            return;
        }
        Intent intent = new Intent(this, LoginActivity.class);
        intent.putExtra(LoginActivity.EXTRA_EMAIL, email);
        intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
        startActivity(intent);
        finish();
    }

    private void showError(String message) {
        textError.setVisibility(View.VISIBLE);
        textError.setText(message);
    }

    private static String text(EditText e) {
        return e.getText().toString().trim();
    }
}
