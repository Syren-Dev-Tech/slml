package com.github.syren_dev_tech.slml.builder.events;

/**
 * Keyboard event (similar to JavaScript's KeyboardEvent).
 * Represents keyboard interactions: key press, key release, etc.
 */
public class KeyboardEvent extends Event {
    private final int keyCode;
    private final int scanCode;
    private final int modifiers;

    /**
     * Modifier key constants (bitflags).
     */
    public static final int SHIFT = 1;
    public static final int CTRL = 2;
    public static final int ALT = 4;
    public static final int META = 8;

    /**
     * Create a keyboard event.
     *
     * @param type The event type (e.g., "keydown", "keyup", "keypress")
     * @param keyCode The key code (Minecraft GLFW key code)
     * @param scanCode The scan code (platform-specific key code)
     * @param modifiers Bit flags for modifier keys (SHIFT, CTRL, ALT, META)
     */
    public KeyboardEvent(String type, int keyCode, int scanCode, int modifiers) {
        super(type);
        this.keyCode = keyCode;
        this.scanCode = scanCode;
        this.modifiers = modifiers;
    }

    /**
     * Get the key code (Minecraft GLFW key code).
     */
    public int getKeyCode() {
        return keyCode;
    }

    /**
     * Get the scan code (platform-specific key code).
     */
    public int getScanCode() {
        return scanCode;
    }

    /**
     * Get the modifier key flags.
     */
    public int getModifiers() {
        return modifiers;
    }

    /**
     * Check if the Shift key is pressed.
     */
    public boolean isShiftPressed() {
        return (modifiers & SHIFT) != 0;
    }

    /**
     * Check if the Ctrl/Control key is pressed.
     */
    public boolean isCtrlPressed() {
        return (modifiers & CTRL) != 0;
    }

    /**
     * Check if the Alt key is pressed.
     */
    public boolean isAltPressed() {
        return (modifiers & ALT) != 0;
    }

    /**
     * Check if the Meta/Command key is pressed.
     */
    public boolean isMetaPressed() {
        return (modifiers & META) != 0;
    }

    @Override
    public String toString() {
        return getClass().getSimpleName() + " { type='" + getType() + "', keyCode=" + keyCode + ", scanCode=" + scanCode + ", modifiers=0x" + Integer.toHexString(modifiers) + " }";
    }
}
