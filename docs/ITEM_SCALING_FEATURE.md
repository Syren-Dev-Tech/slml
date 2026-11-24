<!-- Item Scaling Feature Documentation -->

# Item Scaling Feature

## Overview

The `<item>` element now supports a `scale` attribute that allows items to be rendered at sizes other than the default 16x16 Minecraft inventory size.

## Key Principle

**The scale factor affects BOTH rendering AND layout calculations.**

This is critical for proper integration with parent containers and sibling positioning:
- Scale affects the actual `width` and `height` properties used in layout
- Parent containers see the scaled size when calculating their own dimensions
- Siblings positioned next to scaled items are positioned correctly without overlap

## Basic Usage

### Default (1x scale = 16x16)
```xml
<item id="item1" item="minecraft:diamond" width="auto" height="auto" />
<!-- Actual dimensions: 16x16 -->
<!-- Tooltip appears on hover -->
```

### 2x Scale (32x32)
```xml
<item id="item2" item="minecraft:diamond" width="auto" height="auto" scale="2" />
<!-- Actual dimensions: 32x32 (parent sees 32x32 for layout) -->
```

### 3.5x Scale (56x56)
```xml
<item id="item3" item="minecraft:diamond" width="auto" height="auto" scale="3.5" />
<!-- Actual dimensions: 56x56 -->
```

### 0.5x Scale (8x8)
```xml
<item id="item4" item="minecraft:diamond" width="auto" height="auto" scale="0.5" />
<!-- Actual dimensions: 8x8 -->
```

## How Scale Affects Layout

### Auto-Sized Items
When an item uses auto-sizing (`width="auto"` and/or `height="auto"`):
- Base size is 16x16 (Minecraft standard)
- Multiplied by scale factor
- Result is the actual dimension used by parent and siblings

```
Dimension = BASE_SIZE (16) × scale factor
```

**Example:**
```xml
<container width="auto" height="auto" flex="row" gap="10">
    <item item="minecraft:diamond" width="auto" height="auto" scale="2" />
    <!-- This item is 32x32 -->
    <text>Diamond</text>
    <!-- Text positioned starting at x=42 (32 + 10 gap) -->
</container>
<!-- Container auto-sizes to 32px height + text height -->
```

### Explicit Dimensions
When an item has explicit dimensions, **scale is NOT applied to layout**:
```xml
<item item="minecraft:diamond" width="64" height="64" scale="2" />
<!-- Layout sees: 64x64 (explicit dimension wins) -->
<!-- Rendering: 64x64 image, then scaled 2x (becomes 128x128 visually) -->
```

This is usually NOT what you want. If you want 128x128 layout size:
```xml
<!-- Option 1: Use auto-size with scale -->
<item item="minecraft:diamond" width="auto" height="auto" scale="8" />
<!-- 16 × 8 = 128x128 -->

<!-- Option 2: Use explicit dimension -->
<item item="minecraft:diamond" width="128" height="128" />
<!-- 128x128, no extra scaling -->
```

## Integration with Flex Layouts

Scaled items work correctly in flex containers:

### Row Layout with Scaled Items
```xml
<container width="100%" height="auto" flex-direction="row" gap="8">
    <item id="sword" item="minecraft:diamond_sword" width="auto" height="auto" scale="1.5" />
    <!-- 24x24 -->
    <text>Diamond Sword</text>
    <!-- Positioned at x=32 (24 + 8 gap), y-centered with flex -->
</container>
```

### Column Layout with Scaled Items
```xml
<container width="auto" height="auto" flex-direction="column" gap="8">
    <item id="helmet" item="minecraft:diamond_helmet" width="auto" height="auto" scale="2" />
    <!-- 32x32 -->
    <item id="chestplate" item="minecraft:diamond_chestplate" width="auto" height="auto" scale="2" />
    <!-- 32x32, positioned at y=40 (32 + 8 gap) -->
    <item id="boots" item="minecraft:diamond_boots" width="auto" height="auto" scale="2" />
    <!-- 32x32, positioned at y=80 (32 + 32 + 8 + 8) -->
</container>
<!-- Container width = 32px, height = 108px (32+32+32+8+8) -->
```

## Important Notes

1. **Scale must be positive**: Values ≤ 0 are rejected with a warning
2. **Dynamic scale changes**: If you call `setScale()` at runtime, dimensions are recalculated automatically
3. **XML parsing**: Scale is parsed as a float, allowing decimal values (1.5, 2.3, 0.75, etc.)
4. **JSON compatibility**: Scale is supported in deprecated JSON format via `createItemFromJson()`
5. **Parent container impact**: Parent containers' auto-sizing correctly accounts for scaled item dimensions

## Implementation Details

### Dimension Calculation
```java
if (widthDimension.isAuto()) {
    this.width = (int) (BASE_ITEM_SIZE * scale);  // 16 * scale
}
```

### Rendering Transformation
```java
if (Math.abs(scale - 1.0f) > 0.001f) {
    graphics.pose().translate(centerX, centerY, 0);
    graphics.pose().scale(scale, scale, 1.0f);
    graphics.pose().translate(-8, -8, 0);  // BASE_SIZE/2
    graphics.renderItem(itemStack, 0, 0);
}
```

The rendering uses GuiGraphics transformations to scale around the center point, ensuring the item appears correctly positioned visually while the layout system uses the scaled dimensions.

## Real-World Example

```xml
<container width="100%" height="auto" flex-direction="row" gap="12" padding="8">
    <!-- Large item icon (2x scale) -->
    <item id="mainIcon" item="minecraft:emerald_block" 
          width="auto" height="auto" scale="2" />
    <!-- Layout sees: 32x32 -->

    <container width="auto" height="auto" flex-direction="column" gap="4">
        <!-- Title -->
        <text style="fontSize:12">Emerald Block</text>

        <!-- Description -->
        <text style="fontSize:10;color:#AAAAAA">
            A decorative block made of emerald
        </text>
    </container>
</container>
```

Result:
- Icon: 32x32 (centered vertically in row)
- Text: positioned at x=44 (32 + 12 gap)
- Container height: max(32, text height)
- Proper sibling alignment without overlap

## CSV Comparison

| Feature | Auto-sized | Explicit Size |
|---------|-----------|--------------|
| Scale affects layout? | ✅ Yes | ❌ No |
| Scale affects rendering? | ✅ Yes | ✅ Yes |
| Parent size calculation | Includes scaled size | Ignores scale |
| Use case | General UI icons | Fixed-size elements |

