package com.peerbridge.app.labs;

import android.app.WallpaperManager;
import android.graphics.Bitmap;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.util.DisplayMetrics;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.button.MaterialButton;
import com.peerbridge.app.R;
import com.peerbridge.app.util.Ui;

import java.io.IOException;
import java.util.Random;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * Lab Program 3: on click of a button the device wallpaper starts changing to a random image
 * every 30 seconds.
 */
public class WallpaperActivity extends AppCompatActivity {

    private static final int INTERVAL_SECONDS = 30;

    private final Handler handler = new Handler(Looper.getMainLooper());
    private final ExecutorService executor = Executors.newSingleThreadExecutor();
    private final Random random = new Random();

    private ImageView ivPreview;
    private TextView tvStatus, tvCount;
    private MaterialButton btnToggle;
    private boolean running = false;
    private int secondsLeft;
    private int lastIndex = -1;
    private int changes = 0;

    private final Runnable tick = new Runnable() {
        @Override
        public void run() {
            secondsLeft--;
            if (secondsLeft <= 0) {
                changeWallpaper();
                secondsLeft = INTERVAL_SECONDS;
            }
            tvStatus.setText("Next change in " + secondsLeft + " s");
            handler.postDelayed(this, 1000);
        }
    };

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_wallpaper);
        Ui.setupToolbar(this, "Changing Wallpaper");

        ivPreview = findViewById(R.id.ivPreview);
        tvStatus = findViewById(R.id.tvStatus);
        tvCount = findViewById(R.id.tvCount);
        btnToggle = findViewById(R.id.btnToggle);

        ivPreview.setImageBitmap(WallpaperGenerator.create(0, 540, 960));
        btnToggle.setOnClickListener(v -> {
            if (running) stop();
            else start();
        });
    }

    private void start() {
        running = true;
        btnToggle.setText("STOP CHANGING WALLPAPER");
        changeWallpaper();
        secondsLeft = INTERVAL_SECONDS;
        tvStatus.setText("Next change in " + secondsLeft + " s");
        handler.postDelayed(tick, 1000);
    }

    private void stop() {
        running = false;
        handler.removeCallbacks(tick);
        btnToggle.setText("CLICK HERE TO CHANGE WALLPAPER");
        tvStatus.setText("Stopped");
    }

    private void changeWallpaper() {
        int index;
        do {
            index = random.nextInt(WallpaperGenerator.count());
        } while (index == lastIndex);
        lastIndex = index;

        ivPreview.setImageBitmap(WallpaperGenerator.create(index, 540, 960));
        changes++;
        tvCount.setText("Wallpaper changed " + changes + (changes == 1 ? " time" : " times"));

        DisplayMetrics dm = getResources().getDisplayMetrics();
        int width = dm.widthPixels;
        int height = dm.heightPixels;
        int chosen = index;
        executor.execute(() -> {
            Bitmap full = WallpaperGenerator.create(chosen, width, height);
            try {
                WallpaperManager.getInstance(getApplicationContext()).setBitmap(full);
            } catch (IOException | SecurityException e) {
                runOnUiThread(() -> Toast.makeText(this, "Could not set wallpaper: " + e.getMessage(),
                        Toast.LENGTH_SHORT).show());
            } finally {
                full.recycle();
            }
        });
    }

    @Override
    protected void onDestroy() {
        handler.removeCallbacks(tick);
        executor.shutdown();
        super.onDestroy();
    }
}
