package tech.syren_dev.lib.slml.elements.items;

import java.util.function.BiConsumer;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.TagParser;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.w3c.dom.Element;
import tech.syren_dev.lib.slml.builder.Dimension;
import tech.syren_dev.lib.slml.builder.RenderStyle;
import tech.syren_dev.lib.slml.builder.events.MouseEvent;
import tech.syren_dev.lib.slml.elements.base.BaseUIElement;

/**
 * Renders Minecraft items, including optional slot behavior for menu-backed inventory items.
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

    private boolean slot;
    private int menuIndex = -1;
    private BiConsumer<Integer, MouseEvent> slotClick;

    /**
     * Creates a new ItemElement instance and initializes the internal state required for safe use by callers.
     * @param x the horizontal coordinate in pixels
     * @param y the vertical coordinate in pixels
     * @param width the width in pixels for the target region
     * @param height the height in pixels for the target region
     */
    public ItemElement(int x, int y, int width, int height) {
        super(x, y, width, height);
    }

    /**
     * Creates a new ItemElement instance and initializes the internal state required for safe use by callers.
     * @param x the horizontal coordinate in pixels
     * @param y the vertical coordinate in pixels
     * @param width the width in pixels for the target region
     * @param height the height in pixels for the target region
     */
    public ItemElement(Dimension x, Dimension y, Dimension width, Dimension height) {
        super(x, y, width, height);
    }

    /**
     * Creates and returns an instance from the provided xml source data.
     * @param xmlElement the XML element that provides source attributes and child nodes
     * @return the computed result produced by this operation
     */
    public static ItemElement fromXml(Element xmlElement) {
        float scale = xmlElement.hasAttribute("scale") ? Float.parseFloat(xmlElement.getAttribute("scale")) : 1;
        boolean slot = "slot".equals(xmlElement.getTagName());

        int size = Math.max(1, Math.round(BASE_ITEM_SIZE * scale)) + (slot ? 2 : 0);
        var dims = tech.syren_dev.lib.slml.builder.DimensionParser.parseAllDimensionsFromXmlWithAutoDefaults(xmlElement, 0, 0);

        ItemElement item = new ItemElement(
                dims[0],
                dims[1],
                dims[2].isAuto() ? Dimension.parse(size) : dims[2],
                dims[3].isAuto() ? Dimension.parse(size) : dims[3]
        );

        item.scale = scale;
        item.slot = slot;
        if (slot) {
            item.getRenderStyle().applySlotDefaults();
        }

        if (slot && xmlElement.hasAttribute("index")) {
            item.menuIndex = Integer.parseInt(xmlElement.getAttribute("index"));
        }

        item.itemId = xmlElement.hasAttribute("item") ? xmlElement.getAttribute("item") : xmlElement.getTextContent().trim();
        item.itemNbt = xmlElement.hasAttribute("itemNbt") ? xmlElement.getAttribute("itemNbt") : xmlElement.getAttribute("item-nbt");

        String count = xmlElement.hasAttribute("stackSize") ? xmlElement.getAttribute("stackSize") : xmlElement.getAttribute("count");
        if (!count.isEmpty()) {
            item.displayCount = Integer.parseInt(count);
        }

        item.showCount = xmlElement.hasAttribute("showCount")
                ? Boolean.parseBoolean(xmlElement.getAttribute("showCount"))
                : slot || xmlElement.hasAttribute("stackSize");

        return item;
    }

    /**
     * Returns the current menu index stored on this instance.
     * @return the current menu index value
     */
    public int getMenuIndex() {
        return menuIndex;
    }

    /**
     * Updates the on slot click setting used by this instance in subsequent operations.
     * @param handler the handler input used by this operation
     */
    public void setOnSlotClick(BiConsumer<Integer, MouseEvent> handler) {
        this.slotClick = handler;
    }

    /**
     * Handles a lifecycle or input callback and performs associated state updates.
     * @param event the event payload containing input metadata and state
     * @return true if the requested condition is met; otherwise, false
     */
    @Override
    public boolean onMouseEvent(MouseEvent event) {
        if (slot && slotClick != null && "click".equals(event.getType())) {
            slotClick.accept(menuIndex, event);
            return true;
        }
        return super.onMouseEvent(event);
    }

    /**
     * Updates the render style setting used by this instance in subsequent operations.
     * @param style the style input used by this operation
     */
    @Override
    public void setRenderStyle(RenderStyle style) {
        super.setRenderStyle(style);
        if (slot) {
            getRenderStyle().applySlotDefaults();
        }
    }

    /**
     * Updates internal state based on the provided inputs and current configuration.
     */
    public void updateComputedDimensions() {
        int scaledSize = (int) (BASE_ITEM_SIZE * scale);
        if (this.getWidth() <= 0) {
            this.setWidth(scaledSize);
        }
        if (this.getHeight() <= 0) {
            this.setHeight(scaledSize);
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
        if (menuIndex >= 0) {
            var player = net.minecraft.client.Minecraft.getInstance().player;
            itemStack = player != null && menuIndex < player.containerMenu.slots.size()
                    ? player.containerMenu.getSlot(menuIndex).getItem()
                    : ItemStack.EMPTY;
        }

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

        if (itemStack == null || itemStack.isEmpty()) {
            return;
        }

        graphics.pose().pushPose();
        try {
            int inset = slot ? Math.max(0, getRenderStyle().getBorderWeight()) : 0;
            if (getWidth() <= inset * 2 || getHeight() <= inset * 2) {
                return;
            }

            graphics.pose().translate(getX() + inset, getY() + inset, 0);
            graphics.pose().scale((getWidth() - 2 * inset) / 16f, (getHeight() - 2 * inset) / 16f, 1);
            graphics.renderItem(itemStack, 0, 0);

            if (showCount) {
                String count = slot && (menuIndex >= 0 || displayCount == 1) ? null : Integer.toString(displayCount);
                graphics.renderItemDecorations(net.minecraft.client.Minecraft.getInstance().font, itemStack, 0, 0, count);
            }
        } finally {
            graphics.pose().popPose();
        }
    }

    /**
     * Updates the item stack setting used by this instance in subsequent operations.
     * @param stack the stack input used by this operation
     */
    public void setItemStack(ItemStack stack) {
        this.itemStack = stack;
    }

    /**
     * Returns the current item stack stored on this instance.
     * @return the current item stack value
     */
    public ItemStack getItemStack() {
        return itemStack != null ? itemStack : ItemStack.EMPTY;
    }

    /**
     * Updates the show count setting used by this instance in subsequent operations.
     * @param show true to enable show; false to disable it
     */
    public void setShowCount(boolean show) {
        this.showCount = show;
    }

    /**
     * Updates the scale setting used by this instance in subsequent operations.
     * @param scale the numeric scale value used during computation
     */
    public void setScale(float scale) {
        this.scale = scale;
        markLayoutDirty();
    }
}
