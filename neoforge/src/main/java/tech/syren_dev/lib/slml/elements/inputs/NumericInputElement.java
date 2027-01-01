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

    /**
     * Creates a new NumericInputElement instance and initializes the internal state required for safe use by callers.
     * @param x the horizontal coordinate in pixels
     * @param y the vertical coordinate in pixels
     * @param width the width in pixels for the target region
     * @param height the height in pixels for the target region
     * @param font the font renderer used to measure and draw text
     */
    public NumericInputElement(int x, int y, int width, int height, Font font) {
        super(x, y, width, height, font);
        this.minValue = Integer.MIN_VALUE;
        this.maxValue = Integer.MAX_VALUE;
        this.allowNegative = true;
        this.maxLength = 10;
    }

    /**
     * Creates a new NumericInputElement instance and initializes the internal state required for safe use by callers.
     * @param x the horizontal coordinate in pixels
     * @param y the vertical coordinate in pixels
     * @param width the width in pixels for the target region
     * @param height the height in pixels for the target region
     * @param font the font renderer used to measure and draw text
     */
    public NumericInputElement(Dimension x, Dimension y, Dimension width, Dimension height, Font font) {
        super(x, y, width, height, font);
        this.minValue = Integer.MIN_VALUE;
        this.maxValue = Integer.MAX_VALUE;
        this.allowNegative = true;
        this.maxLength = 10;
    }

    /**
     * Creates and returns an instance from the provided xml source data.
     * @param xmlElement the XML element that provides source attributes and child nodes
     * @param font the font renderer used to measure and draw text
     * @return the computed result produced by this operation
     */
    public static NumericInputElement fromXml(Element xmlElement, Font font) {
        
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
                
            }
        }

        String maxValueStr = xmlElement.getAttribute(Constants.PROP_MAX_VALUE);
        if (!maxValueStr.isEmpty()) {
            try {
                input.maxValue = Integer.parseInt(maxValueStr);
            } catch (NumberFormatException e) {
                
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

    /**
     * Updates the range setting used by this instance in subsequent operations.
     * @param min the numeric min value used during computation
     * @param max the numeric max value used during computation
     */
    public void setRange(int min, int max) {
        this.minValue = min;
        this.maxValue = max;
    }

    /**
     * Updates the allow negative setting used by this instance in subsequent operations.
     * @param allow true to enable allow; false to disable it
     */
    public void setAllowNegative(boolean allow) {
        this.allowNegative = allow;
    }

    /**
     * Returns the current numeric value stored on this instance.
     * @return the current numeric value value
     */
    public int getNumericValue() {
        try {
            return Integer.parseInt(value.toString());
        } catch (NumberFormatException e) {
            return 0;
        }
    }

    /**
     * Adds the provided value to this object and updates dependent state.
     * @param ch the character to append or process for input state
     */
    @Override
    public void addCharacter(char ch) {
        if (!focused || value.length() >= maxLength) {
            return;
        }

        
        if (ch >= '0' && ch <= '9') {
            value.insert(cursorPosition, ch);
            cursorPosition++;
            validateRange();
        }
        
        else if (ch == '-' && allowNegative && cursorPosition == 0 && !value.toString().contains("-")) {
            value.insert(0, ch);
            cursorPosition++;
            validateRange();
        }
    }

    /**
     * Validates the current state and enforces the expected constraints.
     */
    private void validateRange() {
        try {
            int num = Integer.parseInt(value.toString());
            if (num < minValue || num > maxValue) {
                value.deleteCharAt(cursorPosition - 1);
                cursorPosition--;
            }
        } catch (NumberFormatException e) {
            
        }
    }
}
