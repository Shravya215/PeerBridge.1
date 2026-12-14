package com.peerbridge.app.util;

import android.content.res.ColorStateList;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.appbar.MaterialToolbar;
import com.peerbridge.app.R;
import com.peerbridge.app.model.Resource;

public final class Ui {

    private Ui() {
    }

    public static void setupToolbar(AppCompatActivity activity, String title) {
        MaterialToolbar toolbar = activity.findViewById(R.id.toolbar);
        toolbar.setTitle(title);
        toolbar.setNavigationOnClickListener(v -> activity.getOnBackPressedDispatcher().onBackPressed());
    }

    /** Renders a circular letter avatar on a TextView that uses @drawable/bg_circle. */
    public static void avatar(TextView view, String name, int color) {
        view.setText(name == null || name.isEmpty() ? "?" : name.substring(0, 1).toUpperCase());
        view.setBackgroundTintList(ColorStateList.valueOf(color));
    }

    public static int typeIcon(String type) {
        switch (type) {
            case Resource.TYPE_BOOK:
                return R.drawable.ic_book;
            case Resource.TYPE_VIDEO:
                return R.drawable.ic_video;
            case Resource.TYPE_LAB:
                return R.drawable.ic_science;
            case Resource.TYPE_PAPER:
                return R.drawable.ic_quiz;
            default:
                return R.drawable.ic_description;
        }
    }

    public static int typeColor(String type) {
        switch (type) {
            case Resource.TYPE_BOOK:
                return 0xFFFF9F43;
            case Resource.TYPE_VIDEO:
                return 0xFFE5484D;
            case Resource.TYPE_LAB:
                return 0xFF2EB67D;
            case Resource.TYPE_PAPER:
                return 0xFF3D8BFF;
            default:
                return 0xFF6D4AFF;
        }
    }
}
