# `<item>` Element

Display Minecraft items in your UI.

## Basic Usage

```xml
<item item="minecraft:iron_ingot"/>
<item item="minecraft:diamond" count="5"/>
```

## Attributes

- **`item`** - Resource location of the item (e.g., `minecraft:iron_ingot`)
- **`count`** - Stack count (default: 1)
- **`index`** - Menu slot index (for interactive slots)
- **`id`** - Unique identifier for styling and programmatic access
- **`width`** - Item display width (default: 18)
- **`height`** - Item display height (default: 18)
- **`style`** - Inline style attributes
- **`x`**, **`y`** - Position on screen

## Examples

### Static Item Display

```xml
<item item="minecraft:diamond"/>
```

### Item with Stack Count

```xml
<item item="minecraft:iron_ingot" count="64"/>
```

### Item from Menu Slot

```xml
<item id="ingredient" index="0"/>
```

### Dynamic Item with Placeholder

```xml
<item item="{{selected_item}}" count="{{item_count}}"/>
```

## Interacting with Slots

For interactive slots, bind click handlers in your Java code:

```java
ItemElement slotElement = (ItemElement) 
    uiBuilder.getElementRegistry().get("ingredient");

if (slotElement != null) {
    slotElement.setOnSlotClick((index, event) -> {
        // Handle slot click
        System.out.println("Clicked slot " + index);
    });
}
```

## Item Scaling

Scale items in your UI for different display sizes. See [Item Scaling Feature](ITEM_SCALING_FEATURE.md).

## Item Tooltips

Display item tooltips on hover. See [Item Tooltip Feature](ITEM_TOOLTIP_FEATURE.md).

## Java Integration

```java
import tech.syren_dev.lib.slml.elements.items.ItemElement;

ItemElement itemElement = (ItemElement) 
    uiBuilder.getElementRegistry().get("my-item");

if (itemElement != null) {
    // Update item display
    itemElement.setItemStack(newItemStack);
    itemElement.setCount(5);
}
```

## See Also

- [Item Scaling Feature](ITEM_SCALING_FEATURE.md)
- [Item Tooltip Feature](ITEM_TOOLTIP_FEATURE.md)
- [Getting Started Guide](GETTING_STARTED.md)
