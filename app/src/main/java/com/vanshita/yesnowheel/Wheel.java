package com.vanshita.yesnowheel;

import android.content.Context;
import android.graphics.*;

/** Draws the whole widget face: ivory card, wheel, pointer and message. */
final class Wheel {
    static final int SIZE = 360;
    // card, light slice, second slice, text ink, icon outline
    static final int[][] THEMES = {
        {0xFFF5F1E8, 0xFFC4DAE8, 0xFFF6BBCB, 0xFF3B2A31, 0xFF3B2A31},
        {0xFFF5F1E8, 0xFFFEEFB8, 0xFFC4DAE8, 0xFF432F2E, 0xFF432F2E},
        // stand-in aqua and yellow: replace with the reference shades
        {0xFFF5F1E8, 0xFFFFF0A6, 0xFFBFE8DC, 0xFF2F6F66, 0xFF2F6F66},
        {0xFFF5F1E8, 0xFFF5F1E8, 0xFFF9D1D9, 0xFF838F58, 0xFF838F58},
        {0xFFE7D8C9, 0xFFE7D8C9, 0xFFE9C484, 0xFF5E3A55, 0xFFC18EB2}};
    static final int ICONS = 9, IDLE = 0, SPINNING = 1, YES = 2, NO = 3;

    static android.content.SharedPreferences prefs(Context c) {
        return c.getSharedPreferences("wheel", Context.MODE_PRIVATE);
    }

    /** Outline icon, fitted so its bounds sit exactly on (x, y). */
    static Path heart(float x, float y, float size) {
        Path p = new Path();
        Path.Direction cw = Path.Direction.CW;
                p.moveTo(0, 10); p.cubicTo(-12, 2, -16, -5, -14, -11); p.cubicTo(-11, -19, -3, -18, 0, -12);
        p.cubicTo(3, -18, 11, -19, 14, -11); p.cubicTo(16, -5, 12, 2, 0, 10);
        RectF bounds = new RectF();
        p.computeBounds(bounds, true);
        Matrix m = new Matrix();
        m.setRectToRect(bounds, new RectF(x - size / 2, y - size / 2, x + size / 2, y + size / 2),
                Matrix.ScaleToFit.CENTER);
        p.transform(m);
        return p;
    }

    private static final int[] ART = {R.drawable.art_cow, R.drawable.art_flower_friend, R.drawable.art_licking_cat, R.drawable.art_cool_cat, R.drawable.art_slot, R.drawable.art_coffee_cat, R.drawable.art_scream, R.drawable.art_tooth};

    /** Draws the chosen icon centred on (x, y): the heart, or one of the drawings tinted. */
    static void drawIcon(Context c, Canvas v, Paint p, int n, int colour, float x, float y, float size) {
        p.setColor(colour);
        if (n > 0 && n <= ART.length) {
            Paint tint = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.FILTER_BITMAP_FLAG);
            tint.setColorFilter(new PorterDuffColorFilter(colour, PorterDuff.Mode.SRC_IN));
            float h = size * 0.9f;
            v.drawBitmap(BitmapFactory.decodeResource(c.getResources(), ART[n - 1]), null,
                    new RectF(x - h, y - h, x + h, y + h), tint);
            return;
        }
        Paint line = new Paint(p);
        line.setStyle(Paint.Style.STROKE);
        line.setStrokeWidth(size * 0.07f);
        line.setStrokeJoin(Paint.Join.ROUND);
        v.drawPath(heart(x, y, size), line);
    }

    private static void message(Canvas v, Paint p, int state, float t) {
        String text = state == YES ? "YES!!" : state == NO ? "NOOOOO~" : state == SPINNING ? "HMM..." : "TAP TO ASK";
        p.setTextAlign(Paint.Align.LEFT);
        p.setLetterSpacing(0);
        p.setTextSize(state >= YES ? 46 : 36);
        float x = 200 - p.measureText(text) / 2;
        for (int i = 0; i < text.length(); i++) {
            String ch = text.substring(i, i + 1);
            float w = p.measureText(ch), dx = 0, dy = 0, turn = 0, scale = 1;
            if (state == YES) {          // fast happy hops, exclamation marks jump hardest
                boolean bang = ch.equals("!");
                dy = -Math.abs((float) Math.sin(t * 9 - i * 0.6f)) * (bang ? 14 : 8);
                turn = (float) Math.sin(t * 18 + i) * (bang ? 16 : 5);
                scale = bang ? 1.2f : 1;
            } else if (state == NO) {    // slow droop, wavy trembling tail
                dy = i * 0.9f + (float) Math.sin(t * 5 - i * 0.9f) * (i > 3 ? 4 : 1.5f);
                if (ch.equals("~")) { turn = (float) Math.sin(t * 11) * 18; dx = (float) Math.sin(t * 23) * 2; }
            }
            v.save();
            v.translate(x + w / 2 + dx, 378 + dy);
            v.rotate(turn);
            v.scale(scale, scale);
            v.drawText(ch, -w / 2, 0, p);
            v.restore();
            x += w;
        }
    }
    private static Typeface font;

    private static Typeface font(Context c) {
        if (font == null) {
            try { font = Typeface.createFromAsset(c.getAssets(), "AmaticSC-Bold.ttf"); }
            catch (RuntimeException e) { font = Typeface.create("sans-serif-condensed", Typeface.BOLD); }
        }
        return font;
    }

    static Bitmap draw(Context c, float angle, int state, float time) {
        int[] th = THEMES[prefs(c).getInt("theme", 0)];
        Bitmap bitmap = Bitmap.createBitmap(SIZE, SIZE, Bitmap.Config.ARGB_8888);
        Canvas v = new Canvas(bitmap);
        v.scale(SIZE / 400f, SIZE / 400f);
        Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
        p.setColor(th[0]);
        if (prefs(c).getInt("bare", 0) == 0) v.drawRoundRect(0, 0, 400, 400, 52, 52, p);

        float s = 150f / 97f;
        v.save();
        v.translate(200 - 100 * s, 184 - 100 * s);
        v.scale(s, s);

        v.save();
        v.rotate(angle, 100, 100);
        p.setColor(th[2]);
        v.drawCircle(100, 100, 97, p);
        p.setTypeface(font(c));
        p.setTextSize(16);
        p.setLetterSpacing(0.05f);
        for (int i = 0; i < 16; i++) {
            v.save();
            v.rotate(i * 22.5f, 100, 100);
            if (i % 2 == 0) {
                p.setColor(th[1]);
                v.drawArc(17, 17, 183, 183, -101.25f, 22.5f, true, p);
            }
            // text starts at the rim and runs towards the centre
            v.rotate(90, 95, 21);
            p.setColor(th[3]);
            v.drawText(i % 2 == 0 ? "YES" : "NO", 95, 21, p);
            v.restore();
        }
        p.setColor(th[1]);
        for (int i = 0; i < 32; i++) {
            double a = Math.toRadians(i * 11.25 + 5.625);
            v.drawCircle((float) (100 + 90 * Math.sin(a)), (float) (100 - 90 * Math.cos(a)), 3, p);
        }
        v.restore();

        p.setColor(th[1]);
        v.drawCircle(100, 100, 26, p);
        p.setColor(th[4]);
        for (int i = 0; i < 40; i++) {
            double r = Math.toRadians(i * 9);
            v.drawCircle((float) (100 + 23 * Math.sin(r)), (float) (100 - 23 * Math.cos(r)), 0.6f, p);
        }
        drawIcon(c, v, p, prefs(c).getInt("icon", 0), th[4], 100, 100, 24);
        p.setColor(th[3]);
        v.restore();

        Path pointer = new Path();
        pointer.moveTo(182, 22);
        pointer.lineTo(218, 22);
        pointer.lineTo(200, 62);
        pointer.close();
        v.drawPath(pointer, p);

        message(v, p, state, time);
        return bitmap;
    }
}
