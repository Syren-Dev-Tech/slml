package tech.syren_dev.lib.slml.elements.items;

import tech.syren_dev.lib.slml.builder.Dimension;
import tech.syren_dev.lib.slml.builder.DimensionParser;
import tech.syren_dev.lib.slml.elements.base.BaseUIElement;
import tech.syren_dev.lib.slml.helpers.ItemNameHelper;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import org.w3c.dom.Element;

/**
 * An element for rendering item names.
 * Minimal implementation during refactoring.
 */
public class ItemNameElement extends BaseUIElement {
    private String itemId = "";
    private String itemNbt = "";
    private String displayText = "";
    private final Font font;
    private int textColor = 0xFFFFFF;
    private boolean explicitDisplayText = false;

    public ItemNameElement(int x, int y, int width, int height, Font font) {
        super(x, y, width, height);
        this.font = font;
    }

    public ItemNameElement(Dimension x, Dimension y, Dimension width, Dimension height, Font font) {
        super(x, y, width, height);
        this.font = font;
    }

    public static ItemNameElement fromXml(Element xmlElement, Font font) {
        String itemId = xmlElement.hasAttribute("item") ? xmlElement.getAttribute("item") : xmlElement.getTextContent().trim();
        var dims = DimensionParser.parseAllDimensionsFromXmlWithAutoDefaults(xmlElement, 0, 0);
        ItemNameElement element = new ItemNameElement(dims[0], dims[1], dims[2], dims[3], font);
        element.itemId = itemId;
        element.itemNbt = xmlElement.getAttribute(xmlElement.hasAttribute("itemNbt") ? "itemNbt" : "item-nbt");
        element.refreshDisplayTextFromItem();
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
        refreshDisplayTextFromItem();
        markLayoutDirty();
    }

    public void setItemNbt(String itemNbt) {
        this.itemNbt = itemNbt;
        refreshDisplayTextFromItem();
        markLayoutDirty();
    }

    public String getItemId() {
        return itemId;
    }

    public String getItemNbt() {
        return itemNbt;
    }

    /**
     * Sets the display text for the item name.
     *
     * @param text The text to set
     */
    public void setDisplayText(String text) {
        this.displayText = text;
        this.explicitDisplayText = true;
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

    private void refreshDisplayTextFromItem() {
        if (explicitDisplayText) {
            return;
        }
        if (itemId == null || itemId.isBlank()) {
            displayText = "";
            return;
        }
        displayText = ItemNameHelper.getTranslatedItemName(itemId, itemNbt);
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
