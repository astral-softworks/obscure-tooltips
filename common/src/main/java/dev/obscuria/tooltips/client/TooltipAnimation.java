package dev.obscuria.tooltips.client;

import net.minecraft.util.Mth;
import net.minecraft.util.Util;

public final class TooltipAnimation {

    private static final float OPEN_TIME = 160f;
    private static final float CLOSE_TIME = 160f;
    private static final float RESIZE_TIME = 45f;

    private static float open;
    private static float width;
    private static float height;
    private static long lastTime;
    private static float alpha = 1f;

    public static int width() { return Math.round(width); }

    public static int height() { return Math.round(height); }

    public static float scale() { return 0.8f + 0.2f * Easing.EASE_OUT_CUBIC.compute(open); }

    public static float alpha() { return alpha; }

    public static void beginFade() { alpha = open; }

    public static void endFade() { alpha = 1f; }

    public static boolean isClosed() { return open <= 0f; }

    public static void open(int targetWidth, int targetHeight) {
        final var delta = delta();
        if (isClosed()) {
            width = targetWidth * 0.7f;
            height = targetHeight * 0.5f;
        }
        open = Math.min(1f, open + delta / OPEN_TIME);
        resize(targetWidth, targetHeight, delta);
    }

    public static void close(int targetWidth, int targetHeight) {
        final var delta = delta();
        open = Math.max(0f, open - delta / CLOSE_TIME);
        resize(targetWidth * 0.7f, targetHeight * 0.5f, delta);
    }

    public static void reset() {
        open = 0f;
        lastTime = 0;
    }

    private static void resize(float targetWidth, float targetHeight, float delta) {
        final var alpha = 1f - (float) Math.exp(-delta / RESIZE_TIME);
        width = Mth.lerp(alpha, width, targetWidth);
        height = Mth.lerp(alpha, height, targetHeight);
    }

    private static float delta() {
        final var time = Util.getMillis();
        final var delta = lastTime == 0 ? 16f : Math.min(50f, time - lastTime);
        lastTime = time;
        return delta;
    }
}
