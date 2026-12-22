package dev.obscuria.tooltips.client.registry;

import com.mojang.serialization.MapCodec;
import dev.obscuria.tooltips.client.registry.BootstrapContext;
import dev.obscuria.tooltips.ObscureTooltips;
import dev.obscuria.tooltips.client.tooltip.TooltipDefinition;
import dev.obscuria.tooltips.client.tooltip.TooltipLabel;
import dev.obscuria.tooltips.client.tooltip.TooltipStyle;
import dev.obscuria.tooltips.client.tooltip.element.effect.TooltipEffect;
import dev.obscuria.tooltips.client.tooltip.element.frame.TooltipFrame;
import dev.obscuria.tooltips.client.tooltip.element.icon.TooltipIcon;
import dev.obscuria.tooltips.client.tooltip.element.panel.TooltipPanel;
import dev.obscuria.tooltips.client.tooltip.element.slot.TooltipSlot;
import dev.obscuria.tooltips.client.tooltip.filter.ItemFilter;
import dev.obscuria.tooltips.client.tooltip.label.LabelProvider;
import dev.obscuria.tooltips.client.tooltip.layout.TooltipLayout;
import dev.obscuria.tooltips.client.tooltip.particle.TooltipParticle;

public interface TooltipRegistries {

    ResourceRegistry<MapCodec<? extends ItemFilter>> ITEM_FILTER_TYPE = new ResourceRegistry<>("item_filter_type");
    ResourceRegistry<MapCodec<? extends LabelProvider>> LABEL_PROVIDER_TYPE = new ResourceRegistry<>("label_provider_type");
    ResourceRegistry<MapCodec<? extends TooltipParticle>> TOOLTIP_PARTICLE_TYPE = new ResourceRegistry<>("tooltip_particle_type");
    ResourceRegistry<MapCodec<? extends TooltipPanel>> TOOLTIP_PANEL_TYPE = new ResourceRegistry<>("tooltip_panel_type");
    ResourceRegistry<MapCodec<? extends TooltipFrame>> TOOLTIP_FRAME_TYPE = new ResourceRegistry<>("tooltip_frame_type");
    ResourceRegistry<MapCodec<? extends TooltipSlot>> TOOLTIP_SLOT_TYPE = new ResourceRegistry<>("tooltip_slot_type");
    ResourceRegistry<MapCodec<? extends TooltipIcon>> TOOLTIP_ICON_TYPE = new ResourceRegistry<>("tooltip_icon_type");
    ResourceRegistry<MapCodec<? extends TooltipEffect>> TOOLTIP_EFFECT_TYPE = new ResourceRegistry<>("tooltip_effect_type");
    ResourceRegistry<MapCodec<? extends TooltipLayout<?>>> TOOLTIP_LAYOUT_TYPE = new ResourceRegistry<>("tooltip_layout_type");

    interface Resource {

        ResourceRegistry<TooltipPanel> TOOLTIP_PANEL = new ResourceRegistry<>("panel");
        ResourceRegistry<TooltipFrame> TOOLTIP_FRAME = new ResourceRegistry<>("frame");
        ResourceRegistry<TooltipSlot> TOOLTIP_SLOT = new ResourceRegistry<>("slot");
        ResourceRegistry<TooltipIcon> TOOLTIP_ICON = new ResourceRegistry<>("icon");
        ResourceRegistry<TooltipEffect> TOOLTIP_EFFECT = new ResourceRegistry<>("effect");
        ResourceRegistry<TooltipStyle> TOOLTIP_STYLE = new ResourceRegistry<>("style");
        ResourceRegistry<TooltipDefinition> TOOLTIP_DEFINITION = new ResourceRegistry.Ordered<>("definition");
        ResourceRegistry<TooltipLabel> TOOLTIP_LABEL = new ResourceRegistry.Ordered<>("label");
    }

    static void init() {
        ItemFilter.bootstrap(BootstrapContext.create(ITEM_FILTER_TYPE));
        LabelProvider.bootstrap(BootstrapContext.create(LABEL_PROVIDER_TYPE));
        TooltipParticle.bootstrap(BootstrapContext.create(TOOLTIP_PARTICLE_TYPE));
        TooltipPanel.bootstrap(BootstrapContext.create(TOOLTIP_PANEL_TYPE));
        TooltipFrame.bootstrap(BootstrapContext.create(TOOLTIP_FRAME_TYPE));
        TooltipSlot.bootstrap(BootstrapContext.create(TOOLTIP_SLOT_TYPE));
        TooltipIcon.bootstrap(BootstrapContext.create(TOOLTIP_ICON_TYPE));
        TooltipEffect.bootstrap(BootstrapContext.create(TOOLTIP_EFFECT_TYPE));
        TooltipLayout.bootstrap(BootstrapContext.create(TOOLTIP_LAYOUT_TYPE));
    }
}
