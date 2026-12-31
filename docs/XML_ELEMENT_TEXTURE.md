# `<texture>` Element

Display textures from resource packs in your UI.

## Basic Usage

```xml
<texture texture="minecraft:textures/gui/icons.png" u="0" v="0" width="16" height="16"/>
```

## Attributes

- **`texture`** - Resource location of the texture file
- **`u`** - X offset within the texture (pixels)
- **`v`** - Y offset within the texture (pixels)
- **`width`** - Display width (pixels)
- **`height`** - Display height (pixels)
- **`id`** - Unique identifier for styling and programmatic access
- **`style`** - Inline style attributes
- **`x`**, **`y`** - Position on screen

## Examples

### Display a Full Texture

```xml
<texture texture="minecraft:textures/gui/background.png" width="256" height="256"/>
```

### Display Part of a Texture (Spritesheet)

```xml
<texture texture="minecraft:textures/gui/icons.png"
         u="0" v="0" 
         width="16" height="16"/>
```

### Custom Mod Texture

```xml
<texture texture="mymod:textures/decorative/banner.png" 
         width="64" height="32"/>
```

### In a Layout

```xml
<part flex-direction="row" gap="4">
  <texture texture="minecraft:textures/gui/icons.png" u="0" v="0" width="16" height="16"/>
  <text>Icon label</text>
</part>
```

## Texture Coordinates

The `u` and `v` attributes specify the top-left corner of the region to display:

- `u` - Horizontal offset (0 is leftmost)
- `v` - Vertical offset (0 is topmost)
- `width` and `height` - Size of the displayed region

This is useful for spritesheets where multiple images are packed into one texture file.

## Java Integration

```java
import tech.syren_dev.lib.slml.elements.TextureElement;

TextureElement textureElement = (TextureElement) 
    uiBuilder.getElementRegistry().get("my-texture");

if (textureElement != null) {
    // Update texture if needed
    textureElement.setTexture("mymod:textures/new_texture.png");
}
```

## See Also

- [Getting Started Guide](GETTING_STARTED.md)
- [`<part>` Element](XML_ELEMENT_PART.md)
