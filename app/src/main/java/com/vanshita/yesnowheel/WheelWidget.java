package com.vanshita.yesnowheel;

import android.app.PendingIntent;
import android.appwidget.AppWidgetManager;
import android.appwidget.AppWidgetProvider;
import android.content.*;
import android.os.SystemClock;
import android.widget.RemoteViews;

public class WheelWidget extends AppWidgetProvider {
    private static final String SPIN = "com.vanshita.yesnowheel.SPIN";
    private static volatile boolean busy;

    @Override
    public void onUpdate(Context c, AppWidgetManager m, int[] ids) {
        for (int id : ids) show(c, m, id, prefs(c).getFloat("a" + id, 0), Wheel.IDLE, 0);
    }

    @Override
    public void onReceive(Context c, Intent intent) {
        if (!SPIN.equals(intent.getAction())) { super.onReceive(c, intent); return; }
        int id = intent.getIntExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, 0);
        if (busy || id == 0) return;
        busy = true;
        PendingResult pending = goAsync();
        new Thread(() -> {
            try {
                AppWidgetManager m = AppWidgetManager.getInstance(c);
                Spin spin = new Spin(prefs(c).getFloat("a" + id, 0));
                prefs(c).edit().putFloat("a" + id, spin.to % 360).apply();
                long start = SystemClock.uptimeMillis();
                float t = 0;
                while (t < 1) {
                    t = (SystemClock.uptimeMillis() - start) / (float) Spin.DURATION;
                    show(c, m, id, spin.angle(t), Wheel.SPINNING, 0);
                    SystemClock.sleep(60);
                }
                int state = spin.yes ? Wheel.YES : Wheel.NO;
                for (int f = 0; f <= 28; f++) {
                    show(c, m, id, spin.to, state, f * 0.07f);
                    SystemClock.sleep(70);
                }
            } finally {
                busy = false;
                pending.finish();
            }
        }).start();
    }

    private static SharedPreferences prefs(Context c) {
        return Wheel.prefs(c);
    }

    static void refresh(Context c) {
        AppWidgetManager m = AppWidgetManager.getInstance(c);
        new WheelWidget().onUpdate(c, m, m.getAppWidgetIds(new ComponentName(c, WheelWidget.class)));
    }

    private static void show(Context c, AppWidgetManager m, int id, float angle, int state, float time) {
        RemoteViews views = new RemoteViews(c.getPackageName(), R.layout.widget);
        views.setImageViewBitmap(R.id.wheel, Wheel.draw(c, angle, state, time));
        views.setTextColor(R.id.custom, Wheel.THEMES[prefs(c).getInt("theme", 0)][3]);
        views.setOnClickPendingIntent(R.id.custom, PendingIntent.getActivity(c, 0,
                new Intent(c, MainActivity.class), PendingIntent.FLAG_IMMUTABLE));
        Intent tap = new Intent(c, WheelWidget.class).setAction(SPIN)
                .putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, id);
        views.setOnClickPendingIntent(R.id.wheel, PendingIntent.getBroadcast(c, id, tap,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE));
        m.updateAppWidget(id, views);
    }
}
