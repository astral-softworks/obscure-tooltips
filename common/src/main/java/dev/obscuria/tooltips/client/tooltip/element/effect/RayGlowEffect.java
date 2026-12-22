package dev.obscuria.tooltips.client.tooltip.element.effect;

import com.mojang.serialization.MapCodec;
import com.mojang.renderpearl.api.pipeline.RenderPipeline;
import com.mojang.renderpearl.api.pipeline.ColorTargetState;
import com.mojang.renderpearl.api.pipeline.BlendFunction;
import com.mojang.renderpearl.api.pipeline.BlendFactor;
import net.minecraft.client.renderer.RenderPipelines;
import net.neoforged.neoforge.client.event.RegisterRenderPipelinesEvent;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import dev.obscuria.tooltips.client.color.ARGB;
import dev.obscuria.tooltips.client.Easing;
import dev.obscuria.tooltips.ObscureTooltips;
import dev.obscuria.tooltips.client.TooltipState;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;

import java.util.List;

public record RayGlowEffect(
        ARGB primaryColor,
        ARGB secondaryColor
) implements TooltipEffect {

    public static final Identifier TEXTURE;
    private static RenderPipeline pipeline;

    public static void registerPipeline(RegisterRenderPipelinesEvent event) {
        pipeline = RenderPipelines.GUI_TEXTURED.toBuilder()
                .withLocation(ObscureTooltips.key("gui/ray_glow"))
                .withColorTargetState(new ColorTargetState(new BlendFunction(BlendFactor.ONE, BlendFactor.ONE)))
                .build();
        event.registerPipeline(pipeline);
    }
    public static final MapCodec<RayGlowEffect> CODEC;

    @Override
    public MapCodec<RayGlowEffect> codec() {
        return CODEC;
    }

    @Override
    public boolean canApply(List<TooltipEffect> effects) {
        return effects.stream().noneMatch(it -> it instanceof RayGlowEffect);
    }

    @Override
    public void renderIcon(TooltipState state, GuiGraphicsExtractor graphics, int x, int y) {
        final var time = state.timeInSeconds();
        final var base = Mth.clamp(Easing.EASE_OUT_CUBIC.compute(time / 0.5f), 0f, 1f);
        final var scale = base + 0.75f * Math.max(0f, Easing.EASE_IN_CUBIC.mergeOut(Easing.EASE_OUT_CUBIC, 0.35f).compute(time));

        renderSegment(graphics, x, y, scale, 0.5f, time, primaryColor);
        renderSegment(graphics, x, y, 0.75f * scale, -0.33f, time, primaryColor.lerp(secondaryColor, 0.5f));
        renderSegment(graphics, x, y, 0.5f * scale, 0.25f, time, secondaryColor);
    }

    private void renderSegment(GuiGraphicsExtractor graphics, int x, int y, float scale, float rotDelta, float timer, ARGB color) {

        graphics.pose().pushMatrix();
        graphics.pose().translate(x, y);
        graphics.pose().scale(scale, scale);
        graphics.pose().rotate(rotDelta * 3f + rotDelta * timer);
        graphics.blit(pipeline == null ? RenderPipelines.GUI_TEXTURED : pipeline, TEXTURE, -32, -32, 0f, 0f, 64, 64, 64, 64, color.value());
        graphics.pose().popMatrix();
    }

    static {
        TEXTURE = ObscureTooltips.key("textures/gui/effect/ray_glow.png");
        CODEC = RecordCodecBuilder.mapCodec(codec -> codec.group(
                ARGB.CODEC.fieldOf("primary_color").forGetter(RayGlowEffect::primaryColor),
                ARGB.CODEC.fieldOf("secondary_color").forGetter(RayGlowEffect::secondaryColor)
        ).apply(codec, RayGlowEffect::new));
    }
}
