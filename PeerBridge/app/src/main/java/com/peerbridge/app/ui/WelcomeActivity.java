package com.peerbridge.app.ui;

import android.content.Intent;
import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;

import com.peerbridge.app.R;
import com.peerbridge.app.auth.LoginActivity;
import com.peerbridge.app.auth.SignupActivity;
import com.peerbridge.app.data.SessionManager;

public class WelcomeActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        if (new SessionManager(this).isLoggedIn()) {
            startActivity(new Intent(this, MainActivity.class));
            finish();
            return;
        }

        setContentView(R.layout.activity_welcome);
        findViewById(R.id.btnGetStarted).setOnClickListener(v ->
                startActivity(new Intent(this, SignupActivity.class)));
        findViewById(R.id.tvSignIn).setOnClickListener(v ->
                startActivity(new Intent(this, LoginActivity.class)));
    }
}
