# Item Element Tooltip Feature

## Overview

The `<item>` element now automatically displays an inventory-like tooltip when the player hovers over it. The tooltip shows the same information that appears when hovering over items in the player's inventory:
- Item name (with rarity color)
- Item description/lore
- Enchantments
- NBT data
- Any other tooltip information

## Usage

Simply add an `<item>` element to your UI - tooltips are enabled by default:

```xml
<item id="diamond" item="minecraft:diamond" width="auto" height="auto" />
```

When the player's mouse hovers over this item, Minecraft's default item tooltip will appear at the mouse cursor position.

## Features

✅ **Automatic hover detection** - Tracks mouse position during render
✅ **Standard Minecraft tooltips** - Shows same information as inventory
✅ **Works with scaled items** - Tooltips display correctly regardless of scale
✅ **Tooltip positioning** - Tooltip appears at cursor position
✅ **No configuration needed** - Tooltips work out of the box

## Technical Details

### How It Works

1. **Mouse Tracking**
   - During `render()`, the item element tracks the current mouse position
   - Updates hover state: `isHovering = isMouseInside(mouseX, mouseY)`

2. **Tooltip Rendering**
   - After rendering the item icon, checks if `isHovering` is true
   - If hovering, calls `GuiGraphics.renderTooltip(font, itemStack, mouseX, mouseY)`
   - Minecraft's tooltip system automatically handles the rest

3. **Tooltip Content**
   - ItemStack tooltip is calculated by Minecraft
   - Includes item name, description, enchantments, etc.
   - All NBT data is respected

### Implementation Code

```java
// Update hover state during render
setLastMousePosition(mouseX, mouseY);

// After rendering item, check for tooltip
if (isHovering && lastMouseX >= 0 && lastMouseY >= 0) {
    graphics.renderTooltip(font, itemStack, lastMouseX, lastMouseY);
}
```

## Examples

### Basic Item with Tooltip

```xml
<item id="sword" item="minecraft:diamond_sword" width="auto" height="auto" />
<!-- Tooltip shows: "Diamond Sword" with lore if applicable -->
```

### Scaled Item with Tooltip

```xml
<item id="armor" item="minecraft:diamond_chestplate" width="auto" height="auto" scale="2" />
<!-- 32x32 icon, tooltip still appears at cursor -->
```

### Item Count with Tooltip

```xml
<item id="stack" item="minecraft:apple" width="auto" height="auto" showCount="true" count="64" />
<!-- Shows 64x icon, tooltip appears on hover -->
```

### Multiple Items in Grid

```xml
<container width="100%" height="auto" flex-direction="row" gap="8">
    <item item="minecraft:diamond" width="auto" height="auto" />
    <item item="minecraft:emerald" width="auto" height="auto" />
    <item item="minecraft:gold_ingot" width="auto" height="auto" />
</container>
<!-- Each item has its own tooltip on hover -->
```

## Tooltip Behavior

- **Appearance**: Black background with text (Minecraft standard)
- **Position**: At cursor (following mouse as it moves)
- **Duration**: Appears while hovering, disappears when mouse leaves
- **Content**: Dynamically generated from ItemStack NBT data
- **Formatting**: Respects item rarity colors and text formatting

## Special Cases

### Empty/Invalid Items
If the item doesn't exist in the registry, a magenta placeholder is drawn instead, and no tooltip appears (since there's no valid ItemStack).

### Enchanted Items
Enchantments are automatically included in the tooltip text and glow effects are rendered on the item icon.

### Items with Lore
Custom lore text from NBT is included in the tooltip (useful for custom items).

### Colored Items (Leather Armor)
Color is applied to the item icon, and tooltip displays appropriately.

## Performance Notes

- Tooltip rendering is very efficient (only when hovering)
- Mouse position tracking has negligible overhead
- Uses Minecraft's built-in tooltip system (no custom rendering)
- Tooltips render on top layer (Z-order handled by GuiGraphics)

## Troubleshooting

| Issue | Solution |
|-------|----------|
| Tooltip not appearing | Ensure mouse is actually over the item bounds |
| Tooltip cut off at screen edge | This is normal - Minecraft's tooltip system handles edge detection |
| Tooltip shows wrong item | Verify the item ID in `item="..."` attribute |
| Tooltip overlaps other elements | Tooltips render last (after all elements), so they appear on top |

## Future Enhancements

Possible future improvements:
- Custom tooltip formatting via style attribute
- Tooltip delay configuration
- Custom tooltip callback handlers
- Multi-line tooltip support

