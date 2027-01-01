package tech.syren_dev.lib.slml.builder.events;

/**
 * Scroll/Wheel event (similar to JavaScript's WheelEvent). Represents mouse wheel scrolling interactions.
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
     * Creates a new ScrollEvent instance and initializes the internal state required for safe use by callers.
     * @param clientX the numeric client x value used during computation
     * @param clientY the numeric client y value used during computation
     * @param deltaX the numeric delta x value used during computation
     * @param deltaY the numeric delta y value used during computation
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
     * Returns the current delta x stored on this instance.
     * @return the current delta x value
     */
    public double getDeltaX() {
        return deltaX;
    }

    /**
     * Returns the current delta y stored on this instance.
     * @return the current delta y value
     */
    public double getDeltaY() {
        return deltaY;
    }

    /**
     * Returns the current delta z stored on this instance.
     * @return the current delta z value
     */
    public double getDeltaZ() {
        return deltaZ;
    }

    /**
     * Checks whether scrolling up is currently enabled or satisfied.
     * @return true if the requested condition is met; otherwise, false
     */
    public boolean isScrollingUp() {
        return deltaY < 0;
    }

    /**
     * Checks whether scrolling down is currently enabled or satisfied.
     * @return true if the requested condition is met; otherwise, false
     */
    public boolean isScrollingDown() {
        return deltaY > 0;
    }

    /**
     * Checks whether scrolling left is currently enabled or satisfied.
     * @return true if the requested condition is met; otherwise, false
     */
    public boolean isScrollingLeft() {
        return deltaX < 0;
    }

    /**
     * Checks whether scrolling right is currently enabled or satisfied.
     * @return true if the requested condition is met; otherwise, false
     */
    public boolean isScrollingRight() {
        return deltaX > 0;
    }

    /**
     * Builds a readable representation of the current object state for logging and debugging.
     * @return a readable string describing the current object state
     */
    @Override
    public String toString() {
        return getClass().getSimpleName() + " { type='" + getType() + "', client=(" + clientX + "," + clientY + "), delta=(" + deltaX + "," + deltaY + ") }";
    }
}
