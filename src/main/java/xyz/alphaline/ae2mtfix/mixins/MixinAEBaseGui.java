package xyz.alphaline.ae2mtfix.mixins;

import net.minecraft.client.gui.inventory.GuiContainer;
import net.minecraft.inventory.Slot;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import xyz.alphaline.ae2mtfix.SlotHelper;
import yalter.mousetweaks.impl.mixin.AccessGuiContainer;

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

    /**
     * AE2UEL returns a constant true here. Mouse Tweaks polls it every tick while RMB is held and,
     * on true, right-clicks the first slot again: one item per tick instead of one per click.
     * Mirror Mouse Tweaks' own GuiContainerHandler: only report true once, when it cancels a
     * vanilla right-button drag-split.
     */
    @Inject(method = "MT_disableRMBDraggingFunctionality", at = @At("HEAD"), cancellable = true, remap = false)
    private void ae2mtfix$rmbDraggingLikeVanilla(CallbackInfoReturnable<Boolean> cir) {
        Object self = this;
        if (!(self instanceof AccessGuiContainer)) {
            cir.setReturnValue(false);
            return;
        }
        // Slots Mouse Tweaks ignores (crafting grid, ...) must keep vanilla right-click placement:
        // cancelling the drag-split there would swallow the click.
        if (!SlotHelper.isPlayerSlot(((GuiContainer) self).getSlotUnderMouse())) {
            cir.setReturnValue(false);
            return;
        }
        AccessGuiContainer gui = (AccessGuiContainer) self;
        gui.setIgnoreMouseUp(true);
        if (gui.getDragSplitting() && gui.getDragSplittingButton() == 1) {
            gui.setDragSplitting(false);
            cir.setReturnValue(true);
        } else {
            cir.setReturnValue(false);
        }
    }
}
