package dev.obscuria.tooltips.client;

import dev.obscuria.tooltips.client.tooltip.TooltipScroll;
import dev.obscuria.tooltips.client.tooltip.layout.ArmorPreviewLayout;
import dev.obscuria.tooltips.client.tooltip.layout.DefaultLayout;
import dev.obscuria.tooltips.client.tooltip.layout.ToolPreviewLayout;
import dev.obscuria.tooltips.client.tooltip.layout.TooltipLayout;
import dev.obscuria.tooltips.config.ClientConfig;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipComponent;
import net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipPositioner;
import net.minecraft.world.item.ItemStack;
import net.minecraft.core.component.DataComponents;
import org.joml.Vector2ic;

import java.util.ArrayList;
import java.util.List;

public final class TooltipRenderer {

    private static ItemStack lastStack = ItemStack.EMPTY;
    private static ItemStack actualStack = ItemStack.EMPTY;
    private static TooltipLayout<?> layout = new DefaultLayout();
    private static TooltipState state = new EmptyState();

    private static List<ClientTooltipComponent> lastComponents = List.of();
    private static Vector2ic lastPos;
    private static int lastWidth;
    private static int lastHeight;
    private static boolean rendered;
    private static Screen lastScreen;

    public static boolean render(
            GuiGraphicsExtractor graphics, Font font, List<ClientTooltipComponent> components,
            ItemStack stack, int mouseX, int mouseY, ClientTooltipPositioner positioner) {

        if (!ClientConfig.ENABLED.get()) return false;
        if (components.isEmpty()) return false;
        if (stack.isEmpty() || ClientConfig.isIgnored(stack.getItem())) return false;
        perform(stack);

        components = new ArrayList<>(components);
        components = layout.rawProcessPreWrap(state, components, font);
        components = TooltipHelper.wrapLines(graphics, components, font);
        components = layout.rawProcessPostWrap(state, components, font);

        final var margin = (int) ClientConfig.CONTENT_MARGIN.get();
        final var width = margin * 2 + TooltipHelper.widthOf(components, font);
        final var height = margin * 2 + TooltipHelper.heightOf(components, font) - 2;
        final var pos = positioner.positionTooltip(graphics.guiWidth(), graphics.guiHeight(), mouseX, mouseY, width, height);

        TooltipScroll.update(state, 6 + height, graphics.guiHeight());

        final var screen = Minecraft.getInstance().gui.screen();
        if (screen != lastScreen) TooltipAnimation.reset();

        lastComponents = components;
        lastPos = pos;
        lastWidth = width;
        lastHeight = height;
        lastScreen = screen;
        rendered = true;

        if (ClientConfig.ANIMATIONS_ENABLED.get()) TooltipAnimation.open(width, height);
        draw(graphics, font);

        lastStack = actualStack.copy();
        actualStack = ItemStack.EMPTY;
        return true;
    }

    public static void renderClosing(GuiGraphicsExtractor graphics, Screen screen) {
        if (screen != Minecraft.getInstance().gui.screen()) return;
        if (rendered) {
            rendered = false;
            return;
        }
        if (TooltipAnimation.isClosed()) return;
        if (screen != lastScreen || !ClientConfig.ENABLED.get() || !ClientConfig.ANIMATIONS_ENABLED.get()) {
            TooltipAnimation.reset();
            return;
        }
        TooltipAnimation.close(lastWidth, lastHeight);
        if (TooltipAnimation.isClosed()) {
            lastStack = ItemStack.EMPTY;
            return;
        }
        draw(graphics, Minecraft.getInstance().font);
    }

    private static void draw(GuiGraphicsExtractor graphics, Font font) {
        final var margin = (int) ClientConfig.CONTENT_MARGIN.get();
        final var animated = ClientConfig.ANIMATIONS_ENABLED.get();
        final var width = animated ? TooltipAnimation.width() : lastWidth;
        final var height = animated ? TooltipAnimation.height() : lastHeight;
        final var scale = animated ? TooltipAnimation.scale() : 1f;
        final var pos = lastPos;

        graphics.pose().pushMatrix();
        if (animated) TooltipAnimation.beginFade();
        graphics.nextStratum();
        graphics.pose().translate(0f, TooltipScroll.getScroll());
        graphics.pose().translate(pos.x() + width / 2f, pos.y() + height / 2f);
        graphics.pose().scale(scale, scale);
        graphics.pose().translate(-pos.x() - width / 2f, -pos.y() - height / 2f);
        state.renderPanel(graphics, pos, width, height);
        graphics.nextStratum();
        state.renderEffects(graphics, pos, width, height);
        graphics.nextStratum();
        state.renderFrame(graphics, pos, width, height);
        graphics.nextStratum();

        final var clipped = scale < 1f || width != lastWidth || height != lastHeight;
        if (clipped) graphics.enableScissor(pos.x(), pos.y(), pos.x() + width, pos.y() + height);

        var componentX = margin + pos.x();
        var componentY = margin + pos.y();
        for (var component : lastComponents) {
            component.extractText(graphics, font, componentX, componentY);
            component.extractImage(font, componentX, componentY, component.getWidth(font), component.getHeight(font), graphics);
            componentY += component.getHeight(font);
        }

        if (clipped) graphics.disableScissor();
        graphics.pose().popMatrix();
        TooltipAnimation.endFade();
        graphics.nextStratum();
        state.removeExpiredParticles();
    }

    private static void perform(ItemStack stack) {
        actualStack = stack;
        if (ItemStack.isSameItemSameComponents(lastStack, actualStack)) return;
        layout = shouldShowArmorPreview(actualStack) ? ArmorPreviewLayout.INSTANCE
                : shouldShowToolPreview(actualStack) ? ToolPreviewLayout.INSTANCE
                : DefaultLayout.INSTANCE;
        state = layout.extractState(actualStack);
    }

    private static boolean shouldShowArmorPreview(ItemStack stack) {
        if (!ClientConfig.ARMOR_PREVIEW_ENABLED.get()) return false;
        if (ClientConfig.isInArmorPreviewBlacklist(stack.getItem())) return false;
        return stack.has(DataComponents.EQUIPPABLE) && stack.get(DataComponents.EQUIPPABLE).slot().isArmor() || ClientConfig.isInArmorPreviewWhitelist(stack.getItem());
    }

    private static boolean shouldShowToolPreview(ItemStack stack) {
        if (!ClientConfig.TOOL_PREVIEW_ENABLED.get()) return false;
        if (ClientConfig.isInToolPreviewBlacklist(stack.getItem())) return false;
        return stack.has(DataComponents.TOOL) || ClientConfig.isInToolPreviewWhitelist(stack.getItem());
    }

    private static final class EmptyState extends TooltipState {

        private EmptyState() {
            super(ItemStack.EMPTY);
        }
    }
}
