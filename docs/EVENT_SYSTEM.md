# Event System Documentation

## Overview

SLML now uses a modern event-based system inspired by JavaScript and web standards (DOM Level 3 Events), replacing the previous parameter-based approach. This provides:

- **Encapsulation**: All event data is contained in a single Event object
- **Extensibility**: New event properties can be added without breaking existing code
- **Standards Compliance**: Follows JavaScript's event model with event phases and propagation
- **Type Safety**: IDE autocomplete and type checking for event properties

## Event Classes

### Base Event Class

All events inherit from `com.github.syren_dev_tech.slml.builder.events.Event`:

```java
public abstract class Event {
    // Event phase constants
    static final short NONE = 0;
    static final short CAPTURING_PHASE = 1;
    static final short AT_TARGET = 2;
    static final short BUBBLING_PHASE = 3;

    // Core methods
    String getType();              // "click", "wheel", "keydown", etc.
    long getTimestamp();           // When the event was created
    UIEventTarget getTarget();     // Original target element
    UIEventTarget getCurrentTarget(); // Current handling element
    
    // Event control
    void preventDefault();         // Prevent default action
    boolean isDefaultPrevented();  
    void stopPropagation();       // Stop event from bubbling
    boolean isPropagationStopped();
}
```

### MouseEvent

Represents mouse interactions (clicks, movement, etc.):

```java
public class MouseEvent extends Event {
    // Button constants
    static final int BUTTON_LEFT = 0;
    static final int BUTTON_RIGHT = 1;
    static final int BUTTON_MIDDLE = 2;

    // Constructor
    MouseEvent(String type, double clientX, double clientY, int button)

    // Accessors
    double getClientX();
    double getClientY();
    int getButton();
    int getClickCount();         // For detecting double-clicks
    
    // Convenience methods
    boolean isLeftButton();
    boolean isRightButton();
    boolean isMiddleButton();
}
```

### ScrollEvent

Represents mouse wheel scrolling:

```java
public class ScrollEvent extends Event {
    ScrollEvent(double clientX, double clientY, double deltaX, double deltaY)

    double getClientX();
    double getClientY();
    double getDeltaX();         // Horizontal scroll (+ = right, - = left)
    double getDeltaY();         // Vertical scroll (+ = down, - = up)
    double getDeltaZ();         // Z-axis scroll (usually 0)
    
    // Convenience methods
    boolean isScrollingUp();
    boolean isScrollingDown();
    boolean isScrollingLeft();
    boolean isScrollingRight();
}
```

### KeyboardEvent

Represents keyboard interactions:

```java
public class KeyboardEvent extends Event {
    // Modifier key constants (bitflags)
    static final int SHIFT = 1;
    static final int CTRL = 2;
    static final int ALT = 4;
    static final int META = 8;

    KeyboardEvent(String type, int keyCode, int scanCode, int modifiers)

    int getKeyCode();           // Minecraft GLFW key code
    int getScanCode();          // Platform-specific key code
    int getModifiers();         // Bit flags for modifier keys
    
    // Convenience methods
    boolean isShiftPressed();
    boolean isCtrlPressed();
    boolean isAltPressed();
    boolean isMetaPressed();
}
```

## Implementing Event Handlers

### For Custom UI Elements

Override the event methods in your UIElement implementation:

```java
public class MyCustomElement extends BaseUIElement {
    @Override
    public boolean onMouseEvent(MouseEvent event) {
        if ("click".equals(event.getType())) {
            int x = (int) event.getClientX();
            int y = (int) event.getClientY();
            
            if (isMouseInside(x, y)) {
                // Handle click
                handleMyClick();
                event.preventDefault();
                return true;  // Consumed
            }
        }
        return false;  // Not handled
    }

    @Override
    public boolean onScrollEvent(ScrollEvent event) {
        if (event.isScrollingDown()) {
            scrollContent(10);
            return true;
        }
        return false;
    }

    @Override
    public boolean onKeyboardEvent(KeyboardEvent event) {
        if ("keydown".equals(event.getType()) && event.getKeyCode() == GLFW.GLFW_KEY_ENTER) {
            handleEnter(event.isShiftPressed());
            event.preventDefault();
            return true;
        }
        return false;
    }
}
```

### Backward Compatibility

The old parameter-based methods are still available but marked as `@Deprecated`:

```java
// Old way (still works, but deprecated)
boolean mouseClicked(double mouseX, double mouseY, int button);
boolean mouseScrolled(double mouseX, double mouseY, double scrollX, double scrollY);
boolean keyPressed(int keyCode, int scanCode, int modifiers);

// New way (recommended)
boolean onMouseEvent(MouseEvent event);
boolean onScrollEvent(ScrollEvent event);
boolean onKeyboardEvent(KeyboardEvent event);
```

The old methods will delegate to the new ones, so your code will continue to work during the migration period.

## Event Propagation

Events follow a standard propagation model:

1. **Capturing Phase**: Event travels from screen → target
2. **At Target Phase**: Event is at the target element
3. **Bubbling Phase**: Event travels from target → screen

UI elements can:
- **Consume** events by returning `true`
- **Allow propagation** by returning `false`
- **Prevent default** using `event.preventDefault()`
- **Stop propagation** using `event.stopPropagation()`

## Best Practices

1. **Check event type** before processing:
   ```java
   if ("click".equals(event.getType())) { ... }
   ```

2. **Return true only if handled**:
   ```java
   if (canHandle(event)) {
       process(event);
       return true;  // This element consumed it
   }
   return false;     // Let other elements handle it
   ```

3. **Use convenience methods** instead of manual checks:
   ```java
   // Good
   if (event.isScrollingDown()) { ... }
   if (keyEvent.isCtrlPressed()) { ... }
   
   // Avoid
   if (event.getDeltaY() > 0) { ... }
   if ((keyEvent.getModifiers() & KeyboardEvent.CTRL) != 0) { ... }
   ```

4. **Call preventDefault() appropriately**:
   ```java
   if (shouldPreventDefault) {
       event.preventDefault();
   }
   ```

## Migration Guide

### From Old API to New API

#### Mouse Click
```java
// Old
public boolean mouseClicked(double mouseX, double mouseY, int button) {
    if (isMouseInside((int) mouseX, (int) mouseY)) {
        onClicked();
        return true;
    }
    return false;
}

// New
@Override
public boolean onMouseEvent(MouseEvent event) {
    if ("click".equals(event.getType())) {
        if (isMouseInside((int) event.getClientX(), (int) event.getClientY())) {
            onClicked();
            event.preventDefault();
            return true;
        }
    }
    return false;
}
```

#### Scroll
```java
// Old
public boolean mouseScrolled(double mouseX, double mouseY, double scrollX, double scrollY) {
    if (isMouseInside((int) mouseX, (int) mouseY)) {
        scrollContent((int) scrollY);
        return true;
    }
    return false;
}

// New
@Override
public boolean onScrollEvent(ScrollEvent event) {
    if (isMouseInside((int) event.getClientX(), (int) event.getClientY())) {
        int scrollAmount = event.isScrollingDown() ? 10 : -10;
        scrollContent(scrollAmount);
        return true;
    }
    return false;
}
```

#### Keyboard
```java
// Old
public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
    if (keyCode == GLFW.GLFW_KEY_ENTER) {
        onEnter((modifiers & 1) != 0);  // Check shift
        return true;
    }
    return false;
}

// New
@Override
public boolean onKeyboardEvent(KeyboardEvent event) {
    if ("keydown".equals(event.getType()) && 
        event.getKeyCode() == GLFW.GLFW_KEY_ENTER) {
        onEnter(event.isShiftPressed());
        return true;
    }
    return false;
}
```

## Implementation Details

- **ContainerElement**: Dispatches events to child elements in reverse rendering order (top to bottom)
- **ButtonElement**: Calls onClick callback only on left button clicks within bounds
- **UIBuilder**: Routes events from screen to root container element
- All coordinate transformations are automatic - child-relative coordinates are calculated by the dispatcher
