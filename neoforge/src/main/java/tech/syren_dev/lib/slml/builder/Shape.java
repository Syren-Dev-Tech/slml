package tech.syren_dev.lib.slml.builder;

import net.minecraft.client.gui.GuiGraphics;

/** Horizontal spans in a unit square, scaled to the element's pixel bounds. */
public enum Shape {
    RECTANGLE, ELLIPSE, DIAMOND, ARROW_RIGHT, ARROW_LEFT, ARROW_UP, ARROW_DOWN, FLAME;

    /**
     * Performs the draw operation for this instance.
     * @param g the g input used by this operation
     * @param x the horizontal coordinate in pixels
     * @param y the vertical coordinate in pixels
     * @param width the width in pixels for the target region
     * @param height the height in pixels for the target region
     * @param color the numeric color value used during computation
     */
    public void draw(GuiGraphics g, int x, int y, int width, int height, int color) {
        if (width <= 0 || height <= 0)
            return;
        if (this == RECTANGLE) {
            g.fill(x, y, x + width, y + height, color);
            return;
        }
        for (int row = 0; row < height; row++) {
            double v = (row + 0.5) / height;
            double distance = Math.abs(2 * v - 1);
            double half = switch (this) {
                case ELLIPSE -> Math.sqrt(1 - distance * distance) / 2;
                case DIAMOND -> (1 - distance) / 2;
                case ARROW_UP -> v < 0.4 ? v / 0.8 : 0.2;
                case ARROW_DOWN -> v > 0.6 ? (1 - v) / 0.8 : 0.2;
                case FLAME -> v < 0.65 ? v * 0.75 : Math.sqrt(1 - Math.pow((v - 0.65) / 0.35, 2)) / 2;
                default -> 0;
            };
            double left = 0.5 - half, right = 0.5 + half;
            if (this == ARROW_RIGHT || this == ARROW_LEFT) {
                double tail = distance <= 0.4 ? 0 : 0.6;
                double tip = 1 - distance * 0.4;
                left = this == ARROW_RIGHT ? tail : 1 - tip;
                right = this == ARROW_RIGHT ? tip : 1 - tail;
            }
            int start = (int) Math.round(width * left), end = (int) Math.round(width * right);
            if (end > start)
                g.fill(x + start, y + row, x + end, y + row + 1, color);
        }
    }
}
