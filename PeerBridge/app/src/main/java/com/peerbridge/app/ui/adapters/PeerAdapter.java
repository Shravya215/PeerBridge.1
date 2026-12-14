package com.peerbridge.app.ui.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.peerbridge.app.R;
import com.peerbridge.app.model.Peer;
import com.peerbridge.app.util.Ui;

import java.util.ArrayList;
import java.util.List;

public class PeerAdapter extends RecyclerView.Adapter<PeerAdapter.Holder> {

    public interface Listener {
        void onOpen(Peer p);

        void onRequest(Peer p);
    }

    private final List<Peer> items = new ArrayList<>();
    private final Listener listener;

    public PeerAdapter(Listener listener) {
        this.listener = listener;
    }

    public void submit(List<Peer> list) {
        items.clear();
        items.addAll(list);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public Holder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        return new Holder(LayoutInflater.from(parent.getContext()).inflate(R.layout.item_peer, parent, false));
    }

    @Override
    public void onBindViewHolder(@NonNull Holder h, int position) {
        Peer p = items.get(position);
        Ui.avatar(h.avatar, p.name, p.color);
        h.name.setText(p.name);
        h.subject.setText(p.mainSubject + "  •  " + p.yearDept);
        h.rating.setText(p.rating + "  (" + p.reviews + " reviews)");
        h.itemView.setOnClickListener(v -> listener.onOpen(p));
        h.request.setOnClickListener(v -> listener.onRequest(p));
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    static class Holder extends RecyclerView.ViewHolder {
        final TextView avatar, name, subject, rating;
        final View request;

        Holder(View v) {
            super(v);
            avatar = v.findViewById(R.id.tvAvatar);
            name = v.findViewById(R.id.tvName);
            subject = v.findViewById(R.id.tvSubject);
            rating = v.findViewById(R.id.tvRating);
            request = v.findViewById(R.id.btnRequest);
        }
    }
}
