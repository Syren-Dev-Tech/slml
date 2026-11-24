# Element: `<texture>`

The `<texture>` element displays a texture from the resource pack or item atlas.

## Overview

Texture elements are used to display:
- Block and item textures
- UI textures from resource packs
- Custom mod textures
- Item atlas textures

## Attributes

### Identification
- `id` (optional): Unique identifier for this texture

### Positioning & Sizing
See [Common Layout Properties - Positioning](COMMON_LAYOUT_PROPERTIES.md#positioning-properties)
- `x`: Horizontal position (default: 0)
- `y`: Vertical position (default: 0)
- `width`: Texture width (default: auto)
- `height`: Texture height (default: auto)

### Content
- Texture resource location specified as element content (required)
  - Format: `namespace:textures/path/to/texture`
  - Example: `minecraft:textures/block/stone`

### Texture-Specific
- `texture` (optional): Texture resource location (alternative to element content)
- `scale` (optional): Scale factor (default: 1.0)
  - Example: `scale="2.0"` doubles the size
- `u` (optional): Texture U coordinate (default: 0)
- `v` (optional): Texture V coordinate (default: 0)
- `texWidth` (optional): Texture width in pixels (default: 16)
- `texHeight` (optional): Texture height in pixels (default: 16)
- `isItem` (optional): Render from item atlas (`true`/`false`) - default: `false`
- `offsetY` (optional): Vertical render offset (default: 0)

### Flex Item Properties
See [Common Layout Properties - Flex Items](COMMON_LAYOUT_PROPERTIES.md#item-properties)
- `flex-grow`, `flex-shrink`, `align-self`

### Grid Item Properties
- `grid-column`: Column placement
- `grid-row`: Row placement

### Spacing
- `padding`, `margin`: See [Common Layout Properties - Spacing](COMMON_LAYOUT_PROPERTIES.md#spacing-properties)

## Texture Resource Locations

Textures are referenced using Minecraft resource location format:

```
namespace:textures/category/name
```

### Common Textures

**Block textures:**
```
minecraft:textures/block/stone
minecraft:textures/block/dirt
minecraft:textures/block/sand
```

**Item atlas textures:**
```
minecraft:textures/items/diamond
minecraft:textures/items/sword
```

**UI textures:**
```
minecraft:textures/gui/icons
```

**Custom mod textures:**
```
mymod:textures/custom/element
```

## Examples

### Basic Texture
```xml
<texture>minecraft:textures/block/stone</texture>
```

### Sized Texture
```xml
<texture width="32" height="32">minecraft:textures/block/dirt</texture>
```

### Positioned Texture
```xml
<texture x="10" y="20" width="16" height="16">minecraft:textures/items/diamond</texture>
```

### Texture with Scale
```xml
<texture scale="2.0">minecraft:textures/block/sand</texture>
```

### Item Atlas Texture
```xml
<texture isItem="true">minecraft:textures/items/sword</texture>
```

### Texture with Offset
```xml
<texture offsetY="5">minecraft:textures/block/grass</texture>
```

### Texture in Container
```xml
<part flex="row" gap="10" width="200" height="32">
  <texture width="32" height="32">minecraft:textures/block/stone</texture>
  <text align-self="center">Stone Block</text>
</part>
```

### Custom Texture
```xml
<texture width="64" height="64">mymod:textures/custom/banner</texture>
```

### Texture with UV Coordinates
```xml
<texture u="0" v="0" texWidth="16" texHeight="16" width="32" height="32">
  minecraft:textures/block/dirt
</texture>
```

### Texture Grid
```xml
<part display="grid" grid-template-columns="repeat(4, 1fr)" grid-gap="5" width="200" height="auto">
  <texture width="40" height="40">minecraft:textures/block/stone</texture>
  <texture width="40" height="40">minecraft:textures/block/dirt</texture>
  <texture width="40" height="40">minecraft:textures/block/sand</texture>
  <texture width="40" height="40">minecraft:textures/block/grass</texture>
</part>
```

## Common Patterns

### Icon with Label
```xml
<part flex="row" gap="10">
  <texture width="32" height="32">minecraft:textures/block/stone</texture>
  <text align-self="center">Stone</text>
</part>
```

### Texture Border/Frame
```xml
<part padding="5" width="40" height="40">
  <texture width="30" height="30">mymod:textures/custom/element</texture>
</part>
```

### Large Textured Background
```xml
<part width="300" height="200">
  <texture width="100%" height="100%">mymod:textures/ui/background</texture>
</part>
```

### Flexible Texture
```xml
<texture flex-grow="1" align-self="center">minecraft:textures/items/diamond</texture>
```

## Troubleshooting

| Issue | Solution |
|-------|----------|
| Texture not showing | Check resource location path is correct |
| Texture too small/large | Adjust width/height attributes |
| Wrong texture displayed | Verify namespace and path |
| Blurry texture | Ensure scale is set appropriately |

## See Also

- [Common Layout Properties](COMMON_LAYOUT_PROPERTIES.md) - Positioning, spacing, layout
- [`<item>` Element](XML_ELEMENT_ITEM.md) - Minecraft items
- [`<part>` Element](XML_ELEMENT_PART.md) - Containers
