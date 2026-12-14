package com.peerbridge.app.labs;

import android.app.AlarmManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.os.Build;

public final class AlarmScheduler {

    public static final String EXTRA_SESSION_ID = "session_id";
    public static final String EXTRA_TOPIC = "topic";
    public static final String EXTRA_PEER = "peer";

    private AlarmScheduler() {
    }

    public static void schedule(Context context, long sessionId, String topic, String peer, long triggerAt) {
        Intent intent = new Intent(context, AlarmReceiver.class)
                .putExtra(EXTRA_SESSION_ID, sessionId)
                .putExtra(EXTRA_TOPIC, topic)
                .putExtra(EXTRA_PEER, peer);
        PendingIntent pi = PendingIntent.getBroadcast(context, (int) sessionId, intent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);

        AlarmManager am = context.getSystemService(AlarmManager.class);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && !am.canScheduleExactAlarms()) {
            am.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAt, pi);
        } else {
            am.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAt, pi);
        }
    }

    public static void cancel(Context context, long sessionId) {
        PendingIntent pi = PendingIntent.getBroadcast(context, (int) sessionId,
                new Intent(context, AlarmReceiver.class),
                PendingIntent.FLAG_NO_CREATE | PendingIntent.FLAG_IMMUTABLE);
        if (pi != null) {
            context.getSystemService(AlarmManager.class).cancel(pi);
            pi.cancel();
        }
    }
}
