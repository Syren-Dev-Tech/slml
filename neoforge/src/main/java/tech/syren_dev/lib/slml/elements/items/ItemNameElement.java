package tech.syren_dev.lib.slml.elements.items;

import tech.syren_dev.lib.slml.builder.Dimension;
import tech.syren_dev.lib.slml.elements.base.BaseUIElement;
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

    public void updateComputedDimensions() {
        // Calculate height from font if not explicitly set (only for auto dimensions)
        if (getHeightDimension().isAuto() && font != null) {
            this.height = Dimension.parse(Math.max(font.lineHeight, 8));
        }
        // Only compute width from text if it's auto, NOT if it's percentage-based
        if (getWidthDimension().isAuto() && font != null && !displayText.isEmpty()) {
            int textWidth = font.width(displayText);
            this.width = Dimension.parse(Math.max(textWidth, 1));
        }
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        // Text rendering requires proper GuiGraphics pose stack management
        if (font == null || displayText.isEmpty()) {
            return;
        }
        
        graphics.pose().pushPose();
        try {
            graphics.drawString(font, displayText, this.getX(), this.getY(), textColor);
        } finally {
            graphics.pose().popPose();
        }
    }

    public void setItemId(String itemId) {
        this.itemId = itemId;
        markLayoutDirty();
    }

    /**
     * Sets the display text for the item name.
     *
     * @param text The text to set
     */
    public void setDisplayText(String text) {
        this.displayText = text;
        markLayoutDirty();
    }

    /**
     * Gets the current display text.
     *
     * @return the display text
     */
    public String getDisplayText() {
        return displayText;
    }

    /**
     * Sets the text color for the item name.
     *
     * @param color The color to set
     */
    public void setTextColor(int color) {
        this.textColor = color;
    }
}
