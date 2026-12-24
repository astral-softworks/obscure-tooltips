package dev.obscuria.tooltips;

import net.minecraft.resources.Identifier;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class ObscureTooltips {
    public static final String MODID = "obscure_tooltips";
    public static final String DISPLAY_NAME = "Obscure Tooltips";
    public static final Logger LOGGER = LoggerFactory.getLogger(DISPLAY_NAME);

    public static Identifier key(String name) {
        return Identifier.fromNamespaceAndPath(MODID, name);
    }
}
