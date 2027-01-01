package tech.syren_dev.lib.slml.builder;

/**
 * Represents a bounding box with layout information, similar to HTML's DOMRect.
 * Contains both the content box and all box model layers (content, padding, margin).
 * 
 * Properties:
 * - x, y: Position of the margin box top-left corner
 * - width, height: Size of the margin box (includes margin, padding, and content)
 * - top, left, right, bottom: Edges of the margin box
 * - contentWidth, contentHeight: Size of content box (before padding)
 * - contentX, contentY: Position of content box top-left corner
 * - paddingWidth, paddingHeight: Size of padding box (content + padding)
 * - paddingX, paddingY: Position of padding box top-left corner
 */
public class BoundingBox {
    
    private final int x;
    private final int y;
    private final int width;
    private final int height;

    
    private final int paddingX;
    private final int paddingY;
    private final int paddingWidth;
    private final int paddingHeight;

    
    private final int contentX;
    private final int contentY;
    private final int contentWidth;
    private final int contentHeight;

    
    private final int top;
    private final int left;
    private final int right;
    private final int bottom;

    /**
     * Creates a new BoundingBox instance and initializes the internal state required for safe use by callers.
     * @param x the horizontal coordinate in pixels
     * @param y the vertical coordinate in pixels
     * @param width the width in pixels for the target region
     * @param height the height in pixels for the target region
     * @param padding the padding input used by this operation
     */
    public BoundingBox(int x, int y, int width, int height, Spacing padding) {
        this.x = x;
        this.y = y;
        this.width = width;
        this.height = height;
        this.top = y;
        this.left = x;
        this.right = x + width;
        this.bottom = y + height;

        
        this.paddingX = x + padding.getLeft();
        this.paddingY = y + padding.getTop();
        this.paddingWidth = Math.max(0, width - padding.getHorizontal());
        this.paddingHeight = Math.max(0, height - padding.getVertical());

        
        
        this.contentX = paddingX;
        this.contentY = paddingY;
        this.contentWidth = paddingWidth;
        this.contentHeight = paddingHeight;
    }

    /**
     * Creates a new BoundingBox instance and initializes the internal state required for safe use by callers.
     * @param x the horizontal coordinate in pixels
     * @param y the vertical coordinate in pixels
     * @param contentWidth the numeric content width value used during computation
     * @param contentHeight the numeric content height value used during computation
     * @param padding the padding input used by this operation
     * @param margin the margin input used by this operation
     */
    public BoundingBox(int x, int y, int contentWidth, int contentHeight, Spacing padding, Spacing margin) {
        
        this.x = x - margin.getLeft();
        this.y = y - margin.getTop();

        
        int paddingBoxWidth = contentWidth + padding.getHorizontal();
        int paddingBoxHeight = contentHeight + padding.getVertical();

        
        this.width = paddingBoxWidth + margin.getHorizontal();
        this.height = paddingBoxHeight + margin.getVertical();

        this.top = this.y;
        this.left = this.x;
        this.right = this.x + this.width;
        this.bottom = this.y + this.height;

        
        this.paddingX = this.x + margin.getLeft();
        this.paddingY = this.y + margin.getTop();
        this.paddingWidth = paddingBoxWidth;
        this.paddingHeight = paddingBoxHeight;

        
        this.contentX = this.paddingX + padding.getLeft();
        this.contentY = this.paddingY + padding.getTop();
        this.contentWidth = contentWidth;
        this.contentHeight = contentHeight;
    }

    

    /**
     * Returns the current x stored on this instance.
     * @return the current x value
     */
    public int getX() {
        return x;
    }

    /**
     * Returns the current y stored on this instance.
     * @return the current y value
     */
    public int getY() {
        return y;
    }

    /**
     * Returns the current width stored on this instance.
     * @return the current width value
     */
    public int getWidth() {
        return width;
    }

    /**
     * Returns the current height stored on this instance.
     * @return the current height value
     */
    public int getHeight() {
        return height;
    }

    /**
     * Returns the current top stored on this instance.
     * @return the current top value
     */
    public int getTop() {
        return top;
    }

    /**
     * Returns the current left stored on this instance.
     * @return the current left value
     */
    public int getLeft() {
        return left;
    }

    /**
     * Returns the current right stored on this instance.
     * @return the current right value
     */
    public int getRight() {
        return right;
    }

    /**
     * Returns the current bottom stored on this instance.
     * @return the current bottom value
     */
    public int getBottom() {
        return bottom;
    }

    

    /**
     * Returns the current padding x stored on this instance.
     * @return the current padding x value
     */
    public int getPaddingX() {
        return paddingX;
    }

    /**
     * Returns the current padding y stored on this instance.
     * @return the current padding y value
     */
    public int getPaddingY() {
        return paddingY;
    }

    /**
     * Returns the current padding width stored on this instance.
     * @return the current padding width value
     */
    public int getPaddingWidth() {
        return paddingWidth;
    }

    /**
     * Returns the current padding height stored on this instance.
     * @return the current padding height value
     */
    public int getPaddingHeight() {
        return paddingHeight;
    }

    

    /**
     * Returns the current content x stored on this instance.
     * @return the current content x value
     */
    public int getContentX() {
        return contentX;
    }

    /**
     * Returns the current content y stored on this instance.
     * @return the current content y value
     */
    public int getContentY() {
        return contentY;
    }

    /**
     * Returns the current content width stored on this instance.
     * @return the current content width value
     */
    public int getContentWidth() {
        return contentWidth;
    }

    /**
     * Returns the current content height stored on this instance.
     * @return the current content height value
     */
    public int getContentHeight() {
        return contentHeight;
    }

    

    /**
     * Computes and returns the contains operation for this instance.
     * @param px the numeric px value used during computation
     * @param py the numeric py value used during computation
     * @return true if the requested condition is met; otherwise, false
     */
    public boolean contains(int px, int py) {
        return px >= x && px <= right && py >= y && py <= bottom;
    }

    /**
     * Computes and returns the contains in content operation for this instance.
     * @param px the numeric px value used during computation
     * @param py the numeric py value used during computation
     * @return true if the requested condition is met; otherwise, false
     */
    public boolean containsInContent(int px, int py) {
        return px >= contentX && px <= (contentX + contentWidth) &&
               py >= contentY && py <= (contentY + contentHeight);
    }

    /**
     * Returns the current center x stored on this instance.
     * @return the current center x value
     */
    public int getCenterX() {
        return x + (width / 2);
    }

    /**
     * Returns the current center y stored on this instance.
     * @return the current center y value
     */
    public int getCenterY() {
        return y + (height / 2);
    }

    /**
     * Builds a readable representation of the current object state for logging and debugging.
     * @return a readable string describing the current object state
     */
    @Override
    public String toString() {
        return String.format(
            "BoundingBox{x=%d, y=%d, w=%d, h=%d, top=%d, left=%d, right=%d, bottom=%d, " +
            "contentX=%d, contentY=%d, contentW=%d, contentH=%d, " +
            "paddingX=%d, paddingY=%d, paddingW=%d, paddingH=%d}",
            x, y, width, height, top, left, right, bottom,
            contentX, contentY, contentWidth, contentHeight,
            paddingX, paddingY, paddingWidth, paddingHeight
        );
    }
}
