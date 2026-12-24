package dev.obscuria.tooltips.config;

import net.neoforged.neoforge.common.ModConfigSpec;
import net.neoforged.neoforge.common.ModConfigSpec.ConfigValue;
import dev.obscuria.tooltips.ObscureTooltips;
import net.minecraft.world.item.Item;

import java.util.List;

public final class ClientConfig {

    public static final ConfigValue<Boolean> ENABLED;
    public static final ConfigValue<Boolean> ANIMATIONS_ENABLED;
    public static final ConfigValue<Boolean> LABELS_ENABLED;
    public static final ConfigValue<Boolean> SHADOWS_ENABLED;
    public static final ConfigValue<Double> SHADOW_OPACITY;
    public static final ConfigValue<Integer> CONTENT_MARGIN;
    public static final ConfigValue<List<? extends String>> IGNORED_ITEMS;

    public static final ConfigValue<Boolean> AUTO_WRAPPING_ENABLED;

    public static final ConfigValue<Boolean> SCROLL_ENABLED;
    public static final ConfigValue<Integer> SCROLL_SPEED;
    public static final ConfigValue<Integer> SCROLL_MARGIN;

    public static final ConfigValue<Boolean> ARMOR_PREVIEW_ENABLED;
    public static final ConfigValue<List<? extends String>> ARMOR_PREVIEW_WHITELIST;
    public static final ConfigValue<List<? extends String>> ARMOR_PREVIEW_BLACKLIST;

    public static final ConfigValue<Boolean> TOOL_PREVIEW_ENABLED;
    public static final ConfigValue<List<? extends String>> TOOL_PREVIEW_WHITELIST;
    public static final ConfigValue<List<? extends String>> TOOL_PREVIEW_BLACKLIST;

    private static final List<String> DEFAULT_IGNORED_ITEMS = List.of("quality_equipment:reforge_gui_button");
    private static final List<String> DEFAULT_TOOL_PREVIEW_WHITELIST = List.of("minecraft:trident", "minecraft:bow", "minecraft:crossbow", "minecraft:mace");

    public static boolean isIgnored(Item item) {
        return IGNORED_ITEMS.get().contains(idOf(item));
    }

    public static boolean isInArmorPreviewWhitelist(Item item) {
        return ARMOR_PREVIEW_WHITELIST.get().contains(idOf(item));
    }

    public static boolean isInArmorPreviewBlacklist(Item item) {
        return ARMOR_PREVIEW_BLACKLIST.get().contains(idOf(item));
    }

    public static boolean isInToolPreviewWhitelist(Item item) {
        return TOOL_PREVIEW_WHITELIST.get().contains(idOf(item));
    }

    public static boolean isInToolPreviewBlacklist(Item item) {
        return TOOL_PREVIEW_BLACKLIST.get().contains(idOf(item));
    }

    @SuppressWarnings("deprecation")
    private static String idOf(Item item) {
        return item.builtInRegistryHolder().key().identifier().toString();
    }

    public static final ModConfigSpec SPEC;

    static {
        final var builder = new ModConfigSpec.Builder();

        ENABLED = builder
                .comment("Whether Obscure Tooltips should be active at all.")
                .define("enabled", true);
        ANIMATIONS_ENABLED = builder
                .comment("Whether tooltips should animate when they appear, disappear and change size.")
                .define("animationsEnabled", true);
        LABELS_ENABLED = builder
                .comment("Whether Obscure Tooltips should display the second line in the tooltip header.")
                .define("labelsEnabled", true);
        SHADOWS_ENABLED = builder
                .comment("Whether Obscure Tooltips should display drop shadows.")
                .define("shadowsEnabled", true);
        SHADOW_OPACITY = builder
                .comment("The opacity of the drop shadows.")
                .defineInRange("shadowOpacity", 0.3, 0.0, 1.0);
        CONTENT_MARGIN = builder
                .comment("The margin (in pixels) between the tooltip frame and its content.")
                .defineInRange("contentMargin", 3, 0, 16);
        IGNORED_ITEMS = builder
                .comment("List of item IDs that should be ignored by Obscure Tooltips.")
                .defineListAllowEmpty("ignoredItems", DEFAULT_IGNORED_ITEMS, () -> "minecraft:apple", String.class::isInstance);

        builder.push("AutoWrapping");
        AUTO_WRAPPING_ENABLED = builder
                .comment("Whether Obscure Tooltips should wrap lines in tooltips.")
                .define("autoWrappingEnabled", true);
        builder.pop();

        builder.push("Scrolling");
        SCROLL_ENABLED = builder
                .comment("Whether long tooltips should become scrollable when they exceed the screen height.")
                .define("scrollEnabled", true);
        SCROLL_SPEED = builder
                .comment("How fast the tooltip scrolls when using the mouse wheel.")
                .defineInRange("scrollSpeed", 5, 1, 64);
        SCROLL_MARGIN = builder
                .comment("Extra spacing (in pixels) above and below tooltip when scrolling is enabled.")
                .defineInRange("scrollMargin", 10, 0, 64);
        builder.pop();

        builder.push("ArmorPreview");
        ARMOR_PREVIEW_ENABLED = builder
                .comment("Whether Obscure Tooltips should display 3D armor previews.")
                .define("armorPreviewEnabled", true);
        ARMOR_PREVIEW_WHITELIST = builder
                .comment("List of item IDs that should always display a 3D armor preview.")
                .defineListAllowEmpty("armorPreviewWhitelist", List.of(), () -> "minecraft:diamond_helmet", String.class::isInstance);
        ARMOR_PREVIEW_BLACKLIST = builder
                .comment("List of item IDs that should never display a 3D armor preview.")
                .defineListAllowEmpty("armorPreviewBlacklist", List.of(), () -> "minecraft:diamond_helmet", String.class::isInstance);
        builder.pop();

        builder.push("ToolPreview");
        TOOL_PREVIEW_ENABLED = builder
                .comment("Whether Obscure Tooltips should display 3D tool/weapon previews.")
                .define("toolPreviewEnabled", false);
        TOOL_PREVIEW_WHITELIST = builder
                .comment("List of item IDs that should always display a 3D tool/weapon preview.")
                .defineListAllowEmpty("toolPreviewWhitelist", DEFAULT_TOOL_PREVIEW_WHITELIST, () -> "minecraft:trident", String.class::isInstance);
        TOOL_PREVIEW_BLACKLIST = builder
                .comment("List of item IDs that should never display a 3D tool/weapon preview.")
                .defineListAllowEmpty("toolPreviewBlacklist", List.of(), () -> "minecraft:trident", String.class::isInstance);
        builder.pop();

        SPEC = builder.build();
    }
}
