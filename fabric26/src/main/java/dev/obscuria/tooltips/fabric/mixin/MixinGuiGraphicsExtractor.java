package dev.obscuria.tooltips.fabric.mixin;

import dev.obscuria.tooltips.client.TooltipRenderer;
import dev.obscuria.tooltips.fabric.TooltipStack;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipComponent;
import net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipPositioner;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;
import org.objectweb.asm.Opcodes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.List;

@Mixin(GuiGraphicsExtractor.class)
public abstract class MixinGuiGraphicsExtractor {

    @Shadow private @Nullable Runnable deferredTooltip;

    @Inject(method = "setTooltipForNextFrame(Lnet/minecraft/client/gui/Font;Lnet/minecraft/world/item/ItemStack;II)V", at = @At("HEAD"))
    private void captureStack(Font font, ItemStack stack, int x, int y, CallbackInfo info) {
        TooltipStack.current = stack;
    }

    @Inject(method = "setTooltipForNextFrame(Lnet/minecraft/client/gui/Font;Lnet/minecraft/world/item/ItemStack;II)V", at = @At("RETURN"))
    private void releaseStack(Font font, ItemStack stack, int x, int y, CallbackInfo info) {
        TooltipStack.current = ItemStack.EMPTY;
    }

    @Inject(
            method = "setTooltipForNextFrameInternal(Lnet/minecraft/client/gui/Font;Ljava/util/List;IILnet/minecraft/client/gui/screens/inventory/tooltip/ClientTooltipPositioner;Lnet/minecraft/resources/Identifier;ZZ)V",
            at = @At(value = "FIELD", target = "Lnet/minecraft/client/gui/GuiGraphicsExtractor;deferredTooltip:Ljava/lang/Runnable;", opcode = Opcodes.PUTFIELD, shift = At.Shift.AFTER))
    private void deferStack(CallbackInfo info) {
        final var stack = TooltipStack.current;
        final var tooltip = deferredTooltip;
        deferredTooltip = () -> {
            TooltipStack.current = stack;
            tooltip.run();
            TooltipStack.current = ItemStack.EMPTY;
        };
    }

    @Inject(method = "tooltip", at = @At("HEAD"), cancellable = true)
    private void renderTooltip(Font font, List<ClientTooltipComponent> components, int x, int y, ClientTooltipPositioner positioner, @Nullable Identifier style, boolean extraSpace, CallbackInfo info) {
        if (TooltipRenderer.render((GuiGraphicsExtractor) (Object) this, font, components, TooltipStack.current, x, y, positioner)) info.cancel();
    }
}
