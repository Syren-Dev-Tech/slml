package com.github.syren_dev_tech.slml.elements.items;

import com.github.syren_dev_tech.slml.builder.Dimension;
import com.github.syren_dev_tech.slml.elements.base.BaseUIElement;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.w3c.dom.Element;

/**
 * An element for rendering item names.
 * Minimal implementation during refactoring.
 */
public class ItemNameElement extends BaseUIElement {
    private static final Logger LOGGER = LoggerFactory.getLogger("SLML:ItemNameElement");
    private String itemId = "";
    private String displayText = "";
    private final Font font;
    private int textColor = 0xFFFFFF;

    public ItemNameElement(int x, int y, int width, int height, Font font) {
        super(x, y, width, height);
        this.font = font;
    }

    public ItemNameElement(Dimension x, Dimension y, Dimension width, Dimension height, Font font) {
        super(x, y, width, height);
        this.font = font;
    }

    public static ItemNameElement fromXml(Element xmlElement, Font font) {
        String itemId = xmlElement.getAttribute("item");
        ItemNameElement element = new ItemNameElement(0, 0, 100, 20, font);
        element.itemId = itemId;
        return element;
    }

    @Override
    public void updateComputedDimensions() {
        // Simple implementation - calculate width from display text
        if (this.getWidth() <= 0 && font != null) {
            int textWidth = font.width(displayText);
            this.setWidth(Math.max(textWidth, 1));
        }
        if (this.getHeight() <= 0 && font != null) {
            this.setHeight(font.lineHeight);
        }
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        // Minimal render - just draw text
        if (font != null && !displayText.isEmpty()) {
            graphics.drawString(font, displayText, this.getX(), this.getY(), textColor);
        }
    }

    public void setItemId(String itemId) {
        this.itemId = itemId;
        markLayoutDirty();
    }

    public void setDisplayText(String text) {
        this.displayText = text;
        markLayoutDirty();
    }

    public String getDisplayText() {
        return displayText;
    }

    public void setTextColor(int color) {
        this.textColor = color;
    }
}
