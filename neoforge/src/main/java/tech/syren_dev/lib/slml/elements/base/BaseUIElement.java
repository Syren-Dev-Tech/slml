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

    
    protected String id;

    
    protected Dimension x;
    protected Dimension y;
    protected Dimension width;
    protected Dimension height;

    
    protected int flexGrow;
    protected int flexShrink;
    protected String flexBasis;
    protected String alignSelf;

    
    protected String gridColumn;
    protected String gridRow;
    protected String justifySelf;

    
    protected Spacing padding;
    protected Spacing margin;

    
    protected RenderStyle renderStyle;

    protected BaseUIElement parent;
    protected List<BaseUIElement> children;

    
    protected LayoutCalculator layoutCalculator;
    protected BoundingBox cachedBoundingBox;
    protected boolean layoutDirty;
    protected String layoutDirtyReason = "initialization";

    /**
     * Creates a new BaseUIElement instance and initializes the internal state required for safe use by callers.
     * @param x the horizontal coordinate in pixels
     * @param y the vertical coordinate in pixels
     * @param width the width in pixels for the target region
     * @param height the height in pixels for the target region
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
     * Creates a new BaseUIElement instance and initializes the internal state required for safe use by callers.
     * @param x the horizontal coordinate in pixels
     * @param y the vertical coordinate in pixels
     * @param width the width in pixels for the target region
     * @param height the height in pixels for the target region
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

    /**
     * Updates the parent setting used by this instance in subsequent operations.
     * @param parent the parent input used by this operation
     */
    public void setParent(BaseUIElement parent) {
        this.parent = parent;
    }

    /**
     * Adds the provided value to this object and updates dependent state.
     * @param child the child input used by this operation
     * @return the computed result produced by this operation
     */
    public BaseUIElement addChild(BaseUIElement child) {
        this.children.add(child);
        child.setParent(this);
        markLayoutDirty("addChild");
        return child;
    }

    /**
     * Marks state as dirty so dependent layout or caches are recomputed later.
     * @param reason the string value representing reason
     */
    public void markLayoutDirty(String reason) {
        if (!this.layoutDirty) {
            this.layoutDirtyReason = reason;
            LOGGER.trace("markLayoutDirty [{}]: {}", getId() != null ? getId() : "(unnamed)", reason);
        }
        this.layoutDirty = true;
        this.cachedBoundingBox = null;
        
        if (this.parent != null) {
            this.parent.markLayoutDirty("parent-of-" + (getId() != null ? getId() : "unnamed"));
        }
    }

    /**
     * Marks state as dirty so dependent layout or caches are recomputed later.
     */
    public void markLayoutDirty() {
        markLayoutDirty("unspecified");
    }

    /**
     * Updates the layout calculator setting used by this instance in subsequent operations.
     * @param calculator the calculator input used by this operation
     */
    public void setLayoutCalculator(LayoutCalculator calculator) {
        this.layoutCalculator = calculator != null ? calculator : new LayoutCalculator();
        markLayoutDirty("setLayoutCalculator");
    }

    /**
     * Updates internal state based on the provided inputs and current configuration.
     */
    public void updateComputedDimensions() {
        
        
    }

    /**
     * Calculates a derived result using the provided values and existing state.
     * @param availableWidth the numeric available width value used during computation
     * @param availableHeight the numeric available height value used during computation
     * @return the computed result produced by this operation
     */
    public BoundingBox calculateBoundingBox(int availableWidth, int availableHeight) {
        if (layoutDirty || cachedBoundingBox == null) {
            cachedBoundingBox = layoutCalculator.calculateLayout(this, availableWidth, availableHeight);
            layoutDirty = false;
        }
        return cachedBoundingBox;
    }

    /**
     * Returns the current bounding box stored on this instance.
     * @return the current bounding box value
     */
    public BoundingBox getBoundingBox() {
        return cachedBoundingBox;
    }

    /**
     * Returns the current calculated x stored on this instance.
     * @return the current calculated x value
     */
    public int getCalculatedX() {
        return cachedBoundingBox != null ? cachedBoundingBox.getX() : getX();
    }

    /**
     * Returns the current calculated y stored on this instance.
     * @return the current calculated y value
     */
    public int getCalculatedY() {
        return cachedBoundingBox != null ? cachedBoundingBox.getY() : getY();
    }

    /**
     * Returns the current calculated width stored on this instance.
     * @return the current calculated width value
     */
    public int getCalculatedWidth() {
        return cachedBoundingBox != null ? cachedBoundingBox.getWidth() : getWidth();
    }

    /**
     * Returns the current calculated height stored on this instance.
     * @return the current calculated height value
     */
    public int getCalculatedHeight() {
        return cachedBoundingBox != null ? cachedBoundingBox.getHeight() : getHeight();
    }

    /**
     * Returns the current content width stored on this instance.
     * @return the current content width value
     */
    public int getContentWidth() {
        return cachedBoundingBox != null ? cachedBoundingBox.getContentWidth() : 0;
    }

    /**
     * Returns the current content height stored on this instance.
     * @return the current content height value
     */
    public int getContentHeight() {
        return cachedBoundingBox != null ? cachedBoundingBox.getContentHeight() : 0;
    }

    /**
     * Returns the current content x stored on this instance.
     * @return the current content x value
     */
    public int getContentX() {
        return cachedBoundingBox != null ? cachedBoundingBox.getContentX() : getX();
    }

    /**
     * Returns the current content y stored on this instance.
     * @return the current content y value
     */
    public int getContentY() {
        return cachedBoundingBox != null ? cachedBoundingBox.getContentY() : getY();
    }

    /**
     * Returns the current x dimension stored on this instance.
     * @return the current x dimension value
     */
    public Dimension getXDimension() {
        return x;
    }

    /**
     * Returns the current y dimension stored on this instance.
     * @return the current y dimension value
     */
    public Dimension getYDimension() {
        return y;
    }

    /**
     * Returns the current width dimension stored on this instance.
     * @return the current width dimension value
     */
    public Dimension getWidthDimension() {
        return width;
    }

    /**
     * Returns the current height dimension stored on this instance.
     * @return the current height dimension value
     */
    public Dimension getHeightDimension() {
        return height;
    }

    /**
     * Returns the current children stored on this instance.
     * @return the current children value
     */
    public List<BaseUIElement> getChildren() {
        return children;
    }

    /**
     * Returns the current x stored on this instance.
     * @return the current x value
     */
    @Override
    public int getX() {
        return x.getAbsoluteValue();
    }

    /**
     * Returns the current y stored on this instance.
     * @return the current y value
     */
    @Override
    public int getY() {
        return y.getAbsoluteValue();
    }

    /**
     * Returns the current width stored on this instance.
     * @return the current width value
     */
    @Override
    public int getWidth() {
        return width.getAbsoluteValue();
    }

    /**
     * Returns the current height stored on this instance.
     * @return the current height value
     */
    @Override
    public int getHeight() {
        return height.getAbsoluteValue();
    }

    /**
     * Returns the current id stored on this instance.
     * @return the current id value
     */
    @Override
    public String getId() {
        return id;
    }

    /**
     * Updates the id setting used by this instance in subsequent operations.
     * @param id the string value representing id
     */
    @Override
    public void setId(String id) {
        this.id = id;
    }

    /**
     * Returns the current event target id stored on this instance.
     * @return the current event target id value
     */
    @Override
    public String getEventTargetId() {
        return id != null ? id : "(unnamed)";
    }

    /**
     * Returns the current flex grow stored on this instance.
     * @return the current flex grow value
     */
    public int getFlexGrow() {
        return flexGrow;
    }

    /**
     * Updates the flex grow setting used by this instance in subsequent operations.
     * @param flexGrow the numeric flex grow value used during computation
     */
    public void setFlexGrow(int flexGrow) {
        this.flexGrow = Math.max(0, flexGrow);
        markLayoutDirty("setFlexGrow");
    }

    /**
     * Returns the current flex shrink stored on this instance.
     * @return the current flex shrink value
     */
    public int getFlexShrink() {
        return flexShrink;
    }

    /**
     * Updates the flex shrink setting used by this instance in subsequent operations.
     * @param flexShrink the numeric flex shrink value used during computation
     */
    public void setFlexShrink(int flexShrink) {
        this.flexShrink = Math.max(0, flexShrink);
        markLayoutDirty("setFlexShrink");
    }

    /**
     * Returns the current flex basis stored on this instance.
     * @return the current flex basis value
     */
    public String getFlexBasis() {
        return flexBasis;
    }

    /**
     * Updates the flex basis setting used by this instance in subsequent operations.
     * @param flexBasis the string value representing flex basis
     */
    public void setFlexBasis(String flexBasis) {
        this.flexBasis = flexBasis != null ? flexBasis : "auto";
        markLayoutDirty("setFlexBasis");
    }

    /**
     * Returns the current align self stored on this instance.
     * @return the current align self value
     */
    @Override
    public Constants.AlignSelfValue getAlignSelf() {
        return alignSelf != null ? Constants.AlignSelfValue.fromString(alignSelf) : null;
    }

    /**
     * Returns the current align self as string stored on this instance.
     * @return the current align self as string value
     */
    public String getAlignSelfAsString() {
        return alignSelf;
    }

    /**
     * Updates the align self setting used by this instance in subsequent operations.
     * @param alignSelf the string value representing align self
     */
    public void setAlignSelf(String alignSelf) {
        this.alignSelf = alignSelf;
        markLayoutDirty("setAlignSelf");
    }

    /**
     * Returns the current grid column stored on this instance.
     * @return the current grid column value
     */
    public String getGridColumn() {
        return gridColumn;
    }

    /**
     * Updates the grid column setting used by this instance in subsequent operations.
     * @param gridColumn the string value representing grid column
     */
    public void setGridColumn(String gridColumn) {
        this.gridColumn = gridColumn;
        markLayoutDirty("setGridColumn");
    }

    /**
     * Returns the current grid row stored on this instance.
     * @return the current grid row value
     */
    public String getGridRow() {
        return gridRow;
    }

    /**
     * Updates the grid row setting used by this instance in subsequent operations.
     * @param gridRow the string value representing grid row
     */
    public void setGridRow(String gridRow) {
        this.gridRow = gridRow;
        markLayoutDirty("setGridRow");
    }

    /**
     * Returns the current justify self stored on this instance.
     * @return the current justify self value
     */
    @Override
    public Constants.JustifySelfValue getJustifySelf() {
        return justifySelf != null ? Constants.JustifySelfValue.fromString(justifySelf) : null;
    }

    /**
     * Returns the current justify self as string stored on this instance.
     * @return the current justify self as string value
     */
    public String getJustifySelfAsString() {
        return justifySelf;
    }

    /**
     * Updates the justify self setting used by this instance in subsequent operations.
     * @param justifySelf the string value representing justify self
     */
    public void setJustifySelf(String justifySelf) {
        this.justifySelf = justifySelf;
        markLayoutDirty("setJustifySelf");
    }

    /**
     * Updates the align self setting used by this instance in subsequent operations.
     * @param alignSelf the align self input used by this operation
     */
    public void setAlignSelf(Constants.AlignSelfValue alignSelf) {
        this.alignSelf = alignSelf != null ? alignSelf.value : null;
        markLayoutDirty("setAlignSelf(enum)");
    }

    /**
     * Updates the justify self setting used by this instance in subsequent operations.
     * @param justifySelf the justify self input used by this operation
     */
    public void setJustifySelf(Constants.JustifySelfValue justifySelf) {
        this.justifySelf = justifySelf != null ? justifySelf.value : null;
        markLayoutDirty("setJustifySelf(enum)");
    }

    /**
     * Updates the position direct setting used by this instance in subsequent operations.
     * @param x the horizontal coordinate in pixels
     * @param y the vertical coordinate in pixels
     */
    protected void setPositionDirect(int x, int y) {
        this.x = Dimension.parse(x);
        this.y = Dimension.parse(y);
        
    }

    /**
     * Updates the position direct setting used by this instance in subsequent operations.
     * @param x the horizontal coordinate in pixels
     * @param y the vertical coordinate in pixels
     */
    protected void setPositionDirect(Dimension x, Dimension y) {
        this.x = x != null ? x : Dimension.parse(0);
        this.y = y != null ? y : Dimension.parse(0);
        
    }

    /**
     * Updates the position setting used by this instance in subsequent operations.
     * @param x the horizontal coordinate in pixels
     * @param y the vertical coordinate in pixels
     */
    @Override
    public void setPosition(int x, int y) {
        setPositionDirect(x, y);
        markLayoutDirty("setPosition");
    }

    /**
     * Updates the position setting used by this instance in subsequent operations.
     * @param x the horizontal coordinate in pixels
     * @param y the vertical coordinate in pixels
     */
    public void setPosition(Dimension x, Dimension y) {
        setPositionDirect(x, y);
        markLayoutDirty("setPosition(Dimension)");
    }

    /**
     * Updates the size setting used by this instance in subsequent operations.
     * @param width the width in pixels for the target region
     * @param height the height in pixels for the target region
     */
    @Override
    public void setSize(int width, int height) {
        this.width = Dimension.parse(width);
        this.height = Dimension.parse(height);
        markLayoutDirty("setSize");
    }

    /**
     * Updates the size setting used by this instance in subsequent operations.
     * @param width the width in pixels for the target region
     * @param height the height in pixels for the target region
     */
    public void setSize(Dimension width, Dimension height) {
        this.width = width != null ? width : Dimension.parse(0);
        this.height = height != null ? height : Dimension.parse(0);
        markLayoutDirty("setSize(Dimension)");
    }

    /**
     * Updates the x setting used by this instance in subsequent operations.
     * @param x the horizontal coordinate in pixels
     */
    @Override
    public void setX(int x) {
        this.x = Dimension.parse(x);
        markLayoutDirty("setX");
    }

    /**
     * Updates the y setting used by this instance in subsequent operations.
     * @param y the vertical coordinate in pixels
     */
    @Override
    public void setY(int y) {
        this.y = Dimension.parse(y);
        markLayoutDirty("setY");
    }

    /**
     * Updates the width setting used by this instance in subsequent operations.
     * @param width the width in pixels for the target region
     */
    @Override
    public void setWidth(int width) {
        this.width = Dimension.parse(width);
        markLayoutDirty("setWidth");
    }

    /**
     * Updates the height setting used by this instance in subsequent operations.
     * @param height the height in pixels for the target region
     */
    @Override
    public void setHeight(int height) {
        this.height = Dimension.parse(height);
        markLayoutDirty("setHeight");
    }

    /**
     * Checks whether mouse inside is currently enabled or satisfied.
     * @param mouseX the mouse X position in screen coordinates
     * @param mouseY the mouse Y position in screen coordinates
     * @return true if the requested condition is met; otherwise, false
     */
    @Override
    public boolean isMouseInside(int mouseX, int mouseY) {
        
        if (cachedBoundingBox != null) {
            return cachedBoundingBox.contains(mouseX, mouseY);
        }
        
        var x = this.x.getAbsoluteValue();
        var y = this.y.getAbsoluteValue();
        var width = this.width.getAbsoluteValue();
        var height = this.height.getAbsoluteValue();

        return mouseX >= x && mouseX <= x + width && mouseY >= y && mouseY <= y + height;
    }

    /**
     * Handles a lifecycle or input callback and performs associated state updates.
     * @param event the event payload containing input metadata and state
     * @return true if the requested condition is met; otherwise, false
     */
    @Override
    public boolean onMouseEvent(MouseEvent event) {
        return false;
    }

    /**
     * Handles a lifecycle or input callback and performs associated state updates.
     * @param event the event payload containing input metadata and state
     * @return true if the requested condition is met; otherwise, false
     */
    @Override
    public boolean onScrollEvent(ScrollEvent event) {
        return false;
    }

    /**
     * Handles a lifecycle or input callback and performs associated state updates.
     * @param event the event payload containing input metadata and state
     * @return true if the requested condition is met; otherwise, false
     */
    @Override
    public boolean onKeyboardEvent(KeyboardEvent event) {
        return false;
    }

    /**
     * Returns the current padding stored on this instance.
     * @return the current padding value
     */
    @Override
    public Spacing getPadding() {
        return padding;
    }

    /**
     * Updates the padding setting used by this instance in subsequent operations.
     * @param padding the padding input used by this operation
     */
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

    /**
     * Returns the current margin stored on this instance.
     * @return the current margin value
     */
    @Override
    public Spacing getMargin() {
        return margin;
    }

    /**
     * Updates the margin setting used by this instance in subsequent operations.
     * @param margin the margin input used by this operation
     */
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
     * Returns the current total width stored on this instance.
     * @return the current total width value
     */
    public int getTotalWidth() {
        return getWidth() + margin.getHorizontal();
    }

    /**
     * Returns the current total height stored on this instance.
     * @return the current total height value
     */
    public int getTotalHeight() {
        return getHeight() + margin.getVertical();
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
     * @param style the style input used by this operation
     */
    public void setRenderStyle(RenderStyle style) {
        this.renderStyle = style != null ? style : new RenderStyle();
    }

    /**
     * Renders this component using the current layout and rendering context.
     * @param graphics the rendering context used to issue draw commands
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

        
        if (style.hasBackgroundColor()) {
            int bgColor = style.getBackgroundColor();
            graphics.fill(x, y, x + width, y + height, bgColor);
        }

        
        if (style.hasBorderColor()) {
            int borderColor = style.getBorderColor();
            int borderWidth = style.getBorderWeight();
            if (borderWidth > 0) {
                for (int i = 0; i < borderWidth; i++) {
                    
                    graphics.fill(x + i, y + i, x + width - i, y + i + 1, borderColor);
                    
                    graphics.fill(x + i, y + height - i - 1, x + width - i, y + height - i, borderColor);
                    
                    graphics.fill(x + i, y + i, x + i + 1, y + height - i, borderColor);
                    
                    graphics.fill(x + width - i - 1, y + i, x + width - i, y + height - i, borderColor);
                }
            }
        }
    }
}
