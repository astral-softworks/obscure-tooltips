package dev.obscuria.tooltips.client;

import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.renderpearl.api.pipeline.RenderPipeline;
import dev.obscuria.tooltips.ObscureTooltips;
import net.minecraft.client.gui.navigation.ScreenRectangle;
import net.minecraft.client.gui.render.TextureSetup;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.renderer.state.gui.GuiElementRenderState;
import org.jetbrains.annotations.Nullable;

public record FadedElement(GuiElementRenderState element, float alpha) implements GuiElementRenderState {

    @Override
    public void buildVertices(VertexConsumer consumer) {
        final var pipeline = element.pipeline();
        final var scaleColor = pipeline == RenderPipelines.GUI_TEXTURED_PREMULTIPLIED_ALPHA
                || pipeline.getLocation().getNamespace().equals(ObscureTooltips.MODID);
        element.buildVertices(new Consumer(consumer, alpha, scaleColor));
    }

    @Override public RenderPipeline pipeline() { return element.pipeline(); }
    @Override public TextureSetup textureSetup() { return element.textureSetup(); }
    @Override public @Nullable ScreenRectangle scissorArea() { return element.scissorArea(); }
    @Override public @Nullable ScreenRectangle bounds() { return element.bounds(); }

    private record Consumer(VertexConsumer consumer, float alpha, boolean scaleColor) implements VertexConsumer {

        @Override
        public VertexConsumer setColor(int r, int g, int b, int a) {
            final var color = scaleColor ? alpha : 1f;
            consumer.setColor((int) (r * color), (int) (g * color), (int) (b * color), (int) (a * alpha));
            return this;
        }

        @Override
        public VertexConsumer setColor(int color) {
            return setColor(color >> 16 & 255, color >> 8 & 255, color & 255, color >>> 24);
        }

        @Override public VertexConsumer addVertex(float x, float y, float z) { consumer.addVertex(x, y, z); return this; }
        @Override public VertexConsumer setUv(float u, float v) { consumer.setUv(u, v); return this; }
        @Override public VertexConsumer setUv1(int u, int v) { consumer.setUv1(u, v); return this; }
        @Override public VertexConsumer setUv2(int u, int v) { consumer.setUv2(u, v); return this; }
        @Override public VertexConsumer setUv3(float u, float v) { consumer.setUv3(u, v); return this; }
        @Override public VertexConsumer setNormal(float x, float y, float z) { consumer.setNormal(x, y, z); return this; }
        @Override public VertexConsumer setLineWidth(float width) { consumer.setLineWidth(width); return this; }
    }
}
