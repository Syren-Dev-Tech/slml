package tech.syren_dev.lib.slml.builder.events;

/**
 * Keyboard event (similar to JavaScript's KeyboardEvent). Represents keyboard interactions: key press, key release, etc.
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
     * Creates a new KeyboardEvent instance and initializes the internal state required for safe use by callers.
     * @param type the string value representing type
     * @param keyCode the numeric key code value used during computation
     * @param scanCode the numeric scan code value used during computation
     * @param modifiers the numeric modifiers value used during computation
     */
    public KeyboardEvent(String type, int keyCode, int scanCode, int modifiers) {
        super(type);
        this.keyCode = keyCode;
        this.scanCode = scanCode;
        this.modifiers = modifiers;
    }

    /**
     * Returns the current key code stored on this instance.
     * @return the current key code value
     */
    public int getKeyCode() {
        return keyCode;
    }

    /**
     * Returns the current scan code stored on this instance.
     * @return the current scan code value
     */
    public int getScanCode() {
        return scanCode;
    }

    /**
     * Returns the current modifiers stored on this instance.
     * @return the current modifiers value
     */
    public int getModifiers() {
        return modifiers;
    }

    /**
     * Checks whether shift pressed is currently enabled or satisfied.
     * @return true if the requested condition is met; otherwise, false
     */
    public boolean isShiftPressed() {
        return (modifiers & SHIFT) != 0;
    }

    /**
     * Checks whether ctrl pressed is currently enabled or satisfied.
     * @return true if the requested condition is met; otherwise, false
     */
    public boolean isCtrlPressed() {
        return (modifiers & CTRL) != 0;
    }

    /**
     * Checks whether alt pressed is currently enabled or satisfied.
     * @return true if the requested condition is met; otherwise, false
     */
    public boolean isAltPressed() {
        return (modifiers & ALT) != 0;
    }

    /**
     * Checks whether meta pressed is currently enabled or satisfied.
     * @return true if the requested condition is met; otherwise, false
     */
    public boolean isMetaPressed() {
        return (modifiers & META) != 0;
    }

    /**
     * Builds a readable representation of the current object state for logging and debugging.
     * @return a readable string describing the current object state
     */
    @Override
    public String toString() {
        return getClass().getSimpleName() + " { type='" + getType() + "', keyCode=" + keyCode + ", scanCode=" + scanCode + ", modifiers=0x" + Integer.toHexString(modifiers) + " }";
    }
}
