package tech.syren_dev.lib.slml.elements.inputs;

import net.minecraft.client.gui.Font;
import tech.syren_dev.lib.slml.builder.Dimension;
import tech.syren_dev.lib.slml.builder.RenderStyle;
import tech.syren_dev.lib.slml.builder.TextStyle;
import tech.syren_dev.lib.slml.builder.events.*;
import tech.syren_dev.lib.slml.elements.base.BaseUIElement;

/**
 * Base class for input elements.
 */
public abstract class InputElement extends BaseUIElement {
    protected TextStyle textStyle;
    protected RenderStyle renderStyle;
    protected Font font;
    protected boolean focused;

    /**
     * Creates a new InputElement instance and initializes the internal state required for safe use by callers.
     * @param x the horizontal coordinate in pixels
     * @param y the vertical coordinate in pixels
     * @param width the width in pixels for the target region
     * @param height the height in pixels for the target region
     * @param font the font renderer used to measure and draw text
     */
    protected InputElement(int x, int y, int width, int height, Font font) {
        super(x, y, width, height);
        this.font = font;
        this.textStyle = new TextStyle();
        this.renderStyle = new RenderStyle();
        this.focused = false;
    }

    /**
     * Creates a new InputElement instance and initializes the internal state required for safe use by callers.
     * @param x the horizontal coordinate in pixels
     * @param y the vertical coordinate in pixels
     * @param width the width in pixels for the target region
     * @param height the height in pixels for the target region
     * @param font the font renderer used to measure and draw text
     */
    protected InputElement(Dimension x, Dimension y, Dimension width, Dimension height, Font font) {
        super(x, y, width, height);
        this.font = font;
        this.textStyle = new TextStyle();
        this.renderStyle = new RenderStyle();
        this.focused = false;
    }

    /**
     * Returns the current text style stored on this instance.
     * @return the current text style value
     */
    public TextStyle getTextStyle() {
        return textStyle;
    }

    /**
     * Updates the text style setting used by this instance in subsequent operations.
     * @param textStyle the text style input used by this operation
     */
    public void setTextStyle(TextStyle textStyle) {
        this.textStyle = textStyle;
    }

    /**
     * Returns the current render style stored on this instance.
     * @return the current render style value
     */
    public RenderStyle getRenderStyle() {
        return renderStyle;
    }

    /**
     * Updates the render style setting used by this instance in subsequent operations.
     * @param renderStyle the render style input used by this operation
     */
    public void setRenderStyle(RenderStyle renderStyle) {
        this.renderStyle = renderStyle;
    }

    /**
     * Checks whether focused is currently enabled or satisfied.
     * @return true if the requested condition is met; otherwise, false
     */
    public boolean isFocused() {
        return focused;
    }

    /**
     * Handles a lifecycle or input callback and performs associated state updates.
     * @param event the event payload containing input metadata and state
     * @return true if the requested condition is met; otherwise, false
     */
    @Override
    public boolean onMouseEvent(MouseEvent event) {
        focused = isMouseInside((int) event.getClientX(), (int) event.getClientY());
        return focused;
    }

    /**
     * Returns the current value stored on this instance.
     * @return the current value value
     */
    public abstract String getValue();

    /**
     * Updates the value setting used by this instance in subsequent operations.
     * @param value the value to assign, parse, or otherwise process
     */
    public abstract void setValue(String value);
}
