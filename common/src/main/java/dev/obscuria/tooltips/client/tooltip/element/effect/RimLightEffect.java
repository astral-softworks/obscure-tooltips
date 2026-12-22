package dev.obscuria.tooltips.client.tooltip.element.effect;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import dev.obscuria.tooltips.client.TooltipState;
import dev.obscuria.tooltips.client.tooltip.element.QuadPalette;
import dev.obscuria.tooltips.client.tooltip.particle.GraphicUtils;
import net.minecraft.client.gui.GuiGraphicsExtractor;

import java.util.List;

public record RimLightEffect(
        QuadPalette outerPalette,
        QuadPalette innerPalette
) implements TooltipEffect {

    public static final MapCodec<RimLightEffect> CODEC;

    @Override
    public MapCodec<RimLightEffect> codec() {
        return CODEC;
    }

    @Override
    public boolean canApply(List<TooltipEffect> effects) {
        return effects.stream().noneMatch(it -> it instanceof RimLightEffect);
    }

    @Override
    public void renderBack(TooltipState state, GuiGraphicsExtractor graphics, int x, int y, int width, int height) {

        final var pX = x - 3f;
        final var pY = y - 3f;
        final var pWidth = width + 6f;
        final var pHeight = height + 6f;

        final var mesh = new GraphicUtils.Mesh(graphics);
        final var scale = 0.8f + 0.4f * (float) Math.cos(state.timeInSeconds());
        final var offset = Math.min(pWidth, pHeight) * 0.25f * scale;

        mesh.vertex(pX, pY, outerPalette.topLeft());
        mesh.vertex(pX + offset, pY + offset, innerPalette.topLeft());
        mesh.vertex(pX + pWidth - offset, pY + offset, innerPalette.topRight());
        mesh.vertex(pX + pWidth, pY, outerPalette.topRight());

        mesh.vertex(pX + offset, pY + pHeight - offset, innerPalette.bottomLeft());
        mesh.vertex(pX, pY + pHeight, outerPalette.bottomLeft());
        mesh.vertex(pX + pWidth, pY + pHeight, outerPalette.bottomRight());
        mesh.vertex(pX + pWidth - offset, pY + pHeight - offset, innerPalette.bottomRight());

        mesh.vertex(pX, pY, outerPalette.topLeft());
        mesh.vertex(pX, pY + pHeight, outerPalette.bottomLeft());
        mesh.vertex(pX + offset, pY + pHeight - offset, innerPalette.bottomLeft());
        mesh.vertex(pX + offset, pY + offset, innerPalette.topLeft());

        mesh.vertex(pX + pWidth - offset, pY + offset, innerPalette.topRight());
        mesh.vertex(pX + pWidth - offset, pY + pHeight - offset, innerPalette.bottomRight());
        mesh.vertex(pX + pWidth, pY + pHeight, outerPalette.bottomRight());
        mesh.vertex(pX + pWidth, pY, outerPalette.topRight());
        mesh.submit();
    }

    static {
        CODEC = RecordCodecBuilder.mapCodec(codec -> codec.group(
                QuadPalette.CODEC.fieldOf("outer_palette").forGetter(RimLightEffect::outerPalette),
                QuadPalette.CODEC.fieldOf("inner_palette").forGetter(RimLightEffect::innerPalette)
        ).apply(codec, RimLightEffect::new));
    }
}
