package tech.syren_dev.lib.slml.builder;

/**
 * Represents spacing (padding or margins) with individual edge values.
 * Supports shorthand syntax: "10", "10 20", "10 20 30 40"
 */
public class Spacing {
    private int top;
    private int right;
    private int bottom;
    private int left;

    /**
     * Creates a new Spacing instance and initializes the internal state required for safe use by callers.
     */
    public Spacing() {
        this.top = 0;
        this.right = 0;
        this.bottom = 0;
        this.left = 0;
    }

    /**
     * Creates a new Spacing instance and initializes the internal state required for safe use by callers.
     * @param all the numeric all value used during computation
     */
    public Spacing(int all) {
        this.top = all;
        this.right = all;
        this.bottom = all;
        this.left = all;
    }

    /**
     * Creates a new Spacing instance and initializes the internal state required for safe use by callers.
     * @param vertical the numeric vertical value used during computation
     * @param horizontal the numeric horizontal value used during computation
     */
    public Spacing(int vertical, int horizontal) {
        this.top = vertical;
        this.bottom = vertical;
        this.right = horizontal;
        this.left = horizontal;
    }

    /**
     * Creates a new Spacing instance and initializes the internal state required for safe use by callers.
     * @param top the numeric top value used during computation
     * @param right the numeric right value used during computation
     * @param bottom the numeric bottom value used during computation
     * @param left the numeric left value used during computation
     */
    public Spacing(int top, int right, int bottom, int left) {
        this.top = top;
        this.right = right;
        this.bottom = bottom;
        this.left = left;
    }

    /**
     * Parses the provided input value into the internal type expected by this API.
     * @param value the value to assign, parse, or otherwise process
     * @return the parsed value produced from the provided input
     */
    public static Spacing parse(Object value) {
        if (value == null) {
            return new Spacing();
        }

        if (value instanceof Number num) {
            return new Spacing(num.intValue());
        }

        if (value instanceof String str) {
            str = str.trim();
            String[] parts = str.split("\\s+");

            if (parts.length == 1) {
                int all = Integer.parseInt(parts[0]);
                return new Spacing(all);
            } else if (parts.length == 2) {
                int vertical = Integer.parseInt(parts[0]);
                int horizontal = Integer.parseInt(parts[1]);
                return new Spacing(vertical, horizontal);
            } else if (parts.length == 3) {
                int top = Integer.parseInt(parts[0]);
                int horizontal = Integer.parseInt(parts[1]);
                int bottom = Integer.parseInt(parts[2]);
                return new Spacing(top, horizontal, bottom, horizontal);
            } else if (parts.length == 4) {
                int top = Integer.parseInt(parts[0]);
                int right = Integer.parseInt(parts[1]);
                int bottom = Integer.parseInt(parts[2]);
                int left = Integer.parseInt(parts[3]);
                return new Spacing(top, right, bottom, left);
            }
        }

        throw new IllegalArgumentException("Invalid spacing format: " + value);
    }

    
    /**
     * Returns the current top stored on this instance.
     * @param getHorizontal( the get horizontal( input used by this operation
     * @return the current top value
     */
    public int getTop() { return top; }
    public int getRight() { return right; }
    public int getBottom() { return bottom; }
    public int getLeft() { return left; }

    public void setTop(int top) { this.top = top; }
    public void setRight(int right) { this.right = right; }
    public void setBottom(int bottom) { this.bottom = bottom; }
    public void setLeft(int left) { this.left = left; }

    /**
     * Get total horizontal spacing (left + right)
     */
    public int getHorizontal() {
        return left + right;
    }

    /**
     * Returns the current vertical stored on this instance.
     * @return the current vertical value
     */
    public int getVertical() {
        return top + bottom;
    }

    /**
     * Creates and returns a copy of the current value state.
     * @return the computed result produced by this operation
     */
    public Spacing copy() {
        return new Spacing(top, right, bottom, left);
    }

    /**
     * Builds a readable representation of the current object state for logging and debugging.
     * @return a readable string describing the current object state
     */
    @Override
    public String toString() {
        if (top == bottom && right == left) {
            if (top == right) {
                return String.valueOf(top);
            } else {
                return top + " " + right;
            }
        }
        return top + " " + right + " " + bottom + " " + left;
    }
}
