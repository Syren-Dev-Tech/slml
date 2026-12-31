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
     * Constructs a TextElement with integer position and dimension values.
     *
     * @param x The horizontal position from the left edge (in pixels)
     * @param y The vertical position from the top edge (in pixels)
     * @param width The element width (in pixels)
     * @param height The element height (in pixels)
     * @param text The text content to display
     * @param font The Minecraft Font renderer for text measurement and display
     */
    public TextElement(int x, int y, int width, int height, String text, Font font) {
        this(Dimension.parse(x), Dimension.parse(y), Dimension.parse(width), Dimension.parse(height), text, font);
    }

    /**
     * Constructs a TextElement with Dimension objects for flexible sizing.
     *
     * @param x The horizontal position (supports absolute pixels or percentage)
     * @param y The vertical position (supports absolute pixels or percentage)
     * @param width The element width (supports absolute pixels, percentage, or "auto")
     * @param height The element height (supports absolute pixels, percentage, or "auto")
     * @param text The text content to display
     * @param font The Minecraft Font renderer for text measurement and display
     */
    public TextElement(Dimension x, Dimension y, Dimension width, Dimension height, String text, Font font) {
        super(x, y, width, height, text, font);
    }

    /**
     * Creates a TextElement from XML element attributes.
     * 
     * Parses the following XML attributes:
     * - text: Optional explicit text attribute (overrides element content)
     * - x, y: Position attributes (pixels or percentage)
     * - width, height: Size attributes (pixels, percentage, or "auto")
     * - style: CSS-like style declarations
     *
     * @param xmlElement The XML element to parse
     * @param font The Minecraft Font renderer
     * @return A new TextElement configured from the XML attributes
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
     * Renders the text element with its background, border, and styled text content.
     * 
     * Applies the configured render style (colors, transforms, animations) and draws
     * the text at the computed position with proper padding offset.
     *
     * @param graphics The GuiGraphics context for rendering
     * @param mouseX The current mouse X coordinate
     * @param mouseY The current mouse Y coordinate
     * @param partialTick The partial tick time for smooth animations
     */
    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        renderBackgroundAndBorder(graphics);
        int color = getRenderStyle().hasTextColor() ? getRenderStyle().getTextColor() : 0xFFFFFFFF;
        labelStyle.draw(graphics, font, label, getX() + getPadding().getLeft(), getY() + getPadding().getTop(),
                getWidth() - getPadding().getHorizontal(), getHeight() - getPadding().getVertical(), color, false);
    }

    /**
     * Gets the current text content.
     *
     * @return The text currently displayed in this element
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
