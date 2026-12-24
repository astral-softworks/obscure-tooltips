package dev.obscuria.tooltips.client.tooltip.layout;

import com.mojang.serialization.MapCodec;
import dev.obscuria.tooltips.client.TooltipState;
import dev.obscuria.tooltips.client.component.ArmorPreviewComponent;
import dev.obscuria.tooltips.client.component.SplitComponent;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipComponent;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.animal.nautilus.Nautilus;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.equipment.Equippable;
import org.jetbrains.annotations.Nullable;

import java.util.List;

public final class ArmorPreviewLayout extends AbstractHeaderLayout<ArmorPreviewLayout.State> {

    public static final ArmorPreviewLayout INSTANCE = new ArmorPreviewLayout();
    public static final MapCodec<ArmorPreviewLayout> CODEC = MapCodec.unit(INSTANCE);

    private static final float ARMOR_STAND_SCALE = 26f;
    private static final float NAUTILUS_SCALE = 18f;
    private static final int ARMOR_STAND_WIDTH = 40;
    private static final int NAUTILUS_WIDTH = 48;

    @Override
    public MapCodec<ArmorPreviewLayout> codec() {
        return CODEC;
    }

    @Override
    public State extractState(ItemStack stack) {
        return new State(stack);
    }

    @Override
    public List<ClientTooltipComponent> processPostWrap(State state, List<ClientTooltipComponent> components, Font font) {
        if (state.entity == null) return components;
        final var nautilus = state.entity instanceof Nautilus;
        final var scale = nautilus ? NAUTILUS_SCALE : ARMOR_STAND_SCALE;
        final var width = nautilus ? NAUTILUS_WIDTH : ARMOR_STAND_WIDTH;
        return List.of(new SplitComponent(new ArmorPreviewComponent(state.entity, scale, width), components));
    }

    public static class State extends TooltipState {

        public final @Nullable LivingEntity entity;

        protected State(ItemStack stack) {
            super(stack);
            entity = makeEntity(stack);
        }

        private @Nullable LivingEntity makeEntity(ItemStack stack) {
            final var level = Minecraft.getInstance().level;
            if (level == null) return null;
            final var equippable = stack.get(DataComponents.EQUIPPABLE);
            final var entity = equippable != null && isNautilusArmor(equippable)
                    ? new Nautilus(EntityTypes.NAUTILUS, level)
                    : new ArmorStand(EntityTypes.ARMOR_STAND, level);
            entity.setId(-1);
            if (equippable != null) entity.setItemSlot(equippable.slot(), stack);
            return entity;
        }

        private boolean isNautilusArmor(Equippable equippable) {
            return equippable.slot() == EquipmentSlot.BODY
                    && equippable.allowedEntities().isPresent()
                    && equippable.allowedEntities().get().contains(EntityTypes.NAUTILUS.builtInRegistryHolder());
        }
    }
}
