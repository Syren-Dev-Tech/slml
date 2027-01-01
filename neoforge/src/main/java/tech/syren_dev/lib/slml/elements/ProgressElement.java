package tech.syren_dev.lib.slml.elements;

import net.minecraft.client.gui.GuiGraphics;
import org.w3c.dom.Element;
import tech.syren_dev.lib.slml.builder.DimensionParser;
import tech.syren_dev.lib.slml.elements.base.BaseUIElement;

/**
 * Renders either a static shape or a directional progress fill inside a shape.
 */
public final class ProgressElement extends BaseUIElement {
    private final boolean solid;
    private double fraction;

    /**
     * Creates a new ProgressElement instance and initializes the internal state required for safe use by callers.
     * @param xml the XML value containing source values to parse
     * @param solid true to enable solid; false to disable it
     */
    public ProgressElement(Element xml, boolean solid) {
        super(
                DimensionParser.parseDimensionFromXml(xml, "x", 0),
                DimensionParser.parseDimensionFromXml(xml, "y", 0),
                DimensionParser.parseDimensionFromXml(xml, "width", solid ? 16 : 24),
                DimensionParser.parseDimensionFromXml(xml, "height", solid ? 16 : 8)
        );
        this.solid = solid;
        if (!solid) {
            setProgress(number(xml, "value", 0), number(xml, "max", 1));
        }
    }

    /**
     * Computes and returns the number operation for this instance.
     * @param xml the XML value containing source values to parse
     * @param key the key used to look up or store associated values
     * @param fallback the numeric fallback value used during computation
     * @return the computed result produced by this operation
     */
    private static double number(Element xml, String key, double fallback) {
        try {
            return Double.parseDouble(xml.getAttribute(key));
        } catch (NumberFormatException ignored) {
            return fallback;
        }
    }

    /**
     * Updates the progress setting used by this instance in subsequent operations.
     * @param value the value to assign, parse, or otherwise process
     * @param max the numeric max value used during computation
     */
    public void setProgress(double value, double max) {
        fraction = max > 0 && Double.isFinite(value) ? Math.clamp(value / max, 0, 1) : 0;
    }

    /**
     * Returns the current fraction stored on this instance.
     * @return the current fraction value
     */
    public double getFraction() {
        return fraction;
    }

    /**
     * Renders this component using the current layout and rendering context.
     * @param g the g input used by this operation
     * @param mouseX the mouse X position in screen coordinates
     * @param mouseY the mouse Y position in screen coordinates
     * @param partialTick the interpolation value for smooth frame rendering
     */
    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        var style = getRenderStyle();
        int x = getX();
        int y = getY();
        int w = getWidth();
        int h = getHeight();
        var shape = style.getShape();

        if (style.hasBorderColor()) {
            shape.draw(g, x, y, w, h, style.getBorderColor());
            int border = Math.max(0, style.getBorderWeight());
            x += border;
            y += border;
            w -= border * 2;
            h -= border * 2;
        }

        if (w <= 0 || h <= 0) {
            return;
        }

        if (solid || fraction == 1) {
            shape.draw(g, x, y, w, h, style.getFillColor());
            return;
        }

        shape.draw(g, x, y, w, h, style.hasBackgroundColor() ? style.getBackgroundColor() : 0xFF555555);

        int dx = (int) Math.round(w * fraction);
        int dy = (int) Math.round(h * fraction);
        if (fraction == 0) {
            return;
        }

        switch (style.getDirection()) {
            case "up" -> g.enableScissor(x, y + h - dy, x + w, y + h);
            case "down" -> g.enableScissor(x, y, x + w, y + dy);
            case "left" -> g.enableScissor(x + w - dx, y, x + w, y + h);
            default -> g.enableScissor(x, y, x + dx, y + h);
        }

        try {
            shape.draw(g, x, y, w, h, style.getFillColor());
        } finally {
            g.disableScissor();
        }
    }
}
