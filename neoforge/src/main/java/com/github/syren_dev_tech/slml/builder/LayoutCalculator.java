package com.github.syren_dev_tech.slml.builder;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import com.github.syren_dev_tech.slml.elements.base.BaseUIElement;

/**
 * Responsible for calculating layout information for UI elements.
 * Performs a two-pass layout calculation:
 * 1. Intrinsic pass: Calculate natural size from children (bottom-up)
 * 2. Layout pass: Resolve percentages and calculate final positions (top-down)
 */
public class LayoutCalculator {

    private final Map<BaseUIElement, BoundingBox> layoutCache;
    private boolean isDirty;

    public LayoutCalculator() {
        this.layoutCache = new HashMap<>();
        this.isDirty = true;
    }

    /**
     * Mark the layout as dirty, requiring recalculation.
     * Call this whenever an element's properties change.
     */
    public void markDirty() {
        isDirty = true;
        layoutCache.clear();
    }

    /**
     * Calculate layout for the given element and all its descendants.
     * This performs both intrinsic sizing (bottom-up) and position calculation (top-down).
     * 
     * @param element The root element to calculate layout for
     * @param parentAvailableWidth Available width from parent (or screen width for root)
     * @param parentAvailableHeight Available height from parent (or screen height for root)
     * @return The calculated BoundingBox for this element
     */
    public BoundingBox calculateLayout(BaseUIElement element, int parentAvailableWidth, int parentAvailableHeight) {
        if (layoutCache.containsKey(element)) {
            return layoutCache.get(element);
        }

        // Step 1: Calculate intrinsic size (content size from children)
        int intrinsicWidth = calculateIntrinsicWidth(element);
        int intrinsicHeight = calculateIntrinsicHeight(element);

        // Step 2: Resolve element's own dimensions (accounting for percentages and auto)
        Dimension elementWidth = element.getWidthDimension();
        Dimension elementHeight = element.getHeightDimension();

        int resolvedWidth = resolveWidth(element, elementWidth, intrinsicWidth, parentAvailableWidth);
        int resolvedHeight = resolveHeight(element, elementHeight, intrinsicHeight, parentAvailableHeight);

        // Step 3: Resolve element's position (accounting for percentages)
        Dimension elementX = element.getXDimension();
        Dimension elementY = element.getYDimension();

        int resolvedX = resolvePosition(elementX, parentAvailableWidth);
        int resolvedY = resolvePosition(elementY, parentAvailableHeight);

        // Step 4: Apply calculated dimensions back to element
        element.setX(resolvedX);
        element.setY(resolvedY);
        element.setWidth(resolvedWidth);
        element.setHeight(resolvedHeight);

        // Step 5: Create the bounding box with margin and padding applied
        BoundingBox bbox = new BoundingBox(resolvedX, resolvedY, resolvedWidth, resolvedHeight, element.getPadding());

        // Step 5: Recursively calculate layout for children
        layoutChildren(element, bbox);

        // Cache the result
        layoutCache.put(element, bbox);
        return bbox;
    }

    /**
     * Calculate the intrinsic width (natural width based on content/children).
     * If the element has an explicit width, returns 0 (not auto-sized).
     * Otherwise, returns the sum of children widths + their margins.
     */
    private int calculateIntrinsicWidth(BaseUIElement element) {
        // If width is explicitly set and not auto, no intrinsic calculation needed
        Dimension widthDim = element.getWidthDimension();
        if (!widthDim.isAuto() && !widthDim.isPercentage()) {
            return 0;
        }

        List<BaseUIElement> children = element.getChildren();
        if (children.isEmpty()) {
            return 0;
        }

        // For simple flow, sum up all children widths
        // This is a basic implementation - more complex layouts (flex, grid) would override this
        int maxWidth = 0;
        for (BaseUIElement child : children) {
            int childWidth = calculateIntrinsicWidth(child);
            if (childWidth > maxWidth) {
                maxWidth = childWidth;
            }
        }

        return maxWidth + element.getPadding().getHorizontal();
    }

    /**
     * Calculate the intrinsic height (natural height based on content/children).
     * If the element has an explicit height, returns 0 (not auto-sized).
     * Otherwise, returns the sum of children heights + their margins.
     */
    private int calculateIntrinsicHeight(BaseUIElement element) {
        // If height is explicitly set and not auto, no intrinsic calculation needed
        Dimension heightDim = element.getHeightDimension();
        if (!heightDim.isAuto() && !heightDim.isPercentage()) {
            return 0;
        }

        List<BaseUIElement> children = element.getChildren();
        if (children.isEmpty()) {
            return 0;
        }

        // For simple vertical flow, sum up all children heights
        // This is a basic implementation - more complex layouts (flex, grid) would override this
        int totalHeight = 0;
        for (BaseUIElement child : children) {
            int childHeight = calculateIntrinsicHeight(child);
            totalHeight += childHeight;
        }

        return totalHeight + element.getPadding().getVertical();
    }

    /**
     * Resolve the width dimension for an element.
     * Handles auto, percentage, and absolute values.
     */
    private int resolveWidth(BaseUIElement element, Dimension widthDim, int intrinsicWidth, int parentAvailableWidth) {
        if (widthDim.isAuto()) {
            // Use intrinsic width from children
            return intrinsicWidth;
        } else if (widthDim.isPercentage()) {
            // Calculate percentage of parent
            int percentageWidth = widthDim.resolve(parentAvailableWidth);
            // If we have intrinsic content and it's larger, use that
            return Math.max(percentageWidth, intrinsicWidth);
        } else {
            // Absolute value
            return widthDim.getAbsoluteValue();
        }
    }

    /**
     * Resolve the height dimension for an element.
     * Handles auto, percentage, and absolute values.
     */
    private int resolveHeight(BaseUIElement element, Dimension heightDim, int intrinsicHeight, int parentAvailableHeight) {
        if (heightDim.isAuto()) {
            // Use intrinsic height from children
            return intrinsicHeight;
        } else if (heightDim.isPercentage()) {
            // Calculate percentage of parent
            int percentageHeight = heightDim.resolve(parentAvailableHeight);
            // If we have intrinsic content and it's larger, use that
            return Math.max(percentageHeight, intrinsicHeight);
        } else {
            // Absolute value
            return heightDim.getAbsoluteValue();
        }
    }

    /**
     * Resolve a position dimension (x or y).
     * Handles percentage and absolute values.
     */
    private int resolvePosition(Dimension posDim, int parentAvailableSize) {
        if (posDim.isPercentage()) {
            return posDim.resolve(parentAvailableSize);
        } else {
            return posDim.getAbsoluteValue();
        }
    }

    /**
     * Calculate layout for all children of the given element.
     */
    private void layoutChildren(BaseUIElement parent, BoundingBox parentBox) {
        int contentWidth = parentBox.getContentWidth();
        int contentHeight = parentBox.getContentHeight();
        int contentX = parentBox.getContentX();
        int contentY = parentBox.getContentY();

        int currentY = contentY;

        List<BaseUIElement> children = parent.getChildren();
        for (BaseUIElement child : children) {
            // Calculate child layout within parent's content box
            BoundingBox childBox = calculateLayout(child, contentWidth, contentHeight);
            
            // Position child relative to parent if not explicitly positioned
            Dimension childX = child.getXDimension();
            if (childX.getAbsoluteValue() == 0 && !childX.isPercentage()) {
                // Child position not set, use flow layout (stack vertically)
                child.setPosition(contentX, currentY);
                currentY += childBox.getHeight();
            }
        }
    }

    /**
     * Get the cached bounding box for an element (after layout calculation).
     */
    public BoundingBox getLayout(BaseUIElement element) {
        return layoutCache.get(element);
    }

    /**
     * Clear the layout cache.
     */
    public void clear() {
        layoutCache.clear();
    }
}
