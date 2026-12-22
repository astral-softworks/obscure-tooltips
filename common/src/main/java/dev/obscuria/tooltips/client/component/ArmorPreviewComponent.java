package dev.obscuria.tooltips.client.component;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipComponent;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.world.entity.decoration.ArmorStand;
import org.joml.Quaternionf;
import org.joml.Vector3f;

public record ArmorPreviewComponent(ArmorStand armorStand) implements ClientTooltipComponent {
    @Override public int getHeight(Font font) { return 64; }
    @Override public int getWidth(Font font) { return 40; }

    @Override
    public void extractImage(Font font, int x, int y, int width, int height, GuiGraphicsExtractor graphics) {
        var state = Minecraft.getInstance().getEntityRenderDispatcher().extractEntity(armorStand, 1f);
        if (state instanceof LivingEntityRenderState living) {
            living.bodyRot = (System.currentTimeMillis() % 18000L) / 50f;
            living.yRot = 0f;
        }
        var orientation = new Quaternionf().rotateZ((float) Math.PI).rotateX((float) Math.toRadians(25));
        graphics.entity(state, 30f, new Vector3f(0f, state.boundingBoxHeight / 2f, 0f), orientation, null, x, y, x + 40, y + 64);
    }
}
