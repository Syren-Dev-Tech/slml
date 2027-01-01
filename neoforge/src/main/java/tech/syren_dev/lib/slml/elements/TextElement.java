package tech.syren_dev.lib.slml.elements;

import tech.syren_dev.lib.slml.builder.Dimension;
import tech.syren_dev.lib.slml.builder.DimensionParser;
import tech.syren_dev.lib.slml.builder.LabelStyle;
import tech.syren_dev.lib.slml.elements.base.LabelElement;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import org.w3c.dom.Element;

/** 
 * Displays styled text content with support for animations, text transformations, and wrapping.
 * Extends LabelElement to provide full text rendering capabilities with customizable styling.
 */
public class TextElement extends LabelElement {
    /**
     * Creates a new TextElement instance and initializes the internal state required for safe use by callers.
     * @param x the horizontal coordinate in pixels
     * @param y the vertical coordinate in pixels
     * @param width the width in pixels for the target region
     * @param height the height in pixels for the target region
     * @param text the string value representing text
     * @param font the font renderer used to measure and draw text
     */
    public TextElement(int x, int y, int width, int height, String text, Font font) {
        this(Dimension.parse(x), Dimension.parse(y), Dimension.parse(width), Dimension.parse(height), text, font);
    }

    /**
     * Creates a new TextElement instance and initializes the internal state required for safe use by callers.
     * @param x the horizontal coordinate in pixels
     * @param y the vertical coordinate in pixels
     * @param width the width in pixels for the target region
     * @param height the height in pixels for the target region
     * @param text the string value representing text
     * @param font the font renderer used to measure and draw text
     */
    public TextElement(Dimension x, Dimension y, Dimension width, Dimension height, String text, Font font) {
        super(x, y, width, height, text, font);
    }

    /**
     * Creates and returns an instance from the provided xml source data.
     * @param xmlElement the XML element that provides source attributes and child nodes
     * @param font the font renderer used to measure and draw text
     * @return the computed result produced by this operation
     */
    public static TextElement fromXml(Element xmlElement, Font font) {
        String text = xmlElement.hasAttribute("text") ? xmlElement.getAttribute("text") : xmlElement.getTextContent().trim();
        TextElement element = new TextElement(
                DimensionParser.parseDimensionFromXml(xmlElement, "x", 0),
                DimensionParser.parseDimensionFromXml(xmlElement, "y", 0),
                DimensionParser.parseDimensionFromXmlAutoDefault(xmlElement, "width"),
                DimensionParser.parseDimensionFromXmlAutoDefault(xmlElement, "height"), text, font);
        element.labelStyle = LabelStyle.parse(xmlElement.getAttribute("style"));
        return element;
    }

    /**
     * Renders this component using the current layout and rendering context.
     * @param graphics the rendering context used to issue draw commands
     * @param mouseX the mouse X position in screen coordinates
     * @param mouseY the mouse Y position in screen coordinates
     * @param partialTick the interpolation value for smooth frame rendering
     */
    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        renderBackgroundAndBorder(graphics);
        int color = getRenderStyle().hasTextColor() ? getRenderStyle().getTextColor() : 0xFFFFFFFF;
        labelStyle.draw(graphics, font, label, getX() + getPadding().getLeft(), getY() + getPadding().getTop(),
                getWidth() - getPadding().getHorizontal(), getHeight() - getPadding().getVertical(), color, false);
    }

    /**
     * Returns the current text stored on this instance.
     * @param text the text input used by this operation
     * @param content the content input used by this operation
     * @param text the text input used by this operation
     * @return the current text value
     */
    public String getText() { return label; }

    /**
     * Sets the text content and triggers a layout recalculation.
     * 
     * Updates the label text, recalculates dimensions based on content, and
     * marks the layout as dirty to trigger a re-render.
     *
     * @param text The new text content to display
     */
    public void setText(String text) {
        this.label = text;
        updateComputedDimensions();
        markLayoutDirty();
    }

    /**
     * Sets the text color for this element.
     *
     * @param color The ARGB color value (0xAARRGGBB format)
     */
    public void setTextColor(int color) { getRenderStyle().setTextColor(color); }
}
