package com.github.syren_dev_tech.slml.builder.events;

/**
 * Interface for elements that can receive and handle events.
 * Following the EventTarget interface from web standards.
 */
public interface UIEventTarget {
    /**
     * Get a human-readable identifier for this event target.
     */
    String getEventTargetId();

    /**
     * Handle a mouse event.
     *
     * @param event The mouse event to handle
     * @return true if the event was handled (consumed), false otherwise
     */
    boolean onMouseEvent(MouseEvent event);

    /**
     * Handle a scroll event.
     *
     * @param event The scroll event to handle
     * @return true if the event was handled (consumed), false otherwise
     */
    boolean onScrollEvent(ScrollEvent event);

    /**
     * Handle a keyboard event.
     *
     * @param event The keyboard event to handle
     * @return true if the event was handled (consumed), false otherwise
     */
    boolean onKeyboardEvent(KeyboardEvent event);
}
