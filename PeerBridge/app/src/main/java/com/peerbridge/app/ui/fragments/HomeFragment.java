package com.peerbridge.app.ui.fragments;

import android.content.Intent;
import android.os.Bundle;
import android.view.KeyEvent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.inputmethod.EditorInfo;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.chip.Chip;
import com.google.android.material.chip.ChipGroup;
import com.peerbridge.app.R;
import com.peerbridge.app.data.DatabaseHelper;
import com.peerbridge.app.data.PeerRepository;
import com.peerbridge.app.data.SessionManager;
import com.peerbridge.app.model.Peer;
import com.peerbridge.app.ui.MainActivity;
import com.peerbridge.app.ui.PeerDetailActivity;
import com.peerbridge.app.ui.PeersActivity;
import com.peerbridge.app.ui.ResourceActions;
import com.peerbridge.app.ui.adapters.ResourceAdapter;
import com.peerbridge.app.util.Ui;

import java.util.List;

public class HomeFragment extends Fragment {

    private static final String[] POPULAR_SUBJECTS = {
            "Data Structures", "DBMS", "Operating Systems", "Java", "Mathematics", "Web Development", "Mobile App Dev"
    };

    private ResourceAdapter recentAdapter;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_home, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        String user = new SessionManager(requireContext()).getUser();
        ((TextView) view.findViewById(R.id.tvGreeting)).setText("Hi, " + user + " \uD83D\uDC4B");
        TextView avatar = view.findViewById(R.id.tvAvatar);
        Ui.avatar(avatar, user, ContextCompat.getColor(requireContext(), R.color.purple_primary));
        avatar.setOnClickListener(v -> main().openTab(R.id.nav_profile));
        view.findViewById(R.id.btnBell).setOnClickListener(v -> main().openTab(R.id.nav_sessions));

        EditText search = view.findViewById(R.id.etSearch);
        search.setOnEditorActionListener((v, actionId, event) -> {
            boolean enter = event != null && event.getKeyCode() == KeyEvent.KEYCODE_ENTER
                    && event.getAction() == KeyEvent.ACTION_DOWN;
            if (actionId == EditorInfo.IME_ACTION_SEARCH || enter) {
                main().openResources(search.getText().toString());
                return true;
            }
            return false;
        });

        setupQuickAction(view.findViewById(R.id.actionResources), R.drawable.ic_book, "Resources",
                v -> main().openTab(R.id.nav_resources));
        setupQuickAction(view.findViewById(R.id.actionPeers), R.drawable.ic_group, "Find Peers",
                v -> startActivity(new Intent(requireContext(), PeersActivity.class)));
        setupQuickAction(view.findViewById(R.id.actionSessions), R.drawable.ic_event, "Sessions",
                v -> main().openTab(R.id.nav_sessions));
        setupQuickAction(view.findViewById(R.id.actionTools), R.drawable.ic_apps, "Lab Tools",
                v -> main().openTab(R.id.nav_tools));

        view.findViewById(R.id.btnFindPeers).setOnClickListener(v ->
                startActivity(new Intent(requireContext(), PeersActivity.class)));
        view.findViewById(R.id.tvSeeAllPeers).setOnClickListener(v ->
                startActivity(new Intent(requireContext(), PeersActivity.class)));
        view.findViewById(R.id.tvSeeAllResources).setOnClickListener(v -> main().openTab(R.id.nav_resources));

        ChipGroup subjects = view.findViewById(R.id.chipSubjects);
        for (String s : POPULAR_SUBJECTS) {
            Chip chip = new Chip(requireContext());
            chip.setText(s);
            chip.setOnClickListener(v -> main().openResources(s));
            subjects.addView(chip);
        }

        LinearLayout peersRow = view.findViewById(R.id.peersRow);
        List<Peer> peers = PeerRepository.getAll();
        for (int i = 0; i < peers.size(); i++) {
            Peer p = peers.get(i);
            View card = getLayoutInflater().inflate(R.layout.item_peer_small, peersRow, false);
            Ui.avatar(card.findViewById(R.id.tvAvatar), p.name, p.color);
            ((TextView) card.findViewById(R.id.tvName)).setText(p.name);
            ((TextView) card.findViewById(R.id.tvSubject)).setText(p.mainSubject);
            ((TextView) card.findViewById(R.id.tvRating)).setText(String.valueOf(p.rating));
            int index = i;
            card.setOnClickListener(v -> startActivity(new Intent(requireContext(), PeerDetailActivity.class)
                    .putExtra(PeerDetailActivity.EXTRA_PEER_INDEX, index)));
            peersRow.addView(card);
        }

        RecyclerView rv = view.findViewById(R.id.rvRecent);
        rv.setLayoutManager(new LinearLayoutManager(requireContext()));
        rv.setNestedScrollingEnabled(false);
        recentAdapter = new ResourceAdapter(user, new ResourceActions(requireContext(), this::loadRecent));
        rv.setAdapter(recentAdapter);
    }

    @Override
    public void onResume() {
        super.onResume();
        loadRecent();
    }

    private void loadRecent() {
        recentAdapter.submit(DatabaseHelper.getInstance(requireContext()).getRecentResources(3));
    }

    private void setupQuickAction(View root, int icon, String label, View.OnClickListener click) {
        ((ImageView) root.findViewById(R.id.ivIcon)).setImageResource(icon);
        ((TextView) root.findViewById(R.id.tvLabel)).setText(label);
        root.setOnClickListener(click);
    }

    private MainActivity main() {
        return (MainActivity) requireActivity();
    }
}
