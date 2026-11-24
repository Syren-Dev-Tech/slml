package com.github.syren_dev_tech.slml.builder;

import com.google.gson.JsonObject;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Configuration for element rendering (colors, borders).
 */
public class RenderStyle {
    private static final Logger LOGGER = LoggerFactory.getLogger("SLML:RenderStyle");
    private Integer fillColor;
    private Integer borderColor;
    private int borderWeight;

    public RenderStyle() {
        this.fillColor = null;
        this.borderColor = null;
        this.borderWeight = 0;
    }

    public static RenderStyle fromJson(JsonObject json) {
        RenderStyle style = new RenderStyle();

        if (json.has("fillColor")) {
            String colorStr = json.get("fillColor").getAsString();
            style.fillColor = TextStyle.parseHexColor(colorStr);
        }

        if (json.has("borderColor")) {
            String colorStr = json.get("borderColor").getAsString();
            style.borderColor = TextStyle.parseHexColor(colorStr);
        }

        if (json.has("borderWeight")) {
            style.borderWeight = json.get("borderWeight").getAsInt();
        }

        return style;
    }

    /**
     * Convert from the flat JSON style object created by XMLLayoutParser.
     * XMLLayoutParser converts style="backgroundColor:#...;borderColor:...;borderWidth:2" 
     * into a JSON object with those fields as keys.
     *
     * @param styleJson Flat JSON object with backgroundColor, borderColor, borderWidth keys
     * @return A new RenderStyle object with parsed values
     */
    public static RenderStyle fromFlatStyleJson(JsonObject styleJson) {
        RenderStyle style = new RenderStyle();

        if (styleJson == null) {
            return style;
        }

        // Handle backgroundColor (from CSS style string)
        if (styleJson.has("backgroundColor")) {
            try {
                String value = styleJson.get("backgroundColor").getAsString();
                // Skip placeholders - they'll be replaced at runtime
                if (!value.contains("{{")) {
                    style.fillColor = TextStyle.parseHexColor(value);
                    LOGGER.debug("RenderStyle.fromFlatStyleJson: backgroundColor -> fillColor = 0x{}", Integer.toHexString(style.fillColor != null ? style.fillColor : 0));
                } else {
                    LOGGER.debug("RenderStyle.fromFlatStyleJson: backgroundColor is placeholder, will be resolved at runtime");
                }
            } catch (Exception e) {
                LOGGER.warn("Failed to parse backgroundColor from style JSON: {}", e.getMessage());
            }
        }

        // Handle borderColor
        if (styleJson.has("borderColor")) {
            try {
                String value = styleJson.get("borderColor").getAsString();
                // Skip placeholders - they'll be replaced at runtime
                if (!value.contains("{{")) {
                    style.borderColor = TextStyle.parseHexColor(value);
                    LOGGER.debug("RenderStyle.fromFlatStyleJson: borderColor = 0x{}", Integer.toHexString(style.borderColor != null ? style.borderColor : 0));
                } else {
                    LOGGER.debug("RenderStyle.fromFlatStyleJson: borderColor is placeholder, will be resolved at runtime");
                }
            } catch (Exception e) {
                LOGGER.warn("Failed to parse borderColor from style JSON: {}", e.getMessage());
            }
        }

        // Handle borderWidth
        if (styleJson.has("borderWidth")) {
            try {
                style.borderWeight = styleJson.get("borderWidth").getAsInt();
                LOGGER.debug("RenderStyle.fromFlatStyleJson: borderWidth = {}", style.borderWeight);
            } catch (Exception e) {
                LOGGER.warn("Failed to parse borderWidth from style JSON: {}", e.getMessage());
            }
        }

        return style;
    }

    /**
     * Parse CSS-like style attribute string from XML.
     * Supports formats like: "backgroundColor:#6B5345AA;borderColor:#FF0000;borderWidth:2"
     * Also supports placeholders like: "borderColor:{{item_rarity_color}}"
     *
     * @param styleStr CSS-like style string (semicolon-separated key:value pairs)
     * @return A new RenderStyle object with parsed values
     */
    public static RenderStyle fromXmlStyle(String styleStr) {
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

            String key = parts[0].trim();
            String value = parts[1].trim();

            try {
                switch (key.toLowerCase()) {
                    case "backgroundcolor" -> {
                        // Skip placeholders - they'll be replaced at runtime
                        if (!value.contains("{{")) {
                            style.fillColor = TextStyle.parseHexColor(value);
                            LOGGER.debug("RenderStyle: backgroundColor set to 0x{}", Integer.toHexString(style.fillColor != null ? style.fillColor : 0));
                        } else {
                            LOGGER.debug("RenderStyle: backgroundColor is placeholder, will be resolved at runtime");
                        }
                    }
                    case "bordercolor" -> {
                        // Skip placeholders - they'll be replaced at runtime
                        if (!value.contains("{{")) {
                            style.borderColor = TextStyle.parseHexColor(value);
                            LOGGER.debug("RenderStyle: borderColor set to 0x{}", Integer.toHexString(style.borderColor != null ? style.borderColor : 0));
                        } else {
                            LOGGER.debug("RenderStyle: borderColor is placeholder, will be resolved at runtime");
                        }
                    }
                    case "borderwidth" -> {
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

    public Integer getFillColor() {
        return fillColor;
    }

    public void setFillColor(Integer fillColor) {
        this.fillColor = fillColor;
    }

    public Integer getBorderColor() {
        return borderColor;
    }

    public void setBorderColor(Integer borderColor) {
        this.borderColor = borderColor;
    }

    public int getBorderWeight() {
        return borderWeight;
    }

    public void setBorderWeight(int borderWeight) {
        this.borderWeight = borderWeight;
    }

    public boolean hasFillColor() {
        return fillColor != null;
    }

    public boolean hasBorderColor() {
        return borderColor != null;
    }
}
