# `<item-name>` Element

Display translated Minecraft item names in your UI.

## Basic Usage

```xml
<item-name item="minecraft:iron_ingot"/>
```

## Attributes

- **`item`** - Resource location of the item (e.g., `minecraft:iron_ingot`)
- **`id`** - Unique identifier for styling and programmatic access
- **`width`** - Text width (pixels or percentage)
- **`height`** - Text height (pixels)
- **`style`** - Inline style attributes
- **`padding`** - Internal spacing
- **`margin`** - External spacing
- **`x`**, **`y`** - Position on screen

## Examples

### Display Item Name

```xml
<item-name item="minecraft:diamond"/>
<!-- Displays: "Diamond" in the current language -->
```

### Dynamic Item Name

```xml
<item-name item="{{selected_item}}"/>
```

### Styled Item Name

```xml
<item-name item="minecraft:enchanted_book"
           style="text-transform: capitalize; color: #FFFF00;"/>
```

### With Text Wrapping

```xml
<item-name item="{{item_id}}"
           width="200"
           style="text-wrap: word;"/>
```

## Text Styling

Item names support the same text styling as `<text>` elements:

```xml
<item-name item="minecraft:iron_ingot"
           style="text-transform: uppercase;
                   text-align: center;
                   color: #FFD700;"/>
```

## Localization

Item names are automatically translated to the current game language:

```xml
<!-- Automatically displays in player's language -->
<item-name item="minecraft:iron_ore"/>
```

## Java Integration

```java
import tech.syren_dev.lib.slml.elements.ItemNameElement;

ItemNameElement nameElement = (ItemNameElement) 
    uiBuilder.getElementRegistry().get("my-item-name");

if (nameElement != null) {
    nameElement.setItemId("minecraft:diamond");
}
```

## See Also

- [`<item>` Element](XML_ELEMENT_ITEM.md)
- [`<text>` Element](XML_ELEMENT_TEXT.md)
- [Getting Started Guide](GETTING_STARTED.md)
