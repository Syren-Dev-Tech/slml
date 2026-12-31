# Item Scaling Feature

Scale items in your UI for different display sizes and use cases.

## Overview

SLML allows you to scale items beyond the standard 16x16 pixel size for better visibility or artistic effect.

## Basic Usage

```xml
<item item="minecraft:diamond" width="32" height="32"/>
```

## Attributes

- **`item`** - Resource location of the item
- **`count`** - Stack count (default: 1)
- **`width`** - Display width in pixels (default: 18)
- **`height`** - Display height in pixels (default: 18)
- **`scale`** - Scale multiplier (alternative to width/height)

## Examples

### Enlarged Items

```xml
<!-- 2x size -->
<item item="minecraft:diamond" width="32" height="32"/>

<!-- 3x size -->
<item item="minecraft:iron_ingot" width="48" height="48"/>
```

### Using Scale Factor

```xml
<!-- Using scale (2x multiplier) -->
<item item="minecraft:gold_ingot" scale="2"/>

<!-- Using scale (0.5x multiplier for small display) -->
<item item="minecraft:emerald" scale="0.5"/>
```

### In a Layout

```xml
<part flex-direction="column" gap="8" padding="12">
  <text style="text-transform: uppercase;">Featured Items</text>
  
  <!-- Large featured item -->
  <part flex-direction="row" gap="12" justify-content="center">
    <item item="{{featured_item}}" width="64" height="64"/>
    <part flex-direction="column" gap="4" justify-content="center">
      <text style="text-transform: capitalize; font-size: 14;">{{item_name}}</text>
      <text>{{item_description}}</text>
    </part>
  </part>
  
  <!-- Normal sized items in list -->
  <repeated datasource="items">
    <part flex-direction="row" gap="4">
      <item item="{{item_id}}" count="{{quantity}}" width="20" height="20"/>
      <text>{{item_name}}</text>
    </part>
  </repeated>
</part>
```

### Responsive Sizing

```xml
<!-- Adjust size based on screen resolution -->
<part>
  <!-- Large screens: 32x32 -->
  <item item="minecraft:diamond" width="32" height="32" style="display: block; max-width: 100%;"/>
  
  <!-- Small screens: 16x16 (default) -->
  <item item="minecraft:diamond" style="display: none; @media (max-width: 300px) { display: block; }"/>
</part>
```

## Java Integration

```java
import tech.syren_dev.lib.slml.elements.items.ItemElement;

ItemElement itemElement = (ItemElement) 
    uiBuilder.getElementRegistry().get("my-item");

if (itemElement != null) {
    // Set scale factor
    itemElement.setScale(2.0f);
    
    // Or set exact dimensions
    itemElement.setWidth(64);
    itemElement.setHeight(64);
}
```

## Considerations

- Scaling very large items may impact rendering performance
- Item textures scale with nearest-neighbor filtering for Minecraft aesthetic
- Scaled items respect the standard Minecraft enchantment glow
- Stack count text size doesn't scale with the item

## See Also

- [`<item>` Element](XML_ELEMENT_ITEM.md)
- [Item Tooltip Feature](ITEM_TOOLTIP_FEATURE.md)
- [Getting Started Guide](GETTING_STARTED.md)
