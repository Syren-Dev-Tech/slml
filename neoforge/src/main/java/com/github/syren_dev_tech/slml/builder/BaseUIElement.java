package com.github.syren_dev_tech.slml.builder;

import net.minecraft.client.gui.GuiGraphics;
import com.github.syren_dev_tech.slml.builder.events.*;

/**
 * Abstract base class for UI elements with common positioning and sizing. Supports both absolute (pixel) and percentage-based dimensions.
 */
public abstract class BaseUIElement implements UIElement, UIEventTarget {
    // Stored dimensions (can be absolute or percentage)
    protected Dimension xDimension;
    protected Dimension yDimension;
    protected Dimension widthDimension;
    protected Dimension heightDimension;

    // Computed pixel values
    protected int x;
    protected int y;
    protected int width;
    protected int height;

    // Parent dimensions used for percentage calculations
    protected int parentWidth;
    protected int parentHeight;

    // Flex layout properties
    protected int flexGrow;
    protected int flexShrink;
    protected String flexBasis;
    protected String alignSelf;

    // Dirty flag: tracks if dimensions need recomputation
    protected boolean dimensionsDirty = true;
    protected int lastParentWidth = -1;
    protected int lastParentHeight = -1;
    
    // Grid layout properties
    protected String gridColumn;
    protected String gridRow;
    protected String justifySelf;
    
    // Spacing properties
    protected Spacing padding;
    protected Spacing margin;

    // Unique identifier for this element
    protected String id;

    /**
     * Constructor with absolute pixel values.
     */
    protected BaseUIElement(int x, int y, int width, int height) {
        this.xDimension = Dimension.parse(x);
        this.yDimension = Dimension.parse(y);
        this.widthDimension = Dimension.parse(width);
        this.heightDimension = Dimension.parse(height);
        this.parentWidth = 0;
        this.parentHeight = 0;
        this.flexGrow = 0;
        this.flexShrink = 1;
        this.flexBasis = "auto";
        this.alignSelf = null;
        this.gridColumn = null;
        this.gridRow = null;
        this.justifySelf = null;
        this.padding = new Spacing();
        this.margin = new Spacing();
        this.id = null;
        updateComputedDimensions();
    }

    /**
     * Constructor with Dimension objects (allowing percentages).
     */
    protected BaseUIElement(Dimension x, Dimension y, Dimension width, Dimension height) {
        this.xDimension = x != null ? x : Dimension.parse(0);
        this.yDimension = y != null ? y : Dimension.parse(0);
        this.widthDimension = width != null ? width : Dimension.parse(0);
        this.heightDimension = height != null ? height : Dimension.parse(0);
        this.parentWidth = 0;
        this.parentHeight = 0;
        this.flexGrow = 0;
        this.flexShrink = 1;
        this.flexBasis = "auto";
        this.alignSelf = null;
        this.gridColumn = null;
        this.gridRow = null;
        this.justifySelf = null;
        this.padding = new Spacing();
        this.margin = new Spacing();
        this.id = null;
        updateComputedDimensions();
    }

    /**
     * Update computed dimensions based on parent dimensions. Call this whenever parent dimensions change.
     */
    public void updateComputedDimensions() {
        this.x = xDimension.resolve(parentWidth);
        this.y = yDimension.resolve(parentHeight);
        this.width = widthDimension.resolve(parentWidth);
        this.height = heightDimension.resolve(parentHeight);
    }

    /**
     * Set the parent dimensions used for percentage calculations.
     * Only updates computed dimensions if parent dimensions actually changed.
     */
    public void setParentDimensions(int parentWidth, int parentHeight) {
        // Only recompute if parent dimensions actually changed
        if (this.parentWidth != parentWidth || this.parentHeight != parentHeight) {
            this.parentWidth = parentWidth;
            this.parentHeight = parentHeight;
            this.dimensionsDirty = true;
            updateComputedDimensions();
        }
    }

    /**
     * Get the stored dimension objects (not computed values).
     */
    public Dimension getXDimension() {
        return xDimension;
    }

    public Dimension getYDimension() {
        return yDimension;
    }

    public Dimension getWidthDimension() {
        return widthDimension;
    }

    public Dimension getHeightDimension() {
        return heightDimension;
    }

    @Override
    public int getX() {
        return x;
    }

    @Override
    public int getY() {
        return y;
    }

    @Override
    public int getWidth() {
        return width;
    }

    @Override
    public int getHeight() {
        return height;
    }

    @Override
    public String getId() {
        return id;
    }

    @Override
    public void setId(String id) {
        this.id = id;
    }

    @Override
    public String getEventTargetId() {
        return id != null ? id : "(unnamed)";
    }

    /**
     * Get the flex grow factor for this element. Used to determine how much space this element takes up in flex containers.
     */
    public int getFlexGrow() {
        return flexGrow;
    }

    /**
     * Set the flex grow factor for this element.
     */
    public void setFlexGrow(int flexGrow) {
        this.flexGrow = Math.max(0, flexGrow);
    }
    
    /**
     * Get the flex shrink factor for this element.
     */
    public int getFlexShrink() {
        return flexShrink;
    }
    
    /**
     * Set the flex shrink factor for this element.
     */
    public void setFlexShrink(int flexShrink) {
        this.flexShrink = Math.max(0, flexShrink);
    }
    
    /**
     * Get the flex basis for this element ("auto" or a dimension).
     */
    public String getFlexBasis() {
        return flexBasis;
    }
    
    /**
     * Set the flex basis for this element.
     */
    public void setFlexBasis(String flexBasis) {
        this.flexBasis = flexBasis != null ? flexBasis : "auto";
    }
    
    /**
     * Get the align-self alignment for this element (overrides parent align-items).
     */
    public String getAlignSelf() {
        return alignSelf;
    }
    
    /**
     * Set the align-self alignment for this element.
     */
    public void setAlignSelf(String alignSelf) {
        this.alignSelf = alignSelf;
    }
    
    /**
     * Get the grid-column placement for this element.
     */
    public String getGridColumn() {
        return gridColumn;
    }
    
    /**
     * Set the grid-column placement for this element.
     */
    public void setGridColumn(String gridColumn) {
        this.gridColumn = gridColumn;
    }
    
    /**
     * Get the grid-row placement for this element.
     */
    public String getGridRow() {
        return gridRow;
    }
    
    /**
     * Set the grid-row placement for this element.
     */
    public void setGridRow(String gridRow) {
        this.gridRow = gridRow;
    }
    
    /**
     * Get the justify-self alignment for this element within grid cells.
     */
    public String getJustifySelf() {
        return justifySelf;
    }
    
    /**
     * Set the justify-self alignment for this element.
     */
    public void setJustifySelf(String justifySelf) {
        this.justifySelf = justifySelf;
    }

    @Override
    public void setPosition(int x, int y) {
        this.xDimension = Dimension.parse(x);
        this.yDimension = Dimension.parse(y);
        // Don't call updateComputedDimensions() - we're setting absolute values
        // Just update the computed pixels directly
        this.x = x;
        this.y = y;
    }

    /**
     * Set position using Dimension objects (allowing percentages).
     */
    public void setPositionDimensions(Dimension x, Dimension y) {
        this.xDimension = x != null ? x : Dimension.parse(0);
        this.yDimension = y != null ? y : Dimension.parse(0);
        // Only recompute if parent dimensions are set and needed for percentage resolution
        if (this.parentWidth > 0 || this.parentHeight > 0) {
            updateComputedDimensions();
        }
    }

    @Override
    public void setSize(int width, int height) {
        this.widthDimension = Dimension.parse(width);
        this.heightDimension = Dimension.parse(height);
        // Don't call updateComputedDimensions() - we're setting absolute values
        // Just update the computed pixels directly
        this.width = width;
        this.height = height;
    }

    /**
     * Set size using Dimension objects (allowing percentages).
     */
    public void setSizeDimensions(Dimension width, Dimension height) {
        this.widthDimension = width != null ? width : Dimension.parse(0);
        this.heightDimension = height != null ? height : Dimension.parse(0);
        // Only recompute if parent dimensions are set and needed for percentage resolution
        if (this.parentWidth > 0 || this.parentHeight > 0) {
            updateComputedDimensions();
        }
    }
    
    /**
     * Set X position directly (bypassing dimension system).
     */
    public void setX(int x) {
        this.x = x;
        this.xDimension = Dimension.parse(x);
    }
    
    /**
     * Set Y position directly (bypassing dimension system).
     */
    public void setY(int y) {
        this.y = y;
        this.yDimension = Dimension.parse(y);
    }
    
    /**
     * Set width directly (bypassing dimension system).
     */
    public void setWidth(int width) {
        this.width = width;
        this.widthDimension = Dimension.parse(width);
    }
    
    /**
     * Set height directly (bypassing dimension system).
     */
    public void setHeight(int height) {
        this.height = height;
        this.heightDimension = Dimension.parse(height);
    }

    @Override
    public boolean isMouseInside(int mouseX, int mouseY) {
        return mouseX >= x && mouseX <= x + width && mouseY >= y && mouseY <= y + height;
    }

    @Override
    public boolean onMouseEvent(MouseEvent event) {
        return false;
    }

    @Override
    public boolean onScrollEvent(ScrollEvent event) {
        return false;
    }

    @Override
    public boolean onKeyboardEvent(KeyboardEvent event) {
        return false;
    }

    @Override
    public Spacing getPadding() {
        return padding;
    }

    @Override
    public void setPadding(Object padding) {
        if (padding instanceof Spacing) {
            this.padding = (Spacing) padding;
        } else if (padding != null) {
            this.padding = Spacing.parse(padding);
        } else {
            this.padding = new Spacing();
        }
    }

    @Override
    public Spacing getMargin() {
        return margin;
    }

    @Override
    public void setMargin(Object margin) {
        if (margin instanceof Spacing) {
            this.margin = (Spacing) margin;
        } else if (margin != null) {
            this.margin = Spacing.parse(margin);
        } else {
            this.margin = new Spacing();
        }
    }

    /**
     * Get the content area X position (accounting for padding).
     * This is where child content should start being rendered/positioned.
     */
    public int getContentX() {
        return x + padding.getLeft();
    }

    /**
     * Get the content area Y position (accounting for padding).
     * This is where child content should start being rendered/positioned.
     */
    public int getContentY() {
        return y + padding.getTop();
    }

    /**
     * Get the content area width (accounting for padding).
     * This is the available width for child content.
     */
    public int getContentWidth() {
        return Math.max(0, width - padding.getLeft() - padding.getRight());
    }

    /**
     * Get the content area height (accounting for padding).
     * This is the available height for child content.
     */
    public int getContentHeight() {
        return Math.max(0, height - padding.getTop() - padding.getBottom());
    }

    /**
     * Get the total width occupied by this element including margins.
     */
    public int getTotalWidth() {
        return width + margin.getLeft() + margin.getRight();
    }

    /**
     * Get the total height occupied by this element including margins.
     */
    public int getTotalHeight() {
        return height + margin.getTop() + margin.getBottom();
    }

    @Override
    public abstract void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick);
}
