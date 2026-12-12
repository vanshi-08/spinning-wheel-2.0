package com.vanshita.yesnowheel;

import android.animation.ValueAnimator;
import android.app.Activity;
import android.appwidget.AppWidgetManager;
import android.content.ComponentName;
import android.graphics.*;
import android.os.Bundle;
import android.view.Gravity;
import android.widget.*;

public class MainActivity extends Activity {
    private float angle;

    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setGravity(Gravity.CENTER);
        root.setBackgroundColor(0xFFF5F1E8);
        root.setPadding(48, 48, 48, 48);

        ImageView wheel = new ImageView(this);
        wheel.setAdjustViewBounds(true);
        wheel.setImageBitmap(Wheel.draw(this, angle, Wheel.IDLE, 0));
        root.addView(wheel, new LinearLayout.LayoutParams(-1, -2));

        ValueAnimator animator = ValueAnimator.ofFloat(0, 1).setDuration(Spin.DURATION + 2000);
        animator.setInterpolator(t -> t);
        wheel.setOnClickListener(view -> {
            if (animator.isRunning()) return;
            Spin spin = new Spin(angle);
            angle = spin.to % 360;
            animator.removeAllUpdateListeners();
            animator.addUpdateListener(a -> {
                long ms = a.getCurrentPlayTime();
                boolean done = ms >= Spin.DURATION;
                wheel.setImageBitmap(Wheel.draw(this, spin.angle(ms / (float) Spin.DURATION),
                        !done ? Wheel.SPINNING : spin.yes ? Wheel.YES : Wheel.NO,
                        done ? (ms - Spin.DURATION) / 1000f : 0));
            });
            animator.start();
        });

        LinearLayout themes = new LinearLayout(this), icons = new LinearLayout(this), more = new LinearLayout(this);
        ImageView[] t = new ImageView[Wheel.THEMES.length], n = new ImageView[Wheel.ICONS];
        Runnable paint = () -> {
            for (int i = 0; i < t.length; i++) t[i].setImageBitmap(preview(i, -1));
            for (int i = 0; i < n.length; i++) n[i].setImageBitmap(preview(-1, i));
            if (!animator.isRunning()) wheel.setImageBitmap(Wheel.draw(this, angle, Wheel.IDLE, 0));
        };
        for (int i = 0; i < t.length; i++) t[i] = choice(themes, "theme", i, paint);
        for (int i = 0; i < n.length; i++) n[i] = choice(i < 5 ? icons : more, "icon", i, paint);
        root.addView(themes, new LinearLayout.LayoutParams(-1, -2));
        root.addView(icons, new LinearLayout.LayoutParams(-1, -2));
        root.addView(more, new LinearLayout.LayoutParams(-1, -2));
        paint.run();

        Switch solo = new Switch(this);
        solo.setText("Wheel only  ");
        solo.setChecked(Wheel.prefs(this).getInt("bare", 0) == 1);
        solo.setOnCheckedChangeListener((view, on) -> {
            Wheel.prefs(this).edit().putInt("bare", on ? 1 : 0).apply();
            paint.run();
            WheelWidget.refresh(this);
        });
        root.addView(solo, new LinearLayout.LayoutParams(-2, -2));

        Button add = new Button(this);
        add.setText("Add widget to home screen");
        add.setOnClickListener(view -> {
            AppWidgetManager m = getSystemService(AppWidgetManager.class);
            if (m.isRequestPinAppWidgetSupported()) {
                m.requestPinAppWidget(new ComponentName(this, WheelWidget.class), null, null);
            } else {
                Toast.makeText(this, "Long-press your home screen, then choose Widgets",
                        Toast.LENGTH_LONG).show();
            }
        });
        root.addView(add);
        ScrollView scroll = new ScrollView(this);
        scroll.setFillViewport(true);
        scroll.setFitsSystemWindows(true);
        scroll.setBackgroundColor(0xFFF5F1E8);
        scroll.addView(root);
        setContentView(scroll);
    }

    private ImageView choice(LinearLayout row, String key, int value, Runnable paint) {
        ImageView v = new ImageView(this);
        v.setAdjustViewBounds(true);
        v.setPadding(6, 16, 6, 16);
        v.setContentDescription(key + " " + (value + 1));
        v.setOnClickListener(view -> {
            Wheel.prefs(this).edit().putInt(key, value).apply();
            paint.run();
            WheelWidget.refresh(this);
        });
        row.addView(v, new LinearLayout.LayoutParams(0, -2, 1));
        return v;
    }

    /** A theme swatch (theme >= 0) or an icon tile; the selected one gets a ring. */
    private Bitmap preview(int theme, int icon) {
        int current = Wheel.prefs(this).getInt("theme", 0);
        boolean selected = theme >= 0 ? theme == current : icon == Wheel.prefs(this).getInt("icon", 0);
        int[] th = Wheel.THEMES[theme >= 0 ? theme : current];
        Bitmap b = Bitmap.createBitmap(120, 120, Bitmap.Config.ARGB_8888);
        Canvas c = new Canvas(b);
        Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
        p.setColor(th[1]);
        c.drawCircle(60, 60, 48, p);
        if (theme >= 0) {
            p.setColor(th[2]);
            c.drawArc(12, 12, 108, 108, -90, 180, true, p);
            p.setColor(th[4]);
            c.drawCircle(60, 60, 16, p);
        }
        p.setStyle(Paint.Style.STROKE);
        p.setStrokeWidth(5);
        p.setColor(th[4]);
        if (icon >= 0) {
            p.setStyle(Paint.Style.FILL);
            Wheel.drawIcon(this, c, p, icon, th[4], 60, 60, 52);
            p.setStyle(Paint.Style.STROKE);
        }
        p.setColor(th[3]);
        if (selected) c.drawCircle(60, 60, 55, p);
        return b;
    }
}
