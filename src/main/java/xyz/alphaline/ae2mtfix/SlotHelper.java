package xyz.alphaline.ae2mtfix;

import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.inventory.Slot;

/**
 * Class-name based checks so the mod needs no compile dependency on AE2UEL / AE2WTLib.
 */
public final class SlotHelper {

    private static final String[] PLAYER_SLOT_CLASSES = {
            "appeng.container.slot.SlotPlayerInv",
            "appeng.container.slot.SlotPlayerHotBar",
            "p455w0rd.ae2wtlib.api.container.slot.SlotPlayerInv",
            "p455w0rd.ae2wtlib.api.container.slot.SlotPlayerHotBar",
    };

    private SlotHelper() {
    }

    /**
     * AE2 player slots wrap the player inventory in an IItemHandler and hand vanilla a dummy
     * IInventory, so slot.inventory alone cannot identify them.
     */
    public static boolean isPlayerSlot(Slot slot) {
        if (slot == null) {
            return false;
        }
        if (slot.inventory instanceof InventoryPlayer) {
            return true;
        }
        return extendsAny(slot.getClass(), PLAYER_SLOT_CLASSES);
    }

    /** AE2WTLib wireless terminal GUIs (Wireless Crafting Terminal and friends). */
    public static boolean isWirelessTerminalGui(Object gui) {
        return gui != null && extendsAny(gui.getClass(), "p455w0rd.ae2wtlib.api.client.gui.GuiWT");
    }

    private static boolean extendsAny(Class<?> c, String... names) {
        for (; c != null && c != Object.class; c = c.getSuperclass()) {
            String name = c.getName();
            for (String n : names) {
                if (name.equals(n)) {
                    return true;
                }
            }
        }
        return false;
    }
}
