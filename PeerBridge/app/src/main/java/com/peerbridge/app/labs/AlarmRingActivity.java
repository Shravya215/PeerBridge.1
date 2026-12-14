package com.peerbridge.app.labs;

import android.media.AudioAttributes;
import android.media.Ringtone;
import android.media.RingtoneManager;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.widget.TextView;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.NotificationManagerCompat;

import com.peerbridge.app.R;
import com.peerbridge.app.data.DatabaseHelper;
import com.peerbridge.app.model.Session;

/** Full-screen alarm that displays the session topic name and rings until dismissed. */
public class AlarmRingActivity extends AppCompatActivity {

    private Ringtone ringtone;
    private long sessionId;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O_MR1) {
            setShowWhenLocked(true);
            setTurnScreenOn(true);
        }
        setContentView(R.layout.activity_alarm_ring);

        sessionId = getIntent().getLongExtra(AlarmScheduler.EXTRA_SESSION_ID, -1);
        String topic = getIntent().getStringExtra(AlarmScheduler.EXTRA_TOPIC);
        String peer = getIntent().getStringExtra(AlarmScheduler.EXTRA_PEER);
        Session session = sessionId > 0 ? DatabaseHelper.getInstance(this).getSession(sessionId) : null;

        ((TextView) findViewById(R.id.tvTopic)).setText(topic);
        ((TextView) findViewById(R.id.tvPeer)).setText("with " + peer);
        if (session != null) {
            ((TextView) findViewById(R.id.tvWhen)).setText(session.date + "  •  " + session.timeOfDay);
        }

        NotificationManagerCompat.from(this).cancel((int) sessionId);
        startRinging();

        findViewById(R.id.btnDismiss).setOnClickListener(v -> finish());
        findViewById(R.id.btnDone).setOnClickListener(v -> {
            if (sessionId > 0) {
                DatabaseHelper.getInstance(this).updateSessionStatus(sessionId, Session.STATUS_COMPLETED);
            }
            finish();
        });
    }

    private void startRinging() {
        Uri uri = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_ALARM);
        if (uri == null) uri = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_RINGTONE);
        ringtone = RingtoneManager.getRingtone(this, uri);
        if (ringtone == null) return;
        ringtone.setAudioAttributes(new AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_ALARM)
                .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                .build());
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) ringtone.setLooping(true);
        ringtone.play();
    }

    @Override
    protected void onDestroy() {
        if (ringtone != null && ringtone.isPlaying()) ringtone.stop();
        super.onDestroy();
    }
}
