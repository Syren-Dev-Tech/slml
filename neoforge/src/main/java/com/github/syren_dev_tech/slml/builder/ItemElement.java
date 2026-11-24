package com.github.syren_dev_tech.slml.builder;

import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.w3c.dom.Element;

/**
 * An element for rendering Minecraft items with their textures. Takes an item name (e.g., "minecraft:wheat") and renders the item icon. Optionally displays the item count in the bottom-right corner when showCount is enabled.
 */
public class ItemElement extends BaseUIElement {
    private static final Logger LOGGER = LoggerFactory.getLogger("SLML:ItemElement");
    private static final int BASE_ITEM_SIZE = 16; // Minecraft's default item icon size
    private static final float DEFAULT_SCALE = 1.0f; // Default scale if not specified

    private ResourceLocation itemName;
    private ItemStack itemStack;
    private boolean showCount;
    private int count;
    private int stackSize = 1; // Display stack size (default 1, can exceed max stack limit)
    private float scale = DEFAULT_SCALE; // Initialize to default scale (not 0!)
    private final Font font;
    private int lastMouseX = -1;
    private int lastMouseY = -1;
    private boolean isHovering = false;

    public ItemElement(int x, int y, int width, int height, ResourceLocation itemName, Font font) {
        super(x, y, width, height);
        this.itemName = itemName;
        this.font = font;
        this.showCount = false;
        this.count = 1;
        this.stackSize = 1;
        this.scale = 1.0f;
        this.itemStack = ItemStack.EMPTY;
        loadItemStack();
    }

    public ItemElement(Dimension x, Dimension y, Dimension width, Dimension height, ResourceLocation itemName, Font font) {
        super(x, y, width, height);
        this.itemName = itemName;
        this.font = font;
        this.showCount = false;
        this.count = 1;
        this.stackSize = 1;
        this.scale = 1.0f;
        this.itemStack = ItemStack.EMPTY;
        loadItemStack();
    }

    /**
     * Create an ItemElement from an XML element. Expected XML attributes: item (required), x, y, width, height, showCount (optional), count (optional), stackSize (optional)
     */
    public static ItemElement fromXml(Element xmlElement, Font font) {
        String itemIdStr = xmlElement.getAttribute("item");
        if (itemIdStr.isEmpty()) {
            String id = xmlElement.getAttribute("id");
            if (id.isEmpty())
                id = "(no id)";
            LOGGER.error("ItemElement {} missing required item attribute", id);
            throw new IllegalArgumentException("ItemElement " + id + " missing required item attribute");
        }

        LOGGER.debug("ItemElement.fromXml(): Creating element with item ID: {}", itemIdStr);
        ResourceLocation itemName = ResourceLocation.parse(itemIdStr);

        // Parse dimensions - default to auto sizing if not specified
        // This allows flex/grid layouts to properly size items
        Dimension x = DimensionParser.parseDimensionFromXml(xmlElement, "x", 0);
        Dimension y = DimensionParser.parseDimensionFromXml(xmlElement, "y", 0);
        Dimension width = !xmlElement.getAttribute("width").isEmpty()
            ? DimensionParser.parseDimensionFromXml(xmlElement, "width", 0)
            : Dimension.parse("auto");
        Dimension height = !xmlElement.getAttribute("height").isEmpty()
            ? DimensionParser.parseDimensionFromXml(xmlElement, "height", 0)
            : Dimension.parse("auto");

        LOGGER.debug("ItemElement.fromXml(): Dimensions parsed - x={}, y={}, width={}, height={}", x, y, width, height);

        ItemElement element = new ItemElement(x, y, width, height, itemName, font);

        String showCountStr = xmlElement.getAttribute("showCount");
        if (!showCountStr.isEmpty()) {
            element.showCount = Boolean.parseBoolean(showCountStr);
            LOGGER.debug("ItemElement.fromXml(): showCount set to {}", element.showCount);
        }

        String countStr = xmlElement.getAttribute("count");
        if (!countStr.isEmpty()) {
            try {
                element.count = Integer.parseInt(countStr);
                LOGGER.debug("ItemElement.fromXml(): count set to {}", element.count);
            } catch (NumberFormatException e) {
                LOGGER.warn("ItemElement.fromXml(): Failed to parse count: {}", countStr);
            }
        }

        String stackSizeStr = xmlElement.getAttribute("stackSize");
        if (!stackSizeStr.isEmpty()) {
            try {
                element.stackSize = Integer.parseInt(stackSizeStr);
                element.stackSize = Math.max(1, element.stackSize); // Ensure at least 1
                LOGGER.debug("ItemElement.fromXml(): stackSize set to {}", element.stackSize);
            } catch (NumberFormatException e) {
                LOGGER.warn("ItemElement.fromXml(): Failed to parse stackSize: {}", stackSizeStr);
            }
        }

        String scaleStr = xmlElement.getAttribute("scale");
        if (!scaleStr.isEmpty()) {
            try {
                float scaleValue = Float.parseFloat(scaleStr);
                element.setScale(scaleValue); // Use setScale() to trigger dimension recalculation
            } catch (NumberFormatException e) {
                LOGGER.warn("ItemElement.fromXml(): Failed to parse scale: {}", scaleStr);
            }
        }

        LOGGER.debug("ItemElement.fromXml(): Successfully created ItemElement with item: {}", itemName);
        return element;
    }

    /**
     * Load the ItemStack from the registry using the item name.
     */
    private void loadItemStack() {
        try {
            LOGGER.debug("ItemElement.loadItemStack(): Attempting to load item from registry: {}", itemName);
            Item item = BuiltInRegistries.ITEM.get(itemName);
            LOGGER.debug("ItemElement.loadItemStack(): Registry lookup returned: {}", item != null ? item.toString() : "null");

            if (item != null && !item.equals(net.minecraft.world.item.Items.AIR)) {
                this.itemStack = new ItemStack(item, count);
                LOGGER.debug("ItemElement.loadItemStack(): Successfully loaded item: {} -> {} (stack empty: {})", itemName, item.getDescription().getString(), itemStack.isEmpty());
            } else {
                LOGGER.warn("ItemElement.loadItemStack(): Item not found in registry or is AIR: {}", itemName);
                this.itemStack = ItemStack.EMPTY;
            }
        } catch (Exception e) {
            LOGGER.error("ItemElement.loadItemStack(): Failed to load item: {}", itemName, e);
            this.itemStack = ItemStack.EMPTY;
        }
    }

    public void setItem(ResourceLocation itemName) {
        this.itemName = itemName;
        loadItemStack();
    }

    public void setCount(int count) {
        this.count = Math.max(1, count);
        if (!itemStack.isEmpty()) {
            itemStack.setCount(this.count);
        }
    }

    public void setStackSize(int stackSize) {
        this.stackSize = Math.max(1, stackSize);
        // Update the ItemStack's display count to match stackSize
        // The ItemStack will clamp this to its max stack size automatically
        if (!itemStack.isEmpty()) {
            itemStack.setCount(this.stackSize);
        }
    }

    public int getStackSize() {
        return stackSize;
    }

    public ResourceLocation getItemName() {
        return itemName;
    }

    public ItemStack getItemStack() {
        return itemStack;
    }

    public void setShowCount(boolean showCount) {
        this.showCount = showCount;
    }

    /**
     * Get the scale factor for this item element.
     * 
     * @return scale factor (1.0 = 16x16, 2.0 = 32x32, etc.)
     */
    public float getScale() {
        return scale;
    }

    /**
     * Set the scale factor for this item element. Updates dimensions immediately if auto-sized to reflect new scaled size.
     * 
     * @param scale scale factor (must be positive)
     */
    public void setScale(float scale) {
        if (scale > 0) {
            this.scale = scale;
            LOGGER.debug("ItemElement.setScale(): scale set to {}", scale);
            // Recalculate dimensions to reflect new scale
            // This ensures parent containers and sibling positioning account for scaled size
            updateComputedDimensions();
        } else {
            LOGGER.warn("ItemElement.setScale(): Invalid scale value {}, must be positive", scale);
        }
    }

    /**
     * Update mouse position and hover state. Called by parent container during render to track tooltip.
     */
    public void setLastMousePosition(int mouseX, int mouseY) {
        this.lastMouseX = mouseX;
        this.lastMouseY = mouseY;
        this.isHovering = isMouseInside(mouseX, mouseY);
    }

    /**
     * Check if mouse is currently hovering over this item.
     */
    public boolean isMouseOver() {
        return isHovering;
    }

    /**
     * Get the last tracked mouse position.
     */
    public int getLastMouseX() {
        return lastMouseX;
    }

    /**
     * Get the last tracked mouse position.
     */
    public int getLastMouseY() {
        return lastMouseY;
    }

    /**
     * Override updateComputedDimensions to handle auto-sizing and scaling. Items base size is 16x16, multiplied by the scale factor.
     *
     * IMPORTANT: The scale factor affects the ACTUAL width and height properties, not just rendering. This ensures parent containers and sibling positioning correctly account for the scaled item size.
     *
     * Example: - scale=1.0 → width=16, height=16 (default Minecraft item size) - scale=2.0 → width=32, height=32 (parent sees this size for layout) - scale=0.5 → width=8, height=8 (parent sees this size for layout)
     *
     * Explicit dimensions (not auto) are NOT affected by scale - only rendering scales them.
     */
    @Override
    public void updateComputedDimensions() {
        // Resolve position dimensions normally
        this.x = xDimension.resolve(parentWidth);
        this.y = yDimension.resolve(parentHeight);

        // Handle width: check if auto before using resolved value
        if (widthDimension.isAuto()) {
            this.width = (int) (BASE_ITEM_SIZE * scale); // Base size * scale factor
            LOGGER.trace("ItemElement.updateComputedDimensions: width is auto, using {}x{} (scale: {})", this.width, this.height, scale);
        } else {
            this.width = widthDimension.resolve(parentWidth);
        }

        // Handle height: check if auto before using resolved value
        if (heightDimension.isAuto()) {
            this.height = (int) (BASE_ITEM_SIZE * scale); // Base size * scale factor
            LOGGER.trace("ItemElement.updateComputedDimensions: height is auto, using {}x{} (scale: {})", this.width, this.height, scale);
        } else {
            this.height = heightDimension.resolve(parentHeight);
        }

        // Ensure dimensions are never 0
        if (this.width <= 0) {
            this.width = (int) (BASE_ITEM_SIZE * scale);
            LOGGER.warn("ItemElement.updateComputedDimensions: width resolved to {}, using scaled size {}", widthDimension.resolve(parentWidth), this.width);
        }
        if (this.height <= 0) {
            this.height = (int) (BASE_ITEM_SIZE * scale);
            LOGGER.warn("ItemElement.updateComputedDimensions: height resolved to {}, using scaled size {}", heightDimension.resolve(parentHeight), this.height);
        }
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        // Update hover state
        setLastMousePosition(mouseX, mouseY);

        if (!itemStack.isEmpty()) {
            try {
                LOGGER.trace("ItemElement.render(): Rendering {} at screen pos ({},{}), element size {}x{}, scale {}", itemStack.getHoverName().getString(), x, y, width, height, scale);

                // Set ItemStack count to match stackSize for display
                // ItemStack.setCount() automatically respects the item's max stack size
                itemStack.setCount(stackSize);

                // Push a pose (transform matrix) to preserve render state
                graphics.pose().pushPose();

                // Apply scaling if scale is not 1.0
                if (Math.abs(scale - 1.0f) > 0.001f) {
                    // Translate to position, scale around center, translate back
                    float centerX = x + (BASE_ITEM_SIZE * scale) / 2.0f;
                    float centerY = y + (BASE_ITEM_SIZE * scale) / 2.0f;
                    graphics.pose().translate(centerX, centerY, 0);
                    graphics.pose().scale(scale, scale, 1.0f);
                    graphics.pose().translate(-BASE_ITEM_SIZE / 2.0f, -BASE_ITEM_SIZE / 2.0f, 0);
                    // Render at the base position (0,0 in the scaled coordinate system)
                    graphics.renderItem(itemStack, 0, 0);
                    // Render decorations (stack count, etc.) at scaled position
                    graphics.renderItemDecorations(font, itemStack, 0, 0);
                } else {
                    // No scaling needed, render directly
                    graphics.renderItem(itemStack, x, y);
                    // Render decorations (stack count, etc.) at standard position
                    graphics.renderItemDecorations(font, itemStack, x, y);
                }

                // Render count overlay if showCount is enabled and stackSize would not display normally
                // (i.e., when stackSize=1 but showCount=true)
                if (showCount && stackSize == 1 && font != null) {
                    String countText = String.valueOf(stackSize);
                    int countX = x + width - font.width(countText) - 1;
                    int countY = y + height - 8;
                    LOGGER.trace("ItemElement.render(): Rendering explicit count overlay for stackSize=1 at ({},{})", countX, countY);
                    graphics.drawString(font, countText, countX, countY, 0xFFFFFF, true);
                }

                graphics.pose().popPose();

                // Render tooltip if hovering
                if (isHovering && lastMouseX >= 0 && lastMouseY >= 0) {
                    LOGGER.trace("ItemElement.render(): Hovering over item at ({},{}), rendering tooltip", lastMouseX, lastMouseY);
                    try {
                        graphics.renderTooltip(font, itemStack, lastMouseX, lastMouseY);
                    } catch (Exception e) {
                        LOGGER.trace("ItemElement.render(): Could not render tooltip: {}", e.getMessage());
                    }
                }

                LOGGER.trace("ItemElement.render(): Successfully rendered {}", itemName);
            } catch (Exception e) {
                LOGGER.error("ItemElement.render(): Error rendering item {}: {}", itemName, e.getMessage());
                // Draw error box
                graphics.fill(x, y, x + width, y + height, 0xFFFF0000);
            }
        } else {
            LOGGER.trace("ItemElement.render(): ItemStack is empty, drawing magenta placeholder at ({},{}), size {}x{}", x, y, width, height);
            // Draw placeholder for missing item
            graphics.fill(x, y, x + width, y + height, 0xFFAA00AA);
        }
    }
}
