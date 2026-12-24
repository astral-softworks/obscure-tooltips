package dev.obscuria.tooltips.client.component;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.renderer.entity.state.ItemEntityRenderState;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.item.ItemEntity;
import org.jetbrains.annotations.Nullable;
import org.joml.Quaternionf;
import org.joml.Vector3f;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipComponent;
import net.minecraft.world.item.ItemStack;

public record ToolPreviewComponent(ItemStack stack, @Nullable ItemEntity entity) implements ClientTooltipComponent {
    @Override public int getHeight(Font font) { return 64; }
    @Override public int getWidth(Font font) { return 40; }

    @Override
    public void extractImage(Font font, int x, int y, int width, int height, GuiGraphicsExtractor graphics) {
        if (entity != null) {
            var state = Minecraft.getInstance().getEntityRenderDispatcher().extractEntity(entity, 1f);
            if (state instanceof ItemEntityRenderState item) {
                item.ageInTicks = -(System.currentTimeMillis() % 60000L) / 50f - 10f * Mth.PI;
                item.bobOffset = -Mth.HALF_PI - item.ageInTicks / 10f;
                item.lightCoords = 15728880;
                var orientation = new Quaternionf().rotateZ((float) Math.PI).rotateX((float) Math.toRadians(-30));
                graphics.entity(item, 50f, new Vector3f(0f, 0.3f, 0f), orientation, null, x, y, x + 40, y + 64);
                return;
            }
        }
        graphics.pose().pushMatrix();
        graphics.pose().translate(x + 20, y + 32);
        graphics.pose().rotate((float) Math.toRadians(-20));
        graphics.pose().scale(2.5f, 2.5f);
        graphics.item(stack, -8, -8);
        graphics.pose().popMatrix();
    }
}
