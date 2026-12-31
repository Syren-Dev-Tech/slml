# Item Tooltip Feature

Display item tooltips on hover to provide additional information.

## Overview

SLML automatically displays item tooltips when hovering over `<item>` elements, showing item names and other information.

## Basic Usage

```xml
<item item="minecraft:diamond"/>
<!-- Tooltip displays on hover -->
```

## Tooltip Content

Tooltips display:
- Item name (translated to current language)
- Rarity color
- Stack count (if applicable)
- Enchantments and other NBT information
- Durability (if applicable)

## Controlling Tooltips

### Disabling Tooltips

```xml
<item item="minecraft:diamond" style="show-tooltip: false"/>
```

### Custom Tooltip Text

```java
import tech.syren_dev.lib.slml.elements.items.ItemElement;

ItemElement itemElement = (ItemElement) 
    uiBuilder.getElementRegistry().get("my-item");

if (itemElement != null) {
    itemElement.setCustomTooltip("Custom tooltip text");
}
```

## Examples

### Item Display with Tooltip

```xml
<part flex-direction="row" gap="4" padding="4">
  <item id="main-item" item="minecraft:enchanted_book"/>
  <part flex-direction="column">
    <text>Enchanted Book</text>
    <text style="color: #GRAY;">Hover for details</text>
  </part>
</part>
```

### Slot with Tooltip

```xml
<part flex-direction="column" gap="4">
  <text>Select an item</text>
  <item id="selected-slot" index="0"/>
  <!-- Tooltip shows selected item details -->
</part>
```

### In a List

```xml
<repeated datasource="items">
  <part flex-direction="row" gap="4">
    <item item="{{item_id}}" count="{{quantity}}"/>
    <text>{{item_name}}</text>
  </part>
</repeated>
<!-- Each item shows tooltip on hover -->
```

## Java Integration

```java
import tech.syren_dev.lib.slml.elements.items.ItemElement;
import net.minecraft.world.item.ItemStack;

ItemElement itemElement = (ItemElement) 
    uiBuilder.getElementRegistry().get("my-item");

if (itemElement != null) {
    // Set item and tooltip will display automatically
    itemElement.setItemStack(new ItemStack(Items.DIAMOND));
    
    // Add custom tooltip lines
    itemElement.addTooltipLine("Custom line 1");
    itemElement.addTooltipLine("Custom line 2");
}
```

## Tooltip Styling

Tooltip appearance follows Minecraft's default tooltip styling:
- Dark background box
- Yellow text for item names
- Gray text for additional info
- Color-coded by item rarity

## Tooltip Position

Tooltips automatically position themselves:
- Near the item element
- Avoids screen edges
- Follows mouse cursor position
- Updates smoothly as cursor moves

## See Also

- [`<item>` Element](XML_ELEMENT_ITEM.md)
- [Item Scaling Feature](ITEM_SCALING_FEATURE.md)
- [Getting Started Guide](GETTING_STARTED.md)
