package com.github.syren_dev_tech.slml.builder;

import com.github.syren_dev_tech.slml.helpers.Constants;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Configuration for element rendering (colors, borders).
 */
public class RenderStyle {
    private static final Logger LOGGER = LoggerFactory.getLogger("SLML:RenderStyle");

    private Integer backgroundColor;

    private Integer borderColor;
    private Integer borderWeight;

    public RenderStyle() {
        this.backgroundColor = null;

        this.borderColor = null;
        this.borderWeight = null;
    }

    /**
     * Parse CSS-like style attribute string from XML. Supports formats like: "backgroundColor:#6B5345AA;borderColor:#FF0000;borderWidth:2" Also supports placeholders like: "borderColor:{{item_rarity_color}}"
     *
     * @param styleStr CSS-like style string (semicolon-separated key:value pairs)
     * @return A new RenderStyle object with parsed values
     */
    public static RenderStyle fromString(String styleStr) {
        RenderStyle style = new RenderStyle();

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
                    case Constants.StyleValue.BACKGROUND_COLOR -> {
                        // Skip placeholders - they'll be replaced at runtime
                        if (!value.contains("{{")) {
                            style.backgroundColor = TextStyle.parseHexColor(value);
                            LOGGER.debug("RenderStyle: backgroundColor set to 0x{}", Integer.toHexString(style.backgroundColor != null ? style.backgroundColor : 0));
                        } else {
                            LOGGER.debug("RenderStyle: backgroundColor is placeholder, will be resolved at runtime");
                        }
                    }
                    case Constants.StyleValue.BORDER_COLOR -> {
                        // Skip placeholders - they'll be replaced at runtime
                        if (!value.contains("{{")) {
                            style.borderColor = TextStyle.parseHexColor(value);
                            LOGGER.debug("RenderStyle: borderColor set to 0x{}", Integer.toHexString(style.borderColor != null ? style.borderColor : 0));
                        } else {
                            LOGGER.debug("RenderStyle: borderColor is placeholder, will be resolved at runtime");
                        }
                    }
                    case Constants.StyleValue.BORDER_WEIGHT -> {
                        try {
                            style.borderWeight = Integer.parseInt(value);
                            LOGGER.debug("RenderStyle: borderWidth set to {}", style.borderWeight);
                        } catch (NumberFormatException e) {
                            LOGGER.warn("Failed to parse borderWidth value: {}", value);
                        }
                    }
                    // Note: padding and margin are handled by SpacingParser, not here
                    default -> LOGGER.debug("RenderStyle: ignoring unknown property: {}", key);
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

    public void setBackgroundColor(Integer fillColor) {
        this.backgroundColor = fillColor;
    }

    public Integer getBorderColor() {
        return borderColor;
    }

    public void setBorderColor(Integer borderColor) {
        this.borderColor = borderColor;
    }

    public int getBorderWeight() {
        return borderWeight != null ? borderWeight : 0;
    }

    public void setBorderWeight(int borderWeight) {
        this.borderWeight = borderWeight;
    }

    public boolean hasBackgroundColor() {
        return backgroundColor != null;
    }

    public boolean hasBorderColor() {
        return borderColor != null;
    }
}
