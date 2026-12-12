package com.vanshita.yesnowheel;

import java.util.Random;

/** One spin: picks a slice and eases the wheel to it. */
final class Spin {
    static final long DURATION = 2800;
    private static final Random RANDOM = new Random();
    final float from, to;
    final boolean yes;

    Spin(float current) {
        int k = RANDOM.nextInt(16);
        float target = (360 - k * 22.5f + RANDOM.nextFloat() * 14 - 7 + 360) % 360;
        from = current % 360;
        to = from + 1440 + (target - from + 360) % 360;
        yes = k % 2 == 0;
    }

    float angle(float t) {
        float left = 1 - Math.min(t, 1);
        return from + (to - from) * (1 - left * left * left);
    }
}
