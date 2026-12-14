package com.peerbridge.app.ui.adapters;

import android.content.res.ColorStateList;
import android.text.format.DateUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.button.MaterialButton;
import com.peerbridge.app.R;
import com.peerbridge.app.model.Resource;
import com.peerbridge.app.util.Ui;

import java.util.ArrayList;
import java.util.List;

public class ResourceAdapter extends RecyclerView.Adapter<ResourceAdapter.Holder> {

    public interface Listener {
        void onOpen(Resource r);

        void onRequest(Resource r);

        void onShare(Resource r);

        void onLike(Resource r);

        void onDelete(Resource r);
    }

    private final List<Resource> items = new ArrayList<>();
    private final String currentUser;
    private final Listener listener;

    public ResourceAdapter(String currentUser, Listener listener) {
        this.currentUser = currentUser;
        this.listener = listener;
    }

    public void submit(List<Resource> list) {
        items.clear();
        items.addAll(list);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public Holder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_resource, parent, false);
        return new Holder(v);
    }

    @Override
    public void onBindViewHolder(@NonNull Holder h, int position) {
        Resource r = items.get(position);
        int color = Ui.typeColor(r.type);
        h.icon.setImageResource(Ui.typeIcon(r.type));
        h.icon.setImageTintList(ColorStateList.valueOf(color));
        h.iconBox.setBackgroundTintList(ColorStateList.valueOf((color & 0x00FFFFFF) | 0x22000000));
        h.title.setText(r.title);
        h.meta.setText(r.subject + "  •  " + r.type);
        h.sharedBy.setText("Shared by " + r.sharedBy + "  •  "
                + DateUtils.getRelativeTimeSpanString(r.createdAt));
        h.likes.setText(String.valueOf(r.likes));

        boolean mine = r.sharedBy.equals(currentUser);
        if (mine) {
            h.request.setText("Yours");
            h.request.setEnabled(false);
            h.request.setIconResource(0);
        } else {
            h.request.setEnabled(true);
            h.request.setText(r.requested ? "Requested" : "Request");
            h.request.setIconResource(r.requested ? R.drawable.ic_check : 0);
        }

        h.itemView.setOnClickListener(v -> listener.onOpen(r));
        h.itemView.setOnLongClickListener(v -> {
            if (mine) listener.onDelete(r);
            return mine;
        });
        h.request.setOnClickListener(v -> listener.onRequest(r));
        h.share.setOnClickListener(v -> listener.onShare(r));
        h.likes.setOnClickListener(v -> listener.onLike(r));
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    static class Holder extends RecyclerView.ViewHolder {
        final View iconBox;
        final ImageView icon, share;
        final TextView title, meta, sharedBy, likes;
        final MaterialButton request;

        Holder(View v) {
            super(v);
            iconBox = v.findViewById(R.id.iconBox);
            icon = v.findViewById(R.id.ivType);
            share = v.findViewById(R.id.btnShare);
            title = v.findViewById(R.id.tvTitle);
            meta = v.findViewById(R.id.tvMeta);
            sharedBy = v.findViewById(R.id.tvSharedBy);
            likes = v.findViewById(R.id.tvLikes);
            request = v.findViewById(R.id.btnRequest);
        }
    }
}
