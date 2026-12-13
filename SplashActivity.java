package com.saeed.passwordgenerator;

import android.animation.ValueAnimator;
import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.Typeface;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.Gravity;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.TextView;
import java.util.Random;

public class SplashActivity extends Activity {
    private static final int TOTAL_MS = 3000;
    private final Handler handler = new Handler(Looper.getMainLooper());
    private boolean opened = false;
    private LightningView lightning;

    // Draws the lightning bolt and the white-blue screen flash.
    private static class LightningView extends View {
        private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Random rnd = new Random();
        private final float d;
        private Path bolt = new Path();
        private Path branch = new Path();
        private float intensity = 0f;

        LightningView(Context c) {
            super(c);
            d = c.getResources().getDisplayMetrics().density;
            paint.setStyle(Paint.Style.STROKE);
            paint.setStrokeJoin(Paint.Join.ROUND);
            paint.setStrokeCap(Paint.Cap.ROUND);
        }

        void newBolt() {
            int w = getWidth(), h = getHeight();
            if (w == 0 || h == 0) return;
            bolt = new Path();
            branch = new Path();
            float x = w * 0.5f + (rnd.nextFloat() - 0.5f) * w * 0.3f;
            float y = 0f;
            bolt.moveTo(x, y);
            int steps = 10;
            float stepY = h * 0.5f / steps;
            float bx = x, by = y;
            for (int i = 1; i <= steps; i++) {
                x += (rnd.nextFloat() - 0.5f) * w * 0.18f;
                x = Math.max(w * 0.15f, Math.min(w * 0.85f, x));
                y += stepY;
                bolt.lineTo(x, y);
                if (i == 4) { bx = x; by = y; }
            }
            branch.moveTo(bx, by);
            float x2 = bx, y2 = by;
            for (int i = 0; i < 4; i++) {
                x2 += (rnd.nextFloat() - 0.3f) * w * 0.12f;
                y2 += stepY * 0.8f;
                branch.lineTo(x2, y2);
            }
        }

        void setIntensity(float v) { intensity = v; invalidate(); }

        private void stroke(Canvas c, Path p, float widthDp, int alpha, int r, int g, int b) {
            paint.setStrokeWidth(widthDp * d);
            paint.setColor(Color.argb(Math.max(0, Math.min(255, alpha)), r, g, b));
            c.drawPath(p, paint);
        }

        @Override protected void onDraw(Canvas c) {
            if (intensity <= 0f) return;
            c.drawColor(Color.argb((int) (intensity * 80), 170, 200, 255));
            stroke(c, bolt, 26, (int) (intensity * 45), 90, 150, 255);
            stroke(c, bolt, 12, (int) (intensity * 110), 120, 180, 255);
            stroke(c, bolt, 5, (int) (intensity * 220), 190, 220, 255);
            stroke(c, bolt, 2.5f, (int) (intensity * 255), 255, 255, 255);
            stroke(c, branch, 8, (int) (intensity * 90), 120, 180, 255);
            stroke(c, branch, 2, (int) (intensity * 255), 255, 255, 255);
        }
    }

    @Override protected void onCreate(Bundle state) {
        super.onCreate(state);
        int bg = Color.rgb(13, 17, 25);
        getWindow().setStatusBarColor(bg);
        getWindow().setNavigationBarColor(bg);

        FrameLayout root = new FrameLayout(this);
        root.setBackgroundColor(bg);

        lightning = new LightningView(this);
        root.addView(lightning, new FrameLayout.LayoutParams(-1, -1));

        LinearLayout center = new LinearLayout(this);
        center.setOrientation(LinearLayout.VERTICAL);
        center.setGravity(Gravity.CENTER);

        TextView lock = label("🔐", 60, Color.WHITE, false);
        lock.setPadding(0, 0, 0, 18);
        TextView name = label("SAEED", 15, Color.rgb(88, 166, 255), true);
        name.setLetterSpacing(0.35f);
        name.setShadowLayer(24, 0, 0, Color.rgb(88, 166, 255));
        TextView title = label("Password Generator", 30, Color.WHITE, true);
        title.setPadding(0, 6, 0, 10);
        title.setShadowLayer(18, 0, 0, Color.rgb(88, 166, 255));
        TextView sub = label("ساخت رمز عبور تصادفی و امن؛ کاملاً آفلاین", 14, 0xFFADB8C8, false);
        center.addView(lock);
        center.addView(name);
        center.addView(title);
        center.addView(sub);
        root.addView(center, new FrameLayout.LayoutParams(-1, -1));

        TextView brand = label("Powered By Saeed Farhangian", 14, 0xFF8290A3, true);
        brand.setLetterSpacing(0.05f);
        FrameLayout.LayoutParams bp = new FrameLayout.LayoutParams(-2, -2);
        bp.gravity = Gravity.BOTTOM | Gravity.CENTER_HORIZONTAL;
        bp.bottomMargin = 64;
        root.addView(brand, bp);

        setContentView(root);

        lock.setAlpha(0f); name.setAlpha(0f); title.setAlpha(0f);
        sub.setAlpha(0f); brand.setAlpha(0f);

        // 0.25s: lightning strikes twice
        handler.postDelayed(this::strike, 250);
        // 0.70s: lock + SAEED slam in
        handler.postDelayed(() -> {
            lock.setScaleX(1.6f); lock.setScaleY(1.6f);
            lock.animate().alpha(1f).scaleX(1f).scaleY(1f).setDuration(450).start();
            name.setScaleX(1.5f); name.setScaleY(1.5f);
            name.animate().alpha(1f).scaleX(1f).scaleY(1f).setDuration(500).start();
        }, 700);
        // 1.05s: title slides up
        handler.postDelayed(() -> {
            title.setTranslationY(40f);
            title.animate().alpha(1f).translationY(0f).setDuration(600).start();
        }, 1050);
        // 1.4s: subtitle
        handler.postDelayed(() -> sub.animate().alpha(1f).setDuration(600).start(), 1400);
        // 1.9s: brand
        handler.postDelayed(() -> brand.animate().alpha(1f).setDuration(700).start(), 1900);
        // 3s: open main screen
        handler.postDelayed(this::openMain, TOTAL_MS);

        root.setOnClickListener(v -> openMain());
    }

    private void strike() {
        lightning.newBolt();
        final boolean[] second = {false};
        ValueAnimator a = ValueAnimator.ofFloat(0f, 1f);
        a.setDuration(900);
        a.addUpdateListener(an -> {
            float t = (float) an.getAnimatedValue();
            if (t >= 0.22f && !second[0]) { second[0] = true; lightning.newBolt(); }
            lightning.setIntensity(curve(t));
        });
        a.start();
    }

    // Flash, dim, second stronger flash, then fade away.
    private float curve(float t) {
        if (t < 0.10f) return t / 0.10f;
        if (t < 0.20f) return 1f - (t - 0.10f) / 0.10f * 0.7f;
        if (t < 0.30f) return 0.3f + (t - 0.20f) / 0.10f * 0.7f;
        return Math.max(0f, 1f - (t - 0.30f) / 0.70f);
    }

    private TextView label(String s, int size, int color, boolean bold) {
        TextView t = new TextView(this);
        t.setText(s); t.setTextSize(size); t.setTextColor(color);
        t.setGravity(Gravity.CENTER);
        if (bold) t.setTypeface(null, Typeface.BOLD);
        return t;
    }

    private void openMain() {
        if (opened) return;
        opened = true;
        startActivity(new Intent(this, MainActivity.class));
        overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
        finish();
    }

    @Override protected void onDestroy() {
        handler.removeCallbacksAndMessages(null);
        super.onDestroy();
    }
}
