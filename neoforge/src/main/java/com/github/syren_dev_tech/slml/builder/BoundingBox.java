package com.github.syren_dev_tech.slml.builder;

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
    // Margin box (outermost)
    private final int x;
    private final int y;
    private final int width;
    private final int height;

    // Padding box (margin + padding)
    private final int paddingX;
    private final int paddingY;
    private final int paddingWidth;
    private final int paddingHeight;

    // Content box (innermost)
    private final int contentX;
    private final int contentY;
    private final int contentWidth;
    private final int contentHeight;

    // Box edges
    private final int top;
    private final int left;
    private final int right;
    private final int bottom;

    /**
     * Create a bounding box with margin box values.
     * This is the main constructor - all other measurements are derived from box model.
     * 
     * @param x X position of margin box
     * @param y Y position of margin box
     * @param width Width of margin box
     * @param height Height of margin box
     * @param padding Padding values (applied inside margin box)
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

        // Calculate padding box
        this.paddingX = x + padding.getLeft();
        this.paddingY = y + padding.getTop();
        this.paddingWidth = Math.max(0, width - padding.getHorizontal());
        this.paddingHeight = Math.max(0, height - padding.getVertical());

        // Content box is same as padding box in this calculation
        // (The padding box size equals content size for layout purposes)
        this.contentX = paddingX;
        this.contentY = paddingY;
        this.contentWidth = paddingWidth;
        this.contentHeight = paddingHeight;
    }

    /**
     * Create a bounding box with explicit content dimensions.
     * Useful when you know the content size and need to build up the box model.
     * 
     * @param x X position of margin box
     * @param y Y position of margin box
     * @param contentWidth Width of content
     * @param contentHeight Height of content
     * @param padding Padding values
     * @param margin Margin values (affects margin box position and size)
     */
    public BoundingBox(int x, int y, int contentWidth, int contentHeight, Spacing padding, Spacing margin) {
        // Adjust position for margin
        this.x = x - margin.getLeft();
        this.y = y - margin.getTop();

        // Content size + padding = padding box size
        int paddingBoxWidth = contentWidth + padding.getHorizontal();
        int paddingBoxHeight = contentHeight + padding.getVertical();

        // Padding box + margin = margin box size
        this.width = paddingBoxWidth + margin.getHorizontal();
        this.height = paddingBoxHeight + margin.getVertical();

        this.top = this.y;
        this.left = this.x;
        this.right = this.x + this.width;
        this.bottom = this.y + this.height;

        // Padding box
        this.paddingX = this.x + margin.getLeft();
        this.paddingY = this.y + margin.getTop();
        this.paddingWidth = paddingBoxWidth;
        this.paddingHeight = paddingBoxHeight;

        // Content box
        this.contentX = this.paddingX + padding.getLeft();
        this.contentY = this.paddingY + padding.getTop();
        this.contentWidth = contentWidth;
        this.contentHeight = contentHeight;
    }

    // ==================== Margin Box (outermost) ====================

    /**
     * Get X position of the margin box (top-left corner).
     */
    public int getX() {
        return x;
    }

    /**
     * Get Y position of the margin box (top-left corner).
     */
    public int getY() {
        return y;
    }

    /**
     * Get width of the margin box (includes margin, padding, and content).
     */
    public int getWidth() {
        return width;
    }

    /**
     * Get height of the margin box (includes margin, padding, and content).
     */
    public int getHeight() {
        return height;
    }

    /**
     * Get the top edge of the margin box.
     */
    public int getTop() {
        return top;
    }

    /**
     * Get the left edge of the margin box.
     */
    public int getLeft() {
        return left;
    }

    /**
     * Get the right edge of the margin box.
     */
    public int getRight() {
        return right;
    }

    /**
     * Get the bottom edge of the margin box.
     */
    public int getBottom() {
        return bottom;
    }

    // ==================== Padding Box ====================

    /**
     * Get X position of the padding box (top-left corner).
     */
    public int getPaddingX() {
        return paddingX;
    }

    /**
     * Get Y position of the padding box (top-left corner).
     */
    public int getPaddingY() {
        return paddingY;
    }

    /**
     * Get width of the padding box (content + padding, excludes margin).
     */
    public int getPaddingWidth() {
        return paddingWidth;
    }

    /**
     * Get height of the padding box (content + padding, excludes margin).
     */
    public int getPaddingHeight() {
        return paddingHeight;
    }

    // ==================== Content Box ====================

    /**
     * Get X position of the content box (top-left corner).
     */
    public int getContentX() {
        return contentX;
    }

    /**
     * Get Y position of the content box (top-left corner).
     */
    public int getContentY() {
        return contentY;
    }

    /**
     * Get width of the content box (excludes padding and margin).
     */
    public int getContentWidth() {
        return contentWidth;
    }

    /**
     * Get height of the content box (excludes padding and margin).
     */
    public int getContentHeight() {
        return contentHeight;
    }

    // ==================== Utility Methods ====================

    /**
     * Check if a point is inside this bounding box (margin box).
     */
    public boolean contains(int px, int py) {
        return px >= x && px <= right && py >= y && py <= bottom;
    }

    /**
     * Check if a point is inside the content box.
     */
    public boolean containsInContent(int px, int py) {
        return px >= contentX && px <= (contentX + contentWidth) &&
               py >= contentY && py <= (contentY + contentHeight);
    }

    /**
     * Get the center X coordinate.
     */
    public int getCenterX() {
        return x + (width / 2);
    }

    /**
     * Get the center Y coordinate.
     */
    public int getCenterY() {
        return y + (height / 2);
    }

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
