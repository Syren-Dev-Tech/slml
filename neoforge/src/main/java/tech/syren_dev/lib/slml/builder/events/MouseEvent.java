package tech.syren_dev.lib.slml.builder.events;

/**
 * Mouse event (similar to JavaScript's MouseEvent). Represents mouse interactions: click, double-click, etc.
 */
public class MouseEvent extends Event {
    private final double clientX;
    private final double clientY;
    private final int button;
    private int clickCount = 1;

    /**
     * Mouse button constants.
     */
    public static final int BUTTON_LEFT = 0;
    public static final int BUTTON_RIGHT = 1;
    public static final int BUTTON_MIDDLE = 2;

    /**
     * Creates a new MouseEvent instance and initializes the internal state required for safe use by callers.
     * @param type the string value representing type
     * @param clientX the numeric client x value used during computation
     * @param clientY the numeric client y value used during computation
     * @param button the mouse button index associated with this input
     */
    public MouseEvent(String type, double clientX, double clientY, int button) {
        super(type);
        this.clientX = clientX;
        this.clientY = clientY;
        this.button = button;
    }

    /**
     * Returns the current client x stored on this instance.
     * @return the current client x value
     */
    public double getClientX() {
        return clientX;
    }

    /**
     * Returns the current client y stored on this instance.
     * @return the current client y value
     */
    public double getClientY() {
        return clientY;
    }

    /**
     * Returns the current button stored on this instance.
     * @return the current button value
     */
    public int getButton() {
        return button;
    }

    /**
     * Returns the current click count stored on this instance.
     * @return the current click count value
     */
    public int getClickCount() {
        return clickCount;
    }

    /**
     * Updates the click count setting used by this instance in subsequent operations.
     * @param count the numeric count value used during computation
     */
    public void setClickCount(int count) {
        this.clickCount = count;
    }

    /**
     * Checks whether left button is currently enabled or satisfied.
     * @return true if the requested condition is met; otherwise, false
     */
    public boolean isLeftButton() {
        return button == BUTTON_LEFT;
    }

    /**
     * Checks whether right button is currently enabled or satisfied.
     * @return true if the requested condition is met; otherwise, false
     */
    public boolean isRightButton() {
        return button == BUTTON_RIGHT;
    }

    /**
     * Checks whether middle button is currently enabled or satisfied.
     * @return true if the requested condition is met; otherwise, false
     */
    public boolean isMiddleButton() {
        return button == BUTTON_MIDDLE;
    }

    /**
     * Builds a readable representation of the current object state for logging and debugging.
     * @return a readable string describing the current object state
     */
    @Override
    public String toString() {
        return getClass().getSimpleName() + " { type='" + getType() + "', client=(" + clientX + "," + clientY + "), button=" + button + ", clicks=" + clickCount + " }";
    }
}
