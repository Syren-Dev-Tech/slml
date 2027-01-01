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

    /**
     * Creates a new DimensionParser instance and initializes the internal state required for safe use by callers.
     */
    private DimensionParser() {
        
    }

    /**
     * Parses the provided input value into the internal type expected by this API.
     * @param xmlElement the XML element that provides source attributes and child nodes
     * @param attrName the string value representing attr name
     * @param defaultValue the numeric default value value used during computation
     * @return the parsed value produced from the provided input
     */
    public static Dimension parseDimensionFromXml(Element xmlElement, String attrName, int defaultValue) {
        String value = xmlElement.getAttribute(attrName);
        
        if (value.isEmpty()) {
            return Dimension.parse(defaultValue);
        }

        try {
            
            if ("auto".equalsIgnoreCase(value)) {
                return Dimension.parse("auto");
            }
            
            if (value.matches("^-?\\d+$")) {
                return Dimension.parse(Integer.parseInt(value));
            }
            
            return Dimension.parse(value);
        } catch (Exception e) {
            LOGGER.warn("Failed to parse dimension for attribute '{}': value='{}', using default {}", attrName, value, defaultValue);
            return Dimension.parse(defaultValue);
        }
    }

    /**
     * Parses the provided input value into the internal type expected by this API.
     * @param xmlElement the XML element that provides source attributes and child nodes
     * @param attrName the string value representing attr name
     * @return the parsed value produced from the provided input
     */
    public static Dimension parseDimensionFromXmlAutoDefault(Element xmlElement, String attrName) {
        String value = xmlElement.getAttribute(attrName);
        if (value.isEmpty()) {
            
            return Dimension.parse("auto");
        }

        try {
            
            if ("auto".equalsIgnoreCase(value)) {
                return Dimension.parse("auto");
            }
            
            if (value.matches("^-?\\d+$")) {
                return Dimension.parse(Integer.parseInt(value));
            }
            
            return Dimension.parse(value);
        } catch (Exception e) {
            LOGGER.warn("Failed to parse dimension for attribute '{}': value='{}', defaulting to auto", attrName, value);
            return Dimension.parse("auto");
        }
    }

    /**
     * Parses the provided input value into the internal type expected by this API.
     * @param xmlElement the XML element that provides source attributes and child nodes
     * @param defaultX the numeric default x value used during computation
     * @param defaultY the numeric default y value used during computation
     * @param defaultWidth the numeric default width value used during computation
     * @param defaultHeight the numeric default height value used during computation
     * @return the parsed value produced from the provided input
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
     * Parses the provided input value into the internal type expected by this API.
     * @param xmlElement the XML element that provides source attributes and child nodes
     * @param defaultX the numeric default x value used during computation
     * @param defaultY the numeric default y value used during computation
     * @return the parsed value produced from the provided input
     */
    public static Dimension[] parseAllDimensionsFromXmlWithAutoDefaults(Element xmlElement, int defaultX, int defaultY) {
        return new Dimension[] {
            parseDimensionFromXml(xmlElement, "x", defaultX),
            parseDimensionFromXml(xmlElement, "y", defaultY),
            parseDimensionFromXmlAutoDefault(xmlElement, "width"),  
            parseDimensionFromXmlAutoDefault(xmlElement, "height")   
        };
    }
}
