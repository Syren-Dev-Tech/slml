package tech.syren_dev.lib.slml.builder;

/**
 * Represents a dimension value that can be either absolute (pixels), relative (percentage), or auto.
 * Supports values like:
 * - 100 (absolute pixels)
 * - "50%" (percentage of parent)
 * - "100" (string format, absolute pixels)
 * - "auto" (auto-size based on content)
 */
public class Dimension {
    private final int absoluteValue;
    private final float percentageValue;
    private final boolean isPercentage;
    private final boolean isAuto;

    /**
     * Creates a new Dimension instance and initializes the internal state required for safe use by callers.
     * @param absoluteValue the absolute pixel value for this dimension
     */
    private Dimension(int absoluteValue) {
        this.absoluteValue = absoluteValue;
        this.percentageValue = 0;
        this.isPercentage = false;
        this.isAuto = false;
    }

    /**
     * Creates a new Dimension instance and initializes the internal state required for safe use by callers.
     * @param percentageValue the percentage value used to resolve against a parent size
     */
    private Dimension(float percentageValue) {
        this.absoluteValue = 0;
        this.percentageValue = percentageValue;
        this.isPercentage = true;
        this.isAuto = false;
    }

    /**
     * Creates a new Dimension instance and initializes the internal state required for safe use by callers.
     * @param isAuto true to enable auto; false to disable it
     */
    private Dimension(boolean isAuto) {
        this.absoluteValue = 0;
        this.percentageValue = 0;
        this.isPercentage = false;
        this.isAuto = isAuto;
    }

    /**
     * Parses the provided input value into the internal type expected by this API.
     * @param value the value to assign, parse, or otherwise process
     * @return the parsed value produced from the provided input
     */
    public static Dimension parse(Object value) {
        if (value == null) {
            return new Dimension(0);
        }

        if (value instanceof Number num) {
            return new Dimension(num.intValue());
        }

        if (value instanceof String str) {
            str = str.trim();

            if ("auto".equalsIgnoreCase(str)) {
                return new Dimension(true);
            }

            if (str.endsWith("%")) {
                String percentStr = str.substring(0, str.length() - 1).trim();
                try {
                    float percentage = Float.parseFloat(percentStr);
                    return new Dimension(percentage);
                } catch (NumberFormatException e) {
                    throw new IllegalArgumentException("Invalid percentage format: " + str, e);
                }
            } else {
                try {
                    int absolute = Integer.parseInt(str);
                    return new Dimension(absolute);
                } catch (NumberFormatException e) {
                    throw new IllegalArgumentException("Invalid dimension format: " + str, e);
                }
            }
        }

        throw new IllegalArgumentException("Unsupported dimension type: " + value.getClass().getName());
    }

    /**
     * Resolves and returns a computed value from runtime context.
     * @param parentValue the parent dimension in pixels used for percentage resolution
     * @return the computed result produced by this operation
     */
    public int resolve(int parentValue) {
        if (isAuto) {
            return 0;
        }
        if (isPercentage) {
            return Math.round((percentageValue / 100f) * parentValue);
        } else {
            return absoluteValue;
        }
    }

    /**
     * Checks whether percentage is currently enabled or satisfied.
     * @return true if the requested condition is met; otherwise, false
     */
    public boolean isPercentage() {
        return isPercentage;
    }

    /**
     * Checks whether auto is currently enabled or satisfied.
     * @return true if the requested condition is met; otherwise, false
     */
    public boolean isAuto() {
        return isAuto;
    }

    /**
     * Returns the current percentage value stored on this instance.
     * @return the current percentage value value
     */
    public float getPercentageValue() {
        return percentageValue;
    }

    /**
     * Returns the current absolute value stored on this instance.
     * @return the current absolute value value
     */
    public int getAbsoluteValue() {
        return absoluteValue;
    }

    /**
     * Builds a readable representation of the current object state for logging and debugging.
     * @return a readable string describing the current object state
     */
    @Override
    public String toString() {
        if (isAuto) {
            return "auto";
        }
        if (isPercentage) {
            return percentageValue + "%";
        } else {
            return absoluteValue + "px";
        }
    }
}
