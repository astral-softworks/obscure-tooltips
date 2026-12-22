package dev.obscuria.tooltips.client.color;

import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;

public record ARGB(int value) {
    public static final Codec<ARGB> CODEC = Codec.STRING.comapFlatMap(text -> {
        try {
            String hex = text.startsWith("#") ? text.substring(1) : text;
            if (!hex.matches("[0-9a-fA-F]{6}|[0-9a-fA-F]{8}")) return DataResult.error(() -> "Expected RGB or ARGB hex color");
            if (hex.length() == 6) hex = "FF" + hex;
            return DataResult.success(new ARGB((int) Long.parseLong(hex, 16)));
        } catch (NumberFormatException e) {
            return DataResult.error(() -> "Invalid color: " + text);
        }
    }, color -> String.format("#%08X", color.value));

    public float alpha() { return ((value >>> 24) & 255) / 255f; }
    public float red() { return ((value >>> 16) & 255) / 255f; }
    public float green() { return ((value >>> 8) & 255) / 255f; }
    public float blue() { return (value & 255) / 255f; }

    public ARGB lerp(ARGB other, float t) {
        t = Math.clamp(t, 0f, 1f);
        int color = 0;
        for (int shift = 0; shift <= 24; shift += 8) {
            int a = (value >>> shift) & 255;
            int b = (other.value >>> shift) & 255;
            color |= Math.round(a + (b - a) * t) << shift;
        }
        return new ARGB(color);
    }
}
