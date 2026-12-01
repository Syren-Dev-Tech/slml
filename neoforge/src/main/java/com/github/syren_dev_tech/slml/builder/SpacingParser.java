package com.github.syren_dev_tech.slml.builder;

import org.w3c.dom.Element;
import com.github.syren_dev_tech.slml.elements.base.BaseUIElement;
import com.github.syren_dev_tech.slml.elements.base.UIElement;
import com.github.syren_dev_tech.slml.helpers.Constants;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Utility for parsing and applying spacing attributes (padding and margin) from XML.
 */
public class SpacingParser {
    private static final Logger LOGGER = LoggerFactory.getLogger("SLML:SpacingParser");

    private SpacingParser() {
        /* Utility class */
    }

    /**
     * Parse padding from XML element. Supports formats: - padding="10" → all sides 10 - padding="10 20" → vertical 10, horizontal 20 - padding="10 20 30 40" → top right bottom left - paddingTop, paddingRight, etc. → individual sides
     */
    public static Spacing parsePaddingFromXml(Element xmlElement) {
        // Check for unified "padding" attribute first
        String paddingStr = xmlElement.getAttribute(Constants.PROP_PADDING);
        if (!paddingStr.isEmpty()) {
            Spacing padding = Spacing.parse(paddingStr);
            LOGGER.debug("Parsed padding from unified XML attribute: {}", padding);
            return padding;
        }

        // Check for individual padding attributes
        int top = parseIntAttribute(xmlElement, Constants.PROP_PADDING_TOP, 0);
        int right = parseIntAttribute(xmlElement, Constants.PROP_PADDING_RIGHT, 0);
        int bottom = parseIntAttribute(xmlElement, Constants.PROP_PADDING_BOTTOM, 0);
        int left = parseIntAttribute(xmlElement, Constants.PROP_PADDING_LEFT, 0);

        if (top != 0 || right != 0 || bottom != 0 || left != 0) {
            Spacing padding = new Spacing(top, right, bottom, left);
            LOGGER.debug("Parsed padding from individual XML attributes: {}", padding);
            return padding;
        }

        return new Spacing();
    }

    /**
     * Parse margin from XML element. Supports formats: - margin="10" → all sides 10 - margin="10 20" → vertical 10, horizontal 20 - margin="10 20 30 40" → top right bottom left - marginTop, marginRight, etc. → individual sides
     */
    public static Spacing parseMarginFromXml(Element xmlElement) {
        // Check for unified "margin" attribute first
        String marginStr = xmlElement.getAttribute(Constants.PROP_MARGIN);
        if (!marginStr.isEmpty()) {
            Spacing margin = Spacing.parse(marginStr);
            LOGGER.debug("Parsed margin from unified XML attribute: {}", margin);
            return margin;
        }

        // Check for individual margin attributes
        int top = parseIntAttribute(xmlElement, Constants.PROP_MARGIN_TOP, 0);
        int right = parseIntAttribute(xmlElement, Constants.PROP_MARGIN_RIGHT, 0);
        int bottom = parseIntAttribute(xmlElement, Constants.PROP_MARGIN_BOTTOM, 0);
        int left = parseIntAttribute(xmlElement, Constants.PROP_MARGIN_LEFT, 0);

        if (top != 0 || right != 0 || bottom != 0 || left != 0) {
            Spacing margin = new Spacing(top, right, bottom, left);
            LOGGER.debug("Parsed margin from individual XML attributes: {}", margin);
            return margin;
        }

        return new Spacing();
    }

    /**
     * Apply padding and margin to a UI element from XML.
     */
    public static void applySpacingToElementFromXml(Element xmlElement, UIElement element) {
        if (!(element instanceof BaseUIElement base)) {
            return;
        }

        Spacing padding = parsePaddingFromXml(xmlElement);
        if (padding.getTop() != 0 || padding.getRight() != 0 || padding.getBottom() != 0 || padding.getLeft() != 0) {
            base.setPadding(padding);
            LOGGER.debug("Applied padding from XML to element {}: {}", base.getId() != null ? base.getId() : "(unnamed)", padding);
        }

        Spacing margin = parseMarginFromXml(xmlElement);
        if (margin.getTop() != 0 || margin.getRight() != 0 || margin.getBottom() != 0 || margin.getLeft() != 0) {
            base.setMargin(margin);
            LOGGER.debug("Applied margin from XML to element {}: {}", base.getId() != null ? base.getId() : "(unnamed)", margin);
        }
    }

    /**
     * Parse padding and margin from CSS-like style string. Supports: "padding:10;margin:5" or "padding:5 10 15 20;margin:2"
     *
     * @param styleStr CSS-like style string
     * @return A Spacing object for padding, or null/empty if not found
     */
    public static Spacing parsePaddingFromXmlStyle(String styleStr) {
        if (styleStr == null || styleStr.isEmpty()) {
            return new Spacing();
        }

        String[] properties = styleStr.split(";");
        for (String prop : properties) {
            prop = prop.trim();
            if (prop.isEmpty()) {
                continue;
            }

            String[] parts = prop.split(":", 2);
            if (parts.length != 2) {
                continue;
            }

            String key = parts[0].trim();
            String value = parts[1].trim();

            if (key.equalsIgnoreCase("padding")) {
                Spacing padding = Spacing.parse(value);
                LOGGER.debug("Parsed padding from style string: {}", padding);
                return padding;
            }
        }

        return new Spacing();
    }

    /**
     * Parse margin from CSS-like style string. Supports: "padding:10;margin:5" or "margin:5 10 15 20"
     *
     * @param styleStr CSS-like style string
     * @return A Spacing object for margin, or null/empty if not found
     */
    public static Spacing parseMarginFromXmlStyle(String styleStr) {
        if (styleStr == null || styleStr.isEmpty()) {
            return new Spacing();
        }

        String[] properties = styleStr.split(";");
        for (String prop : properties) {
            prop = prop.trim();
            if (prop.isEmpty()) {
                continue;
            }

            String[] parts = prop.split(":", 2);
            if (parts.length != 2) {
                continue;
            }

            String key = parts[0].trim();
            String value = parts[1].trim();

            if (key.equalsIgnoreCase("margin")) {
                Spacing margin = Spacing.parse(value);
                LOGGER.debug("Parsed margin from style string: {}", margin);
                return margin;
            }
        }

        return new Spacing();
    }

    /**
     * Parse a single integer attribute from XML element.
     */
    private static int parseIntAttribute(Element xmlElement, String attrName, int defaultValue) {
        String value = xmlElement.getAttribute(attrName);
        if (value.isEmpty()) {
            return defaultValue;
        }

        try {
            return Integer.parseInt(value);
        } catch (NumberFormatException e) {
            LOGGER.warn("Failed to parse integer attribute '{}': value='{}'", attrName, value);
            return defaultValue;
        }
    }
}
