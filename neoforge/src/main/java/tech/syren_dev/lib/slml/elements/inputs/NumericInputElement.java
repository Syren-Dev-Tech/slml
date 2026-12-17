package tech.syren_dev.lib.slml.elements.inputs;

import tech.syren_dev.lib.slml.builder.Dimension;
import tech.syren_dev.lib.slml.builder.DimensionParser;
import tech.syren_dev.lib.slml.helpers.Constants;
import net.minecraft.client.gui.Font;
import org.w3c.dom.Element;

/**
 * A numeric input element that only accepts numbers.
 */
public class NumericInputElement extends TextInputElement {
    private int minValue;
    private int maxValue;
    private boolean allowNegative;

    public NumericInputElement(int x, int y, int width, int height, Font font) {
        super(x, y, width, height, font);
        this.minValue = Integer.MIN_VALUE;
        this.maxValue = Integer.MAX_VALUE;
        this.allowNegative = true;
        this.maxLength = 10;
    }

    public NumericInputElement(Dimension x, Dimension y, Dimension width, Dimension height, Font font) {
        super(x, y, width, height, font);
        this.minValue = Integer.MIN_VALUE;
        this.maxValue = Integer.MAX_VALUE;
        this.allowNegative = true;
        this.maxLength = 10;
    }

    /**
     * Create a NumericInputElement from an XML element. Expected XML attributes: x, y, width, height, minValue (optional), maxValue (optional), allowNegative (optional), placeholder (optional)
     */
    public static NumericInputElement fromXml(Element xmlElement, Font font) {
        // Parse dimensions using DimensionParser to support percentages
        Dimension[] dims = DimensionParser.parseAllDimensionsFromXml(xmlElement, 0, 0, 100, 20);
        Dimension x = dims[0];
        Dimension y = dims[1];
        Dimension width = dims[2];
        Dimension height = dims[3];

        NumericInputElement input = new NumericInputElement(x, y, width, height, font);

        String minValueStr = xmlElement.getAttribute(Constants.PROP_MIN_VALUE);
        if (!minValueStr.isEmpty()) {
            try {
                input.minValue = Integer.parseInt(minValueStr);
            } catch (NumberFormatException e) {
                // Use default
            }
        }

        String maxValueStr = xmlElement.getAttribute(Constants.PROP_MAX_VALUE);
        if (!maxValueStr.isEmpty()) {
            try {
                input.maxValue = Integer.parseInt(maxValueStr);
            } catch (NumberFormatException e) {
                // Use default
            }
        }

        String allowNegativeStr = xmlElement.getAttribute(Constants.PROP_ALLOW_NEGATIVE);
        if (!allowNegativeStr.isEmpty()) {
            input.allowNegative = Boolean.parseBoolean(allowNegativeStr);
        }

        String placeholder = xmlElement.getAttribute(Constants.PROP_PLACEHOLDER);
        if (!placeholder.isEmpty()) {
            input.placeholder = placeholder;
        }

        return input;
    }

    public void setRange(int min, int max) {
        this.minValue = min;
        this.maxValue = max;
    }

    /**
     * Sets whether negative numbers are allowed.
     *
     * @param allow true to allow negative numbers, false otherwise
     */
    public void setAllowNegative(boolean allow) {
        this.allowNegative = allow;
    }

    /**
     * Gets the numeric value of the input field.
     *
     * @return the numeric value as an integer
     */
    public int getNumericValue() {
        try {
            return Integer.parseInt(value.toString());
        } catch (NumberFormatException e) {
            return 0;
        }
    }

    @Override
    public void addCharacter(char ch) {
        if (!focused || value.length() >= maxLength) {
            return;
        }

        // Allow digits
        if (ch >= '0' && ch <= '9') {
            value.insert(cursorPosition, ch);
            cursorPosition++;
            validateRange();
        }
        // Allow minus sign only at the beginning if allowed
        else if (ch == '-' && allowNegative && cursorPosition == 0 && !value.toString().contains("-")) {
            value.insert(0, ch);
            cursorPosition++;
            validateRange();
        }
    }

    private void validateRange() {
        try {
            int num = Integer.parseInt(value.toString());
            if (num < minValue || num > maxValue) {
                value.deleteCharAt(cursorPosition - 1);
                cursorPosition--;
            }
        } catch (NumberFormatException e) {
            // Invalid number format, allow user to continue typing
        }
    }
}
