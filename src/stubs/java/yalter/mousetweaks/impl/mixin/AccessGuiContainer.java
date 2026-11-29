package yalter.mousetweaks.impl.mixin;

/**
 * Compile-only stub of Mouse Tweaks' accessor interface (mixed into GuiContainer by Mouse Tweaks).
 * Only the primitive-typed methods we call are declared; the real interface is used at runtime.
 */
public interface AccessGuiContainer {

    void setIgnoreMouseUp(boolean value);

    boolean getDragSplitting();

    void setDragSplitting(boolean value);

    int getDragSplittingButton();
}
