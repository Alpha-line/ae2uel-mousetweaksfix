package xyz.alphaline.ae2mtfix.mixins;

import net.minecraft.client.gui.inventory.GuiContainer;
import net.minecraft.inventory.Slot;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import xyz.alphaline.ae2mtfix.SlotHelper;

/**
 * AE2WTLib wireless terminals (e.g. GuiWCT) are plain GuiContainers tagged @MouseTweaksIgnore,
 * so Mouse Tweaks' generic handler disables itself for them. Re-enable it there, restricted
 * to player inventory slots, with the wheel tweak kept off (ME grid scrolling).
 */
@Pseudo
@Mixin(targets = "yalter.mousetweaks.handlers.GuiContainerHandler", remap = false)
public abstract class MixinGuiContainerHandler {

    @Shadow
    protected GuiContainer guiContainer;

    @Inject(method = "isMouseTweaksDisabled", at = @At("HEAD"), cancellable = true, remap = false)
    private void ae2mtfix$enableForWirelessTerminals(CallbackInfoReturnable<Boolean> cir) {
        if (SlotHelper.isWirelessTerminalGui(this.guiContainer)) {
            cir.setReturnValue(false);
        }
    }

    @Inject(method = "isWheelTweakDisabled", at = @At("HEAD"), cancellable = true, remap = false)
    private void ae2mtfix$noWheelForWirelessTerminals(CallbackInfoReturnable<Boolean> cir) {
        if (SlotHelper.isWirelessTerminalGui(this.guiContainer)) {
            cir.setReturnValue(true);
        }
    }

    /**
     * Mouse Tweaks calls this on every RMB press, before checking whether the slot is ignored, and it
     * cancels the vanilla drag-split. On ignored slots (crafting grid) that swallows the right-click.
     */
    @Inject(method = "disableRMBDraggingFunctionality", at = @At("HEAD"), cancellable = true, remap = false)
    private void ae2mtfix$keepVanillaRmbOnIgnoredSlots(CallbackInfoReturnable<Boolean> cir) {
        if (SlotHelper.isWirelessTerminalGui(this.guiContainer)
                && !SlotHelper.isPlayerSlot(this.guiContainer.getSlotUnderMouse())) {
            cir.setReturnValue(false);
        }
    }

    @Inject(method = "isIgnored", at = @At("HEAD"), cancellable = true, remap = false)
    private void ae2mtfix$onlyPlayerSlotsInWirelessTerminals(Slot slot, CallbackInfoReturnable<Boolean> cir) {
        if (SlotHelper.isWirelessTerminalGui(this.guiContainer)) {
            cir.setReturnValue(!SlotHelper.isPlayerSlot(slot));
        }
    }
}
