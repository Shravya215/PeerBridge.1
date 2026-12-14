package com.peerbridge.app.auth;

import android.content.Intent;
import android.content.res.ColorStateList;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;
import com.peerbridge.app.R;
import com.peerbridge.app.data.DatabaseHelper;
import com.peerbridge.app.util.Ui;

/**
 * Lab Program 5 (part 1): SIGN-UP activity with Username and Password.
 * The password is validated against the rules in {@link PasswordValidator}; on success the
 * credentials are passed to {@link LoginActivity} in a Bundle.
 */
public class SignupActivity extends AppCompatActivity {

    public static final String KEY_USERNAME = "username";
    public static final String KEY_PASSWORD = "password";

    private TextInputLayout tilUsername, tilPassword;
    private TextInputEditText etUsername, etPassword;
    private TextView ruleCase, ruleAlnum, ruleSpecial, ruleLength;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_signup);
        Ui.setupToolbar(this, "");

        tilUsername = findViewById(R.id.tilUsername);
        tilPassword = findViewById(R.id.tilPassword);
        etUsername = findViewById(R.id.etUsername);
        etPassword = findViewById(R.id.etPassword);
        ruleCase = findViewById(R.id.ruleCase);
        ruleAlnum = findViewById(R.id.ruleAlnum);
        ruleSpecial = findViewById(R.id.ruleSpecial);
        ruleLength = findViewById(R.id.ruleLength);

        etPassword.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                tilPassword.setError(null);
                updateRules(s.toString());
            }

            @Override
            public void afterTextChanged(Editable s) {
            }
        });
        updateRules("");

        findViewById(R.id.btnSignUp).setOnClickListener(v -> signUp());
        findViewById(R.id.tvGoLogin).setOnClickListener(v -> {
            startActivity(new Intent(this, LoginActivity.class));
            finish();
        });
    }

    private void updateRules(String p) {
        mark(ruleCase, PasswordValidator.hasUpperAndLower(p));
        mark(ruleAlnum, PasswordValidator.hasLettersAndNumbers(p));
        mark(ruleSpecial, PasswordValidator.hasSpecialChar(p));
        mark(ruleLength, PasswordValidator.hasMinLength(p));
    }

    private void mark(TextView rule, boolean ok) {
        int color = ContextCompat.getColor(this, ok ? R.color.accent_green : R.color.text_secondary);
        rule.setTextColor(color);
        rule.setCompoundDrawablesRelativeWithIntrinsicBounds(ok ? R.drawable.ic_check : R.drawable.ic_close, 0, 0, 0);
        rule.setCompoundDrawableTintList(ColorStateList.valueOf(color));
    }

    private void signUp() {
        String username = text(etUsername);
        String password = text(etPassword);
        tilUsername.setError(null);
        tilPassword.setError(null);

        if (username.isEmpty()) {
            tilUsername.setError("Enter a username");
            return;
        }
        String error = PasswordValidator.validate(password);
        if (error != null) {
            tilPassword.setError(error);
            Toast.makeText(this, error, Toast.LENGTH_SHORT).show();
            return;
        }

        DatabaseHelper db = DatabaseHelper.getInstance(this);
        if (db.userExists(username)) {
            tilUsername.setError("Username already taken");
            return;
        }
        db.registerUser(username, password);
        Toast.makeText(this, "Sign up successful! Please sign in.", Toast.LENGTH_SHORT).show();

        Bundle bundle = new Bundle();
        bundle.putString(KEY_USERNAME, username);
        bundle.putString(KEY_PASSWORD, password);
        Intent intent = new Intent(this, LoginActivity.class);
        intent.putExtras(bundle);
        startActivity(intent);
        finish();
    }

    private static String text(TextInputEditText et) {
        return et.getText() == null ? "" : et.getText().toString().trim();
    }
}
