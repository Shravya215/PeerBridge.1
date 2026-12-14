package com.peerbridge.app.ui;

import android.content.Intent;
import android.os.Bundle;
import android.widget.TextView;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.chip.Chip;
import com.google.android.material.chip.ChipGroup;
import com.peerbridge.app.R;
import com.peerbridge.app.data.PeerRepository;
import com.peerbridge.app.labs.SessionReminderActivity;
import com.peerbridge.app.model.Peer;
import com.peerbridge.app.util.Ui;

import java.util.Arrays;
import java.util.List;

public class PeerDetailActivity extends AppCompatActivity {

    public static final String EXTRA_PEER_INDEX = "peer_index";
    private static final List<String> WEEK = Arrays.asList("Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun");

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_peer_detail);
        Ui.setupToolbar(this, "");

        int index = getIntent().getIntExtra(EXTRA_PEER_INDEX, 0);
        Peer peer = PeerRepository.get(Math.max(0, index));

        Ui.avatar(findViewById(R.id.tvAvatar), peer.name, peer.color);
        ((TextView) findViewById(R.id.tvName)).setText(peer.name);
        ((TextView) findViewById(R.id.tvRating)).setText(peer.rating + " (" + peer.reviews + " reviews)");
        ((TextView) findViewById(R.id.tvYear)).setText(peer.yearDept);
        ((TextView) findViewById(R.id.tvAbout)).setText(peer.about);

        ChipGroup subjects = findViewById(R.id.chipSubjects);
        for (String s : peer.subjects) {
            Chip chip = new Chip(this);
            chip.setText(s);
            subjects.addView(chip);
        }

        List<String> available = Arrays.asList(peer.availability);
        ChipGroup days = findViewById(R.id.chipDays);
        for (String day : WEEK) {
            Chip chip = new Chip(this);
            chip.setText(day);
            chip.setCheckable(true);
            chip.setChecked(available.contains(day));
            chip.setEnabled(available.contains(day));
            chip.setClickable(false);
            days.addView(chip);
        }

        findViewById(R.id.btnRequest).setOnClickListener(v ->
                startActivity(new Intent(this, SessionReminderActivity.class)
                        .putExtra(SessionReminderActivity.EXTRA_PEER, peer.name)
                        .putExtra(SessionReminderActivity.EXTRA_TOPIC, peer.mainSubject)));
    }
}
