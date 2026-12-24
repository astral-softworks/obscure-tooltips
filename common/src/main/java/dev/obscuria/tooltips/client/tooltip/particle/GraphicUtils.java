package dev.obscuria.tooltips.client.tooltip.particle;

import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.renderpearl.api.pipeline.RenderPipeline;
import dev.obscuria.tooltips.client.color.ARGB;
import dev.obscuria.tooltips.client.tooltip.element.QuadPalette;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.navigation.ScreenRectangle;
import net.minecraft.client.gui.render.TextureSetup;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.renderer.state.gui.GuiElementRenderState;
import org.joml.Matrix3x2f;
import java.util.ArrayList;
import java.util.List;

public interface GraphicUtils {
    static void drawFrame(GuiGraphicsExtractor graphics, int x, int y, int width, int height, QuadPalette palette) {
        drawHLine(graphics, x, y, width, palette.topLeft(), palette.topRight());
        drawHLine(graphics, x, y + height - 1, width, palette.bottomLeft(), palette.bottomRight());
        drawVLine(graphics, x, y + 1, height - 2, palette.topLeft(), palette.bottomLeft());
        drawVLine(graphics, x + width - 1, y + 1, height - 2, palette.topRight(), palette.bottomRight());
    }

    static void drawHLine(GuiGraphicsExtractor graphics, int x, int y, int length, ARGB start, ARGB end) {
        drawRect(graphics, x, y, length, 1, start, end, start, end);
    }

    static void drawVLine(GuiGraphicsExtractor graphics, int x, int y, int length, ARGB start, ARGB end) {
        drawRect(graphics, x, y, 1, length, start, start, end, end);
    }

    static void drawHLineOverlay(GuiGraphicsExtractor graphics, int x, int y, int length, ARGB start, ARGB end) { drawHLine(graphics, x, y, length, start, end); }
    static void drawVLineOverlay(GuiGraphicsExtractor graphics, int x, int y, int length, ARGB start, ARGB end) { drawVLine(graphics, x, y, length, start, end); }

    static void drawRect(GuiGraphicsExtractor graphics, int x, int y, int width, int height, QuadPalette palette) {
        drawRect(graphics, x, y, width, height, palette.topLeft(), palette.topRight(), palette.bottomLeft(), palette.bottomRight());
    }

    static void drawRect(GuiGraphicsExtractor graphics, int x, int y, int width, int height, ARGB tl, ARGB tr, ARGB bl, ARGB br) {
        if (width <= 0 || height <= 0) return;
        var mesh = new Mesh(graphics);
        mesh.vertex(x, y, tl);
        mesh.vertex(x, y + height, bl);
        mesh.vertex(x + width, y + height, br);
        mesh.vertex(x + width, y, tr);
        mesh.submit();
    }

    record Vertex(float x, float y, int color) {}

    final class Mesh implements GuiElementRenderState {
        private final GuiGraphicsExtractor graphics;
        private final Matrix3x2f pose;
        private final ScreenRectangle scissor;
        private final List<Vertex> vertices = new ArrayList<>();
        private ScreenRectangle bounds;

        public Mesh(GuiGraphicsExtractor graphics) {
            this.graphics = graphics;
            this.pose = new Matrix3x2f(graphics.pose());
            this.scissor = graphics.scissorStack.peek();
        }

        public void vertex(float x, float y, ARGB color) {
            vertices.add(new Vertex(x, y, color.value()));
        }

        public void submit() {
            if (vertices.isEmpty()) return;
            float minX = Float.POSITIVE_INFINITY, minY = Float.POSITIVE_INFINITY;
            float maxX = Float.NEGATIVE_INFINITY, maxY = Float.NEGATIVE_INFINITY;
            for (var v : vertices) {
                minX = Math.min(minX, v.x());
                minY = Math.min(minY, v.y());
                maxX = Math.max(maxX, v.x());
                maxY = Math.max(maxY, v.y());
            }
            int x = (int) Math.floor(minX), y = (int) Math.floor(minY);
            bounds = new ScreenRectangle(x, y, (int) Math.ceil(maxX) - x, (int) Math.ceil(maxY) - y).transformMaxBounds(pose);
            if (scissor != null) bounds = bounds.intersection(scissor);
            if (bounds != null) graphics.guiRenderState.addGuiElement(this);
        }

        @Override public void buildVertices(VertexConsumer consumer) {
            for (var v : vertices) consumer.addVertexWith2DPose(pose, v.x(), v.y()).setColor(v.color());
        }
        @Override public RenderPipeline pipeline() { return RenderPipelines.GUI; }
        @Override public TextureSetup textureSetup() { return TextureSetup.noTexture(); }
        @Override public ScreenRectangle scissorArea() { return scissor; }
        @Override public ScreenRectangle bounds() { return bounds; }
    }
}
