package dev.obscuria.tooltips.client.registry;

import com.google.gson.JsonParser;
import dev.obscuria.tooltips.ObscureTooltips;
import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.ResourceManagerReloadListener;
import org.apache.commons.lang3.StringUtils;

import java.io.IOException;

public final class TooltipManager implements ResourceManagerReloadListener {

    public static final TooltipManager INSTANCE = new TooltipManager();

    private TooltipManager() {}

    @Override
    public void onResourceManagerReload(ResourceManager manager) {
        for (var kind : ResourceKind.values()) {
            kind.spec.onReloadStart();
            final var resources = manager.listResources(kind.spec.resourceDir(), this::isValidResource);
            resources.forEach((path, resource) -> loadResource(kind, path, resource));
            kind.spec.onReloadEnd();
        }
    }

    private boolean isValidResource(Identifier path) {
        return path.toString().endsWith(".json");
    }

    private void loadResource(ResourceKind kind, Identifier path, Resource resource) {
        try (var reader = resource.openAsReader()) {
            kind.spec.load(extractKey(kind, path), JsonParser.parseReader(reader));
        } catch (IOException | com.google.gson.JsonParseException exception) {
            ObscureTooltips.LOGGER.error("Failed to load resource {}: {}", path, exception.getMessage());
        }
    }

    private Identifier extractKey(ResourceKind kind, Identifier path) {
        return path.withPath(it -> {
            var result = StringUtils.removeStart(it, kind.spec.resourceDir() + "/");
            result = StringUtils.removeEnd(result, ".json");
            return result;
        });
    }
}
