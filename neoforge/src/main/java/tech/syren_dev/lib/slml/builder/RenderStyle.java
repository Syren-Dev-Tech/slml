package tech.syren_dev.lib.slml.builder;

import tech.syren_dev.lib.slml.helpers.Constants;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Configuration for element rendering (colors, borders).
 */
public class RenderStyle {
    private static final Logger LOGGER = LoggerFactory.getLogger("SLML:RenderStyle");

    private String originalStyleString; 
    private Integer backgroundColor;

    private Integer borderColor;
    private Integer borderWeight;
    private Integer textColor;
    private Integer minWidth;
    private Integer minHeight;

    private Shape shape = Shape.RECTANGLE;
    private int fillColor = 0xFFFFFFFF;
    private String direction = "right";

    /**
     * Returns the current shape stored on this instance.
     * @param RenderStyle( the render style( input used by this operation
     * @return the current shape value
     */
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
     * Creates and returns an instance from the provided string source data.
     * @param styleStr the string value describing style
     * @return the computed result produced by this operation
     */
    public static RenderStyle fromString(String styleStr) {
        RenderStyle style = new RenderStyle();
        style.originalStyleString = styleStr; 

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
                        
                        if (!value.contains("{{")) {
                            style.backgroundColor = TextStyle.parseHexColor(value);
                        }
                    }
                    case Constants.StyleValue.BORDER_COLOR -> {
                        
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
                    
                    default -> {}
                }
            } catch (Exception e) {
                LOGGER.warn("Error parsing style property {}:{} - {}", key, value, e.getMessage());
            }
        }

        return style;
    }

    /**
     * Returns the current background color stored on this instance.
     * @return the current background color value
     */
    public Integer getBackgroundColor() {
        return backgroundColor;
    }

    /**
     * Updates the background color setting used by this instance in subsequent operations.
     * @param fillColor the ARGB color value used when rendering
     */
    public void setBackgroundColor(Integer fillColor) {
        this.backgroundColor = fillColor;
    }

    /**
     * Returns the current border color stored on this instance.
     * @return the current border color value
     */
    public Integer getBorderColor() {
        return borderColor;
    }

    /**
     * Updates the border color setting used by this instance in subsequent operations.
     * @param borderColor the ARGB color value used when rendering
     */
    public void setBorderColor(Integer borderColor) {
        this.borderColor = borderColor;
    }

    /**
     * Returns the current border weight stored on this instance.
     * @return the current border weight value
     */
    public int getBorderWeight() {
        return borderWeight != null ? borderWeight : 0;
    }

    /**
     * Applies the requested transformation to this object and related child state.
     */
    public void applySlotDefaults() {
        if (backgroundColor == null) backgroundColor = 0xFF8B8B8B;
        if (borderColor == null) borderColor = 0xFF373737;
        if (borderWeight == null) borderWeight = 1;
    }

    /**
     * Updates the border weight setting used by this instance in subsequent operations.
     * @param borderWeight the numeric border weight value used during computation
     */
    public void setBorderWeight(int borderWeight) {
        this.borderWeight = borderWeight;
    }

    /**
     * Returns the current text color stored on this instance.
     * @return the current text color value
     */
    public Integer getTextColor() {
        return textColor;
    }

    /**
     * Updates the text color setting used by this instance in subsequent operations.
     * @param textColor the ARGB color value used when rendering
     */
    public void setTextColor(Integer textColor) {
        this.textColor = textColor;
    }

    /**
     * Checks whether this instance currently has text color available.
     * @return true if the requested condition is met; otherwise, false
     */
    public boolean hasTextColor() {
        return textColor != null;
    }

    /**
     * Checks whether this instance currently has background color available.
     * @return true if the requested condition is met; otherwise, false
     */
    public boolean hasBackgroundColor() {
        return backgroundColor != null;
    }

    /**
     * Checks whether this instance currently has border color available.
     * @return true if the requested condition is met; otherwise, false
     */
    public boolean hasBorderColor() {
        return borderColor != null;
    }

    /**
     * Returns the current min width stored on this instance.
     * @return the current min width value
     */
    public int getMinWidth() {
        return minWidth != null ? minWidth : 0;
    }

    /**
     * Returns the current min height stored on this instance.
     * @return the current min height value
     */
    public int getMinHeight() {
        return minHeight != null ? minHeight : 0;
    }

    /**
     * Checks whether this instance currently has min width available.
     * @return true if the requested condition is met; otherwise, false
     */
    public boolean hasMinWidth() {
        return minWidth != null && minWidth > 0;
    }

    /**
     * Checks whether this instance currently has min height available.
     * @return true if the requested condition is met; otherwise, false
     */
    public boolean hasMinHeight() {
        return minHeight != null && minHeight > 0;
    }

    /**
     * Returns the current original style string stored on this instance.
     * @return the current original style string value
     */
    public String getOriginalStyleString() {
        return originalStyleString;
    }
}
