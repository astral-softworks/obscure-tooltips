package dev.obscuria.tooltips;

import dev.obscuria.tooltips.client.TooltipRenderer;
import dev.obscuria.tooltips.client.tooltip.element.effect.RayGlowEffect;
import dev.obscuria.tooltips.client.registry.TooltipRegistries;
import dev.obscuria.tooltips.client.registry.TooltipManager;
import dev.obscuria.tooltips.config.ClientConfig;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.PackType;
import net.minecraft.server.packs.repository.Pack;
import net.minecraft.server.packs.repository.PackSource;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.neoforge.client.event.AddClientReloadListenersEvent;
import net.neoforged.neoforge.client.event.RenderTooltipEvent;
import net.neoforged.neoforge.client.event.ScreenEvent;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.AddPackFindersEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Mod(value = ObscureTooltips.MODID, dist = Dist.CLIENT)
public final class ObscureTooltips {
    public static final String MODID = "obscure_tooltips";
    public static final String DISPLAY_NAME = "Obscure Tooltips";
    public static final Logger LOGGER = LoggerFactory.getLogger(DISPLAY_NAME);

    public static Identifier key(String name) {
        return Identifier.fromNamespaceAndPath(MODID, name);
    }

    public ObscureTooltips(IEventBus modBus, ModContainer container) {
        container.registerConfig(ModConfig.Type.CLIENT, ClientConfig.SPEC, "obscuria/obscure_tooltips-client.toml");
        TooltipRegistries.init();
        modBus.addListener(this::reload);
        modBus.addListener(this::packs);
        modBus.addListener(RayGlowEffect::registerPipeline);
        NeoForge.EVENT_BUS.addListener(this::tooltip);
        NeoForge.EVENT_BUS.addListener(this::screenRendered);
    }

    private void reload(AddClientReloadListenersEvent event) {
        event.addListener(key("styles"), TooltipManager.INSTANCE);
    }

    private void packs(AddPackFindersEvent event) {
        event.addPackFinders(key("packs/vibrant_tooltips"), PackType.CLIENT_RESOURCES, Component.literal("Vibrant Tooltips"), PackSource.BUILT_IN, true, Pack.Position.TOP);
    }

    private void screenRendered(ScreenEvent.Render.Post event) {
        TooltipRenderer.renderClosing(event.getGuiGraphics(), event.getScreen());
    }

    private void tooltip(RenderTooltipEvent.Pre event) {
        if (TooltipRenderer.render(event.getGraphics(), event.getFont(), event.getComponents(), event.getItemStack(), event.getX(), event.getY(), event.getTooltipPositioner())) event.setCanceled(true);
    }
}
