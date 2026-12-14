package com.peerbridge.app.ui.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.button.MaterialButton;
import com.peerbridge.app.R;
import com.peerbridge.app.data.PeerRepository;
import com.peerbridge.app.model.Session;
import com.peerbridge.app.util.Ui;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class SessionAdapter extends RecyclerView.Adapter<SessionAdapter.Holder> {

    public interface Listener {
        void onComplete(Session s);

        void onCancel(Session s);
    }

    private final List<Session> items = new ArrayList<>();
    private final Listener listener;
    private final SimpleDateFormat timeFormat = new SimpleDateFormat("hh:mm a", Locale.getDefault());

    public SessionAdapter(Listener listener) {
        this.listener = listener;
    }

    public void submit(List<Session> list) {
        items.clear();
        items.addAll(list);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public Holder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        return new Holder(LayoutInflater.from(parent.getContext()).inflate(R.layout.item_session, parent, false));
    }

    @Override
    public void onBindViewHolder(@NonNull Holder h, int position) {
        Session s = items.get(position);
        int peerIndex = PeerRepository.indexOf(s.peer);
        int color = peerIndex >= 0 ? PeerRepository.get(peerIndex).color : 0xFF6D4AFF;
        Ui.avatar(h.avatar, s.peer, color);
        h.topic.setText(s.topic);
        h.peer.setText("with " + s.peer);
        h.date.setText(s.date);
        h.time.setText(s.timeOfDay + "  •  " + timeFormat.format(new Date(s.triggerAt)));
        boolean hasMessage = s.message != null && !s.message.isEmpty();
        h.message.setVisibility(hasMessage ? View.VISIBLE : View.GONE);
        h.message.setText(hasMessage ? "\u201C" + s.message + "\u201D" : "");

        boolean upcoming = Session.STATUS_UPCOMING.equals(s.status);
        h.complete.setVisibility(upcoming ? View.VISIBLE : View.GONE);
        h.cancel.setText(upcoming ? "Cancel" : "Delete");
        h.status.setText(upcoming
                ? (s.triggerAt > System.currentTimeMillis() ? "Alarm set" : "Due")
                : "Completed");
        h.complete.setOnClickListener(v -> listener.onComplete(s));
        h.cancel.setOnClickListener(v -> listener.onCancel(s));
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    static class Holder extends RecyclerView.ViewHolder {
        final TextView avatar, topic, peer, date, time, message, status;
        final MaterialButton complete, cancel;

        Holder(View v) {
            super(v);
            avatar = v.findViewById(R.id.tvAvatar);
            topic = v.findViewById(R.id.tvTopic);
            peer = v.findViewById(R.id.tvPeer);
            date = v.findViewById(R.id.tvDate);
            time = v.findViewById(R.id.tvTime);
            message = v.findViewById(R.id.tvMessage);
            status = v.findViewById(R.id.tvStatus);
            complete = v.findViewById(R.id.btnComplete);
            cancel = v.findViewById(R.id.btnCancel);
        }
    }
}
