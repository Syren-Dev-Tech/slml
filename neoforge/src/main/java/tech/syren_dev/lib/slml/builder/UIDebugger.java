package tech.syren_dev.lib.slml.builder;

import net.minecraft.client.gui.GuiGraphics;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import tech.syren_dev.lib.slml.elements.ButtonElement;
import tech.syren_dev.lib.slml.elements.TextElement;
import tech.syren_dev.lib.slml.elements.base.ContainerBase;
import tech.syren_dev.lib.slml.elements.base.UIElement;

/**
 * Debugging utility for UI layouts and rendering. Provides inspection, validation, and visual debugging of UI elements.
 */
public class UIDebugger {
    private static final Logger LOGGER = LoggerFactory.getLogger("SLML:UIDebugger");

    private boolean enabled = false;
    private boolean showBounds = false;
    private boolean showIds = false;
    private final UIBuilder builder;

    /**
     * Creates a new UIDebugger instance and initializes the internal state required for safe use by callers.
     * @param builder the UI builder used to resolve and manage UI elements
     */
    public UIDebugger(UIBuilder builder) {
        this.builder = builder;
    }

    /**
     * Enables this behavior so it is active for future interactions.
     */
    public void enable() {
        this.enabled = true;
        LOGGER.debug("UI Debugger enabled");
    }

    /**
     * Disables this behavior so it is no longer active.
     */
    public void disable() {
        this.enabled = false;
    }

    /**
     * Enables this behavior so it is active for future interactions.
     */
    public void enableBoundsRendering() {
        this.showBounds = true;
        LOGGER.debug("UI bounds rendering enabled");
    }

    /**
     * Enables this behavior so it is active for future interactions.
     */
    public void enableIdRendering() {
        this.showIds = true;
        LOGGER.debug("UI ID rendering enabled");
    }

    /**
     * Performs the log hierarchy operation for this instance.
     */
    public void logHierarchy() {
        if (builder == null || builder.getRootContainer() == null) {
            LOGGER.warn("Cannot log hierarchy: no root container");
            return;
        }

        LOGGER.debug("=== UI HIERARCHY ===");
        logElementHierarchy(builder.getRootContainer(), 0);
        LOGGER.debug("=== END HIERARCHY ===");
    }

    /**
     * Performs the log element hierarchy operation for this instance.
     * @param element the element input used by this operation
     * @param depth the numeric depth value used during computation
     */
    private void logElementHierarchy(UIElement element, int depth) {
        String indent = "  ".repeat(depth);
        String id = element.getId() != null ? " [" + element.getId() + "]" : "";
        String type = element.getClass().getSimpleName();
        String bounds = String.format("(%d, %d, %dx%d)", element.getX(), element.getY(), element.getWidth(), element.getHeight());

        LOGGER.debug("{}{}{} {}", indent, type, id, bounds);

        if (element instanceof ContainerBase container) {
            for (UIElement child : container.getChildren()) {
                logElementHierarchy(child, depth + 1);
            }
        }
    }

    /**
     * Validates the current state and enforces the expected constraints.
     * @param screenWidth the available screen width in pixels
     * @param screenHeight the available screen height in pixels
     * @return true if the requested condition is met; otherwise, false
     */
    public boolean validateBounds(int screenWidth, int screenHeight) {
        if (builder == null || builder.getRootContainer() == null) {
            LOGGER.warn("Cannot validate bounds: no root container");
            return false;
        }

        LOGGER.debug("=== VALIDATING BOUNDS (Screen: {}x{}) ===", screenWidth, screenHeight);
        boolean valid = validateElementBounds(builder.getRootContainer(), screenWidth, screenHeight, 0);
        LOGGER.debug("=== BOUNDS VALIDATION {}  ===", valid ? "PASSED" : "FAILED");

        return valid;
    }

    /**
     * Validates the current state and enforces the expected constraints.
     * @param element the element input used by this operation
     * @param screenWidth the available screen width in pixels
     * @param screenHeight the available screen height in pixels
     * @param depth the numeric depth value used during computation
     * @return true if the requested condition is met; otherwise, false
     */
    private boolean validateElementBounds(UIElement element, int screenWidth, int screenHeight, int depth) {
        String indent = "  ".repeat(depth);
        String elementId = getElementId(element);

        int x = element.getX();
        int y = element.getY();
        int width = element.getWidth();
        int height = element.getHeight();

        boolean elementValid = isElementWithinBounds(x, y, width, height, screenWidth, screenHeight);
        BoundsInfo boundsInfo = new BoundsInfo(x, y, width, height, screenWidth, screenHeight);
        logElementBoundsStatus(element, elementValid, indent, elementId, boundsInfo);

        if (element instanceof ContainerBase container) {
            elementValid = validateContainerChildren(container, screenWidth, screenHeight, depth, elementId, indent) && elementValid;
        }

        return elementValid;
    }

    /**
     * Returns the current element id stored on this instance.
     * @param element the element input used by this operation
     * @return the current element id value
     */
    private String getElementId(UIElement element) {
        return element.getId() != null ? element.getId() : "(unnamed)";
    }

    /**
     * Checks whether element within bounds is currently enabled or satisfied.
     * @param x the horizontal coordinate in pixels
     * @param y the vertical coordinate in pixels
     * @param width the width in pixels for the target region
     * @param height the height in pixels for the target region
     * @param screenWidth the available screen width in pixels
     * @param screenHeight the available screen height in pixels
     * @return true if the requested condition is met; otherwise, false
     */
    private boolean isElementWithinBounds(int x, int y, int width, int height, int screenWidth, int screenHeight) {
        boolean xValid = x >= 0 && x < screenWidth;
        boolean yValid = y >= 0 && y < screenHeight;
        boolean widthValid = width > 0 && (x + width) <= screenWidth;
        boolean heightValid = height > 0 && (y + height) <= screenHeight;
        return xValid && yValid && widthValid && heightValid;
    }

    /**
     * Performs the log element bounds status operation for this instance.
     * @param element the element input used by this operation
     * @param elementValid true to enable element valid; false to disable it
     * @param indent the string value representing indent
     * @param elementId the identifier for element
     * @param bounds the bounds input used by this operation
     */
    private void logElementBoundsStatus(UIElement element, boolean elementValid, String indent, String elementId, BoundsInfo bounds) {
        String id = element.getId() != null ? " [" + element.getId() + "]" : "";
        String status = elementValid ? "OK" : "XX";

        if (!elementValid) {
            LOGGER.warn("{}[{}] {}{} Position: ({},{}) Size: {}x{}", indent, status, element.getClass().getSimpleName(), id, bounds.x, bounds.y, bounds.width, bounds.height);
            logBoundsViolations(indent, elementId, bounds);
        } else {
            LOGGER.debug("{}[{}] {}{} ({}, {}) {}x{}", indent, status, element.getClass().getSimpleName(), id, bounds.x, bounds.y, bounds.width, bounds.height);
        }
    }

    /**
     * Performs the log bounds violations operation for this instance.
     * @param indent the string value representing indent
     * @param elementId the identifier for element
     * @param bounds the bounds input used by this operation
     */
    private void logBoundsViolations(String indent, String elementId, BoundsInfo bounds) {
        if (bounds.x < 0 || bounds.x >= bounds.screenWidth) {
            LOGGER.warn("{}  [{}] X position {} is outside bounds [0, {})", indent, elementId, bounds.x, bounds.screenWidth);
        }
        if (bounds.y < 0 || bounds.y >= bounds.screenHeight) {
            LOGGER.warn("{}  [{}] Y position {} is outside bounds [0, {})", indent, elementId, bounds.y, bounds.screenHeight);
        }
        if (bounds.width <= 0 || (bounds.x + bounds.width) > bounds.screenWidth) {
            LOGGER.warn("{}  [{}] Width {} extends beyond screen width {} (right edge: {})", indent, elementId, bounds.width, bounds.screenWidth, bounds.x + bounds.width);
        }
        if (bounds.height <= 0 || (bounds.y + bounds.height) > bounds.screenHeight) {
            LOGGER.warn("{}  [{}] Height {} extends beyond screen height {} (bottom edge: {})", indent, elementId, bounds.height, bounds.screenHeight, bounds.y + bounds.height);
        }
    }

    private static class BoundsInfo {
        int x;
        int y;
        int width;
        int height;
        int screenWidth;
        int screenHeight;

        /**
         * Creates a new BoundsInfo instance and initializes the internal state required for safe use by callers.
         * @param x the horizontal coordinate in pixels
         * @param y the vertical coordinate in pixels
         * @param width the width in pixels for the target region
         * @param height the height in pixels for the target region
         * @param screenWidth the available screen width in pixels
         * @param screenHeight the available screen height in pixels
         */
        BoundsInfo(int x, int y, int width, int height, int screenWidth, int screenHeight) {
            this.x = x;
            this.y = y;
            this.width = width;
            this.height = height;
            this.screenWidth = screenWidth;
            this.screenHeight = screenHeight;
        }
    }

    /**
     * Validates the current state and enforces the expected constraints.
     * @param container the container input used by this operation
     * @param screenWidth the available screen width in pixels
     * @param screenHeight the available screen height in pixels
     * @param depth the numeric depth value used during computation
     * @param elementId the identifier for element
     * @param indent the string value representing indent
     * @return true if the requested condition is met; otherwise, false
     */
    private boolean validateContainerChildren(ContainerBase container, int screenWidth, int screenHeight, int depth, String elementId, String indent) {
        boolean isScrollable = hasScrollableContent(container);
        if (isScrollable) {
            LOGGER.debug("{}  [{}] Container is scrollable - skipping child bounds validation", indent, elementId);
            return true;
        }

        boolean allChildrenValid = true;
        for (UIElement child : container.getChildren()) {
            boolean childValid = validateElementBounds(child, screenWidth, screenHeight, depth + 1);
            allChildrenValid = allChildrenValid && childValid;
        }
        return allChildrenValid;
    }

    /**
     * Checks whether this instance currently has scrollable content available.
     * @param container the container input used by this operation
     * @return true if the requested condition is met; otherwise, false
     */
    private boolean hasScrollableContent(ContainerBase container) {
        int containerHeight = container.getHeight();
        int totalChildHeight = 0;

        for (UIElement child : container.getChildren()) {
            totalChildHeight += child.getHeight();
        }

        return totalChildHeight > containerHeight;
    }

    /**
     * Performs the verify layout consistency operation for this instance.
     */
    public void verifyLayoutConsistency() {
        if (builder == null || builder.getRootContainer() == null) {
            LOGGER.warn("Cannot verify layout: no root container");
            return;
        }

        LOGGER.debug("=== VERIFYING LAYOUT CONSISTENCY ===");
        verifyElement(builder.getRootContainer(), 0);
        LOGGER.debug("=== END VERIFICATION ===");
    }

    /**
     * Performs the verify element operation for this instance.
     * @param element the element input used by this operation
     * @param depth the numeric depth value used during computation
     */
    private void verifyElement(UIElement element, int depth) {
        String indent = "  ".repeat(depth);
        String id = element.getId() != null ? " [" + element.getId() + "]" : "";

        
        if (element.getWidth() <= 0 || element.getHeight() <= 0) {
            LOGGER.warn("{}{}{} has zero dimensions: {}×{}", indent, element.getClass().getSimpleName(), id, element.getWidth(), element.getHeight());
        }

        
        if (element.getX() < 0 || element.getY() < 0) {
            LOGGER.warn("{}{}{} has negative position: ({}, {})", indent, element.getClass().getSimpleName(), id, element.getX(), element.getY());
        }

        
        LOGGER.debug("{}{}{}  Position: ({}, {}) Size: {}×{}", indent, element.getClass().getSimpleName(), id, element.getX(), element.getY(), element.getWidth(), element.getHeight());

        if (element instanceof ContainerBase container) {
            LOGGER.debug("{}  Children: {}", indent, container.getChildren().size());
            for (UIElement child : container.getChildren()) {
                verifyElement(child, depth + 1);
            }
        }
    }

    /**
     * Performs the inspect element operation for this instance.
     * @param elementId the identifier for element
     */
    public void inspectElement(String elementId) {
        if (builder == null) {
            LOGGER.warn("Cannot inspect: builder is null");
            return;
        }

        UIElement element = builder.getElementById(elementId);
        if (element == null) {
            LOGGER.warn("Element not found: {}", elementId);
            return;
        }

        LOGGER.debug("=== ELEMENT INSPECTION: {} ===", elementId);
        LOGGER.debug("Type: {}", element.getClass().getSimpleName());
        LOGGER.debug("Position: ({}, {})", element.getX(), element.getY());
        LOGGER.debug("Size: {}×{}", element.getWidth(), element.getHeight());

        if (element instanceof TextElement text) {
            LOGGER.debug("Text: {}", text.getText());
        } else if (element instanceof ButtonElement button) {
            LOGGER.debug("Label: {}", button.getLabel());
        } else if (element instanceof ContainerBase container) {
            LOGGER.debug("Children: {}", container.getChildren().size());
            for (UIElement child : container.getChildren()) {
                String childId = child.getId() != null ? child.getId() : "(no id)";
                LOGGER.debug("  - {} [{}]", child.getClass().getSimpleName(), childId);
            }
        }

        LOGGER.debug("=== END INSPECTION ===");
    }

    /**
     * Renders this component using the current layout and rendering context.
     * @param graphics the rendering context used to issue draw commands
     * @param screenWidth the available screen width in pixels
     * @param screenHeight the available screen height in pixels
     */
    public void render(GuiGraphics graphics, int screenWidth, int screenHeight) {
        if (!enabled) {
            return;
        }

        if (showBounds) {
            renderBounds(graphics, builder.getRootContainer(), screenWidth, screenHeight);
        }

        if (showIds) {
            renderIds(graphics, builder.getRootContainer());
        }
    }

    /**
     * Renders this component using the current layout and rendering context.
     * @param graphics the rendering context used to issue draw commands
     * @param element the element input used by this operation
     * @param screenWidth the available screen width in pixels
     * @param screenHeight the available screen height in pixels
     */
    private void renderBounds(GuiGraphics graphics, UIElement element, int screenWidth, int screenHeight) {
        int x = element.getX();
        int y = element.getY();
        int width = element.getWidth();
        int height = element.getHeight();

        
        if (x + width < 0 || x > screenWidth || y + height < 0 || y > screenHeight) {
            if (element instanceof ContainerBase container) {
                for (UIElement child : container.getChildren()) {
                    renderBounds(graphics, child, screenWidth, screenHeight);
                }
            }
            return;
        }

        
        int color;
        if (element instanceof ContainerBase) {
            color = 0xFF0000FF; 
        } else if (element instanceof ButtonElement) {
            color = 0xFF00FF00; 
        } else if (element instanceof TextElement) {
            color = 0xFFFFFF00; 
        } else {
            color = 0xFFFF00FF; 
        }

        
        drawHollowRect(graphics, x, y, x + width, y + height, color, 1);

        
        if (element instanceof ContainerBase container) {
            for (UIElement child : container.getChildren()) {
                renderBounds(graphics, child, screenWidth, screenHeight);
            }
        }
    }

    /**
     * Renders this component using the current layout and rendering context.
     * @param graphics the rendering context used to issue draw commands
     * @param element the element input used by this operation
     */
    private void renderIds(GuiGraphics graphics, UIElement element) {
        if (element.getId() != null && !element.getId().isEmpty()) {
            
            int x = element.getX() + 2;
            int y = element.getY() + 2;
            graphics.drawString(null, element.getId(), x, y, 0xFFFFFFFF);
        }

        
        if (element instanceof ContainerBase container) {
            for (UIElement child : container.getChildren()) {
                renderIds(graphics, child);
            }
        }
    }

    /**
     * Performs the draw hollow rect operation for this instance.
     * @param graphics the rendering context used to issue draw commands
     * @param x1 the numeric x1 value used during computation
     * @param y1 the numeric y1 value used during computation
     * @param x2 the numeric x2 value used during computation
     * @param y2 the numeric y2 value used during computation
     * @param color the numeric color value used during computation
     * @param width the width in pixels for the target region
     */
    private void drawHollowRect(GuiGraphics graphics, int x1, int y1, int x2, int y2, int color, int width) {
        
        graphics.fill(x1, y1, x2, y1 + width, color);
        
        graphics.fill(x1, y2 - width, x2, y2, color);
        
        graphics.fill(x1, y1, x1 + width, y2, color);
        
        graphics.fill(x2 - width, y1, x2, y2, color);
    }

    /**
     * Performs the log render time operation for this instance.
     * @param nanoTime the numeric nano time value used during computation
     */
    public void logRenderTime(long nanoTime) {
        if (!enabled) {
            return;
        }

        double millis = nanoTime / 1_000_000.0;
        if (millis > 5.0) {
            LOGGER.warn("Slow render: {}ms", String.format("%.2f", millis)); 
        }
    }

    /**
     * Performs the dump layout operation for this instance.
     */
    public void dumpLayout() {
        if (builder == null || builder.getRootContainer() == null) {
            LOGGER.warn("Cannot dump layout: no root container");
            return;
        }

        LOGGER.debug("=== LAYOUT DUMP ===");
        dumpElement(builder.getRootContainer(), 0);
        LOGGER.debug("=== END DUMP ===");
    }

    /**
     * Performs the dump element operation for this instance.
     * @param element the element input used by this operation
     * @param depth the numeric depth value used during computation
     */
    private void dumpElement(UIElement element, int depth) {
        String indent = "  ".repeat(depth);
        StringBuilder sb = new StringBuilder();
        sb.append(indent).append(element.getClass().getSimpleName());

        if (element.getId() != null) {
            sb.append(" [").append(element.getId()).append("]");
        }

        sb.append(" @ (").append(element.getX()).append(",").append(element.getY()).append(")");
        sb.append(" ").append(element.getWidth()).append("x").append(element.getHeight());

        if (element instanceof TextElement text) {
            sb.append(" text=\"").append(text.getText()).append("\"");
        } else if (element instanceof ButtonElement button) {
            sb.append(" label=\"").append(button.getLabel()).append("\"");
        } else if (element instanceof ContainerBase container) {
            sb.append(" children=").append(container.getChildren().size());
        }

        LOGGER.debug(sb.toString()); 

        if (element instanceof ContainerBase container) {
            for (UIElement child : container.getChildren()) {
                dumpElement(child, depth + 1);
            }
        }
    }
}
