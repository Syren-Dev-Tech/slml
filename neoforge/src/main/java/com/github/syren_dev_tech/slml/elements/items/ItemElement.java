package com.github.syren_dev_tech.slml.elements.items;

import com.github.syren_dev_tech.slml.builder.Dimension;
import com.github.syren_dev_tech.slml.elements.base.BaseUIElement;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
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

    private ItemStack itemStack = ItemStack.EMPTY;
    private boolean showCount = false;
    private float scale = DEFAULT_SCALE;

    public ItemElement(int x, int y, int width, int height) {
        super(x, y, width, height);
    }

    public ItemElement(Dimension x, Dimension y, Dimension width, Dimension height) {
        super(x, y, width, height);
    }

    public static ItemElement fromXml(Element xmlElement) {
        return new ItemElement(0, 0, BASE_ITEM_SIZE, BASE_ITEM_SIZE);
    }

    @Override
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
        // Minimal render - just fill with a color
        int x = this.getX();
        int y = this.getY();
        int width = this.getWidth();
        int height = this.getHeight();
        graphics.fill(x, y, x + width, y + height, 0xFF8B8B8B);
    }

    public void setItemStack(ItemStack stack) {
        this.itemStack = stack;
    }

    public ItemStack getItemStack() {
        return itemStack;
    }

    public void setShowCount(boolean show) {
        this.showCount = show;
    }

    public void setScale(float scale) {
        this.scale = scale;
        markLayoutDirty();
    }
}
