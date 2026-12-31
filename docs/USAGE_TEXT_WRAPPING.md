# Text Wrapping - Usage Example

This example demonstrates how to use text wrapping in SLML to handle text that exceeds the available width.

## Basic Text Wrapping

Set `text-wrap` on a `<text>` or `<button>` using either inline styles or an ID rule:

```xml
<part width="140" flex="column" padding="6" gap="4">
  <styles>
    <style id="greeting">text-wrap: word; text-align: center;</style>
  </styles>
  <text id="greeting" width="100%">{{greeting_text}}</text>
  <text style="text-wrap: character">{{item_identifier}}</text>
</part>
```

## Wrapping Modes

### Word Wrapping

- **Value:** `text-wrap: word`
- **Behavior:** Breaks at whitespace boundaries
- **Fallback:** A word wider than a full line splits into characters

```xml
<text width="100" style="text-wrap: word">
  This is a long sentence that will break at word boundaries
</text>
```

### Character Wrapping

- **Value:** `text-wrap: character`
- **Behavior:** Breaks at any character boundary
- **Special handling:** Keeps emoji and combining marks together

```xml
<text width="100" style="text-wrap: character">
  VeryLongItemNameWithoutSpacesThatNeedsToBreakApart
</text>
```

### No Wrapping (Default)

- **Value:** `text-wrap: none` (default)
- **Behavior:** Keeps existing single-line behavior

```xml
<text style="text-wrap: none">Single line only</text>
```

## Sizing Behavior

### Auto Height

Wrapping uses the available width **after** padding and margins. Omit `height` to grow vertically and move following elements down:

```xml
<part flex="column" gap="4">
  <text id="description" width="200" style="text-wrap: word">
    This text will wrap and push elements below it down based on how many lines it needs.
  </text>
  <text>This element moves down as needed</text>
</part>
```

### Fixed Height

A fixed height clips excess lines:

```xml
<text width="200" height="30" style="text-wrap: word">
  This text will be clipped if it exceeds 30 pixels in height.
</text>
```

## Special Behavior

### Line Breaks

Explicit line breaks are preserved in wrapping modes:

```xml
<text style="text-wrap: word">
Line 1
Line 2
  This will keep the manual line breaks.
</text>
```

### Reveal Animations

Reveal animations reserve space for all lines from the start:

```xml
<text style="text-wrap: word; animation: character-by-character 2s">
  This long text will animate character by character, with space reserved for all lines.
</text>
```

## Complete Example

```xml
<part xmlns="https://syren-dev-tech.com/slml" 
      flex="column" gap="8" padding="12" width="300">
  <styles>
    <style id="heading">
      text-transform: uppercase;
      text-align: center;
      animation: fade-in 300ms, typewriter 1s;
    </style>
    <style id="description">
      text-wrap: word;
      text-align: left;
      color: #CCCCCC;
    </style>
    <style id="item-name">
      text-wrap: character;
      color: #FFD700;
    </style>
  </styles>
  
  <!-- Title -->
  <text id="heading" width="100%">Item Details</text>
  
  <!-- Description with word wrapping -->
  <text id="description" width="100%">{{item_description}}</text>
  
  <!-- Item name with character wrapping -->
  <text id="item-name" width="100%">{{item_name}}</text>
  
  <!-- Instructions with auto height -->
  <part flex="column" gap="4" width="100%" padding="8" style="background-color: #222222;">
    <text style="text-wrap: word; text-align: center; width: 100%;">
      Click the item to view more details or drag to move it.
    </text>
  </part>
</part>
```

## Java Integration

Access wrapped text elements in your Java code:

```java
import tech.syren_dev.lib.slml.elements.TextElement;
import tech.syren_dev.lib.slml.builder.UIBuilder;

TextElement descriptionText = (TextElement) 
    uiBuilder.getElementRegistry().get("description");

if (descriptionText != null) {
    // Update the text content, which will re-wrap if necessary
    descriptionText.setText("New description text that will wrap properly");
}
```

## Best Practices

1. **Set width on wrapped text** - Wrapping needs a container width to work properly
2. **Use word wrapping for natural text** - Use `text-wrap: word` for sentences and paragraphs
3. **Use character wrapping for identifiers** - Use `text-wrap: character` for item names and codes
4. **Account for padding** - Wrapping width is calculated after padding is applied
5. **Test with long content** - Always test your layouts with longer text to ensure they don't overflow
6. **Avoid fixed heights unless necessary** - Use auto height to let content flow naturally
7. **Combine with animations carefully** - Reveal animations work well with wrapping but reserve all space upfront

## Troubleshooting

### Text not wrapping?
- Ensure `width` is set on the text element
- Verify `text-wrap` is set to `word` or `character`
- Check that parent container has sufficient width

### Text being clipped?
- Remove or increase `height` attribute
- Check parent container's `overflow` behavior
- Verify padding calculations

### Animation appearing cut off?
- Use reveal animations (`character-by-character`, `word-by-word`) for wrapped text
- Remember that reveal animations reserve space for all lines
- Test animation timing with your expected line count
