package com.peerbridge.app.ui.fragments;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.peerbridge.app.R;
import com.peerbridge.app.auth.SignupActivity;
import com.peerbridge.app.labs.CalculatorActivity;
import com.peerbridge.app.labs.CounterActivity;
import com.peerbridge.app.labs.SessionReminderActivity;
import com.peerbridge.app.labs.VisitingCardActivity;
import com.peerbridge.app.labs.WallpaperActivity;

/** Entry point to the six Mobile Application Development lab programs built into PeerBridge. */
public class ToolsFragment extends Fragment {

    private static final class Tool {
        final int icon;
        final String title, description;
        final Class<?> target;

        Tool(int icon, String title, String description, Class<?> target) {
            this.icon = icon;
            this.title = title;
            this.description = description;
            this.target = target;
        }
    }

    private static final Tool[] TOOLS = {
            new Tool(R.drawable.ic_badge, "Peer Visiting Card",
                    "Dream job visiting card with logo, contact details and a divider line.",
                    VisitingCardActivity.class),
            new Tool(R.drawable.ic_calculate, "Study Calculator",
                    "Simple calculator for addition, subtraction, multiplication and division.",
                    CalculatorActivity.class),
            new Tool(R.drawable.ic_image, "Motivation Wallpapers",
                    "Changes your phone wallpaper randomly every 30 seconds.",
                    WallpaperActivity.class),
            new Tool(R.drawable.ic_timer, "Focus Counter",
                    "START / STOP counter that counts up from one while you study.",
                    CounterActivity.class),
            new Tool(R.drawable.ic_lock, "Secure Sign Up & Login",
                    "Password rules, 2 login attempts and Bundle data transfer.",
                    SignupActivity.class),
            new Tool(R.drawable.ic_alarm, "Session Reminder (SQLite)",
                    "Save a session with date and time of day, then trigger an alarm.",
                    SessionReminderActivity.class),
    };

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_tools, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        LinearLayout list = view.findViewById(R.id.toolList);
        for (int i = 0; i < TOOLS.length; i++) {
            Tool tool = TOOLS[i];
            View item = getLayoutInflater().inflate(R.layout.item_tool, list, false);
            ((ImageView) item.findViewById(R.id.ivIcon)).setImageResource(tool.icon);
            ((TextView) item.findViewById(R.id.tvProgram)).setText("PROGRAM " + (i + 1));
            ((TextView) item.findViewById(R.id.tvTitle)).setText(tool.title);
            ((TextView) item.findViewById(R.id.tvDescription)).setText(tool.description);
            item.setOnClickListener(v -> startActivity(new Intent(requireContext(), tool.target)));
            list.addView(item);
        }
    }
}
