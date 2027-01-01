package tech.syren_dev.lib.slml.builder;

import org.w3c.dom.Element;
import tech.syren_dev.lib.slml.elements.base.BaseUIElement;
import tech.syren_dev.lib.slml.elements.base.UIElement;
import tech.syren_dev.lib.slml.helpers.Constants;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Utility for parsing and applying spacing attributes (padding and margin) from XML.
 */
public class SpacingParser {
    private static final Logger LOGGER = LoggerFactory.getLogger("SLML:SpacingParser");

    /**
     * Creates a new SpacingParser instance and initializes the internal state required for safe use by callers.
     */
    private SpacingParser() {
        
    }

    /**
     * Computes and returns the with style spacing operation for this instance.
     * @param original the original input used by this operation
     * @param prefix the string value representing prefix
     * @return the computed result produced by this operation
     */
    private static Element withStyleSpacing(Element original, String prefix) {
        Element copy = (Element) original.cloneNode(false);
        java.util.Map<String, String> values = new java.util.HashMap<>();
        for (String declaration : original.getAttribute("style").split(";")) {
            String[] pair = declaration.split(":", 2);
            if (pair.length != 2) continue;
            String key = pair[0].trim().replace("-", "").toLowerCase(java.util.Locale.ROOT);
            values.put(key, pair[1].trim());
        }
        Spacing base = Spacing.parse(original.hasAttribute(prefix) ? original.getAttribute(prefix) : values.getOrDefault(prefix, "0"));
        String[] sides = {"top", "right", "bottom", "left"};
        int[] defaults = {base.getTop(), base.getRight(), base.getBottom(), base.getLeft()};
        copy.removeAttribute(prefix);
        for (int i = 0; i < sides.length; i++) {
            String attr = prefix + "-" + sides[i];
            if (!copy.hasAttribute(attr)) copy.setAttribute(attr, values.getOrDefault(prefix + sides[i], Integer.toString(defaults[i])));
        }
        return copy;
    }

    /**
     * Parses the provided input value into the internal type expected by this API.
     * @param xmlElement the XML element that provides source attributes and child nodes
     * @return the parsed value produced from the provided input
     */
    public static Spacing parsePaddingFromXml(Element xmlElement) {
        
        xmlElement = withStyleSpacing(xmlElement, "padding");
        String paddingStr = xmlElement.getAttribute(Constants.PROP_PADDING);
        if (!paddingStr.isEmpty()) {
            return Spacing.parse(paddingStr);
        }

        
        int top = parseIntAttribute(xmlElement, Constants.PROP_PADDING_TOP, 0);
        int right = parseIntAttribute(xmlElement, Constants.PROP_PADDING_RIGHT, 0);
        int bottom = parseIntAttribute(xmlElement, Constants.PROP_PADDING_BOTTOM, 0);
        int left = parseIntAttribute(xmlElement, Constants.PROP_PADDING_LEFT, 0);

        if (top != 0 || right != 0 || bottom != 0 || left != 0) {
            return new Spacing(top, right, bottom, left);
        }

        return new Spacing();
    }

    /**
     * Parses the provided input value into the internal type expected by this API.
     * @param xmlElement the XML element that provides source attributes and child nodes
     * @return the parsed value produced from the provided input
     */
    public static Spacing parseMarginFromXml(Element xmlElement) {
        
        xmlElement = withStyleSpacing(xmlElement, "margin");
        String marginStr = xmlElement.getAttribute(Constants.PROP_MARGIN);
        if (!marginStr.isEmpty()) {
            return Spacing.parse(marginStr);
        }

        
        int top = parseIntAttribute(xmlElement, Constants.PROP_MARGIN_TOP, 0);
        int right = parseIntAttribute(xmlElement, Constants.PROP_MARGIN_RIGHT, 0);
        int bottom = parseIntAttribute(xmlElement, Constants.PROP_MARGIN_BOTTOM, 0);
        int left = parseIntAttribute(xmlElement, Constants.PROP_MARGIN_LEFT, 0);

        if (top != 0 || right != 0 || bottom != 0 || left != 0) {
            return new Spacing(top, right, bottom, left);
        }

        return new Spacing();
    }

    /**
     * Applies the requested transformation to this object and related child state.
     * @param xmlElement the XML element that provides source attributes and child nodes
     * @param element the element input used by this operation
     */
    public static void applySpacingToElementFromXml(Element xmlElement, UIElement element) {
        if (!(element instanceof BaseUIElement base)) {
            return;
        }

        Spacing padding = parsePaddingFromXml(xmlElement);
        if (padding.getTop() != 0 || padding.getRight() != 0 || padding.getBottom() != 0 || padding.getLeft() != 0) {
            base.setPadding(padding);
        }

        Spacing margin = parseMarginFromXml(xmlElement);
        if (margin.getTop() != 0 || margin.getRight() != 0 || margin.getBottom() != 0 || margin.getLeft() != 0) {
            base.setMargin(margin);
        }
    }

    /**
     * Parses the provided input value into the internal type expected by this API.
     * @param styleStr the string value describing style
     * @return the parsed value produced from the provided input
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
                return Spacing.parse(value);
            }
        }

        return new Spacing();
    }

    /**
     * Parses the provided input value into the internal type expected by this API.
     * @param styleStr the string value describing style
     * @return the parsed value produced from the provided input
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
                return Spacing.parse(value);
            }
        }

        return new Spacing();
    }

    /**
     * Parses the provided input value into the internal type expected by this API.
     * @param xmlElement the XML element that provides source attributes and child nodes
     * @param attrName the string value representing attr name
     * @param defaultValue the numeric default value value used during computation
     * @return the parsed value produced from the provided input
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
