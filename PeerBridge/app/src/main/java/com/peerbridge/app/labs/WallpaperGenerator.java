package com.peerbridge.app.labs;

import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.Shader;
import android.graphics.Typeface;

/** Draws motivational study wallpapers so the app needs no bundled image files. */
public final class WallpaperGenerator {

    private static final int[][] GRADIENTS = {
            {0xFF6D4AFF, 0xFFB9A8FF},
            {0xFF4B2FD6, 0xFFFF7AB6},
            {0xFF1E3C72, 0xFF2A5298},
            {0xFF11998E, 0xFF38EF7D},
            {0xFFFF9F43, 0xFFE5484D},
            {0xFF232526, 0xFF6D4AFF},
    };

    private static final String[] QUOTES = {
            "Learn Together,\nGrow Together",
            "Share what you know.\nLearn what you don't.",
            "Knowledge grows\nwhen it is shared",
            "Small steps\nevery day",
            "Teach. Learn.\nRepeat.",
            "Every expert was\nonce a beginner",
    };

    private WallpaperGenerator() {
    }

    public static int count() {
        return GRADIENTS.length;
    }

    public static Bitmap create(int index, int width, int height) {
        Bitmap bmp = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888);
        Canvas canvas = new Canvas(bmp);
        int[] colors = GRADIENTS[index % GRADIENTS.length];

        Paint bg = new Paint();
        bg.setShader(new LinearGradient(0, 0, width, height, colors[0], colors[1], Shader.TileMode.CLAMP));
        canvas.drawRect(0, 0, width, height, bg);

        Paint bubble = new Paint(Paint.ANTI_ALIAS_FLAG);
        bubble.setColor(0x22FFFFFF);
        canvas.drawCircle(width * 0.85f, height * 0.15f, width * 0.35f, bubble);
        canvas.drawCircle(width * 0.1f, height * 0.8f, width * 0.45f, bubble);
        bubble.setColor(0x14FFFFFF);
        canvas.drawCircle(width * 0.5f, height * 0.5f, width * 0.6f, bubble);

        Paint text = new Paint(Paint.ANTI_ALIAS_FLAG);
        text.setColor(0xFFFFFFFF);
        text.setTextAlign(Paint.Align.CENTER);
        text.setTypeface(Typeface.create(Typeface.DEFAULT, Typeface.BOLD));
        text.setTextSize(width * 0.085f);
        text.setShadowLayer(8f, 0f, 3f, 0x55000000);

        String[] lines = QUOTES[index % QUOTES.length].split("\n");
        float lineHeight = text.getTextSize() * 1.3f;
        float y = height / 2f - (lines.length - 1) * lineHeight / 2f;
        for (String line : lines) {
            canvas.drawText(line, width / 2f, y, text);
            y += lineHeight;
        }

        Paint brand = new Paint(Paint.ANTI_ALIAS_FLAG);
        brand.setColor(0xCCFFFFFF);
        brand.setTextAlign(Paint.Align.CENTER);
        brand.setTextSize(width * 0.04f);
        brand.setLetterSpacing(0.2f);
        canvas.drawText("PEERBRIDGE", width / 2f, height * 0.9f, brand);
        return bmp;
    }
}
