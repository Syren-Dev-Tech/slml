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
     * Creates a progress element from XML attributes.
     *
     * @param xml source XML element
     * @param solid true to render as a solid shape, false to render as a progress bar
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

    private static double number(Element xml, String key, double fallback) {
        try {
            return Double.parseDouble(xml.getAttribute(key));
        } catch (NumberFormatException ignored) {
            return fallback;
        }
    }

    /**
     * Sets current progress.
     *
     * @param value current value
     * @param max maximum value
     */
    public void setProgress(double value, double max) {
        fraction = max > 0 && Double.isFinite(value) ? Math.clamp(value / max, 0, 1) : 0;
    }

    /**
     * @return normalized progress fraction in [0, 1]
     */
    public double getFraction() {
        return fraction;
    }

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
