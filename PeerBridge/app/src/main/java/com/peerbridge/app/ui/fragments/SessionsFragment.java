package com.peerbridge.app.ui.fragments;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.tabs.TabLayout;
import com.peerbridge.app.R;
import com.peerbridge.app.data.DatabaseHelper;
import com.peerbridge.app.labs.AlarmScheduler;
import com.peerbridge.app.labs.SessionReminderActivity;
import com.peerbridge.app.model.Session;
import com.peerbridge.app.ui.adapters.SessionAdapter;

import java.util.List;

/** Lists the session records stored in SQLite by Lab Program 6. */
public class SessionsFragment extends Fragment implements SessionAdapter.Listener {

    private SessionAdapter adapter;
    private TextView tvEmpty;
    private String status = Session.STATUS_UPCOMING;
    private DatabaseHelper db;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_sessions, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        db = DatabaseHelper.getInstance(requireContext());
        tvEmpty = view.findViewById(R.id.tvEmpty);

        adapter = new SessionAdapter(this);
        RecyclerView rv = view.findViewById(R.id.rvSessions);
        rv.setLayoutManager(new LinearLayoutManager(requireContext()));
        rv.setAdapter(adapter);

        TabLayout tabs = view.findViewById(R.id.tabs);
        tabs.addTab(tabs.newTab().setText("Upcoming"));
        tabs.addTab(tabs.newTab().setText("Completed"));
        tabs.addOnTabSelectedListener(new TabLayout.OnTabSelectedListener() {
            @Override
            public void onTabSelected(TabLayout.Tab tab) {
                status = tab.getPosition() == 0 ? Session.STATUS_UPCOMING : Session.STATUS_COMPLETED;
                load();
            }

            @Override
            public void onTabUnselected(TabLayout.Tab tab) {
            }

            @Override
            public void onTabReselected(TabLayout.Tab tab) {
            }
        });

        view.findViewById(R.id.fabAdd).setOnClickListener(v ->
                startActivity(new Intent(requireContext(), SessionReminderActivity.class)));
    }

    @Override
    public void onResume() {
        super.onResume();
        load();
    }

    private void load() {
        List<Session> list = db.getSessions(status);
        adapter.submit(list);
        tvEmpty.setVisibility(list.isEmpty() ? View.VISIBLE : View.GONE);
        tvEmpty.setText(Session.STATUS_UPCOMING.equals(status)
                ? "No upcoming sessions.\nTap \"Request Session\" to book one with a peer."
                : "No completed sessions yet.");
    }

    @Override
    public void onComplete(Session s) {
        AlarmScheduler.cancel(requireContext(), s.id);
        db.updateSessionStatus(s.id, Session.STATUS_COMPLETED);
        load();
    }

    @Override
    public void onCancel(Session s) {
        new MaterialAlertDialogBuilder(requireContext())
                .setTitle(Session.STATUS_UPCOMING.equals(s.status) ? "Cancel session?" : "Delete session?")
                .setMessage("\"" + s.topic + "\" with " + s.peer + " will be removed and its alarm cancelled.")
                .setNegativeButton("Keep", null)
                .setPositiveButton("Remove", (d, w) -> {
                    AlarmScheduler.cancel(requireContext(), s.id);
                    db.deleteSession(s.id);
                    load();
                })
                .show();
    }
}
