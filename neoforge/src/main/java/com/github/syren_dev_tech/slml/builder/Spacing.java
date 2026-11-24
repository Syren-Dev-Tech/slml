package com.github.syren_dev_tech.slml.builder;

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
     * Default constructor - all zeros
     */
    public Spacing() {
        this.top = 0;
        this.right = 0;
        this.bottom = 0;
        this.left = 0;
    }

    /**
     * Constructor with all edges equal
     */
    public Spacing(int all) {
        this.top = all;
        this.right = all;
        this.bottom = all;
        this.left = all;
    }

    /**
     * Constructor with vertical and horizontal
     */
    public Spacing(int vertical, int horizontal) {
        this.top = vertical;
        this.bottom = vertical;
        this.right = horizontal;
        this.left = horizontal;
    }

    /**
     * Constructor with all edges
     */
    public Spacing(int top, int right, int bottom, int left) {
        this.top = top;
        this.right = right;
        this.bottom = bottom;
        this.left = left;
    }

    /**
     * Parse spacing from CSS-like syntax:
     * "10" → all edges 10
     * "10 20" → top/bottom 10, left/right 20
     * "10 20 30" → top 10, left/right 20, bottom 30
     * "10 20 30 40" → top 10, right 20, bottom 30, left 40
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

    // Getters and setters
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
     * Get total vertical spacing (top + bottom)
     */
    public int getVertical() {
        return top + bottom;
    }

    /**
     * Create a copy of this spacing
     */
    public Spacing copy() {
        return new Spacing(top, right, bottom, left);
    }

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
