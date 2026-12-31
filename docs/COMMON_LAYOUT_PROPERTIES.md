# Common Layout Properties

This document describes properties that are shared across multiple SLML elements.

## Positioning

Control the position of elements on the screen.

- **`x`** - Horizontal position from the left edge (in pixels)
- **`y`** - Vertical position from the top edge (in pixels)

Example:
```xml
<text x="10" y="20">Positioned text</text>
```

## Sizing

Control the dimensions of elements.

- **`width`** - Element width (in pixels or percentage)
- **`height`** - Element height (in pixels or percentage)

Examples:
```xml
<part width="200" height="100"/>
<text width="100%">Full width text</text>
```

## Flexbox

Control layout direction and child alignment using flexbox properties.

### Flex Direction

- **`flex`** or **`flex-direction`** - `column` (vertical, default) or `row` (horizontal)

```xml
<part flex-direction="row" gap="4">
  <text>Item 1</text>
  <text>Item 2</text>
</part>
```

### Alignment

- **`align-items`** - Align children perpendicular to flex direction
  - `flex-start` - Align to the start
  - `center` - Center alignment
  - `flex-end` - Align to the end

- **`justify-content`** - Align children along the flex direction
  - `flex-start` - Start alignment
  - `center` - Center alignment
  - `flex-end` - End alignment
  - `space-between` - Space between items
  - `space-around` - Space around items

Example:
```xml
<part flex-direction="column" align-items="center" justify-content="center">
  <text>Centered content</text>
</part>
```

### Gap

- **`gap`** - Space between child elements (in pixels)

```xml
<part flex-direction="column" gap="8">
  <text>First item</text>
  <text>Second item</text>
</part>
```

## Grid

Control layout using CSS grid properties.

- **`display`** - `grid` to enable grid layout
- **`grid-template-columns`** - Define column widths (e.g., `100px 100px` or `1fr 1fr`)
- **`grid-template-rows`** - Define row heights (e.g., `50px 50px` or `1fr 1fr`)

Example:
```xml
<part display="grid" grid-template-columns="100px 100px" grid-template-rows="50px 50px">
  <text>Cell 1</text>
  <text>Cell 2</text>
  <text>Cell 3</text>
  <text>Cell 4</text>
</part>
```

## Spacing

Control internal and external spacing around elements.

### Padding

- **`padding`** - Internal space inside the element (in pixels)
  - Single value: `padding="8"` applies to all sides
  - Multiple values: `padding="8 4"` (top/bottom, left/right)

```xml
<part padding="12">
  <text>Content with padding</text>
</part>
```

### Margin

- **`margin`** - External space outside the element (in pixels)
  - Single value: `margin="8"` applies to all sides
  - Multiple values: `margin="8 4"` (top/bottom, left/right)

```xml
<text margin="4">Text with margin</text>
```

## Identification

Identify elements for styling or programmatic access.

- **`id`** - Unique identifier for the element within the layout

```xml
<text id="status">Status text</text>
```

The `id` can be used to:
- Apply CSS-like rules via `<style id="...">` declarations
- Retrieve elements programmatically from Java code
- Bind event listeners to specific elements

## Combining Properties

Properties can be combined to create complex layouts:

```xml
<part id="container" flex-direction="column" gap="8" padding="12" width="300" height="400">
  <text id="title" width="100%">Title</text>
  <part flex-direction="row" gap="4" justify-content="space-between">
    <text>Left</text>
    <text>Right</text>
  </part>
</part>
```
