package com.github.syren_dev_tech.slml.elements;

import com.github.syren_dev_tech.slml.builder.Dimension;
import com.github.syren_dev_tech.slml.builder.DimensionParser;
import com.github.syren_dev_tech.slml.elements.base.BaseUIElement;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.w3c.dom.Element;

/**
 * A text display element.
 * Minimal implementation during refactoring.
 */
public class TextElement extends BaseUIElement {
    private static final Logger LOGGER = LoggerFactory.getLogger("SLML:TextElement");
    private String text = "";
    private final Font font;
    private int textColor = 0xFFFFFF;

    public TextElement(int x, int y, int width, int height, String text, Font font) {
        super(x, y, width, height);
        this.text = text;
        this.font = font;
    }

    public TextElement(Dimension x, Dimension y, Dimension width, Dimension height, String text, Font font) {
        super(x, y, width, height);
        this.text = text;
        this.font = font;
    }

    public static TextElement fromXml(Element xmlElement, Font font) {
        String text = xmlElement.getTextContent() != null ? xmlElement.getTextContent().trim() : "";
        
        // Parse positioning and sizing from XML attributes
        Dimension x = DimensionParser.parseDimensionFromXml(xmlElement, "x", 0);
        Dimension y = DimensionParser.parseDimensionFromXml(xmlElement, "y", 0);
        Dimension width = DimensionParser.parseDimensionFromXmlAutoDefault(xmlElement, "width");
        Dimension height = DimensionParser.parseDimensionFromXmlAutoDefault(xmlElement, "height");
        
        return new TextElement(x, y, width, height, text, font);
    }

    @Override
    public void updateComputedDimensions() {
        // Simple implementation - calculate width from text
        if (this.getWidth() <= 0 && font != null) {
            int textWidth = font.width(text);
            this.setWidth(Math.max(textWidth, 1));
        }
        if (this.getHeight() <= 0 && font != null) {
            this.setHeight(font.lineHeight);
        }
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        // Minimal render - just draw text
        if (font != null) {
            graphics.drawString(font, text, this.getX(), this.getY(), textColor);
        }
    }

    public String getText() {
        return text;
    }

    public void setText(String text) {
        this.text = text;
        markLayoutDirty();
    }

    public void setTextColor(int color) {
        this.textColor = color;
    }
}
