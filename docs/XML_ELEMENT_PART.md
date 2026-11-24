# Element: `<part>`

The `<part>` element is a generic container for grouping and laying out child elements. It's the fundamental building block for creating flexible, responsive UI layouts.

## Overview

A `<part>` element serves as a container that can:
- Arrange children using flexbox (default) or grid layout
- Provide spacing and padding
- Group related UI elements
- Create the overall structure of your interface

## Attributes

### Identification
- `id` (required): Unique identifier for this element

### Positioning & Sizing
See [Common Layout Properties - Positioning](COMMON_LAYOUT_PROPERTIES.md#positioning-properties)
- `x`: Horizontal position (default: 0)
- `y`: Vertical position (default: 0)
- `width`: Element width (default: auto)
- `height`: Element height (default: auto)

### Display & Layout
- `display`: Layout mode (`flex`, `grid`, `block`) - default: `flex`

### Flexbox Properties
See [Common Layout Properties - Flexbox](COMMON_LAYOUT_PROPERTIES.md#flexbox-layout-system)
- `flex`: Direction (`row`, `column`)
- `justify-content`: Main axis alignment
- `align-items`: Cross axis alignment
- `align-content`: Multi-line alignment
- `flex-wrap`: Wrapping behavior
- `gap`: Space between children
- `row-gap`, `column-gap`: Directional gaps

### Grid Properties
See [Common Layout Properties - Grid](COMMON_LAYOUT_PROPERTIES.md#grid-layout-system)
- `display`: Set to `grid`
- `grid-template-columns`: Column layout
- `grid-template-rows`: Row layout
- `grid-auto-flow`: Auto-placement direction
- `grid-auto-columns`, `grid-auto-rows`: Implicit sizing
- `grid-gap`, `grid-column-gap`, `grid-row-gap`: Gaps
- `justify-items`: Item alignment

### Flex Item Properties (when inside flex container)
- `flex-grow`: Growth factor (default: 0)
- `flex-shrink`: Shrink factor (default: 1)
- `flex-basis`: Base size before growing/shrinking
- `align-self`: Override parent alignment
- `order`: Visual ordering

### Grid Item Properties (when inside grid container)
- `grid-column`: Column placement
- `grid-row`: Row placement
- `grid-column-span`: Column span
- `grid-row-span`: Row span

### Spacing
See [Common Layout Properties - Spacing](COMMON_LAYOUT_PROPERTIES.md#spacing-properties)
- `padding`, `padding-top`, `padding-right`, `padding-bottom`, `padding-left`: Internal spacing
- `margin`, `margin-top`, `margin-right`, `margin-bottom`, `margin-left`: External spacing

## Child Elements

A `<part>` can contain:
- Other `<part>` elements
- `<datasource>` (for data declarations)
- `<text>` (text display)
- `<button>` (interactive buttons)
- `<item>` (Minecraft items)
- `<item-name>` (translated item names)
- `<texture>` (texture display)
- `<input-text>` (text input)
- `<input-numeric>` (numeric input)
- `<input-checkbox>` (checkbox)
- `<repeated>` (dynamic lists)
- `<layout>` (component inclusion)

## Examples

### Basic Container
```xml
<part id="main_container" width="400" height="300">
  <text>Content goes here</text>
</part>
```

### Horizontal Layout (Row)
```xml
<part id="toolbar" flex="row" justify-content="space-between" align-items="center" width="400" height="40">
  <text>File</text>
  <button id="save">Save</button>
  <button id="close">Close</button>
</part>
```

### Vertical Layout (Column)
```xml
<part id="menu" flex="column" gap="10" width="150" height="300">
  <button id="new">New</button>
  <button id="open">Open</button>
  <button id="settings">Settings</button>
</part>
```

### Flexible Growing Content
```xml
<part id="layout" flex="column" width="300" height="400">
  <part id="header" height="50">Header</part>
  <part id="content" flex-grow="1" flex="column">
    Content expands to fill available space
  </part>
  <part id="footer" height="50">Footer</part>
</part>
```

### Grid Layout
```xml
<part id="grid" display="grid" 
      grid-template-columns="1fr 1fr 1fr" 
      grid-template-rows="auto auto"
      grid-gap="10"
      width="300" height="auto">
  <text grid-column="1" grid-row="1">Top Left</text>
  <text grid-column="2" grid-row="1">Top Center</text>
  <text grid-column="3" grid-row="1">Top Right</text>
  <text grid-column="1/4" grid-row="2">Spanning row</text>
</part>
```

### Nested Layouts with Padding
```xml
<part id="outer" padding="10" flex="column" gap="10">
  <part id="box1" padding="5" width="100%" height="80">
    <text>Box 1</text>
  </part>
  <part id="box2" padding="5" width="100%" height="80">
    <text>Box 2</text>
  </part>
</part>
```

### Responsive with Percentage Sizing
```xml
<part id="responsive" flex="row" width="100%" height="100%" gap="10">
  <part id="sidebar" width="20%" height="100%">Sidebar</part>
  <part id="content" flex-grow="1" height="100%">Main content</part>
  <part id="right" width="15%" height="100%">Info panel</part>
</part>
```

### Complex Dashboard Layout
```xml
<part id="dashboard" display="grid"
      grid-template-columns="auto 1fr auto"
      grid-template-rows="auto 1fr auto"
      grid-gap="10"
      width="600" height="400"
      padding="10">
  
  <!-- Header spans all columns -->
  <part id="header" grid-column="1/4" grid-row="1" height="40">
    Dashboard
  </part>
  
  <!-- Left sidebar -->
  <part id="sidebar" grid-column="1" grid-row="2" width="150" flex="column">
    <button id="btn1">Home</button>
    <button id="btn2">Settings</button>
  </part>
  
  <!-- Main content -->
  <part id="content" grid-column="2" grid-row="2" flex="column" gap="5">
    <text>Main content area</text>
  </part>
  
  <!-- Right panel -->
  <part id="info" grid-column="3" grid-row="2" width="150">
    Info panel
  </part>
  
  <!-- Footer spans all columns -->
  <part id="footer" grid-column="1/4" grid-row="3" height="30">
    Status bar
  </part>
  
</part>
```

## Common Patterns

### Three-Part Layout (Header/Content/Footer)
```xml
<part id="layout" flex="column" width="400" height="300">
  <part id="header" height="40" flex="row" justify-content="center">
    <text>Header</text>
  </part>
  <part id="content" flex-grow="1" flex="column">
    <text>Main content grows to fill</text>
  </part>
  <part id="footer" height="40" flex="row" justify-content="center">
    <text>Footer</text>
  </part>
</part>
```

### Sidebar + Main Layout
```xml
<part id="layout" flex="row" width="600" height="400">
  <part id="sidebar" width="150" flex="column" gap="10" padding="10">
    <button>Nav 1</button>
    <button>Nav 2</button>
  </part>
  <part id="main" flex-grow="1" flex="column" padding="10">
    <text>Main content</text>
  </part>
</part>
```

### Centered Content
```xml
<part id="centered" 
      flex="row" 
      justify-content="center" 
      align-items="center" 
      width="400" 
      height="300">
  <text>Centered text</text>
</part>
```

### Spaced Apart Items
```xml
<part id="toolbar" 
      flex="row" 
      justify-content="space-between" 
      width="400" 
      height="40">
  <button id="left">Left</button>
  <button id="right">Right</button>
</part>
```

## See Also

- [Common Layout Properties](COMMON_LAYOUT_PROPERTIES.md) - Detailed property documentation
- [`<text>` Element](XML_ELEMENT_TEXT.md) - Text display
- [`<button>` Element](XML_ELEMENT_BUTTON.md) - Buttons
- [Flexbox Layout System](COMMON_LAYOUT_PROPERTIES.md#flexbox-layout-system) - Detailed flexbox guide
- [Grid Layout System](COMMON_LAYOUT_PROPERTIES.md#grid-layout-system) - Detailed grid guide
