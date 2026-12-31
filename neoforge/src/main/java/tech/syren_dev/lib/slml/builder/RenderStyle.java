package tech.syren_dev.lib.slml.builder;

import tech.syren_dev.lib.slml.helpers.Constants;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Configuration for element rendering (colors, borders).
 */
public class RenderStyle {
    private static final Logger LOGGER = LoggerFactory.getLogger("SLML:RenderStyle");

    private String originalStyleString; // Store original for re-parsing with placeholders
    private Integer backgroundColor;

    private Integer borderColor;
    private Integer borderWeight;
    private Integer textColor;
    private Integer minWidth;
    private Integer minHeight;

    private Shape shape = Shape.RECTANGLE;
    private int fillColor = 0xFFFFFFFF;
    private String direction = "right";

    public Shape getShape() { return shape; }
    public int getFillColor() { return fillColor; }
    public String getDirection() { return direction; }

    public RenderStyle() {
        this.originalStyleString = "";
        this.backgroundColor = null;

        this.borderColor = null;
        this.borderWeight = null;
        this.textColor = null;
        this.minWidth = null;
        this.minHeight = null;
    }

    /**
     * Parse CSS-like style attribute string from XML. Supports formats like: "backgroundColor:#6B5345AA;borderColor:#FF0000;borderWidth:2" Also supports placeholders like: "borderColor:{{item_rarity_color}}"
     *
     * @param styleStr CSS-like style string (semicolon-separated key:value pairs)
     * @return A new RenderStyle object with parsed values
     */
    public static RenderStyle fromString(String styleStr) {
        RenderStyle style = new RenderStyle();
        style.originalStyleString = styleStr; // Store original for re-parsing with placeholders

        if (styleStr == null || styleStr.isEmpty()) {
            return style;
        }

        String[] properties = styleStr.split(";");
        for (String prop : properties) {
            prop = prop.trim();
            if (prop.isEmpty()) {
                continue;
            }

            String[] parts = prop.split(":", 2);
            if (parts.length != 2) {
                LOGGER.warn("Invalid style property (no colon): {}", prop);
                continue;
            }

            Constants.StyleValue key = Constants.StyleValue.fromString(parts[0].trim());
            String value = parts[1].trim();

            try {
                switch (key) {
                    case SHAPE -> style.shape = Shape.valueOf(value.toUpperCase(java.util.Locale.ROOT).replace('-', '_'));
                    case FILL_COLOR -> style.fillColor = TextStyle.parseHexColor(value);
                    case DIRECTION -> style.direction = value;
                    case Constants.StyleValue.BACKGROUND_COLOR -> {
                        // Skip placeholders - they'll be replaced at runtime
                        if (!value.contains("{{")) {
                            style.backgroundColor = TextStyle.parseHexColor(value);
                        }
                    }
                    case Constants.StyleValue.BORDER_COLOR -> {
                        // Skip placeholders - they'll be replaced at runtime
                        if (!value.contains("{{")) {
                            style.borderColor = TextStyle.parseHexColor(value);
                        }
                    }
                    case Constants.StyleValue.BORDER_WEIGHT -> {
                        try {
                            style.borderWeight = Integer.parseInt(value);
                        } catch (NumberFormatException e) {
                            LOGGER.warn("Failed to parse borderWidth value: {}", value);
                        }
                    }
                    case Constants.StyleValue.TEXT_COLOR -> {
                        // Skip placeholders - they'll be replaced at runtime
                        if (!value.contains("{{")) {
                            style.textColor = TextStyle.parseHexColor(value);
                        }
                    }
                    case Constants.StyleValue.MIN_WIDTH -> {
                        try {
                            style.minWidth = Integer.parseInt(value);
                        } catch (NumberFormatException e) {
                            LOGGER.warn("Failed to parse minWidth value: {}", value);
                        }
                    }
                    case Constants.StyleValue.MIN_HEIGHT -> {
                        try {
                            style.minHeight = Integer.parseInt(value);
                        } catch (NumberFormatException e) {
                            LOGGER.warn("Failed to parse minHeight value: {}", value);
                        }
                    }
                    // Note: padding and margin are handled by SpacingParser, not here
                    default -> {}
                }
            } catch (Exception e) {
                LOGGER.warn("Error parsing style property {}:{} - {}", key, value, e.getMessage());
            }
        }

        return style;
    }

    public Integer getBackgroundColor() {
        return backgroundColor;
    }

    /**
     * Sets the background color of the element.
     *
     * @param fillColor the color to set
     */
    public void setBackgroundColor(Integer fillColor) {
        this.backgroundColor = fillColor;
    }

    public Integer getBorderColor() {
        return borderColor;
    }

    /**
     * Sets the border color of the element.
     *
     * @param borderColor the color to set
     */
    public void setBorderColor(Integer borderColor) {
        this.borderColor = borderColor;
    }

    public int getBorderWeight() {
        return borderWeight != null ? borderWeight : 0;
    }

    public void applySlotDefaults() {
        if (backgroundColor == null) backgroundColor = 0xFF8B8B8B;
        if (borderColor == null) borderColor = 0xFF373737;
        if (borderWeight == null) borderWeight = 1;
    }

    /**
     * Sets the border weight of the element.
     *
     * @param borderWeight the weight to set
     */
    public void setBorderWeight(int borderWeight) {
        this.borderWeight = borderWeight;
    }

    public Integer getTextColor() {
        return textColor;
    }

    /**
     * Sets the text color of the element.
     *
     * @param textColor the color to set
     */
    public void setTextColor(Integer textColor) {
        this.textColor = textColor;
    }

    /**
     * Checks if the element has a text color defined.
     *
     * @return true if text color is set, false otherwise
     */
    public boolean hasTextColor() {
        return textColor != null;
    }

    /**
     * Checks if the element has a background color defined.
     *
     * @return true if background color is set, false otherwise
     */
    public boolean hasBackgroundColor() {
        return backgroundColor != null;
    }

    /**
     * Checks if the element has a border color defined.
     *
     * @return true if border color is set, false otherwise
     */
    public boolean hasBorderColor() {
        return borderColor != null;
    }

    public int getMinWidth() {
        return minWidth != null ? minWidth : 0;
    }

    /**
     * Gets the minimum height of the element.
     *
     * @return the minimum height
     */
    public int getMinHeight() {
        return minHeight != null ? minHeight : 0;
    }

    /**
     * Checks if the element has a minimum width defined.
     *
     * @return true if minimum width is set, false otherwise
     */
    public boolean hasMinWidth() {
        return minWidth != null && minWidth > 0;
    }

    /**
     * Checks if the element has a minimum height defined.
     *
     * @return true if minimum height is set, false otherwise
     */
    public boolean hasMinHeight() {
        return minHeight != null && minHeight > 0;
    }

    public String getOriginalStyleString() {
        return originalStyleString;
    }
}
