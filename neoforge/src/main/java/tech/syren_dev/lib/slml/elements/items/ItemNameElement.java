package tech.syren_dev.lib.slml.elements.items;

import tech.syren_dev.lib.slml.builder.Dimension;
import tech.syren_dev.lib.slml.builder.DimensionParser;
import tech.syren_dev.lib.slml.elements.base.BaseUIElement;
import tech.syren_dev.lib.slml.helpers.ItemNameHelper;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import org.w3c.dom.Element;

/**
 * An element for rendering item names. Minimal implementation during refactoring.
 */
public class ItemNameElement extends BaseUIElement {
    private String itemId = "";
    private String itemNbt = "";
    private String displayText = "";
    private final Font font;
    private int textColor = 0xFFFFFF;
    private boolean explicitDisplayText = false;

    /**
     * Creates a new ItemNameElement instance and initializes the internal state required for safe use by callers.
     * @param x the horizontal coordinate in pixels
     * @param y the vertical coordinate in pixels
     * @param width the width in pixels for the target region
     * @param height the height in pixels for the target region
     * @param font the font renderer used to measure and draw text
     */
    public ItemNameElement(int x, int y, int width, int height, Font font) {
        super(x, y, width, height);
        this.font = font;
    }

    /**
     * Creates a new ItemNameElement instance and initializes the internal state required for safe use by callers.
     * @param x the horizontal coordinate in pixels
     * @param y the vertical coordinate in pixels
     * @param width the width in pixels for the target region
     * @param height the height in pixels for the target region
     * @param font the font renderer used to measure and draw text
     */
    public ItemNameElement(Dimension x, Dimension y, Dimension width, Dimension height, Font font) {
        super(x, y, width, height);
        this.font = font;
    }

    /**
     * Creates and returns an instance from the provided xml source data.
     * @param xmlElement the XML element that provides source attributes and child nodes
     * @param font the font renderer used to measure and draw text
     * @return the computed result produced by this operation
     */
    public static ItemNameElement fromXml(Element xmlElement, Font font) {
        String itemId = xmlElement.hasAttribute("item") ? xmlElement.getAttribute("item") : xmlElement.getTextContent().trim();
        var dims = DimensionParser.parseAllDimensionsFromXmlWithAutoDefaults(xmlElement, 0, 0);
        ItemNameElement element = new ItemNameElement(dims[0], dims[1], dims[2], dims[3], font);
        element.itemId = itemId;
        element.itemNbt = xmlElement.getAttribute(xmlElement.hasAttribute("itemNbt") ? "itemNbt" : "item-nbt");
        element.refreshDisplayTextFromItem();
        return element;
    }

    /**
     * Updates internal state based on the provided inputs and current configuration.
     */
    public void updateComputedDimensions() {
        
        if (getHeightDimension().isAuto() && font != null) {
            this.height = Dimension.parse(Math.max(font.lineHeight, 8));
        }
        
        if (getWidthDimension().isAuto() && font != null && !displayText.isEmpty()) {
            int textWidth = font.width(displayText);
            this.width = Dimension.parse(Math.max(textWidth, 1));
        }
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

    /**
     * Updates the item id setting used by this instance in subsequent operations.
     * @param itemId the identifier for item
     */
    public void setItemId(String itemId) {
        this.itemId = itemId;
        refreshDisplayTextFromItem();
        markLayoutDirty();
    }

    /**
     * Updates the item nbt setting used by this instance in subsequent operations.
     * @param itemNbt the string value representing item nbt
     */
    public void setItemNbt(String itemNbt) {
        this.itemNbt = itemNbt;
        refreshDisplayTextFromItem();
        markLayoutDirty();
    }

    /**
     * Returns the current item id stored on this instance.
     * @return the current item id value
     */
    public String getItemId() {
        return itemId;
    }

    /**
     * Returns the current item nbt stored on this instance.
     * @return the current item nbt value
     */
    public String getItemNbt() {
        return itemNbt;
    }

    /**
     * Updates the display text setting used by this instance in subsequent operations.
     * @param text the string value representing text
     */
    public void setDisplayText(String text) {
        this.displayText = text;
        this.explicitDisplayText = true;
        markLayoutDirty();
    }

    /**
     * Returns the current display text stored on this instance.
     * @return the current display text value
     */
    public String getDisplayText() {
        return displayText;
    }

    /**
     * Performs the refresh display text from item operation for this instance.
     */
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
     * Updates the text color setting used by this instance in subsequent operations.
     * @param color the numeric color value used during computation
     */
    public void setTextColor(int color) {
        this.textColor = color;
    }
}
