package dev.obscuria.tooltips.client;

@FunctionalInterface
public interface Easing {
    Easing EASE_IN_CUBIC = t -> t * t * t;
    Easing EASE_OUT_CUBIC = t -> 1f - (1f - t) * (1f - t) * (1f - t);
    Easing EASE_OUT_EXPO = t -> t >= 1f ? 1f : 1f - (float) Math.pow(2, -10 * t);
    Easing EASE_OUT_BACK = t -> 1f + 2.70158f * (t - 1f) * (t - 1f) * (t - 1f) + 1.70158f * (t - 1f) * (t - 1f);

    float compute(float t);

    default Easing mergeOut(Easing out, float split) {
        return t -> t < split ? compute(Math.clamp(t / split, 0f, 1f)) : 1f - out.compute(Math.clamp((t - split) / (1f - split), 0f, 1f));
    }
}
