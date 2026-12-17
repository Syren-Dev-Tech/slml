package tech.syren_dev.lib.slml.builder;

import org.w3c.dom.Element;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Utility class for parsing dimensions from XML.
 * Handles absolute pixel values, percentage values, and auto-sizing.
 */
public class DimensionParser {
    private static final Logger LOGGER = LoggerFactory.getLogger("SLML:DimensionParser");

    private DimensionParser() {
        /* This utility class should not be instantiated */
    }

    /**
     * Parse a dimension value from an XML element attribute.
     * Looks for the given attribute and parses it as a dimension.
     * Returns a default dimension if the attribute is not present.
     *
     * Supports: "100" (pixels), "50%" (percentage), "auto" (auto-size)
     *
     * @param xmlElement The XML element to parse from
     * @param attrName The attribute name to look for
     * @param defaultValue The default value if attribute is not present
     * @return A Dimension object
     */
    public static Dimension parseDimensionFromXml(Element xmlElement, String attrName, int defaultValue) {
        String value = xmlElement.getAttribute(attrName);
        
        if (value.isEmpty()) {
            return Dimension.parse(defaultValue);
        }

        try {
            // Handle auto keyword
            if ("auto".equalsIgnoreCase(value)) {
                return Dimension.parse("auto");
            }
            // Try parsing as integer first
            if (value.matches("^-?\\d+$")) {
                return Dimension.parse(Integer.parseInt(value));
            }
            // Otherwise parse as percentage or other format
            return Dimension.parse(value);
        } catch (Exception e) {
            LOGGER.warn("Failed to parse dimension for attribute '{}': value='{}', using default {}", attrName, value, defaultValue);
            return Dimension.parse(defaultValue);
        }
    }

    /**
     * Parse a dimension value from an XML element attribute, defaulting to auto-sizing.
     * This variant is used for width/height where auto-sizing from content is the default behavior.
     *
     * @param xmlElement The XML element to parse from
     * @param attrName The attribute name to look for
     * @return A Dimension object (auto if not specified, explicit if specified)
     */
    public static Dimension parseDimensionFromXmlAutoDefault(Element xmlElement, String attrName) {
        String value = xmlElement.getAttribute(attrName);
        if (value.isEmpty()) {
            // DEFAULT TO AUTO for width/height when not specified
            return Dimension.parse("auto");
        }

        try {
            // Handle auto keyword
            if ("auto".equalsIgnoreCase(value)) {
                return Dimension.parse("auto");
            }
            // Try parsing as integer first
            if (value.matches("^-?\\d+$")) {
                return Dimension.parse(Integer.parseInt(value));
            }
            // Otherwise parse as percentage or other format
            return Dimension.parse(value);
        } catch (Exception e) {
            LOGGER.warn("Failed to parse dimension for attribute '{}': value='{}', defaulting to auto", attrName, value);
            return Dimension.parse("auto");
        }
    }

    /**
     * Parse all dimensional properties (x, y, width, height) from an XML element.
     *
     * @param xmlElement The XML element to parse from
     * @param defaultX Default X position
     * @param defaultY Default Y position
     * @param defaultWidth Default width
     * @param defaultHeight Default height
     * @return An array of [x, y, width, height] Dimensions
     */
    public static Dimension[] parseAllDimensionsFromXml(Element xmlElement, int defaultX, int defaultY, int defaultWidth, int defaultHeight) {
        return new Dimension[] {
            parseDimensionFromXml(xmlElement, "x", defaultX),
            parseDimensionFromXml(xmlElement, "y", defaultY),
            parseDimensionFromXml(xmlElement, "width", defaultWidth),
            parseDimensionFromXml(xmlElement, "height", defaultHeight)
        };
    }

    /**
     * Parse all dimensional properties (x, y, width, height) from an XML element, with width/height defaulting to auto.
     *
     * @param xmlElement The XML element to parse from
     * @param defaultX Default X position
     * @param defaultY Default Y position
     * @return An array of [x, y, width, height] Dimensions
     */
    public static Dimension[] parseAllDimensionsFromXmlWithAutoDefaults(Element xmlElement, int defaultX, int defaultY) {
        return new Dimension[] {
            parseDimensionFromXml(xmlElement, "x", defaultX),
            parseDimensionFromXml(xmlElement, "y", defaultY),
            parseDimensionFromXmlAutoDefault(xmlElement, "width"),  // DEFAULT TO AUTO
            parseDimensionFromXmlAutoDefault(xmlElement, "height")   // DEFAULT TO AUTO
        };
    }
}
