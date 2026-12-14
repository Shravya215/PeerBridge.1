package com.peerbridge.app.labs;

import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.widget.Button;
import android.widget.TextView;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import com.peerbridge.app.R;
import com.peerbridge.app.util.Ui;

/**
 * Lab Program 4: Counter Application. START begins counting from one, updating the TextView
 * every second, until STOP is pressed.
 */
public class CounterActivity extends AppCompatActivity {

    private static final String STATE_COUNT = "count";
    private static final String STATE_RUNNING = "running";

    private final Handler handler = new Handler(Looper.getMainLooper());
    private TextView tvCounter, tvStatus;
    private Button btnStart, btnStop;
    private int count = 0;
    private boolean running = false;

    private final Runnable increment = new Runnable() {
        @Override
        public void run() {
            count++;
            tvCounter.setText(String.valueOf(count));
            handler.postDelayed(this, 1000);
        }
    };

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_counter);
        Ui.setupToolbar(this, "Counter Application");

        tvCounter = findViewById(R.id.tvCounter);
        tvStatus = findViewById(R.id.tvStatus);
        btnStart = findViewById(R.id.btnStart);
        btnStop = findViewById(R.id.btnStop);

        btnStart.setOnClickListener(v -> start(true));
        btnStop.setOnClickListener(v -> stop());

        if (savedInstanceState != null) {
            count = savedInstanceState.getInt(STATE_COUNT);
            tvCounter.setText(String.valueOf(count));
            if (savedInstanceState.getBoolean(STATE_RUNNING)) start(false);
        }
        updateButtons();
    }

    private void start(boolean fromOne) {
        if (running) return;
        running = true;
        if (fromOne) {
            count = 1;
            tvCounter.setText(String.valueOf(count));
        }
        handler.postDelayed(increment, 1000);
        updateButtons();
    }

    private void stop() {
        running = false;
        handler.removeCallbacks(increment);
        updateButtons();
    }

    private void updateButtons() {
        btnStart.setEnabled(!running);
        btnStop.setEnabled(running);
        tvStatus.setText(running ? "Counting..." : (count > 0 ? "Stopped at " + count : "Press START to begin"));
    }

    @Override
    protected void onSaveInstanceState(Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putInt(STATE_COUNT, count);
        outState.putBoolean(STATE_RUNNING, running);
    }

    @Override
    protected void onDestroy() {
        handler.removeCallbacks(increment);
        super.onDestroy();
    }
}
