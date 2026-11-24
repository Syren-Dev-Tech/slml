package com.github.syren_dev_tech.slml.builder.events;

/**
 * Mouse event (similar to JavaScript's MouseEvent).
 * Represents mouse interactions: click, double-click, etc.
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
     * Create a mouse event.
     *
     * @param type The event type (e.g., "click", "mousedown", "mouseup", "mousemove")
     * @param clientX The X coordinate of the mouse cursor
     * @param clientY The Y coordinate of the mouse cursor
     * @param button The mouse button (0 = left, 1 = right, 2 = middle)
     */
    public MouseEvent(String type, double clientX, double clientY, int button) {
        super(type);
        this.clientX = clientX;
        this.clientY = clientY;
        this.button = button;
    }

    /**
     * Get the X coordinate of the mouse cursor (client coordinates).
     */
    public double getClientX() {
        return clientX;
    }

    /**
     * Get the Y coordinate of the mouse cursor (client coordinates).
     */
    public double getClientY() {
        return clientY;
    }

    /**
     * Get the mouse button that triggered this event.
     */
    public int getButton() {
        return button;
    }

    /**
     * Get the number of clicks in rapid succession.
     */
    public int getClickCount() {
        return clickCount;
    }

    /**
     * Set the click count (useful for detecting double-clicks).
     */
    public void setClickCount(int count) {
        this.clickCount = count;
    }

    /**
     * Check if the left mouse button is pressed.
     */
    public boolean isLeftButton() {
        return button == BUTTON_LEFT;
    }

    /**
     * Check if the right mouse button is pressed.
     */
    public boolean isRightButton() {
        return button == BUTTON_RIGHT;
    }

    /**
     * Check if the middle mouse button is pressed.
     */
    public boolean isMiddleButton() {
        return button == BUTTON_MIDDLE;
    }

    @Override
    public String toString() {
        return getClass().getSimpleName() + " { type='" + getType() + "', client=(" + clientX + "," + clientY + "), button=" + button + ", clicks=" + clickCount + " }";
    }
}
