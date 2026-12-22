package dev.obscuria.tooltips.client.tooltip.element.frame;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.resources.Identifier;

public record NineSlicedFrame(Identifier textureSheet) implements TooltipFrame {

    public static final MapCodec<NineSlicedFrame> CODEC;

    @Override
    public MapCodec<NineSlicedFrame> codec() {
        return CODEC;
    }

    @Override
    public void render(GuiGraphicsExtractor graphics, int x, int y, int width, int height) {
        graphics.blit(net.minecraft.client.renderer.RenderPipelines.GUI_TEXTURED, textureSheet, x - 31, y - 31, 1f, 1f, 45, 45, 140, 140);
        graphics.blit(net.minecraft.client.renderer.RenderPipelines.GUI_TEXTURED, textureSheet, x + width - 14, y - 31, 93f, 1f, 45, 45, 140, 140);
        graphics.blit(net.minecraft.client.renderer.RenderPipelines.GUI_TEXTURED, textureSheet, x - 31, y + height - 14, 1f, 93f, 45, 45, 140, 140);
        graphics.blit(net.minecraft.client.renderer.RenderPipelines.GUI_TEXTURED, textureSheet, x + width - 14, y + height - 14, 93f, 93f, 45, 45, 140, 140);

        graphics.blit(net.minecraft.client.renderer.RenderPipelines.GUI_TEXTURED, textureSheet, x + width / 2 - 23, y - 31, 47f, 1f, 45, 45, 140, 140);
        graphics.blit(net.minecraft.client.renderer.RenderPipelines.GUI_TEXTURED, textureSheet, x + width / 2 - 23, y + height - 14, 47f, 93f, 45, 45, 140, 140);
    }

    static {
        CODEC = RecordCodecBuilder.mapCodec(codec -> codec.group(
                Identifier.CODEC.fieldOf("texture_sheet").forGetter(NineSlicedFrame::textureSheet)
        ).apply(codec, NineSlicedFrame::new));
    }
}
