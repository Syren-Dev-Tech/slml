# Element: `<item-name>`

The `<item-name>` element displays the translated name of a Minecraft item in the client's language.

## Overview

Item name elements display translated item names (e.g., "Diamond" instead of "minecraft:diamond"). They support:
- Automatic translation to client language
- Fallback to humanized item ID if translation not found
- Dynamic item references via placeholders
- Flexible positioning and sizing

## Attributes

### Identification
- `id` (optional): Unique identifier for this element

### Positioning & Sizing
See [Common Layout Properties - Positioning](COMMON_LAYOUT_PROPERTIES.md#positioning-properties)
- `x`: Horizontal position (default: 0)
- `y`: Vertical position (default: 0)
- `width`: Element width (default: auto)
- `height`: Element height (default: auto)

### Content
- `item` (required): Minecraft item ID to translate (e.g., `minecraft:diamond`)
  - Supports placeholders: `{{item_name}}`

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
- `minecraft:diamond` → "Diamond"
- `minecraft:iron_sword` → "Iron Sword"
- `minecraft:enchanted_book` → "Enchanted Book"

## Translation Behavior

- **If translation exists**: Displays client's translated name
- **If translation missing**: Displays humanized item ID (camelCase → spaced words)
- **Automatic**: No manual configuration needed

## Placeholder Support

Item IDs can use placeholders for dynamic translation:

```xml
<item-name item="{{selected_item}}" />
```

Usage in Java:
```java
parser.setPlaceholder("selected_item", "minecraft:diamond_sword");
```

## Examples

### Basic Item Name
```xml
<item-name item="minecraft:diamond" />
```

Result: "Diamond" (translated to client language)

### Item Name from Placeholder
```xml
<item-name item="{{trade_input}}" />
```

Usage in Java:
```java
parser.setPlaceholder("trade_input", "minecraft:wheat");
```

Result: "Wheat" (translated)

### Item with Label
```xml
<part flex="row" gap="10">
  <text>Item:</text>
  <item-name item="minecraft:gold_ingot" />
</part>
```

Result: "Item: Gold Ingot"

### Trade Display with Names
```xml
<part flex="row" gap="10" align-items="center">
  <item width="32" height="32">minecraft:wheat</item>
  <item-name item="minecraft:wheat" />
  <text>→</text>
  <item width="32" height="32">minecraft:emerald</item>
  <item-name item="minecraft:emerald" />
</part>
```

### In List/Repeated
```xml
<datasource id="items" path="mymod:data/items.json" />
<repeated datasource="items">
  <part flex="row" gap="10">
    <item width="32" height="32">{{item_id}}</item>
    <item-name item="{{item_id}}" flex-grow="1" />
    <text>Price: {{price}}</text>
  </part>
</repeated>
```

### Item Name in Grid
```xml
<part display="grid" grid-template-columns="auto 1fr" grid-gap="10">
  <item width="32" height="32">minecraft:diamond</item>
  <item-name item="minecraft:diamond" align-self="center" />
  
  <item width="32" height="32">minecraft:gold_ingot</item>
  <item-name item="minecraft:gold_ingot" align-self="center" />
  
  <item width="32" height="32">minecraft:iron_ingot</item>
  <item-name item="minecraft:iron_ingot" align-self="center" />
</part>
```

### Inventory Display
```xml
<part id="inventory" flex="column" gap="5">
  <part flex="row" gap="10" padding="5">
    <item width="20" height="20">{{item1_id}}</item>
    <item-name item="{{item1_id}}" flex-grow="1" />
  </part>
  <part flex="row" gap="10" padding="5">
    <item width="20" height="20">{{item2_id}}</item>
    <item-name item="{{item2_id}}" flex-grow="1" />
  </part>
</part>
```

### Multilingual Support Example
```xml
<!-- Same XML, automatically translates to client language -->
<part flex="column" gap="5">
  <item-name item="minecraft:apple" />
  <item-name item="minecraft:diamond" />
  <item-name item="minecraft:gold_ingot" />
</part>
```

Results:
- English: "Apple", "Diamond", "Gold Ingot"
- German: "Apfel", "Diamant", "Goldbarren"
- French: "Pomme", "Diamant", "Lingot d'or"
- etc. (automatically based on client language)

## Common Patterns

### Trade Information
```xml
<part flex="row" gap="10" align-items="center">
  <text>Librarian wants:</text>
  <item-name item="{{input_item}}" />
  <text>, offers:</text>
  <item-name item="{{output_item}}" />
</part>
```

### Tooltip-like Display
```xml
<part id="item_info" flex="column" gap="5" padding="10">
  <item width="32" height="32">{{item_id}}</item>
  <item-name item="{{item_id}}" />
  <text>Rarity: {{rarity}}</text>
</part>
```

### Inventory List
```xml
<part flex="column" gap="2">
  <repeated datasource="inventory">
    <item-name item="{{item_id}}" flex-grow="1" />
  </repeated>
</part>
```

## See Also

- [Common Layout Properties](COMMON_LAYOUT_PROPERTIES.md) - Positioning, spacing, layout
- [`<item>` Element](XML_ELEMENT_ITEM.md) - Item display
- [`<text>` Element](XML_ELEMENT_TEXT.md) - Text display
- [`<repeated>` Element](XML_ELEMENT_REPEATED.md) - Dynamic lists
