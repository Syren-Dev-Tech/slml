package com.github.syren_dev_tech.slml.builder;

import com.github.syren_dev_tech.slml.helpers.ItemNameHelper;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.w3c.dom.Element;

/**
 * An item-name element that displays the translated name of an item. Takes an item ID (e.g., "minecraft:dirt") and renders its localized name.
 */
public class ItemNameElement extends BaseUIElement {
    private static final Logger LOGGER = LoggerFactory.getLogger("SLML:ItemNameElement");

    private String itemId;
    private String displayText;
    private TextStyle style;
    private final Font font;
    private boolean autoSizeFromText = false;

    public ItemNameElement(int x, int y, String itemId, Font font) {
        super(x, y, 0, 0);
        this.itemId = itemId != null ? itemId : "";
        this.font = font;
        this.style = new TextStyle();
        this.autoSizeFromText = true;
        updateDisplayText();
    }

    public ItemNameElement(Dimension x, Dimension y, String itemId, Font font) {
        super(x, y, Dimension.parse("auto"), Dimension.parse("auto"));
        this.itemId = itemId != null ? itemId : "";
        this.font = font;
        this.style = new TextStyle();
        this.autoSizeFromText = true;
        updateDisplayText();
        LOGGER.debug("ItemNameElement constructor: itemId='{}', displayText='{}', font={}, size={}x{}", this.itemId, this.displayText, font != null ? "set" : "null", this.width, this.height);
    }

    /**
     * Constructor with explicit pixel dimensions. Used for dynamic element creation where size is pre-calculated.
     */
    public ItemNameElement(int x, int y, int width, int height, String itemId, Font font) {
        super(x, y, width, height);
        this.itemId = itemId != null ? itemId : "";
        this.font = font;
        this.style = new TextStyle();
        this.autoSizeFromText = false;
        updateDisplayText();
    }

    /**
     * Create an ItemNameElement from an XML element. Expected XML attributes: item (required), x, y, width, height, flexGrow (optional)
     */
    public static ItemNameElement fromXml(Element xmlElement, Font font) {
        LOGGER.debug("ItemNameElement.fromXml called");

        String itemId = xmlElement.getAttribute("item");
        if (itemId.isEmpty()) {
            String id = xmlElement.getAttribute("id");
            if (id.isEmpty())
                id = "(no id)";
            LOGGER.error("ItemNameElement {} missing required item attribute", id);
            throw new IllegalArgumentException("ItemNameElement " + id + " missing required item attribute");
        }

        LOGGER.debug("ItemNameElement.fromXml: item='{}'", itemId);

        // Parse position dimensions
        Dimension x = DimensionParser.parseDimensionFromXml(xmlElement, "x", 0);
        Dimension y = DimensionParser.parseDimensionFromXml(xmlElement, "y", 0);

        // Parse size dimensions - use "auto" if not specified so they can be auto-sized from content
        Dimension width = !xmlElement.getAttribute("width").isEmpty() 
            ? DimensionParser.parseDimensionFromXml(xmlElement, "width", 0)
            : Dimension.parse("auto");
        Dimension height = !xmlElement.getAttribute("height").isEmpty()
            ? DimensionParser.parseDimensionFromXml(xmlElement, "height", 0)
            : Dimension.parse("auto");

        LOGGER.debug("ItemNameElement.fromXml: item='{}', Position: x={}, y={}, Size: width={}, height={}", itemId, x, y, width, height);

        ItemNameElement element = new ItemNameElement(x, y, itemId, font);

        // Determine what needs auto-sizing
        boolean hasExplicitWidth = !xmlElement.getAttribute("width").isEmpty();
        boolean hasExplicitHeight = !xmlElement.getAttribute("height").isEmpty();

        // Override auto dimensions with explicit ones if provided
        if (hasExplicitWidth || hasExplicitHeight) {
            element.setSizeDimensions(width, height);
            LOGGER.debug("ItemNameElement: set explicit dimensions width={}, height={}", width, height);
        } else {
            // Both auto - dimensions were already set in constructor with auto values
            // Call updateComputedDimensions to calculate actual sizes
            element.updateComputedDimensions();
            LOGGER.debug("ItemNameElement: auto-sized both dimensions to {}x{}", element.width, element.height);
        }

        // Parse flexGrow if present
        String flexGrowStr = xmlElement.getAttribute("flexGrow");
        if (flexGrowStr.isEmpty()) {
            flexGrowStr = xmlElement.getAttribute("flex-grow");
        }
        if (!flexGrowStr.isEmpty()) {
            try {
                int flexGrow = Integer.parseInt(flexGrowStr);
                element.setFlexGrow(flexGrow);
            } catch (NumberFormatException e) {
                LOGGER.warn("ItemNameElement.fromXml: Failed to parse flexGrow: {}", flexGrowStr);
            }
        }

        LOGGER.debug("ItemNameElement created: id={} item='{}' displayText='{}' final size={}x{}", element.getId() != null ? element.getId() : "(no id)", itemId, element.displayText, element.width, element.height);

        return element;
    }

    /**
     * Update the display text by translating the item ID.
     */
    private void updateDisplayText() {
        this.displayText = ItemNameHelper.getTranslatedItemName(itemId);
        LOGGER.debug("ItemNameElement.updateDisplayText: item='{}' -> displayText='{}'", itemId, displayText);
        if (this.displayText == null || this.displayText.isEmpty()) {
            LOGGER.warn("ItemNameElement.updateDisplayText: displayText is null or empty for item='{}'", itemId);
        }
        updateSize();
    }

    public void setItemId(String itemId) {
        String oldId = this.itemId;
        this.itemId = itemId != null ? itemId : "";
        updateDisplayText();
        LOGGER.debug("ItemNameElement.setItemId for {}: '{}' -> '{}' (displayText: '{}', size: {}x{})", getId() != null ? getId() : "(unnamed)", oldId, this.itemId, displayText, this.width, this.height);
    }

    public String getItemId() {
        return itemId;
    }

    public String getDisplayText() {
        return displayText;
    }

    public TextStyle getStyle() {
        return style;
    }

    public void setStyle(TextStyle style) {
        this.style = style;
    }

    private void updateSize() {
        // Auto-size any dimension that is 0
        if (this.width == 0) {
            // Width not set - calculate from text
            int calculatedWidth = font.width(displayText);
            this.width = Math.max(calculatedWidth, 1);
        }
        if (this.height == 0) {
            // Height not set - use font's rendering definition for line height
            this.height = font != null ? font.lineHeight : 9; // Use font's line height or fallback to 9
        }
    }

    /**
     * Override updateComputedDimensions to handle auto-sizing from text content. When width or height dimensions are auto, recalculate from item name instead of using resolved (0) value.
     */
    @Override
    public void updateComputedDimensions() {
        // Resolve position dimensions normally
        this.x = xDimension.resolve(parentWidth);
        this.y = yDimension.resolve(parentHeight);

        // Handle width: check if auto before using resolved value
        if (widthDimension.isAuto()) {
            int calculatedWidth = font != null ? font.width(displayText) : (displayText != null ? displayText.length() * 6 : 0);
            this.width = Math.max(calculatedWidth, 1);
            LOGGER.trace("ItemNameElement.updateComputedDimensions: width is auto, calculated from text '{}': {}", displayText, this.width);
        } else {
            this.width = widthDimension.resolve(parentWidth);
        }

        // Handle height: check if auto before using resolved value
        if (heightDimension.isAuto()) {
            this.height = font != null ? font.lineHeight : 9; // Use font's rendering definition or fallback to 9
            LOGGER.trace("ItemNameElement.updateComputedDimensions: height is auto, using font line height: {}", this.height);
        } else {
            this.height = heightDimension.resolve(parentHeight);
        }

        // Ensure height is never 0
        if (this.height <= 0) {
            this.height = font != null ? font.lineHeight : 9;
            LOGGER.warn("ItemNameElement.updateComputedDimensions: height resolved to {}, using font line height: {}", heightDimension.resolve(parentHeight), this.height);
        }
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        if (!isValidForRendering()) {
            return;
        }
        try {
            performRender(graphics);
        } catch (Exception e) {
            LOGGER.error("Error rendering item-name element", e);
        }
    }

    private boolean isValidForRendering() {
        if (displayText == null || displayText.isEmpty()) {
            LOGGER.trace("ItemNameElement.render: {} - text is {}, skipping", getId() != null ? getId() : "(unnamed)", displayText == null ? "null" : "empty");
            return false;
        }

        if (this.width <= 0 || this.height <= 0) {
            LOGGER.warn("ItemNameElement.render: {} has 0 size ({}x{}), item='{}', skipping", getId() != null ? getId() : "(unnamed)", width, height, itemId);
            return false;
        }

        if (font == null) {
            LOGGER.error("ItemNameElement.render: {} - font is null, cannot render", getId() != null ? getId() : "(unnamed)");
            return false;
        }

        return true;
    }

    private void performRender(GuiGraphics graphics) {
        String formattedText = style.buildFormattingCode() + displayText;
        int renderColor = style.getColor();
        String elementId = getId() != null ? getId() : "(unnamed)";

        LOGGER.trace("ItemNameElement.render: {} at ({},{}) size {}x{} color=0x{} item='{}' text='{}'", elementId, x, y, width, height, Integer.toHexString(renderColor), itemId, formattedText);

        graphics.drawString(font, Component.literal(formattedText), x, y, renderColor);
        LOGGER.trace("ItemNameElement.render: {} - item name rendered successfully", elementId);
    }
}
