package tech.syren_dev.lib.slml.builder;

import java.util.Locale;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;

/**
 * Shared measurement and drawing for XML text and button labels.
 * Defines properties like font size, weight, and alignment that are common to many UI elements.
 */
public final class LabelStyle {
    private int size = 9;
    private boolean bold;
    private boolean italic;
    private String align = "left";

    /**
     * Parses a LabelStyle from a CSS-like string (e.g., "fontsize:12;fontweight:bold;textalign:center").
     *
     * @param source The source string containing style declarations.
     * @return A new LabelStyle instance populated with parsed properties.
     */
    public static LabelStyle parse(String source) {
        LabelStyle style = new LabelStyle();
        for (String declaration : source.split(";")) {
            String[] pair = declaration.split(":", 2);
            if (pair.length != 2) continue;
            String key = pair[0].trim().replace("-", "").toLowerCase(Locale.ROOT);
            String value = pair[1].trim();
            try {
                switch (key) {
                    case "fontsize" -> style.size = Math.max(1, Integer.parseInt(value));
                    case "fontweight" -> style.bold = value.equalsIgnoreCase("bold");
                    case "fontstyle" -> style.italic = value.equalsIgnoreCase("italic");
                    case "textalign" -> style.align = value;
                    default -> { }
                }
            } catch (NumberFormatException ignored) {
                // Unresolved placeholders or malformed sizes retain the default.
            }
        }
        return style;
    }

    private Component component(String text) {
        return Component.literal(text).withStyle(s -> s.withBold(bold).withItalic(italic));
    }

    /**
     * Gets the height of the text based on the defined font size.
     *
     * @return the height in pixels
     */
    public int height() { return size; }

    /**
     * Calculates the width of the text given a Font and the text string.
     *
     * @param font The Minecraft Font renderer.
     * @param text The text to measure.
     * @return the width in pixels
     */
    public int width(Font font, String text) {
        return (int) Math.ceil((font == null ? text.length() * 6 : font.width(component(text))) * size / 9f);
    }

    /**
     * Draws the text using the style properties.
     *
     * @param graphics The GuiGraphics used for rendering.
     * @param font The Minecraft Font renderer.
     * @param text The text to draw.
     * @param x The x coordinate of the start of the text.
     * @param y The y coordinate of the start of the text.
     * @param width The maximum width available for the text.
     * @param height The maximum height available for the text.
     * @param color The color of the text.
     * @param button Whether the text is part of a button (influences vertical centering).
     */
    public void draw(GuiGraphics graphics, Font font, String text, int x, int y,
                     int width, int height, int color, boolean button) {
        if (font == null || text.isEmpty()) return;
        int textWidth = width(font, text);
        int offset = button || "center".equals(align) ? (width - textWidth) / 2
                : "right".equals(align) ? width - textWidth : 0;
        graphics.pose().pushPose();
        try {
            graphics.pose().translate(x + offset, y + (button ? (height - size) / 2 : 0), 0);
            graphics.pose().scale(size / 9f, size / 9f, 1);
            graphics.drawString(font, component(text), 0, 0, color);
        } finally {
            graphics.pose().popPose();
        }
    }
}
