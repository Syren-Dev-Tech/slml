package tech.syren_dev.lib.slml.elements.items;

import tech.syren_dev.lib.slml.builder.Dimension;
import tech.syren_dev.lib.slml.elements.base.BaseUIElement;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.TagParser;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.CustomData;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.w3c.dom.Element;

/**
 * An element for rendering Minecraft items.
 * Minimal implementation during refactoring.
 */
public class ItemElement extends BaseUIElement {
    private static final Logger LOGGER = LoggerFactory.getLogger("SLML:ItemElement");
    private static final int BASE_ITEM_SIZE = 16;
    private static final float DEFAULT_SCALE = 1.0f;

    private ItemStack itemStack;
    private boolean showCount = false;
    private float scale = DEFAULT_SCALE;
    private String itemId;
    private int displayCount = 1;
    private String itemNbt;

    public ItemElement(int x, int y, int width, int height) {
        super(x, y, width, height);
    }

    public ItemElement(Dimension x, Dimension y, Dimension width, Dimension height) {
        super(x, y, width, height);
    }

    public static ItemElement fromXml(Element xmlElement) {
        float scale = xmlElement.hasAttribute("scale") ? Float.parseFloat(xmlElement.getAttribute("scale")) : 1;
        int size = Math.max(1, Math.round(BASE_ITEM_SIZE * scale));
        var dims = tech.syren_dev.lib.slml.builder.DimensionParser.parseAllDimensionsFromXmlWithAutoDefaults(xmlElement, 0, 0);
        ItemElement item = new ItemElement(dims[0], dims[1], dims[2].isAuto() ? Dimension.parse(size) : dims[2], dims[3].isAuto() ? Dimension.parse(size) : dims[3]);
        item.scale = scale;
        item.itemId = xmlElement.hasAttribute("item") ? xmlElement.getAttribute("item") : xmlElement.getTextContent().trim();
        item.itemNbt = xmlElement.hasAttribute("itemNbt") ? xmlElement.getAttribute("itemNbt") : xmlElement.getAttribute("item-nbt");
        String count = xmlElement.hasAttribute("stackSize") ? xmlElement.getAttribute("stackSize") : xmlElement.getAttribute("count");
        if (!count.isEmpty()) item.displayCount = Integer.parseInt(count);
        item.showCount = xmlElement.hasAttribute("showCount") ? Boolean.parseBoolean(xmlElement.getAttribute("showCount")) : xmlElement.hasAttribute("stackSize");
        return item;
    }

    public void updateComputedDimensions() {
        // Simple implementation - size based on item size and scale
        int scaledSize = (int) (BASE_ITEM_SIZE * scale);
        if (this.getWidth() <= 0) {
            this.setWidth(scaledSize);
        }
        if (this.getHeight() <= 0) {
            this.setHeight(scaledSize);
        }
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        renderBackgroundAndBorder(graphics);
        if (itemStack == null && itemId != null && !itemId.isBlank()) {
            ResourceLocation id = ResourceLocation.tryParse(itemId);
            if (id != null) {
                itemStack = new ItemStack(net.minecraft.core.registries.BuiltInRegistries.ITEM.get(id));
                if (itemNbt != null && !itemNbt.isBlank()) {
                    try {
                        CompoundTag tag = TagParser.parseTag(itemNbt);
                        itemStack.set(DataComponents.CUSTOM_DATA, CustomData.of(tag));
                    } catch (Exception e) {
                        LOGGER.warn("Failed to parse itemNbt for item {}: {}", itemId, itemNbt);
                    }
                }
            }
        }
        if (itemStack == null || itemStack.isEmpty()) return;
        graphics.pose().pushPose();
        try {
            graphics.pose().translate(getX(), getY(), 0);
            graphics.pose().scale(getWidth() / 16f, getHeight() / 16f, 1);
            graphics.renderItem(itemStack, 0, 0);
            if (showCount) graphics.renderItemDecorations(net.minecraft.client.Minecraft.getInstance().font, itemStack, 0, 0, Integer.toString(displayCount));
        } finally {
            graphics.pose().popPose();
        }
    }

    /**
     * Set the item stack to display.
     *
     * @param stack The item stack to set
     */
    public void setItemStack(ItemStack stack) {
        this.itemStack = stack;
    }

    /**
     * Gets the item stack to display.
     *
     * @return The item stack, or ItemStack.EMPTY if null
     */
    public ItemStack getItemStack() {
        return itemStack != null ? itemStack : ItemStack.EMPTY;
    }

    /**
     * Set whether to show the stack count.
     *
     * @param show true to show count, false otherwise
     */
    public void setShowCount(boolean show) {
        this.showCount = show;
    }

    /**
     * Set the scale of the item.
     *
     * @param scale The scale to set
     */
    public void setScale(float scale) {
        this.scale = scale;
        markLayoutDirty();
    }
}
