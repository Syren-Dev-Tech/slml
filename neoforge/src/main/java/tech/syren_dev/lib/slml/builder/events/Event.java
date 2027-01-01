package tech.syren_dev.lib.slml.builder.events;

/**
 * Base Event class following web standards (similar to JavaScript's Event). Events encapsulate all data related to a user interaction or state change.
 */
public abstract class Event {
    private final String type;
    private final long timestamp;
    private UIEventTarget target;
    private UIEventTarget currentTarget;
    private boolean propagationStopped = false;
    private boolean defaultPrevented = false;

    /**
     * Event phase constants (following DOM Level 3 Events spec)
     */
    public static final short NONE = 0;
    public static final short CAPTURING_PHASE = 1;
    public static final short AT_TARGET = 2;
    public static final short BUBBLING_PHASE = 3;

    private short eventPhase = NONE;

    /**
     * Creates a new Event instance and initializes the internal state required for safe use by callers.
     * @param type the string value representing type
     */
    protected Event(String type) {
        this.type = type;
        this.timestamp = System.currentTimeMillis();
    }

    /**
     * Returns the current type stored on this instance.
     * @return the current type value
     */
    public String getType() {
        return type;
    }

    /**
     * Returns the current timestamp stored on this instance.
     * @return the current timestamp value
     */
    public long getTimestamp() {
        return timestamp;
    }

    /**
     * Returns the current target stored on this instance.
     * @return the current target value
     */
    public UIEventTarget getTarget() {
        return target;
    }

    /**
     * Updates the target setting used by this instance in subsequent operations.
     * @param target the target input used by this operation
     */
    public void setTarget(UIEventTarget target) {
        this.target = target;
    }

    /**
     * Returns the current current target stored on this instance.
     * @return the current current target value
     */
    public UIEventTarget getCurrentTarget() {
        return currentTarget;
    }

    /**
     * Updates the current target setting used by this instance in subsequent operations.
     * @param currentTarget the current target input used by this operation
     */
    public void setCurrentTarget(UIEventTarget currentTarget) {
        this.currentTarget = currentTarget;
    }

    /**
     * Returns the current event phase stored on this instance.
     * @return the current event phase value
     */
    public short getEventPhase() {
        return eventPhase;
    }

    /**
     * Updates the event phase setting used by this instance in subsequent operations.
     * @param phase the numeric phase value used during computation
     */
    public void setEventPhase(short phase) {
        this.eventPhase = phase;
    }

    /**
     * Performs the stop propagation operation for this instance.
     */
    public void stopPropagation() {
        propagationStopped = true;
    }

    /**
     * Checks whether propagation stopped is currently enabled or satisfied.
     * @return true if the requested condition is met; otherwise, false
     */
    public boolean isPropagationStopped() {
        return propagationStopped;
    }

    /**
     * Performs the prevent default operation for this instance.
     */
    public void preventDefault() {
        defaultPrevented = true;
    }

    /**
     * Checks whether default prevented is currently enabled or satisfied.
     * @return true if the requested condition is met; otherwise, false
     */
    public boolean isDefaultPrevented() {
        return defaultPrevented;
    }

    /**
     * Builds a readable representation of the current object state for logging and debugging.
     * @return a readable string describing the current object state
     */
    @Override
    public String toString() {
        return getClass().getSimpleName() + " { type='" + type + "', timestamp=" + timestamp + " }";
    }
}
