package com.github.syren_dev_tech.slml.builder;

import net.minecraft.client.gui.GuiGraphics;
import com.github.syren_dev_tech.slml.builder.events.*;

/**
 * Base interface for all UI elements that can be rendered and interacted with.
 */
public interface UIElement {

    /**
     * Render this element on screen.
     *
     * @param graphics The GuiGraphics used for rendering
     * @param mouseX The current mouse X position
     * @param mouseY The current mouse Y position
     * @param partialTick Partial tick value for interpolation
     */
    void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick);

    /**
     * Get the X position of this element.
     */
    int getX();

    /**
     * Get the Y position of this element.
     */
    int getY();

    /**
     * Get the width of this element.
     */
    int getWidth();

    /**
     * Get the height of this element.
     */
    int getHeight();

    /**
     * Get the unique identifier for this element (if set).
     */
    String getId();

    /**
     * Set the identifier for this element.
     */
    void setId(String id);

    /**
     * Set the position of this element.
     */
    void setPosition(int x, int y);

    /**
     * Set the size of this element.
     */
    void setSize(int width, int height);
    
    /**
     * Set X position directly.
     */
    void setX(int x);
    
    /**
     * Set Y position directly.
     */
    void setY(int y);
    
    /**
     * Set width directly.
     */
    void setWidth(int width);
    
    /**
     * Set height directly.
     */
    void setHeight(int height);

    /**
     * Check if a point is inside this element.
     */
    boolean isMouseInside(int mouseX, int mouseY);

    /**
     * Handle mouse events (click, move, etc.).
     * Following web standards for event handling.
     *
     * @param event The mouse event
     * @return true if the event was handled (consumed)
     */
    boolean onMouseEvent(MouseEvent event);

    /**
     * Handle scroll/wheel events.
     * Following web standards for event handling.
     *
     * @param event The scroll event
     * @return true if the event was handled (consumed)
     */
    boolean onScrollEvent(ScrollEvent event);

    /**
     * Handle keyboard events (key press, key release, etc.).
     * Following web standards for event handling.
     *
     * @param event The keyboard event
     * @return true if the event was handled (consumed)
     */
    boolean onKeyboardEvent(KeyboardEvent event);
    
    // ============ Flexbox Properties ============
    
    /**
     * Get the flex grow factor for this element.
     */
    int getFlexGrow();
    
    /**
     * Set the flex grow factor for this element.
     */
    void setFlexGrow(int flexGrow);
    
    /**
     * Get the flex shrink factor for this element.
     */
    int getFlexShrink();
    
    /**
     * Set the flex shrink factor for this element.
     */
    void setFlexShrink(int flexShrink);
    
    /**
     * Get the flex basis for this element.
     */
    String getFlexBasis();
    
    /**
     * Set the flex basis for this element.
     */
    void setFlexBasis(String flexBasis);
    
    /**
     * Get the align-self alignment for this element (overrides parent align-items).
     */
    String getAlignSelf();
    
    /**
     * Set the align-self alignment for this element.
     */
    void setAlignSelf(String alignSelf);
    
    // ============ Grid Properties ============
    
    /**
     * Get the grid-column placement for this element.
     */
    String getGridColumn();
    
    /**
     * Set the grid-column placement for this element.
     */
    void setGridColumn(String gridColumn);
    
    /**
     * Get the grid-row placement for this element.
     */
    String getGridRow();
    
    /**
     * Set the grid-row placement for this element.
     */
    void setGridRow(String gridRow);
    
    /**
     * Get the justify-self alignment for this element within grid cells.
     */
    String getJustifySelf();
    
    /**
     * Set the justify-self alignment for this element.
     */
    void setJustifySelf(String justifySelf);
    
    /**
     * Get the padding (space inside element).
     * Returns a Spacing object with top, right, bottom, left values.
     */
    Spacing getPadding();
    
    /**
     * Set the padding for this element.
     * @param padding Spacing object or string in CSS format: "10", "10 20", "10 20 30 40"
     */
    void setPadding(Object padding);
    
    /**
     * Get the margin (space outside element).
     * Returns a Spacing object with top, right, bottom, left values.
     */
    Spacing getMargin();
    
    /**
     * Set the margin for this element.
     * @param margin Spacing object or string in CSS format: "10", "10 20", "10 20 30 40"
     */
    void setMargin(Object margin);
}
