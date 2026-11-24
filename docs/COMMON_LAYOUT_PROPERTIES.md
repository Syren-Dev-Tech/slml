# Common Layout Properties

This document describes properties that are shared across multiple UI elements in SLML.

## Positioning Properties

Positioning properties control the location and size of elements on screen.

### Attributes

| Attribute | Type | Default | Description |
|-----------|------|---------|-------------|
| `x` | dimension | 0 | Horizontal position from the left in pixels or percentages |
| `y` | dimension | 0 | Vertical position from the top in pixels or percentages |
| `width` | dimension | auto | Element width in pixels, percentages, or auto (content-based) |
| `height` | dimension | auto | Element height in pixels, percentages, or auto (content-based) |

### Supported Value Formats

- **Pixels**: `100`, `50`, `200`
- **Percentages**: `50%`, `100%`, `75.5%`
- **Decimals**: `100.5`, `50.25%`
- **Placeholders**: `{{width}}`, `{{screenHeight}}`
- **Auto**: `auto` (sized based on content)

### Examples

```xml
<!-- Fixed size -->
<part id="container" x="10" y="20" width="300" height="150" />

<!-- Percentage-based sizing -->
<part id="flexible" width="50%" height="100%" />

<!-- Auto-sizing (sized by content) -->
<text id="label" width="auto" height="auto">Click me</text>

<!-- With placeholders -->
<part id="dynamic" width="{{containerWidth}}" height="{{containerHeight}}" />

<!-- Mixed units -->
<button id="btn" x="10" y="50%" width="200" height="30" />
```

### Auto-Sizing Behavior

When `width` or `height` is omitted or set to `auto`:

- **Flex container**: Sizes children along main axis, opposite axis stretches or shrinks
- **Grid container**: Uses track sizing rules (auto, fr, pixels)
- **Text/Item elements**: Sizes to fit content
- **No children**: Defaults to 0 (must be explicitly set for visibility)

---

## Spacing Properties

Spacing properties control padding (internal space) and margin (external space) around elements.

### Padding Properties

Padding adds space inside an element, between its content and border.

| Attribute | Type | Default | Description |
|-----------|------|---------|-------------|
| `padding` | spacing | 0 | Shorthand for all four sides |
| `padding-top` | dimension | 0 | Space above content |
| `padding-right` | dimension | 0 | Space to the right of content |
| `padding-bottom` | dimension | 0 | Space below content |
| `padding-left` | dimension | 0 | Space to the left of content |

### Margin Properties

Margin adds space outside an element, between it and neighboring elements.

| Attribute | Type | Default | Description |
|-----------|------|---------|-------------|
| `margin` | spacing | 0 | Shorthand for all four sides |
| `margin-top` | dimension | 0 | Space above element |
| `margin-right` | dimension | 0 | Space to the right of element |
| `margin-bottom` | dimension | 0 | Space below element |
| `margin-left` | dimension | 0 | Space to the left of element |

### CSS Shorthand Syntax

Both padding and margin support CSS-like shorthand:

| Format | Meaning | Example |
|--------|---------|---------|
| `10` | All sides | `padding="10"` = 10px on all sides |
| `10 20` | Vertical, Horizontal | `padding="10 20"` = 10px top/bottom, 20px left/right |
| `10 20 30` | Top, Horizontal, Bottom | `padding="10 20 30"` = 10px top, 20px left/right, 30px bottom |
| `10 20 30 40` | Top, Right, Bottom, Left | `padding="10 20 30 40"` = 10px top, 20px right, 30px bottom, 40px left |

### Examples

```xml
<!-- Uniform padding on all sides -->
<part id="padded" padding="10">
  <text>Content with 10px padding all around</text>
</part>

<!-- Different vertical and horizontal padding -->
<part id="container" padding="10 20">
  <text>10px top/bottom, 20px left/right</text>
</part>

<!-- Specific sides with individual properties -->
<button id="btn" 
        padding-top="5"
        padding-right="10"
        padding-bottom="5"
        padding-left="10">
  Custom Button
</button>

<!-- Margin between elements -->
<part id="list" flex="column" gap="10">
  <text margin="5">Item 1</text>
  <text margin="5">Item 2</text>
  <text margin="5">Item 3</text>
</part>

<!-- Mixed padding and margin -->
<part id="box" padding="10" margin="5" width="200" height="100">
  Content with padding inside, margin outside
</part>
```

---

## Flexbox Layout System

Flexbox is a one-dimensional layout system that arranges items in a row or column.

### Container Properties

Properties applied to a flex container that affect how children are laid out.

| Attribute | Valid Values | Default | Description |
|-----------|--------------|---------|-------------|
| `display` | `flex`, `grid`, `block` | `flex` | Display mode (flex container) |
| `flex` | `row`, `column` | `row` | Main axis direction |
| `flex-wrap` | `nowrap`, `wrap`, `wrap-reverse` | `nowrap` | Wrapping behavior |
| `justify-content` | `flex-start`, `flex-end`, `center`, `space-between`, `space-around`, `space-evenly` | `flex-start` | Main axis alignment |
| `align-items` | `flex-start`, `center`, `flex-end`, `stretch` | `flex-start` | Cross axis alignment |
| `align-content` | Same as justify-content | `flex-start` | Multi-line alignment (when wrap enabled) |
| `gap` | dimension | 0 | Uniform space between children |
| `row-gap` | dimension | 0 | Space between rows |
| `column-gap` | dimension | 0 | Space between columns |

### Item Properties

Properties applied to flex items (children) that affect how they behave.

| Attribute | Type | Default | Description |
|-----------|------|---------|-------------|
| `flex-grow` | non-negative integer | 0 | Growth factor for unused space |
| `flex-shrink` | non-negative integer | 1 | Shrink factor for overflow |
| `flex-basis` | dimension | `auto` | Base size before growing/shrinking |
| `align-self` | Same as align-items | `auto` | Override parent's align-items |
| `order` | integer | 0 | Visual ordering of items |

### Main Axis Alignment (justify-content)

Controls how items are distributed along the main axis (horizontal for row, vertical for column).

| Value | Behavior |
|-------|----------|
| `flex-start` | Items aligned to start of axis |
| `flex-end` | Items aligned to end of axis |
| `center` | Items centered on axis |
| `space-between` | Space distributed between items |
| `space-around` | Space distributed around each item |
| `space-evenly` | Equal space between all items and edges |

### Cross Axis Alignment (align-items)

Controls how items are distributed perpendicular to the main axis.

| Value | Behavior |
|-------|----------|
| `flex-start` | Items aligned to start of cross axis |
| `center` | Items centered on cross axis |
| `flex-end` | Items aligned to end of cross axis |
| `stretch` | Items stretch to fill cross axis |

### Examples

```xml
<!-- Horizontal row with centered items -->
<part id="header" display="flex" flex="row" justify-content="space-between" align-items="center" width="100%" height="50">
  <text>Title</text>
  <button id="close">×</button>
</part>

<!-- Vertical column with gap -->
<part id="menu" display="flex" flex="column" gap="10" width="150" height="300">
  <button id="btn1">New</button>
  <button id="btn2">Open</button>
  <button id="btn3">Save</button>
</part>

<!-- Growing items to fill space -->
<part id="toolbar" display="flex" flex="row" justify-content="space-around" width="400" height="30">
  <button id="btn1" flex-grow="1">Left</button>
  <button id="btn2" flex-grow="1">Middle</button>
  <button id="btn3" flex-grow="1">Right</button>
</part>

<!-- Mixed sizing with flex-grow -->
<part id="layout" display="flex" flex="column" gap="5" width="300" height="200">
  <part id="header" height="40">Header</part>
  <part id="content" flex-grow="1">Content grows to fill</part>
  <part id="footer" height="40">Footer</part>
</part>

<!-- Wrapping items -->
<part id="wrapped" display="flex" flex="row" flex-wrap="wrap" gap="10" width="300" height="auto">
  <item width="80" height="80">minecraft:diamond</item>
  <item width="80" height="80">minecraft:gold_ingot</item>
  <item width="80" height="80">minecraft:emerald</item>
</part>
```

---

## Grid Layout System

Grid is a two-dimensional layout system that arranges items in rows and columns.

### Container Properties

Properties applied to a grid container that define the grid structure.

| Attribute | Type | Default | Description |
|-----------|------|---------|-------------|
| `display` | `grid` | - | Enables grid layout |
| `grid-template-columns` | grid-dimension | - | Column track sizes |
| `grid-template-rows` | grid-dimension | - | Row track sizes |
| `grid-auto-flow` | `row`, `column`, `row dense`, `column dense` | `row` | Auto-placement direction |
| `grid-auto-columns` | grid-dimension | `auto` | Implicit column size |
| `grid-auto-rows` | grid-dimension | `auto` | Implicit row size |
| `grid-gap` | dimension | 0 | Space between all tracks |
| `grid-column-gap` | dimension | 0 | Space between columns |
| `grid-row-gap` | dimension | 0 | Space between rows |
| `justify-items` | `flex-start`, `center`, `flex-end`, `stretch` | `stretch` | Horizontal item alignment |

### Item Properties

Properties applied to grid items that define their position and span.

| Attribute | Type | Description |
|-----------|------|-------------|
| `grid-column` | grid-placement | Column placement (e.g., `1`, `1/3`, `1/span 2`) |
| `grid-row` | grid-placement | Row placement (e.g., `1`, `1/3`, `1/span 2`) |
| `grid-column-span` | non-negative integer | Alternative to grid-column span |
| `grid-row-span` | non-negative integer | Alternative to grid-row span |

### Track Sizing Units

| Unit | Meaning | Example |
|------|---------|---------|
| `auto` | Automatic size from content | `grid-template-columns="auto 100px auto"` |
| Pixels | Fixed size | `grid-template-columns="100 200 150"` |
| `fr` | Fractional units (share space) | `grid-template-columns="1fr 2fr 1fr"` |
| `%` | Percentage | `grid-template-columns="50% 50%"` |
| `repeat()` | Repeat pattern | `grid-template-columns="repeat(3, 1fr)"` |

### Grid Placement Syntax

| Format | Meaning | Example |
|--------|---------|---------|
| `1` | Column/row 1 | `grid-column="1"` |
| `1/3` | From 1 to 3 | `grid-column="1/3"` |
| `1/span 2` | Starting at 1, span 2 | `grid-column="1/span 2"` |
| `span 2` | Span 2 tracks | `grid-column="span 2"` |

### Examples

```xml
<!-- Simple 3-column grid -->
<part id="grid" display="grid" 
      grid-template-columns="1fr 1fr 1fr" 
      grid-gap="10" 
      width="300" height="auto">
  <item>minecraft:diamond</item>
  <item>minecraft:gold_ingot</item>
  <item>minecraft:emerald</item>
</part>

<!-- Responsive grid with auto-fit -->
<part id="responsive" display="grid"
      grid-template-columns="repeat(3, 1fr)"
      grid-gap="10"
      width="400" height="auto">
  <text grid-column="1">Top Left</text>
  <text grid-column="2">Top Center</text>
  <text grid-column="3">Top Right</text>
</part>

<!-- Complex layout with spanning -->
<part id="dashboard" display="grid"
      grid-template-columns="1fr 2fr 1fr"
      grid-template-rows="auto 1fr auto"
      grid-gap="10"
      width="500" height="400">
  <text grid-column="1/4" grid-row="1">Header spanning all columns</text>
  <part grid-column="1" grid-row="2">Sidebar</part>
  <part grid-column="2" grid-row="2">Main Content</part>
  <part grid-column="3" grid-row="2">Right Panel</part>
  <text grid-column="1/4" grid-row="3">Footer</text>
</part>

<!-- Mixed sizing -->
<part id="mixed" display="grid"
      grid-template-columns="auto 100px 1fr"
      grid-template-rows="30 auto 30"
      grid-gap="5">
  <text>Fixed</text>
  <text>100px</text>
  <text>Flexible</text>
</part>
```

---

## Identification Properties

Properties for uniquely identifying elements.

| Attribute | Type | Required | Description |
|-----------|------|----------|-------------|
| `id` | identifier | Yes (for containers) | Unique element identifier within layout |

### Format

- Must start with letter or underscore: `a-zA-Z_`
- Followed by letters, digits, or underscores: `a-zA-Z0-9_`
- Examples: `myElement`, `my_element`, `_private`, `element123`

### Examples

```xml
<part id="main_container">
  <text id="header_text">Welcome</text>
  <button id="action_btn">Click Here</button>
  <part id="_internal_panel">Internal Panel</part>
</part>
```

---

## See Also

- [Flex Layout Properties](common-layout-properties.md#flexbox-layout-system)
- [Grid Layout Properties](common-layout-properties.md#grid-layout-system)
- [Positioning Properties](common-layout-properties.md#positioning-properties)
- [Spacing Properties](common-layout-properties.md#spacing-properties)
