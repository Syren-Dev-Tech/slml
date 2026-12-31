# `<text>` Element

Display text with placeholder support and styling options.

## Basic Usage

```xml
<text>Static text content</text>
<text>Welcome, {{player_name}}!</text>
```

## Attributes

- **`id`** - Unique identifier for styling and programmatic access
- **`width`** - Text width (pixels or percentage)
- **`height`** - Text height (pixels)
- **`style`** - Inline style attributes
- **`padding`** - Internal spacing
- **`margin`** - External spacing
- **`x`**, **`y`** - Position on screen

## Text Wrapping

Use `text-wrap` for automatic line breaking:

```xml
<text width="200" style="text-wrap: word">
  This long text will automatically wrap to multiple lines.
</text>
```

Options:
- `text-wrap: none` (default) - Single line
- `text-wrap: word` - Break at word boundaries
- `text-wrap: character` - Break at character boundaries

See [Text Wrapping Usage Guide](USAGE_TEXT_WRAPPING.md) for detailed examples.

## Styling

### Text Transform

```xml
<text style="text-transform: uppercase">uppercase text</text>
<text style="text-transform: lowercase">LOWERCASE TEXT</text>
<text style="text-transform: capitalize">capitalize text</text>
```

### Text Alignment

```xml
<text width="100%" style="text-align: center">Centered text</text>
<text width="100%" style="text-align: left">Left aligned</text>
<text width="100%" style="text-align: right">Right aligned</text>
```

### Color

```xml
<text style="color: #FFD700">Golden text</text>
```

## Animations

```xml
<text style="animation: fade-in 300ms, typewriter 1s">Animated text</text>
```

Available animations:
- `fade-in`, `fade-out`
- `slide-in`, `slide-out`
- `character-by-character` (typewriter)
- `word-by-word`

## Placeholders

Insert dynamic values using `{{placeholder}}` syntax:

```xml
<text>Player: {{player_name}}</text>
<text>Level: {{player_level}}</text>
<text>Items: {{item_count}}/{{max_items}}</text>
```

## Examples

### Status Display

```xml
<text id="status" style="text-transform: uppercase; color: #90EE90;">
  Status: {{status_text}}
</text>
```

### Wrapped Description

```xml
<text id="description" 
      width="200" 
      style="text-wrap: word; text-align: left; color: #CCCCCC;">
  {{item_description}}
</text>
```

### Animated Title

```xml
<text id="title"
      width="100%"
      style="text-transform: uppercase; text-align: center;
              animation: fade-in 300ms, typewriter 1s;
              color: #FFD700;">
  Welcome to the shop
</text>
```

## Java Integration

```java
import tech.syren_dev.lib.slml.elements.TextElement;

TextElement textElement = (TextElement) 
    uiBuilder.getElementRegistry().get("status");

if (textElement != null) {
    textElement.setText("New text content");
}
```

## See Also

- [Common Layout Properties](COMMON_LAYOUT_PROPERTIES.md)
- [Text Wrapping Usage Guide](USAGE_TEXT_WRAPPING.md)
- [Getting Started Guide](GETTING_STARTED.md)
