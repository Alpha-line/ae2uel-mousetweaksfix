package xyz.alphaline.ae2mtfix.mixins;

import net.minecraft.inventory.Slot;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import xyz.alphaline.ae2mtfix.SlotHelper;

/**
 * AE2UEL hard-disables Mouse Tweaks in every AE2 GUI (MT_isMouseTweaksDisabled() = true),
 * which kills shift + left-click dragging over the player inventory in ME terminals.
 *
 * Re-enable Mouse Tweaks, but only let it act on real player inventory slots:
 * the ME grid, fake/ghost slots, pattern and crafting slots stay ignored, so AE2's own
 * click handling is untouched. The wheel tweak stays disabled (it would fight the
 * terminal scrollbar).
 */
@Pseudo
@Mixin(targets = "appeng.client.gui.AEBaseGui", remap = false)
public abstract class MixinAEBaseGui {

    @Inject(method = "MT_isMouseTweaksDisabled", at = @At("HEAD"), cancellable = true, remap = false)
    private void ae2mtfix$enableMouseTweaks(CallbackInfoReturnable<Boolean> cir) {
        cir.setReturnValue(false);
    }

    @Inject(method = "MT_isIgnored", at = @At("HEAD"), cancellable = true, remap = false)
    private void ae2mtfix$onlyPlayerSlots(Slot slot, CallbackInfoReturnable<Boolean> cir) {
        cir.setReturnValue(!SlotHelper.isPlayerSlot(slot));
    }
}
