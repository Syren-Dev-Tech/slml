# `<part>` Element

The `<part>` element is a container for grouping and laying out child elements.

## Basic Usage

```xml
<part id="container" flex-direction="column" gap="4">
  <text>Child element 1</text>
  <text>Child element 2</text>
</part>
```

## Attributes

- **`id`** - Unique identifier for styling and programmatic access
- **`flex-direction`** - `row` or `column` (default: `column`)
- **`flex`** - Alias for `flex-direction`
- **`gap`** - Space between child elements (pixels)
- **`padding`** - Internal spacing (pixels)
- **`margin`** - External spacing (pixels)
- **`width`** - Element width (pixels or percentage)
- **`height`** - Element height (pixels or percentage)
- **`align-items`** - Align children perpendicular to flex direction
- **`justify-content`** - Align children along the flex direction
- **`display`** - `grid` to use CSS Grid layout
- **`grid-template-columns`** - Define column widths
- **`grid-template-rows`** - Define row heights
- **`style`** - Inline style attributes

## Examples

### Vertical Stack (Column)

```xml
<part flex-direction="column" gap="8">
  <text>Item 1</text>
  <text>Item 2</text>
  <text>Item 3</text>
</part>
```

### Horizontal Layout (Row)

```xml
<part flex-direction="row" gap="4" justify-content="space-between">
  <text>Left</text>
  <text>Right</text>
</part>
```

### Centered Content

```xml
<part flex-direction="column" align-items="center" justify-content="center">
  <text>Centered text</text>
</part>
```

### Grid Layout

```xml
<part display="grid" grid-template-columns="100px 100px" gap="4">
  <text>Cell 1</text>
  <text>Cell 2</text>
  <text>Cell 3</text>
  <text>Cell 4</text>
</part>
```

## See Also

- [Common Layout Properties](COMMON_LAYOUT_PROPERTIES.md)
- [Furnace Styling Example](USAGE_FURNACE_STYLING.md)
