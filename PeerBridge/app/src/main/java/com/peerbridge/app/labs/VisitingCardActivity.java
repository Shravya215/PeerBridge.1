package com.peerbridge.app.labs;

import android.content.Intent;
import android.os.Bundle;
import android.widget.TextView;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import com.peerbridge.app.R;
import com.peerbridge.app.data.SessionManager;
import com.peerbridge.app.util.Ui;

/**
 * Lab Program 1: Dream Job Visiting Card. Company logo at the top right, company name in
 * capitals and centred, employee details below, and a horizontal line between the job title
 * and the phone number.
 */
public class VisitingCardActivity extends AppCompatActivity {

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_visiting_card);
        Ui.setupToolbar(this, "Visiting Card");

        String user = new SessionManager(this).getUser();
        TextView name = findViewById(R.id.tvName);
        name.setText(user);
        String email = user.toLowerCase().replaceAll("\\s+", ".") + "@peerbridge.in";
        ((TextView) findViewById(R.id.tvEmail)).setText(email);

        findViewById(R.id.btnShareCard).setOnClickListener(v -> {
            String card = "PEERBRIDGE TECHNOLOGIES\n"
                    + user + " - Software Engineer (Android)\n"
                    + "Phone: +91 98765 43210\n"
                    + "Address: Shavige Malleshwara Hills, Kumaraswamy Layout, Bengaluru - 560078\n"
                    + "Email: " + email + "\n"
                    + "Fax: +91 80 2666 0789\n"
                    + "Web: www.peerbridge.in";
            Intent send = new Intent(Intent.ACTION_SEND)
                    .setType("text/plain")
                    .putExtra(Intent.EXTRA_TEXT, card);
            startActivity(Intent.createChooser(send, "Share visiting card"));
        });
    }
}
