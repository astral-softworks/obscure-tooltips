package dev.obscuria.tooltips.fabric.mixin;

import dev.obscuria.tooltips.fabric.TooltipStack;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(AbstractContainerScreen.class)
public abstract class MixinAbstractContainerScreen {

    @Shadow protected @Nullable Slot hoveredSlot;

    @Inject(method = "extractTooltip", at = @At("HEAD"))
    private void captureStack(GuiGraphicsExtractor graphics, int mouseX, int mouseY, CallbackInfo info) {
        if (hoveredSlot != null) TooltipStack.current = hoveredSlot.getItem();
    }

    @Inject(method = "extractTooltip", at = @At("RETURN"))
    private void releaseStack(GuiGraphicsExtractor graphics, int mouseX, int mouseY, CallbackInfo info) {
        TooltipStack.current = ItemStack.EMPTY;
    }
}
