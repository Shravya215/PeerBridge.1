package com.peerbridge.app.auth;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.textfield.TextInputEditText;
import com.peerbridge.app.R;
import com.peerbridge.app.data.DatabaseHelper;
import com.peerbridge.app.data.SessionManager;
import com.peerbridge.app.ui.MainActivity;
import com.peerbridge.app.util.Ui;

/**
 * Lab Program 5 (part 2): LOGIN activity. Credentials come from the sign-up Bundle (or the
 * users table for returning users). Only two attempts are allowed; after that the SIGN IN
 * button is disabled with a "Failed Login Attempts" toast.
 */
public class LoginActivity extends AppCompatActivity {

    public static final String KEY_LOGIN_MESSAGE = "login_message";
    private static final int MAX_ATTEMPTS = 2;
    private static final String STATE_ATTEMPTS = "attempts";

    private TextInputEditText etUsername, etPassword;
    private Button btnSignIn;
    private TextView tvAttempts;
    private int failedAttempts = 0;
    private String signupUsername, signupPassword;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);
        Ui.setupToolbar(this, "");

        etUsername = findViewById(R.id.etUsername);
        etPassword = findViewById(R.id.etPassword);
        btnSignIn = findViewById(R.id.btnSignIn);
        tvAttempts = findViewById(R.id.tvAttempts);

        Bundle bundle = getIntent().getExtras();
        if (bundle != null) {
            signupUsername = bundle.getString(SignupActivity.KEY_USERNAME);
            signupPassword = bundle.getString(SignupActivity.KEY_PASSWORD);
            ((TextView) findViewById(R.id.tvSubtitle))
                    .setText("Account created for " + signupUsername + ". Sign in to continue.");
        }

        if (savedInstanceState != null) {
            failedAttempts = savedInstanceState.getInt(STATE_ATTEMPTS);
        }
        updateAttemptsUi();

        btnSignIn.setOnClickListener(v -> signIn());
        findViewById(R.id.tvGoSignup).setOnClickListener(v -> {
            startActivity(new Intent(this, SignupActivity.class));
            finish();
        });
    }

    @Override
    protected void onSaveInstanceState(Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putInt(STATE_ATTEMPTS, failedAttempts);
    }

    private void signIn() {
        String username = etUsername.getText() == null ? "" : etUsername.getText().toString().trim();
        String password = etPassword.getText() == null ? "" : etPassword.getText().toString();

        boolean matchesBundle = signupUsername != null
                && signupUsername.equals(username) && signupPassword.equals(password);
        boolean valid = matchesBundle || DatabaseHelper.getInstance(this).checkUser(username, password);

        if (valid) {
            new SessionManager(this).login(username);
            Bundle bundle = new Bundle();
            bundle.putString(SignupActivity.KEY_USERNAME, username);
            bundle.putString(KEY_LOGIN_MESSAGE, "Successful Login");
            Intent intent = new Intent(this, MainActivity.class);
            intent.putExtras(bundle);
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
            finish();
            return;
        }

        failedAttempts++;
        if (failedAttempts >= MAX_ATTEMPTS) {
            Toast.makeText(this, "Failed Login Attempts", Toast.LENGTH_LONG).show();
        } else {
            Toast.makeText(this, "Login Failed", Toast.LENGTH_SHORT).show();
        }
        updateAttemptsUi();
    }

    private void updateAttemptsUi() {
        int remaining = MAX_ATTEMPTS - failedAttempts;
        if (remaining <= 0) {
            btnSignIn.setEnabled(false);
            tvAttempts.setText("Sign in disabled after " + MAX_ATTEMPTS + " failed attempts");
            tvAttempts.setTextColor(getColor(R.color.accent_red));
        } else {
            tvAttempts.setText("Attempts remaining: " + remaining);
        }
    }
}
