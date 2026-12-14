package com.peerbridge.app.ui;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.EditText;
import android.widget.TextView;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.chip.Chip;
import com.google.android.material.chip.ChipGroup;
import com.peerbridge.app.R;
import com.peerbridge.app.data.PeerRepository;
import com.peerbridge.app.labs.SessionReminderActivity;
import com.peerbridge.app.model.Peer;
import com.peerbridge.app.ui.adapters.PeerAdapter;
import com.peerbridge.app.util.Ui;

import java.util.List;

public class PeersActivity extends AppCompatActivity implements PeerAdapter.Listener {

    private static final String[] FILTERS = {"All", "Data Structures", "DBMS", "Operating Systems",
            "Java", "Android", "Mathematics", "Web Development"};

    private PeerAdapter adapter;
    private EditText etSearch;
    private TextView tvEmpty;
    private String subject;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_peers);
        Ui.setupToolbar(this, "Find Peers");

        etSearch = findViewById(R.id.etSearch);
        tvEmpty = findViewById(R.id.tvEmpty);
        adapter = new PeerAdapter(this);
        RecyclerView rv = findViewById(R.id.rvPeers);
        rv.setLayoutManager(new LinearLayoutManager(this));
        rv.setAdapter(adapter);

        ChipGroup chips = findViewById(R.id.chipFilters);
        for (int i = 0; i < FILTERS.length; i++) {
            String label = FILTERS[i];
            Chip chip = new Chip(this);
            chip.setText(label);
            chip.setCheckable(true);
            chip.setCheckedIconVisible(false);
            chip.setChecked(i == 0);
            chip.setOnClickListener(v -> {
                subject = "All".equals(label) ? null : label;
                load();
            });
            chips.addView(chip);
        }

        etSearch.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                load();
            }

            @Override
            public void afterTextChanged(Editable s) {
            }
        });
        load();
    }

    private void load() {
        List<Peer> list = PeerRepository.search(etSearch.getText().toString(), subject);
        adapter.submit(list);
        tvEmpty.setVisibility(list.isEmpty() ? View.VISIBLE : View.GONE);
    }

    @Override
    public void onOpen(Peer p) {
        startActivity(new Intent(this, PeerDetailActivity.class)
                .putExtra(PeerDetailActivity.EXTRA_PEER_INDEX, PeerRepository.indexOf(p.name)));
    }

    @Override
    public void onRequest(Peer p) {
        startActivity(new Intent(this, SessionReminderActivity.class)
                .putExtra(SessionReminderActivity.EXTRA_PEER, p.name));
    }
}
