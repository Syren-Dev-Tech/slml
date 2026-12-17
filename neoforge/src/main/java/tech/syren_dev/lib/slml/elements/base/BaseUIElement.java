package tech.syren_dev.lib.slml.elements.base;

import java.util.ArrayList;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import net.minecraft.client.gui.GuiGraphics;
import tech.syren_dev.lib.slml.builder.Dimension;
import tech.syren_dev.lib.slml.builder.Spacing;
import tech.syren_dev.lib.slml.builder.BoundingBox;
import tech.syren_dev.lib.slml.builder.LayoutCalculator;
import tech.syren_dev.lib.slml.builder.RenderStyle;
import tech.syren_dev.lib.slml.builder.events.*;
import tech.syren_dev.lib.slml.helpers.Constants;

/**
 * Abstract base class for UI elements with common positioning and sizing. Supports both absolute (pixel) and percentage-based dimensions.
 * Implements a complete box model with padding, margin, and automatic layout calculation.
 */
public abstract class BaseUIElement implements UIElement, UIEventTarget {

    private static final Logger LOGGER = LoggerFactory.getLogger("SLML:BaseUIElement");

    // Unique identifier for this element
    protected String id;

    // Stored dimensions (can be absolute or percentage)
    protected Dimension x;
    protected Dimension y;
    protected Dimension width;
    protected Dimension height;

    // Flex layout properties
    protected int flexGrow;
    protected int flexShrink;
    protected String flexBasis;
    protected String alignSelf;

    // Grid layout properties
    protected String gridColumn;
    protected String gridRow;
    protected String justifySelf;

    // Spacing properties
    protected Spacing padding;
    protected Spacing margin;

    // Render style
    protected RenderStyle renderStyle;

    protected BaseUIElement parent;
    protected List<BaseUIElement> children;

    // Layout calculation
    protected LayoutCalculator layoutCalculator;
    protected BoundingBox cachedBoundingBox;
    protected boolean layoutDirty;
    protected String layoutDirtyReason = "initialization";

    /**
     * Constructor with absolute pixel values.
     */
    protected BaseUIElement(int x, int y, int width, int height) {
        this.x = Dimension.parse(x);
        this.y = Dimension.parse(y);
        this.width = Dimension.parse(width);
        this.height = Dimension.parse(height);
        this.flexGrow = 0;
        this.flexShrink = 1;
        this.flexBasis = "auto";
        this.alignSelf = null;
        this.gridColumn = null;
        this.gridRow = null;
        this.justifySelf = null;
        this.padding = new Spacing();
        this.margin = new Spacing();
        this.renderStyle = new RenderStyle();
        this.id = null;
        this.parent = null;
        this.children = new ArrayList<>();
        this.layoutCalculator = new LayoutCalculator();
        this.cachedBoundingBox = null;
        this.layoutDirty = true;
    }

    /**
     * Constructor with Dimension objects (allowing percentages).
     */
    protected BaseUIElement(Dimension x, Dimension y, Dimension width, Dimension height) {
        this.x = x != null ? x : Dimension.parse(0);
        this.y = y != null ? y : Dimension.parse(0);
        this.width = width != null ? width : Dimension.parse(0);
        this.height = height != null ? height : Dimension.parse(0);
        this.flexGrow = 0;
        this.flexShrink = 1;
        this.flexBasis = "auto";
        this.alignSelf = null;
        this.gridColumn = null;
        this.gridRow = null;
        this.justifySelf = null;
        this.padding = new Spacing();
        this.margin = new Spacing();
        this.renderStyle = new RenderStyle();
        this.id = null;
        this.parent = null;
        this.children = new ArrayList<>();
        this.layoutCalculator = new LayoutCalculator();
        this.cachedBoundingBox = null;
        this.layoutDirty = true;
    }

    public void setParent(BaseUIElement parent) {
        this.parent = parent;
    }

    public BaseUIElement addChild(BaseUIElement child) {
        this.children.add(child);
        child.setParent(this);
        markLayoutDirty("addChild");
        return child;
    }

    /**
     * Mark the layout as dirty, requiring recalculation.
     * This should be called whenever any property that affects layout changes.
     * @param reason The reason why layout is being marked dirty (for debugging)
     */
    public void markLayoutDirty(String reason) {
        if (!this.layoutDirty) {
            this.layoutDirtyReason = reason;
            LOGGER.trace("markLayoutDirty [{}]: {}", getId() != null ? getId() : "(unnamed)", reason);
        }
        this.layoutDirty = true;
        this.cachedBoundingBox = null;
        // Propagate up the tree
        if (this.parent != null) {
            this.parent.markLayoutDirty("parent-of-" + (getId() != null ? getId() : "unnamed"));
        }
    }

    /**
     * Mark the layout as dirty, requiring recalculation (default reason).
     * This should be called whenever any property that affects layout changes.
     */
    public void markLayoutDirty() {
        markLayoutDirty("unspecified");
    }

    /**
     * Set a custom layout calculator for this element.
     * Use this to implement custom layout algorithms (flex, grid, etc.).
     */
    public void setLayoutCalculator(LayoutCalculator calculator) {
        this.layoutCalculator = calculator != null ? calculator : new LayoutCalculator();
        markLayoutDirty("setLayoutCalculator");
    }

    /**
     * Update computed dimensions for this element based on its content.
     * This method is called before rendering and can be overridden by subclasses
     * to calculate dimensions based on content (e.g., text width for TextElement).
     * Default implementation does nothing - subclasses should override as needed.
     */
    public void updateComputedDimensions() {
        // Default implementation: no-op
        // Subclasses like TextElement, ButtonElement, etc. override this to compute dimensions
    }

    /**
     * Calculate or retrieve the cached bounding box for this element.
     * The bounding box includes all layout information: positions, sizes, padding, margin.
     * 
     * @param availableWidth The available width from parent (or screen width for root)
     * @param availableHeight The available height from parent (or screen height for root)
     * @return The calculated BoundingBox
     */
    public BoundingBox calculateBoundingBox(int availableWidth, int availableHeight) {
        if (layoutDirty || cachedBoundingBox == null) {
            cachedBoundingBox = layoutCalculator.calculateLayout(this, availableWidth, availableHeight);
            layoutDirty = false;
        }
        return cachedBoundingBox;
    }

    /**
     * Get the calculated bounding box (without recalculation).
     * Returns null if layout has not been calculated yet.
     */
    public BoundingBox getBoundingBox() {
        return cachedBoundingBox;
    }

    /**
     * Get the calculated X position (margin box).
     * This includes margin and is the true screen position.
     * Requires prior call to calculateBoundingBox().
     */
    public int getCalculatedX() {
        return cachedBoundingBox != null ? cachedBoundingBox.getX() : getX();
    }

    /**
     * Get the calculated Y position (margin box).
     * This includes margin and is the true screen position.
     * Requires prior call to calculateBoundingBox().
     */
    public int getCalculatedY() {
        return cachedBoundingBox != null ? cachedBoundingBox.getY() : getY();
    }

    /**
     * Get the calculated width (margin box).
     * This includes margin, padding, and content.
     * Requires prior call to calculateBoundingBox().
     */
    public int getCalculatedWidth() {
        return cachedBoundingBox != null ? cachedBoundingBox.getWidth() : getWidth();
    }

    /**
     * Get the calculated height (margin box).
     * This includes margin, padding, and content.
     * Requires prior call to calculateBoundingBox().
     */
    public int getCalculatedHeight() {
        return cachedBoundingBox != null ? cachedBoundingBox.getHeight() : getHeight();
    }

    /**
     * Get the calculated content width (excluding padding and margin).
     * Requires prior call to calculateBoundingBox().
     */
    public int getContentWidth() {
        return cachedBoundingBox != null ? cachedBoundingBox.getContentWidth() : 0;
    }

    /**
     * Get the calculated content height (excluding padding and margin).
     * Requires prior call to calculateBoundingBox().
     */
    public int getContentHeight() {
        return cachedBoundingBox != null ? cachedBoundingBox.getContentHeight() : 0;
    }

    /**
     * Get the calculated content X position.
     * This is where the actual content starts (after margin and padding).
     * Requires prior call to calculateBoundingBox().
     */
    public int getContentX() {
        return cachedBoundingBox != null ? cachedBoundingBox.getContentX() : getX();
    }

    /**
     * Get the calculated content Y position.
     * This is where the actual content starts (after margin and padding).
     * Requires prior call to calculateBoundingBox().
     */
    public int getContentY() {
        return cachedBoundingBox != null ? cachedBoundingBox.getContentY() : getY();
    }

    /**
     * Get the stored X dimension (may be absolute, percentage, or auto).
     * This is for internal layout calculation use.
     * @return The X dimension object
     */
    public Dimension getXDimension() {
        return x;
    }

    /**
     * Get the stored Y dimension (may be absolute, percentage, or auto).
     * This is for internal layout calculation use.
     * @return The Y dimension object
     */
    public Dimension getYDimension() {
        return y;
    }

    /**
     * Get the stored width dimension (may be absolute, percentage, or auto).
     * This is for internal layout calculation use.
     * @return The width dimension object
     */
    public Dimension getWidthDimension() {
        return width;
    }

    /**
     * Get the stored height dimension (may be absolute, percentage, or auto).
     * This is for internal layout calculation use.
     * @return The height dimension object
     */
    public Dimension getHeightDimension() {
        return height;
    }

    /**
     * Get the list of children.
     * This is for internal layout calculation use.
     * @return The list of child elements
     */
    public List<BaseUIElement> getChildren() {
        return children;
    }

    @Override
    public int getX() {
        return x.getAbsoluteValue();
    }

    @Override
    public int getY() {
        return y.getAbsoluteValue();
    }

    @Override
    public int getWidth() {
        return width.getAbsoluteValue();
    }

    @Override
    public int getHeight() {
        return height.getAbsoluteValue();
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
        markLayoutDirty("setFlexGrow");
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
        markLayoutDirty("setFlexShrink");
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
        markLayoutDirty("setFlexBasis");
    }

    @Override
    public Constants.AlignSelfValue getAlignSelf() {
        return alignSelf != null ? Constants.AlignSelfValue.fromString(alignSelf) : null;
    }

    /**
     * Get the align-self alignment as a string value.
     */
    public String getAlignSelfAsString() {
        return alignSelf;
    }

    /**
     * Set the align-self alignment for this element.
     */
    public void setAlignSelf(String alignSelf) {
        this.alignSelf = alignSelf;
        markLayoutDirty("setAlignSelf");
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
        markLayoutDirty("setGridColumn");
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
        markLayoutDirty("setGridRow");
    }

    @Override
    public Constants.JustifySelfValue getJustifySelf() {
        return justifySelf != null ? Constants.JustifySelfValue.fromString(justifySelf) : null;
    }

    /**
     * Get the justify-self alignment as a string value.
     */
    public String getJustifySelfAsString() {
        return justifySelf;
    }

    /**
     * Set the justify-self alignment for this element.
     */
    public void setJustifySelf(String justifySelf) {
        this.justifySelf = justifySelf;
        markLayoutDirty("setJustifySelf");
    }

    /**
     * Set the align-self alignment using an enum for type safety.
     */
    public void setAlignSelf(Constants.AlignSelfValue alignSelf) {
        this.alignSelf = alignSelf != null ? alignSelf.value : null;
        markLayoutDirty("setAlignSelf(enum)");
    }

    /**
     * Set the justify-self alignment using an enum for type safety.
     */
    public void setJustifySelf(Constants.JustifySelfValue justifySelf) {
        this.justifySelf = justifySelf != null ? justifySelf.value : null;
        markLayoutDirty("setJustifySelf(enum)");
    }

    /**
     * Set position directly without marking layout dirty.
     * Used for temporary render adjustments that don't affect layout.
     */
    protected void setPositionDirect(int x, int y) {
        this.x = Dimension.parse(x);
        this.y = Dimension.parse(y);
        // Do NOT call markLayoutDirty() - this is a temporary render adjustment
    }

    /**
     * Set position directly without marking layout dirty.
     * Used for temporary render adjustments that don't affect layout.
     */
    protected void setPositionDirect(Dimension x, Dimension y) {
        this.x = x != null ? x : Dimension.parse(0);
        this.y = y != null ? y : Dimension.parse(0);
        // Do NOT call markLayoutDirty() - this is a temporary render adjustment
    }

    @Override
    public void setPosition(int x, int y) {
        setPositionDirect(x, y);
        markLayoutDirty("setPosition");
    }

    /**
     * Set position using Dimension objects (allowing percentages).
     */
    public void setPosition(Dimension x, Dimension y) {
        setPositionDirect(x, y);
        markLayoutDirty("setPosition(Dimension)");
    }

    @Override
    public void setSize(int width, int height) {
        this.width = Dimension.parse(width);
        this.height = Dimension.parse(height);
        markLayoutDirty("setSize");
    }

    /**
     * Set size using Dimension objects (allowing percentages).
     */
    public void setSize(Dimension width, Dimension height) {
        this.width = width != null ? width : Dimension.parse(0);
        this.height = height != null ? height : Dimension.parse(0);
        markLayoutDirty("setSize(Dimension)");
    }

    /**
     * Set X position directly (bypassing dimension system).
     */
    @Override
    public void setX(int x) {
        this.x = Dimension.parse(x);
        markLayoutDirty("setX");
    }

    /**
     * Set Y position directly (bypassing dimension system).
     */
    @Override
    public void setY(int y) {
        this.y = Dimension.parse(y);
        markLayoutDirty("setY");
    }

    /**
     * Set width directly (bypassing dimension system).
     */
    @Override
    public void setWidth(int width) {
        this.width = Dimension.parse(width);
        markLayoutDirty("setWidth");
    }

    /**
     * Set height directly (bypassing dimension system).
     */
    @Override
    public void setHeight(int height) {
        this.height = Dimension.parse(height);
        markLayoutDirty("setHeight");
    }

    @Override
    public boolean isMouseInside(int mouseX, int mouseY) {
        // Use calculated bounding box if available, otherwise fall back to stored values
        if (cachedBoundingBox != null) {
            return cachedBoundingBox.contains(mouseX, mouseY);
        }
        
        var x = this.x.getAbsoluteValue();
        var y = this.y.getAbsoluteValue();
        var width = this.width.getAbsoluteValue();
        var height = this.height.getAbsoluteValue();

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
        if (padding instanceof Spacing spacing) {
            this.padding = spacing;
        } else if (padding != null) {
            this.padding = Spacing.parse(padding);
        } else {
            this.padding = new Spacing();
        }
        markLayoutDirty("setPadding");
    }

    @Override
    public Spacing getMargin() {
        return margin;
    }

    @Override
    public void setMargin(Object margin) {
        if (margin instanceof Spacing spacing) {
            this.margin = spacing;
        } else if (margin != null) {
            this.margin = Spacing.parse(margin);
        } else {
            this.margin = new Spacing();
        }
        markLayoutDirty("setMargin");
    }

    /**
     * Get the total width including margins.
     * Useful for layout calculations that need to account for margin spacing.
     */
    public int getTotalWidth() {
        return getWidth() + margin.getHorizontal();
    }

    /**
     * Get the total height including margins.
     * Useful for layout calculations that need to account for margin spacing.
     */
    public int getTotalHeight() {
        return getHeight() + margin.getVertical();
    }

    /**
     * Get the render style for this element (colors, borders).
     *
     * @return The RenderStyle object
     */
    public RenderStyle getRenderStyle() {
        return renderStyle;
    }

    /**
     * Set the render style for this element.
     *
     * @param style The RenderStyle object to set
     */
    public void setRenderStyle(RenderStyle style) {
        this.renderStyle = style != null ? style : new RenderStyle();
    }

    /**
     * Render the background and border for this element.
     *
     * @param graphics The GuiGraphics used for rendering
     */
    protected void renderBackgroundAndBorder(GuiGraphics graphics) {
        RenderStyle style = getRenderStyle();
        if (style == null || (!style.hasBackgroundColor() && !style.hasBorderColor())) {
            return;
        }

        int x = getX();
        int y = getY();
        int width = getWidth();
        int height = getHeight();

        // Draw background
        if (style.hasBackgroundColor()) {
            int bgColor = style.getBackgroundColor();
            graphics.fill(x, y, x + width, y + height, bgColor);
        }

        // Draw border
        if (style.hasBorderColor()) {
            int borderColor = style.getBorderColor();
            int borderWidth = style.getBorderWeight();
            if (borderWidth > 0) {
                for (int i = 0; i < borderWidth; i++) {
                    // Top
                    graphics.fill(x + i, y + i, x + width - i, y + i + 1, borderColor);
                    // Bottom
                    graphics.fill(x + i, y + height - i - 1, x + width - i, y + height - i, borderColor);
                    // Left
                    graphics.fill(x + i, y + i, x + i + 1, y + height - i, borderColor);
                    // Right
                    graphics.fill(x + width - i - 1, y + i, x + width - i, y + height - i, borderColor);
                }
            }
        }
    }
}
