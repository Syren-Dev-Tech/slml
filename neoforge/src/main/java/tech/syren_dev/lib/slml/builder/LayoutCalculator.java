package tech.syren_dev.lib.slml.builder;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import tech.syren_dev.lib.slml.elements.base.BaseUIElement;

/**
 * Responsible for calculating layout information for UI elements. Performs a two-pass layout calculation: 1. Intrinsic pass: Calculate natural size from children (bottom-up) 2. Layout pass: Resolve percentages and calculate final positions (top-down)
 */
public class LayoutCalculator {

    private final Map<BaseUIElement, BoundingBox> layoutCache;

    /**
     * Creates a new LayoutCalculator instance and initializes the internal state required for safe use by callers.
     */
    public LayoutCalculator() {
        this.layoutCache = new HashMap<>();
    }

    /**
     * Marks state as dirty so dependent layout or caches are recomputed later.
     */
    public void markDirty() {
        layoutCache.clear();
    }

    /**
     * Calculates a derived result using the provided values and existing state.
     * @param element the element input used by this operation
     * @param parentAvailableWidth the numeric parent available width value used during computation
     * @param parentAvailableHeight the numeric parent available height value used during computation
     * @return the computed result produced by this operation
     */
    public BoundingBox calculateLayout(BaseUIElement element, int parentAvailableWidth, int parentAvailableHeight) {
        if (layoutCache.containsKey(element)) {
            return layoutCache.get(element);
        }

        
        int intrinsicWidth = calculateIntrinsicWidth(element);
        int intrinsicHeight = calculateIntrinsicHeight(element);

        
        Dimension elementWidth = element.getWidthDimension();
        Dimension elementHeight = element.getHeightDimension();

        int resolvedWidth = resolveWidth(element, elementWidth, intrinsicWidth, parentAvailableWidth);
        int resolvedHeight = resolveHeight(element, elementHeight, intrinsicHeight, parentAvailableHeight);

        
        Dimension elementX = element.getXDimension();
        Dimension elementY = element.getYDimension();

        int resolvedX = resolvePosition(elementX, parentAvailableWidth);
        int resolvedY = resolvePosition(elementY, parentAvailableHeight);

        
        element.setX(resolvedX);
        element.setY(resolvedY);
        element.setWidth(resolvedWidth);
        element.setHeight(resolvedHeight);

        
        BoundingBox bbox = new BoundingBox(resolvedX, resolvedY, resolvedWidth, resolvedHeight, element.getPadding());

        
        layoutChildren(element, bbox);

        
        layoutCache.put(element, bbox);
        return bbox;
    }

    /**
     * Calculates a derived result using the provided values and existing state.
     * @param element the element input used by this operation
     * @return the computed result produced by this operation
     */
    private int calculateIntrinsicWidth(BaseUIElement element) {
        
        Dimension widthDim = element.getWidthDimension();
        if (!widthDim.isAuto() && !widthDim.isPercentage()) {
            return 0;
        }

        List<BaseUIElement> children = element.getChildren();
        if (children.isEmpty()) {
            return 0;
        }

        
        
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
     * Calculates a derived result using the provided values and existing state.
     * @param element the element input used by this operation
     * @return the computed result produced by this operation
     */
    private int calculateIntrinsicHeight(BaseUIElement element) {
        
        Dimension heightDim = element.getHeightDimension();
        if (!heightDim.isAuto() && !heightDim.isPercentage()) {
            return 0;
        }

        List<BaseUIElement> children = element.getChildren();
        if (children.isEmpty()) {
            return 0;
        }

        
        
        int totalHeight = 0;
        for (BaseUIElement child : children) {
            int childHeight = calculateIntrinsicHeight(child);
            totalHeight += childHeight;
        }

        return totalHeight + element.getPadding().getVertical();
    }

    /**
     * Resolves and returns a computed value from runtime context.
     * @param element the element input used by this operation
     * @param widthDim the width dim input used by this operation
     * @param intrinsicWidth the numeric intrinsic width value used during computation
     * @param parentAvailableWidth the numeric parent available width value used during computation
     * @return the computed result produced by this operation
     */
    private int resolveWidth(BaseUIElement element, Dimension widthDim, int intrinsicWidth, int parentAvailableWidth) {
        if (widthDim.isAuto()) {
            
            return intrinsicWidth;
        } else if (widthDim.isPercentage()) {
            
            int percentageWidth = widthDim.resolve(parentAvailableWidth);
            
            return Math.max(percentageWidth, intrinsicWidth);
        } else {
            
            return widthDim.getAbsoluteValue();
        }
    }

    /**
     * Resolves and returns a computed value from runtime context.
     * @param element the element input used by this operation
     * @param heightDim the height dim input used by this operation
     * @param intrinsicHeight the numeric intrinsic height value used during computation
     * @param parentAvailableHeight the numeric parent available height value used during computation
     * @return the computed result produced by this operation
     */
    private int resolveHeight(BaseUIElement element, Dimension heightDim, int intrinsicHeight, int parentAvailableHeight) {
        if (heightDim.isAuto()) {
            
            return intrinsicHeight;
        } else if (heightDim.isPercentage()) {
            
            int percentageHeight = heightDim.resolve(parentAvailableHeight);
            
            return Math.max(percentageHeight, intrinsicHeight);
        } else {
            
            return heightDim.getAbsoluteValue();
        }
    }

    /**
     * Resolves and returns a computed value from runtime context.
     * @param posDim the pos dim input used by this operation
     * @param parentAvailableSize the numeric parent available size value used during computation
     * @return the computed result produced by this operation
     */
    private int resolvePosition(Dimension posDim, int parentAvailableSize) {
        if (posDim.isPercentage()) {
            return posDim.resolve(parentAvailableSize);
        } else {
            return posDim.getAbsoluteValue();
        }
    }

    /**
     * Performs the layout children operation for this instance.
     * @param parent the parent input used by this operation
     * @param parentBox the parent box input used by this operation
     */
    private void layoutChildren(BaseUIElement parent, BoundingBox parentBox) {
        int contentWidth = parentBox.getContentWidth();
        int contentHeight = parentBox.getContentHeight();
        int contentX = parentBox.getContentX();
        int contentY = parentBox.getContentY();

        int currentY = contentY;

        List<BaseUIElement> children = parent.getChildren();
        for (BaseUIElement child : children) {
            
            BoundingBox childBox = calculateLayout(child, contentWidth, contentHeight);

            
            Dimension childX = child.getXDimension();
            if (childX.getAbsoluteValue() == 0 && !childX.isPercentage()) {
                
                child.setPosition(contentX, currentY);
                currentY += childBox.getHeight();
            }
        }
    }

    /**
     * Returns the current layout stored on this instance.
     * @param element the element input used by this operation
     * @return the current layout value
     */
    public BoundingBox getLayout(BaseUIElement element) {
        return layoutCache.get(element);
    }

    /**
     * Clears the current state and resets any cached values tied to it.
     */
    public void clear() {
        layoutCache.clear();
    }
}
