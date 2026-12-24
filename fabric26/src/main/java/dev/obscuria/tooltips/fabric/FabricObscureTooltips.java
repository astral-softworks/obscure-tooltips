package dev.obscuria.tooltips.fabric;

import dev.obscuria.tooltips.ObscureTooltips;
import dev.obscuria.tooltips.client.TooltipRenderer;
import dev.obscuria.tooltips.client.registry.TooltipManager;
import dev.obscuria.tooltips.client.registry.TooltipRegistries;
import dev.obscuria.tooltips.config.ClientConfig;
import fuzs.forgeconfigapiport.fabric.api.v5.ConfigRegistry;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.fabricmc.fabric.api.resource.v1.ResourceLoader;
import net.fabricmc.fabric.api.resource.v1.pack.PackActivationType;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.network.chat.Component;
import net.minecraft.server.packs.PackType;
import net.neoforged.fml.config.ModConfig;

public final class FabricObscureTooltips implements ClientModInitializer {

    @Override
    public void onInitializeClient() {
        ConfigRegistry.INSTANCE.register(ObscureTooltips.MODID, ModConfig.Type.CLIENT, ClientConfig.SPEC, "obscuria/obscure_tooltips-client.toml");
        TooltipRegistries.init();
        ResourceLoader.get(PackType.CLIENT_RESOURCES).registerReloadListener(ObscureTooltips.key("styles"), TooltipManager.INSTANCE);
        var container = FabricLoader.getInstance().getModContainer(ObscureTooltips.MODID).orElseThrow();
        ResourceLoader.registerBuiltinPack(ObscureTooltips.key("vibrant_tooltips"), container, Component.literal("Vibrant Tooltips"), PackActivationType.ALWAYS_ENABLED);
        ScreenEvents.AFTER_INIT.register((client, screen, width, height) -> ScreenEvents.afterExtract(screen)
                .register((current, graphics, mouseX, mouseY, delta) -> TooltipRenderer.renderClosing(graphics, current)));
    }
}
