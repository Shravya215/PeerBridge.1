package com.peerbridge.app.labs;

import android.app.DatePickerDialog;
import android.os.Bundle;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.chip.ChipGroup;
import com.google.android.material.materialswitch.MaterialSwitch;
import com.google.android.material.textfield.MaterialAutoCompleteTextView;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;
import com.peerbridge.app.R;
import com.peerbridge.app.data.DatabaseHelper;
import com.peerbridge.app.data.PeerRepository;
import com.peerbridge.app.model.Peer;
import com.peerbridge.app.model.Session;
import com.peerbridge.app.util.Ui;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.List;
import java.util.Locale;

/**
 * Lab Program 6 (adapted from the Medicine Database program): enter a session topic, date and
 * time of the day (Morning / Afternoon / Evening / Night), insert it into SQLite, and trigger an
 * alarm at that date and time which displays the topic name.
 */
public class SessionReminderActivity extends AppCompatActivity {

    public static final String EXTRA_PEER = "peer";
    public static final String EXTRA_TOPIC = "topic";

    private static final long DEMO_DELAY_MS = 10_000;

    private final SimpleDateFormat dateFormat = new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault());
    private final SimpleDateFormat displayFormat = new SimpleDateFormat("dd MMM, hh:mm a", Locale.getDefault());
    private final Calendar selectedDate = Calendar.getInstance();

    private TextInputLayout tilTopic, tilPeer, tilDate;
    private TextInputEditText etTopic, etDate, etMessage;
    private MaterialAutoCompleteTextView actPeer;
    private ChipGroup chipTime;
    private MaterialSwitch switchDemo;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_session_reminder);
        Ui.setupToolbar(this, "Request a Session");

        tilTopic = findViewById(R.id.tilTopic);
        tilPeer = findViewById(R.id.tilPeer);
        tilDate = findViewById(R.id.tilDate);
        etTopic = findViewById(R.id.etTopic);
        etDate = findViewById(R.id.etDate);
        etMessage = findViewById(R.id.etMessage);
        actPeer = findViewById(R.id.actPeer);
        chipTime = findViewById(R.id.chipTime);
        switchDemo = findViewById(R.id.switchDemo);

        List<Peer> peers = PeerRepository.getAll();
        String[] names = new String[peers.size()];
        for (int i = 0; i < names.length; i++) names[i] = peers.get(i).name;
        actPeer.setSimpleItems(names);

        String peer = getIntent().getStringExtra(EXTRA_PEER);
        if (peer != null) actPeer.setText(peer, false);
        String topic = getIntent().getStringExtra(EXTRA_TOPIC);
        if (topic != null) etTopic.setText(topic);

        etDate.setText(dateFormat.format(selectedDate.getTime()));
        etDate.setOnClickListener(v -> pickDate());
        tilDate.setEndIconOnClickListener(v -> pickDate());

        findViewById(R.id.btnInsert).setOnClickListener(v -> insert());
    }

    private void pickDate() {
        DatePickerDialog dialog = new DatePickerDialog(this, (view, year, month, day) -> {
            selectedDate.set(year, month, day);
            etDate.setText(dateFormat.format(selectedDate.getTime()));
            tilDate.setError(null);
        }, selectedDate.get(Calendar.YEAR), selectedDate.get(Calendar.MONTH),
                selectedDate.get(Calendar.DAY_OF_MONTH));
        dialog.getDatePicker().setMinDate(System.currentTimeMillis() - 1000);
        dialog.show();
    }

    private String timeOfDay() {
        int id = chipTime.getCheckedChipId();
        if (id == R.id.chipAfternoon) return "Afternoon";
        if (id == R.id.chipEvening) return "Evening";
        if (id == R.id.chipNight) return "Night";
        return "Morning";
    }

    /** Morning 9 AM, Afternoon 2 PM, Evening 6 PM, Night 9 PM. */
    private static int hourFor(String timeOfDay) {
        switch (timeOfDay) {
            case "Afternoon":
                return 14;
            case "Evening":
                return 18;
            case "Night":
                return 21;
            default:
                return 9;
        }
    }

    private void insert() {
        String topic = etTopic.getText() == null ? "" : etTopic.getText().toString().trim();
        String peer = actPeer.getText().toString().trim();
        tilTopic.setError(topic.isEmpty() ? "Enter the session topic" : null);
        tilPeer.setError(peer.isEmpty() ? "Choose a peer" : null);
        if (topic.isEmpty() || peer.isEmpty()) return;

        String timeOfDay = timeOfDay();
        Calendar when = (Calendar) selectedDate.clone();
        when.set(Calendar.HOUR_OF_DAY, hourFor(timeOfDay));
        when.set(Calendar.MINUTE, 0);
        when.set(Calendar.SECOND, 0);
        when.set(Calendar.MILLISECOND, 0);

        long now = System.currentTimeMillis();
        long triggerAt = switchDemo.isChecked() ? now + DEMO_DELAY_MS : when.getTimeInMillis();

        Session s = new Session();
        s.topic = topic;
        s.peer = peer;
        s.date = dateFormat.format(when.getTime());
        s.timeOfDay = timeOfDay;
        s.message = etMessage.getText() == null ? "" : etMessage.getText().toString().trim();
        s.triggerAt = triggerAt;
        long id = DatabaseHelper.getInstance(this).insertSession(s);

        if (triggerAt > now) {
            AlarmScheduler.schedule(this, id, topic, peer, triggerAt);
            String at = switchDemo.isChecked() ? "in 10 seconds" : "for " + displayFormat.format(when.getTime());
            Toast.makeText(this, "Session inserted. Alarm set " + at, Toast.LENGTH_LONG).show();
        } else {
            Toast.makeText(this, "Session inserted, but " + timeOfDay.toLowerCase(Locale.ROOT)
                    + " has already passed today, so no alarm was set", Toast.LENGTH_LONG).show();
        }
        finish();
    }
}
