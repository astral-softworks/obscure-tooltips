package dev.obscuria.tooltips.mixin;

import dev.obscuria.tooltips.client.FadedElement;
import dev.obscuria.tooltips.client.TooltipAnimation;
import net.minecraft.client.renderer.state.gui.GuiElementRenderState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(targets = "net.minecraft.client.renderer.state.gui.GuiRenderState$Node")
public abstract class MixinGuiRenderStateNode {

    @Unique
    private float obscureTooltips$alpha;

    @Inject(method = "<init>", at = @At("RETURN"))
    private void captureAlpha(CallbackInfo info) {
        obscureTooltips$alpha = TooltipAnimation.alpha();
    }

    @ModifyVariable(method = {"addGuiElement", "addGlyph"}, at = @At("HEAD"), argsOnly = true)
    private GuiElementRenderState fade(GuiElementRenderState element) {
        if (obscureTooltips$alpha >= 1f) return element;
        return new FadedElement(element, obscureTooltips$alpha);
    }
}
