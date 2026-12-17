package tech.syren_dev.lib.slml.elements;

import tech.syren_dev.lib.slml.builder.Dimension;
import tech.syren_dev.lib.slml.builder.DimensionParser;
import tech.syren_dev.lib.slml.builder.LabelStyle;
import tech.syren_dev.lib.slml.elements.base.BaseUIElement;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import org.w3c.dom.Element;

/** Text with matching styled measurement and rendering. */
public class TextElement extends BaseUIElement {
    private String text;
    private final Font font;
    private LabelStyle labelStyle = LabelStyle.parse("");
    private final boolean autoWidth;
    private final boolean autoHeight;

    public TextElement(int x, int y, int width, int height, String text, Font font) {
        this(Dimension.parse(x), Dimension.parse(y), Dimension.parse(width), Dimension.parse(height), text, font);
    }

    public TextElement(Dimension x, Dimension y, Dimension width, Dimension height, String text, Font font) {
        super(x, y, width, height);
        this.text = text;
        this.font = font;
        autoWidth = width.isAuto();
        autoHeight = height.isAuto();
    }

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

    @Override
    public void updateComputedDimensions() {
        if (autoHeight) this.height = Dimension.parse(labelStyle.height() + getPadding().getTop() + getPadding().getBottom());
        if (autoWidth) this.width = Dimension.parse(Math.max(1, labelStyle.width(font, text)) + getPadding().getLeft() + getPadding().getRight());
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        renderBackgroundAndBorder(graphics);
        int color = getRenderStyle().hasTextColor() ? getRenderStyle().getTextColor() : 0xFFFFFFFF;
        labelStyle.draw(graphics, font, text, getX() + getPadding().getLeft(), getY() + getPadding().getTop(),
                getWidth() - getPadding().getLeft() - getPadding().getRight(),
                getHeight() - getPadding().getTop() - getPadding().getBottom(), color, false);
    }

    public String getText() { return text; }

    public void setText(String text) {
        this.text = text;
        updateComputedDimensions();
        markLayoutDirty();
    }

    public void setTextColor(int color) { getRenderStyle().setTextColor(color); }
}
