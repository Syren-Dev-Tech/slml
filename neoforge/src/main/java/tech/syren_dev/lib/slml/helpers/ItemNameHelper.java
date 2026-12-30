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
     * Get the translated display name of an item from its resource location string. For example: "minecraft:wheat" -> "Wheat"
     *
     * @param itemId The item resource location as a string (e.g., "minecraft:wheat")
     * @return The translated item name, or a humanized version of the ID if translation fails
     */
    public static String getTranslatedItemName(String itemId) {
        return getTranslatedItemName(itemId, null);
    }

    /**
     * Get the translated display name of an item, optionally applying NBT before resolving the name.
     * This supports items whose hover name depends on custom data.
     *
     * @param itemId The item resource location as a string (e.g., "minecraft:wheat")
     * @param itemNbt Optional NBT string to apply as CUSTOM_DATA
     * @return The translated item name, or a humanized version of the ID if translation fails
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
     * Convert an item ID like "minecraft:wheat" to "Wheat". Handles underscores and capitalizes properly.
     *
     * @param itemId The item ID to humanize
     * @return A humanized version of the ID
     */
    private static String humanizeItemId(String itemId) {
        // Remove the namespace prefix (e.g., "minecraft:")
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
     * Get the texture path for an item. For example: "minecraft:wheat" -> "minecraft:textures/item/wheat.png"
     *
     * @param itemId The item resource location as a string
     * @return The texture path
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
