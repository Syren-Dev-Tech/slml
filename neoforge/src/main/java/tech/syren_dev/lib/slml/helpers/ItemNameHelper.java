package tech.syren_dev.lib.slml.helpers;

import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.TagParser;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.CustomData;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Utility class for getting item information and translations.
 */
public class ItemNameHelper {
    private ItemNameHelper() {}

    private static final Logger LOGGER = LoggerFactory.getLogger("SLML:ItemNameHelper");

    /**
     * Returns the current translated item name stored on this instance.
     * @param itemId the identifier for item
     * @return the current translated item name value
     */
    public static String getTranslatedItemName(String itemId) {
        return getTranslatedItemName(itemId, null);
    }

    /**
     * Returns the current translated item name stored on this instance.
     * @param itemId the identifier for item
     * @param itemNbt the string value representing item nbt
     * @return the current translated item name value
     */
    public static String getTranslatedItemName(String itemId, String itemNbt) {
        try {
            ResourceLocation itemLocation = ResourceLocation.parse(itemId);
            Item item = BuiltInRegistries.ITEM.get(itemLocation);

            if (item != null && item != Items.AIR) {
                ItemStack stack = new ItemStack(item);
                applyItemNbt(stack, itemId, itemNbt);

                String displayName = stack.getHoverName().getString();
                if (displayName != null && !displayName.isEmpty()) {
                    return displayName;
                }
            }
        } catch (Exception e) {
            LOGGER.warn("Failed to get translated name for item: {}", itemId, e);
        }

        return humanizeItemId(itemId);
    }

    /**
     * Applies the requested transformation to this object and related child state.
     * @param stack the stack input used by this operation
     * @param itemId the identifier for item
     * @param itemNbt the string value representing item nbt
     */
    private static void applyItemNbt(ItemStack stack, String itemId, String itemNbt) {
        if (itemNbt == null || itemNbt.isBlank()) {
            return;
        }
        try {
            CompoundTag tag = TagParser.parseTag(itemNbt);
            stack.set(DataComponents.CUSTOM_DATA, CustomData.of(tag));
        } catch (Exception e) {
            LOGGER.warn("Failed to parse itemNbt for item {}: {}", itemId, itemNbt);
        }
    }

    /**
     * Computes and returns the humanize item id operation for this instance.
     * @param itemId the identifier for item
     * @return the computed result produced by this operation
     */
    private static String humanizeItemId(String itemId) {
        
        String name = itemId;
        if (name.contains(":")) {
            name = name.substring(name.indexOf(":") + 1);
        }

        name = name.replace("_", " ");

        String[] words = name.split(" ");
        StringBuilder result = new StringBuilder();

        for (String word : words) {
            if (!word.isEmpty()) {
                result.append(Character.toUpperCase(word.charAt(0))).append(word.substring(1).toLowerCase());
                result.append(" ");
            }
        }

        return result.toString().trim();
    }

    /**
     * Returns the current item texture path stored on this instance.
     * @param itemId the identifier for item
     * @return the current item texture path value
     */
    public static String getItemTexturePath(String itemId) {
        try {
            ResourceLocation itemLocation = ResourceLocation.parse(itemId);
            Item item = BuiltInRegistries.ITEM.get(itemLocation);

            if (item != null && item != Items.AIR) {
                String namespace = itemLocation.getNamespace();
                String path = itemLocation.getPath();

                return namespace + ":textures/item/" + path + ".png";
            }
        } catch (Exception e) {
            LOGGER.warn("Failed to get texture path for item: {}", itemId, e);
        }

        return "minecraft:textures/item/diamond.png";
    }
}
