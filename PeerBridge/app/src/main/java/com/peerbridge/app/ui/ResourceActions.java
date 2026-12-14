package com.peerbridge.app.ui;

import android.content.ActivityNotFoundException;
import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.widget.Toast;

import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.peerbridge.app.data.DatabaseHelper;
import com.peerbridge.app.model.Resource;
import com.peerbridge.app.ui.adapters.ResourceAdapter;

/** Shared handling of resource card actions for every screen that lists resources. */
public class ResourceActions implements ResourceAdapter.Listener {

    private final Context context;
    private final DatabaseHelper db;
    private final Runnable onChanged;

    public ResourceActions(Context context, Runnable onChanged) {
        this.context = context;
        this.db = DatabaseHelper.getInstance(context);
        this.onChanged = onChanged;
    }

    @Override
    public void onOpen(Resource r) {
        StringBuilder msg = new StringBuilder();
        msg.append(r.description == null || r.description.isEmpty() ? "No description" : r.description)
                .append("\n\nSubject: ").append(r.subject)
                .append("\nType: ").append(r.type)
                .append("\nShared by: ").append(r.sharedBy)
                .append("\nLikes: ").append(r.likes);
        MaterialAlertDialogBuilder builder = new MaterialAlertDialogBuilder(context)
                .setTitle(r.title)
                .setMessage(msg)
                .setPositiveButton("Close", null);
        if (r.link != null && !r.link.isEmpty()) {
            builder.setNeutralButton("Open link", (d, w) -> openLink(r.link));
        }
        builder.show();
    }

    private void openLink(String link) {
        String url = link.startsWith("http") ? link : "https://" + link;
        try {
            context.startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(url)));
        } catch (ActivityNotFoundException e) {
            Toast.makeText(context, "No app can open this link", Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    public void onRequest(Resource r) {
        boolean nowRequested = !r.requested;
        db.setRequested(r.id, nowRequested);
        Toast.makeText(context, nowRequested
                        ? "Request sent to " + r.sharedBy + " for \"" + r.title + "\""
                        : "Request cancelled",
                Toast.LENGTH_SHORT).show();
        onChanged.run();
    }

    @Override
    public void onShare(Resource r) {
        Intent send = new Intent(Intent.ACTION_SEND);
        send.setType("text/plain");
        send.putExtra(Intent.EXTRA_SUBJECT, r.title);
        send.putExtra(Intent.EXTRA_TEXT, "Check out \"" + r.title + "\" (" + r.subject + ", " + r.type
                + ") shared by " + r.sharedBy + " on PeerBridge!"
                + (r.link != null && !r.link.isEmpty() ? "\n" + r.link : ""));
        context.startActivity(Intent.createChooser(send, "Share resource via"));
    }

    @Override
    public void onLike(Resource r) {
        db.likeResource(r.id);
        onChanged.run();
    }

    @Override
    public void onDelete(Resource r) {
        new MaterialAlertDialogBuilder(context)
                .setTitle("Remove resource?")
                .setMessage("\"" + r.title + "\" will no longer be visible to peers.")
                .setNegativeButton("Cancel", null)
                .setPositiveButton("Remove", (d, w) -> {
                    db.deleteResource(r.id);
                    onChanged.run();
                })
                .show();
    }
}
