package com.github.syren_dev_tech.slml.builder.events;

/**
 * Scroll/Wheel event (similar to JavaScript's WheelEvent).
 * Represents mouse wheel scrolling interactions.
 */
public class ScrollEvent extends Event {
    private final double clientX;
    private final double clientY;
    private final double deltaX;
    private final double deltaY;
    private final double deltaZ;

    /**
     * Scroll direction constants.
     */
    public static final int DIRECTION_UP = -1;
    public static final int DIRECTION_DOWN = 1;

    /**
     * Create a scroll event.
     *
     * @param clientX The X coordinate of the mouse cursor
     * @param clientY The Y coordinate of the mouse cursor
     * @param deltaX The horizontal scroll amount (positive = right, negative = left)
     * @param deltaY The vertical scroll amount (positive = down, negative = up)
     */
    public ScrollEvent(double clientX, double clientY, double deltaX, double deltaY) {
        super("wheel");
        this.clientX = clientX;
        this.clientY = clientY;
        this.deltaX = deltaX;
        this.deltaY = deltaY;
        this.deltaZ = 0;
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
     * Get the horizontal scroll delta.
     */
    public double getDeltaX() {
        return deltaX;
    }

    /**
     * Get the vertical scroll delta.
     */
    public double getDeltaY() {
        return deltaY;
    }

    /**
     * Get the Z-axis scroll delta (for 3D scrolling, usually 0).
     */
    public double getDeltaZ() {
        return deltaZ;
    }

    /**
     * Check if scrolling up (negative deltaY).
     */
    public boolean isScrollingUp() {
        return deltaY < 0;
    }

    /**
     * Check if scrolling down (positive deltaY).
     */
    public boolean isScrollingDown() {
        return deltaY > 0;
    }

    /**
     * Check if scrolling left (negative deltaX).
     */
    public boolean isScrollingLeft() {
        return deltaX < 0;
    }

    /**
     * Check if scrolling right (positive deltaX).
     */
    public boolean isScrollingRight() {
        return deltaX > 0;
    }

    @Override
    public String toString() {
        return getClass().getSimpleName() + " { type='" + getType() + "', client=(" + clientX + "," + clientY + "), delta=(" + deltaX + "," + deltaY + ") }";
    }
}
