package com.github.syren_dev_tech.slml.builder.events;

/**
 * Base Event class following web standards (similar to JavaScript's Event).
 * Events encapsulate all data related to a user interaction or state change.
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
     * Create a new event of the specified type.
     *
     * @param type The event type (e.g., "click", "scroll", "keydown")
     */
    public Event(String type) {
        this.type = type;
        this.timestamp = System.currentTimeMillis();
    }

    /**
     * Get the event type (e.g., "click", "scroll", "keydown").
     */
    public String getType() {
        return type;
    }

    /**
     * Get the timestamp when this event was created.
     */
    public long getTimestamp() {
        return timestamp;
    }

    /**
     * Get the element that this event was originally dispatched on.
     */
    public UIEventTarget getTarget() {
        return target;
    }

    /**
     * Set the target element. This should be called by the event dispatcher.
     */
    public void setTarget(UIEventTarget target) {
        this.target = target;
    }

    /**
     * Get the element currently handling this event (may be different from target due to delegation).
     */
    public UIEventTarget getCurrentTarget() {
        return currentTarget;
    }

    /**
     * Set the current target element. This should be called by the event dispatcher.
     */
    public void setCurrentTarget(UIEventTarget currentTarget) {
        this.currentTarget = currentTarget;
    }

    /**
     * Get the current phase of the event (CAPTURING_PHASE, AT_TARGET, BUBBLING_PHASE, or NONE).
     */
    public short getEventPhase() {
        return eventPhase;
    }

    /**
     * Set the event phase. This should be called by the event dispatcher.
     */
    public void setEventPhase(short phase) {
        this.eventPhase = phase;
    }

    /**
     * Stop the event from bubbling up the DOM tree.
     */
    public void stopPropagation() {
        propagationStopped = true;
    }

    /**
     * Check if propagation has been stopped.
     */
    public boolean isPropagationStopped() {
        return propagationStopped;
    }

    /**
     * Prevent the default action associated with this event.
     */
    public void preventDefault() {
        defaultPrevented = true;
    }

    /**
     * Check if the default action has been prevented.
     */
    public boolean isDefaultPrevented() {
        return defaultPrevented;
    }

    @Override
    public String toString() {
        return getClass().getSimpleName() + " { type='" + type + "', timestamp=" + timestamp + " }";
    }
}
