package dev.obscuria.tooltips.client.tooltip.element.icon;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import dev.obscuria.tooltips.client.registry.BootstrapContext;
import dev.obscuria.tooltips.client.TooltipState;
import dev.obscuria.tooltips.client.tooltip.element.Transform;
import dev.obscuria.tooltips.client.registry.TooltipRegistries;
import net.minecraft.client.gui.GuiGraphicsExtractor;

import java.util.function.Function;

public interface TooltipIcon {

    Codec<TooltipIcon> DIRECT_CODEC = TooltipRegistries.TOOLTIP_ICON_TYPE.byNameCodec().dispatch(TooltipIcon::codec, Function.identity());
    Codec<TooltipIcon> CODEC = TooltipRegistries.Resource.TOOLTIP_ICON.byNameCodec();

    MapCodec<? extends TooltipIcon> codec();

    void render(TooltipState state, GuiGraphicsExtractor graphics, int x, int y);

    default void pushTransform(TooltipState state, Transform transform, GuiGraphicsExtractor graphics, int x, int y) {
        graphics.pose().pushMatrix();
        graphics.pose().translate(x, y);
        graphics.pose().translate((float) transform.offset().x, (float) transform.offset().y);
        graphics.pose().scale(transform.scale(), transform.scale());
        graphics.pose().rotate((float) Math.toRadians(transform.rotation()));
        applyScale(state, graphics, x, y);
        applyRotation(state, graphics, x, y);

        graphics.pose().pushMatrix();
        graphics.pose().translate(-8f, -8f);
    }

    default void popTransform(GuiGraphicsExtractor graphics) {
        graphics.pose().popMatrix();
        graphics.pose().popMatrix();
    }

    default void applyScale(TooltipState state, GuiGraphicsExtractor graphics, int x, int y) {}

    default void applyRotation(TooltipState state, GuiGraphicsExtractor graphics, int x, int y) {}

    static void bootstrap(BootstrapContext<MapCodec<? extends TooltipIcon>> context) {
        context.register("static", () -> StaticIcon.CODEC);
        context.register("accent", () -> AccentIcon.CODEC);
        context.register("accent_spin", () -> AccentSpinIcon.CODEC);
        context.register("accent_burst", () -> AccentBurstIcon.CODEC);
    }
}
