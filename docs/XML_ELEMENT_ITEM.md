# Element: `<item>`

The `<item>` element displays a Minecraft item in the UI.

## Overview

Item elements are used to display Minecraft items (blocks, tools, etc.) with optional stack counts. They support:
- Item ID references (e.g., `minecraft:diamond`)
- Dynamic item IDs via placeholders
- Stack count display
- Flexible positioning and sizing

## Attributes

### Identification
- `id` (optional): Unique identifier for this item

### Positioning & Sizing
See [Common Layout Properties - Positioning](COMMON_LAYOUT_PROPERTIES.md#positioning-properties)
- `x`: Horizontal position (default: 0)
- `y`: Vertical position (default: 0)
- `width`: Item width (default: auto)
  - When auto: 16 pixels (or scaled based on `scale` attribute)
  - In flex layouts: properly reserves space for item, allowing siblings to position correctly
- `height`: Item height (default: auto)
  - When auto: 16 pixels (or scaled based on `scale` attribute)
  - In flex layouts: properly reserves space for item, allowing siblings to position correctly

### Content
- Item ID specified as element content

### Item-Specific
- `showCount` (optional): Display stack count (`true`/`false`) - default: `false`
- `count` (optional): Stack size (1-64) - default: 1

### Flex Item Properties
See [Common Layout Properties - Flex Items](COMMON_LAYOUT_PROPERTIES.md#item-properties)
- `flex-grow`, `flex-shrink`, `align-self`

### Grid Item Properties
- `grid-column`: Column placement
- `grid-row`: Row placement

### Spacing
- `padding`, `margin`: See [Common Layout Properties - Spacing](COMMON_LAYOUT_PROPERTIES.md#spacing-properties)

## Item ID Format

Item IDs follow Minecraft naming convention:
```
namespace:item_name
```

Examples:
- `minecraft:diamond`
- `minecraft:iron_sword`
- `minecraft:enchanted_book`
- `mymod:custom_item`

## Placeholder Support

Item IDs can use placeholders for dynamic content:

```xml
<item>{{trade_output}}</item>
<item>{{selected_item}}</item>
```

## Examples

### Basic Item
```xml
<item>minecraft:diamond</item>
```

### Item with Count
```xml
<item showCount="true" count="32">minecraft:stone</item>
```

### Sized Item
```xml
<item width="32" height="32">minecraft:gold_ingot</item>
```

### Positioned Item
```xml
<item x="10" y="20" width="16" height="16">minecraft:apple</item>
```

### Dynamic Item from Placeholder
```xml
<item>{{trade_output}}</item>
```

Usage in Java:
```java
parser.setPlaceholder("trade_output", "minecraft:emerald");
```

### Items in Grid
```xml
<part id="inventory" display="grid"
      grid-template-columns="repeat(5, 1fr)"
      grid-gap="2"
      width="100" height="100">
  <item>minecraft:diamond</item>
  <item>minecraft:gold_ingot</item>
  <item>minecraft:iron_ingot</item>
  <item>minecraft:coal</item>
  <item>minecraft:stick</item>
</part>
```

### Items in Flex Row
```xml
<part id="trade" flex="row" gap="10" width="300" height="32">
  <item width="32" height="32">minecraft:wheat</item>
  <text flex-grow="1">×64</text>
  <text>→</text>
  <item width="32" height="32">minecraft:emerald</item>
  <text>×1</text>
</part>
```

### Item List (Repeated)
```xml
<datasource id="items" path="mymod:data/items.json" />
<part id="items_list" display="grid"
      grid-template-columns="repeat(5, 1fr)"
      grid-gap="5"
      width="200" height="auto">
  <repeated datasource="items">
    <item width="32" height="32" showCount="true" count="{{stack_size}}">{{item_id}}</item>
  </repeated>
</part>
```

### Item with Flexible Sizing
```xml
<item flex-grow="1" align-self="center">minecraft:diamond_sword</item>
```

## Common Patterns

### Trade Display
```xml
<part flex="row" gap="5" align-items="center">
  <item width="32" height="32">minecraft:wheat</item>
  <text>×64</text>
  <text>→</text>
  <item width="32" height="32">minecraft:emerald</item>
</part>
```

### Item with Label
```xml
<part flex="column" gap="5" align-items="center">
  <item width="32" height="32">minecraft:diamond</item>
  <text>Diamond</text>
</part>
```

### Inventory Slot
```xml
<part id="slot" width="20" height="20" padding="1">
  <item width="18" height="18">{{slot_item}}</item>
</part>
```

## See Also

- [Common Layout Properties](COMMON_LAYOUT_PROPERTIES.md) - Positioning, spacing, layout
- [`<item-name>` Element](XML_ELEMENT_ITEM_NAME.md) - Translated item names
- [`<repeated>` Element](XML_ELEMENT_REPEATED.md) - Dynamic item lists
- [Placeholder Substitution](DATASOURCE_PROPERTY_EXTRACTION.md) - Using placeholders
