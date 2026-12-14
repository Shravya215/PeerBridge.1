package com.peerbridge.app.labs;

import android.Manifest;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.media.AudioAttributes;
import android.media.RingtoneManager;
import android.net.Uri;
import android.os.Build;
import android.widget.Toast;

import androidx.core.app.NotificationCompat;
import androidx.core.app.NotificationManagerCompat;
import androidx.core.content.ContextCompat;

import com.peerbridge.app.R;

/** Fires when a session alarm is due and shows the session topic as an alarm notification. */
public class AlarmReceiver extends BroadcastReceiver {

    public static final String CHANNEL_ID = "session_alarms";

    @Override
    public void onReceive(Context context, Intent intent) {
        long id = intent.getLongExtra(AlarmScheduler.EXTRA_SESSION_ID, 0);
        String topic = intent.getStringExtra(AlarmScheduler.EXTRA_TOPIC);
        String peer = intent.getStringExtra(AlarmScheduler.EXTRA_PEER);

        Toast.makeText(context, "Session reminder: " + topic + " with " + peer, Toast.LENGTH_LONG).show();

        Uri sound = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_ALARM);
        if (sound == null) sound = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION);
        createChannel(context, sound);

        Intent open = new Intent(context, AlarmRingActivity.class)
                .putExtras(intent)
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TOP);
        PendingIntent content = PendingIntent.getActivity(context, (int) id, open,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);

        NotificationCompat.Builder builder = new NotificationCompat.Builder(context, CHANNEL_ID)
                .setSmallIcon(R.drawable.ic_stat_alarm)
                .setContentTitle("Session Reminder: " + topic)
                .setContentText("Your peer session with " + peer + " is due now")
                .setPriority(NotificationCompat.PRIORITY_HIGH)
                .setCategory(NotificationCompat.CATEGORY_ALARM)
                .setSound(sound)
                .setAutoCancel(true)
                .setContentIntent(content)
                .setFullScreenIntent(content, true);

        boolean canNotify = Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU
                || ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS)
                == PackageManager.PERMISSION_GRANTED;
        try {
            if (canNotify) {
                NotificationManagerCompat.from(context).notify((int) id, builder.build());
            } else {
                context.startActivity(open);
            }
        } catch (SecurityException e) {
            context.startActivity(open);
        }
    }

    private static void createChannel(Context context, Uri sound) {
        NotificationChannel channel = new NotificationChannel(CHANNEL_ID,
                context.getString(R.string.alarm_channel_name), NotificationManager.IMPORTANCE_HIGH);
        channel.setDescription(context.getString(R.string.alarm_channel_desc));
        channel.enableVibration(true);
        channel.setSound(sound, new AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_ALARM)
                .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                .build());
        context.getSystemService(NotificationManager.class).createNotificationChannel(channel);
    }
}
