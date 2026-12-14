package com.peerbridge.app.ui.fragments;

import android.content.Intent;
import android.content.res.ColorStateList;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;

import com.google.android.material.chip.Chip;
import com.google.android.material.chip.ChipGroup;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.peerbridge.app.R;
import com.peerbridge.app.data.DatabaseHelper;
import com.peerbridge.app.data.SessionManager;
import com.peerbridge.app.labs.VisitingCardActivity;
import com.peerbridge.app.ui.AboutSdgActivity;
import com.peerbridge.app.ui.AddResourceActivity;
import com.peerbridge.app.ui.MainActivity;
import com.peerbridge.app.ui.PeersActivity;
import com.peerbridge.app.ui.WelcomeActivity;
import com.peerbridge.app.util.Ui;

public class ProfileFragment extends Fragment {

    private static final String[] MY_SUBJECTS = {"DSA", "DBMS", "Java", "Mathematics"};

    private SessionManager session;
    private View root;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_profile, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        root = view;
        session = new SessionManager(requireContext());
        String user = session.getUser();

        Ui.avatar(view.findViewById(R.id.tvAvatar), user,
                ContextCompat.getColor(requireContext(), R.color.purple_primary));
        ((TextView) view.findViewById(R.id.tvName)).setText(user);

        ChipGroup chips = view.findViewById(R.id.chipSubjects);
        for (String s : MY_SUBJECTS) {
            Chip chip = new Chip(requireContext());
            chip.setText(s);
            chips.addView(chip);
        }

        LinearLayout menu = view.findViewById(R.id.menuList);
        addRow(menu, R.drawable.ic_badge, "My Peer Visiting Card",
                v -> startActivity(new Intent(requireContext(), VisitingCardActivity.class)));
        addRow(menu, R.drawable.ic_add, "Share a Resource",
                v -> startActivity(new Intent(requireContext(), AddResourceActivity.class)));
        addRow(menu, R.drawable.ic_event, "My Sessions",
                v -> ((MainActivity) requireActivity()).openTab(R.id.nav_sessions));
        addRow(menu, R.drawable.ic_group, "Find Peer Mentors",
                v -> startActivity(new Intent(requireContext(), PeersActivity.class)));
        addRow(menu, R.drawable.ic_public, "About PeerBridge & SDGs",
                v -> startActivity(new Intent(requireContext(), AboutSdgActivity.class)));
        View logout = addRow(menu, R.drawable.ic_logout, "Logout", v -> confirmLogout());
        int red = ContextCompat.getColor(requireContext(), R.color.accent_red);
        ((TextView) logout.findViewById(R.id.tvLabel)).setTextColor(red);
        ((ImageView) logout.findViewById(R.id.ivIcon)).setImageTintList(ColorStateList.valueOf(red));
    }

    @Override
    public void onResume() {
        super.onResume();
        DatabaseHelper db = DatabaseHelper.getInstance(requireContext());
        ((TextView) root.findViewById(R.id.tvStatResources))
                .setText(String.valueOf(db.countResourcesSharedBy(session.getUser())));
        ((TextView) root.findViewById(R.id.tvStatSessions)).setText(String.valueOf(db.countSessions()));
    }

    private View addRow(LinearLayout parent, int icon, String label, View.OnClickListener click) {
        View row = getLayoutInflater().inflate(R.layout.item_menu_row, parent, false);
        ((ImageView) row.findViewById(R.id.ivIcon)).setImageResource(icon);
        ((TextView) row.findViewById(R.id.tvLabel)).setText(label);
        row.setOnClickListener(click);
        parent.addView(row);
        return row;
    }

    private void confirmLogout() {
        new MaterialAlertDialogBuilder(requireContext())
                .setTitle("Logout?")
                .setMessage("You will need to sign in again to access PeerBridge.")
                .setNegativeButton("Cancel", null)
                .setPositiveButton("Logout", (d, w) -> {
                    session.logout();
                    Intent intent = new Intent(requireContext(), WelcomeActivity.class);
                    intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                    startActivity(intent);
                })
                .show();
    }
}
