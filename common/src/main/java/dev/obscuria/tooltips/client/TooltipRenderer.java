package dev.obscuria.tooltips.client;

import dev.obscuria.tooltips.client.tooltip.TooltipScroll;
import dev.obscuria.tooltips.client.tooltip.layout.ArmorPreviewLayout;
import dev.obscuria.tooltips.client.tooltip.layout.DefaultLayout;
import dev.obscuria.tooltips.client.tooltip.layout.ToolPreviewLayout;
import dev.obscuria.tooltips.client.tooltip.layout.TooltipLayout;
import dev.obscuria.tooltips.config.ClientConfig;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipComponent;
import net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipPositioner;
import net.minecraft.world.item.ItemStack;
import net.minecraft.core.component.DataComponents;

import java.util.ArrayList;
import java.util.List;

public final class TooltipRenderer {

    private static ItemStack lastStack = ItemStack.EMPTY;
    private static ItemStack actualStack = ItemStack.EMPTY;
    private static TooltipLayout<?> layout = new DefaultLayout();
    private static TooltipState state = new EmptyState();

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

        graphics.pose().pushMatrix();
        graphics.nextStratum();
        graphics.pose().translate(0f, TooltipScroll.getScroll());
        state.renderPanel(graphics, pos, width, height);
        graphics.nextStratum();
        state.renderEffects(graphics, pos, width, height);
        graphics.nextStratum();
        state.renderFrame(graphics, pos, width, height);
        graphics.nextStratum();

        var componentX = margin + pos.x();
        var componentY = margin + pos.y();
        for (var component : components) {
            component.extractText(graphics, font, componentX, componentY);
            component.extractImage(font, componentX, componentY, component.getWidth(font), component.getHeight(font), graphics);
            componentY += component.getHeight(font);
        }

        graphics.pose().popMatrix();

        lastStack = actualStack.copy();
        actualStack = ItemStack.EMPTY;
        state.removeExpiredParticles();
        return true;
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
