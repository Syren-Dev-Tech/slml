# Element: `<button>`

The `<button>` element creates interactive buttons that users can click.

## Overview

Buttons are interactive UI elements used for:
- Triggering actions
- Navigation
- Form submission
- Menu selection

## Attributes

### Identification
- `id` (required): Unique identifier for this button

### Positioning & Sizing
See [Common Layout Properties - Positioning](COMMON_LAYOUT_PROPERTIES.md#positioning-properties)
- `x`: Horizontal position (default: 0)
- `y`: Vertical position (default: 0)
- `width`: Button width (default: auto)
- `height`: Button height (default: auto)

### Content
- `label` (optional): Button text (can include `{{placeholders}}`)
  - Alternative: Use element text content

### Button-Specific
- `vanilla` (optional): Use Minecraft vanilla style (`true`/`false`) - default: `false`
- `active` (optional): Enable/disable button (`true`/`false`) - default: `true`
- `disabled` (optional): Disable button (`true`/`false`) - default: `false`
  - When `disabled="true"`, the button cannot be clicked and renders as grayed out
  - When `disabled="false"` or omitted, the button is active and clickable
  - Note: `disabled` takes precedence if both `active` and `disabled` are specified

### Flex Item Properties
See [Common Layout Properties - Flex Items](COMMON_LAYOUT_PROPERTIES.md#item-properties)
- `flex-grow`, `flex-shrink`, `flex-basis`
- `align-self`

### Grid Item Properties
- `grid-column`: Column placement
- `grid-row`: Row placement

### Spacing
See [Common Layout Properties - Spacing](COMMON_LAYOUT_PROPERTIES.md#spacing-properties)
- `padding`, `padding-top`, `padding-right`, `padding-bottom`, `padding-left`
- `margin`, `margin-top`, `margin-right`, `margin-bottom`, `margin-left`

## Button Content

Button text can be specified two ways:

### Method 1: Attribute
```xml\n<button id="btn" label="Click Me" />
```

### Method 2: Element Content
```xml
<button id="btn">Click Me</button>
```

## Styling

### Standard Style
```xml
<button id="standard">Standard Button</button>
```

### Vanilla Minecraft Style
```xml
<button id="vanilla" vanilla="true">Vanilla Button</button>
```

## Enabling/Disabling

### Enabled Button (default)
```xml
<button id="enabled" active="true">Click Me</button>
```

### Disabled Button
```xml
<button id="disabled" active="false">Disabled</button>
```

## Placeholder Support

Buttons support dynamic text via placeholders:

```xml
<button id="action">{{action_name}}</button>
```

Usage in Java:
```java
parser.setPlaceholder("action_name", "Save File");
```

## Examples

### Basic Button
```xml
<button id="submit">Submit</button>
```

### Sized Button
```xml
<button id="btn" width="100" height="30">Click</button>
```

### Positioned Button
```xml
<button id="btn" x="10" y="20" width="80" height="20">OK</button>
```

### Button with Dynamic Text
```xml
<button id="action">{{action_text}}</button>
```

### Vanilla Style Button
```xml
<button id="minecraft_btn" vanilla="true">Minecraft Look</button>
```

### Disabled Button
```xml
<button id="locked" disabled="true">Locked</button>
```

Disabled buttons:
- Cannot be clicked by users
- Render with grayed-out appearance
- Can be re-enabled dynamically via code:

```java
ButtonElement btn = (ButtonElement) uiBuilder.getElementById("locked");
btn.setDisabled(false);  // Re-enable the button
// or
btn.setActive(true);     // Equivalent
```

### Buttons in Toolbar
```xml
<part id="toolbar" flex="row" gap="5" width="300" height="30">
  <button id="new" flex-grow="1">New</button>
  <button id="open" flex-grow="1">Open</button>
  <button id="save" flex-grow="1">Save</button>
</part>
```

### Spaced Buttons
```xml
<part id="actions" flex="row" justify-content="space-between" width="300" height="30">
  <button id="cancel">Cancel</button>
  <button id="confirm">OK</button>
</part>
```

### Button Grid
```xml
<part id="keypad" display="grid"
      grid-template-columns="1fr 1fr 1fr"
      grid-gap="5"
      width="150" height="150">
  <button id="b1">1</button>
  <button id="b2">2</button>
  <button id="b3">3</button>
  <button id="b4">4</button>
  <button id="b5">5</button>
  <button id="b6">6</button>
</part>
```

### Button with Padding
```xml
<button id="padded" padding="10 15">Padded Button</button>
```

### Dynamic Button List
```xml
<datasource id="actions" path="mymod:data/actions.json" />
<part flex="column" gap="5">
  <repeated datasource="actions">
    <button id="{{action_id}}" flex-grow="1">{{action_label}}</button>
  </repeated>
</part>
```

## Common Patterns

### Dialog Buttons
```xml
<part id="dialog_buttons" flex="row" justify-content="flex-end" gap="10" width="300" height="30">
  <button id="cancel">Cancel</button>
  <button id="ok">OK</button>
</part>
```

### Single Action Button
```xml
<button id="action" width="100" height="30">Execute</button>
```

### Toggle Button (using active state)
```xml
<!-- Enabled -->
<button id="toggle" active="true">Enabled</button>

<!-- Disabled -->
<button id="toggle" active="false">Disabled</button>
```

### Button Menu
```xml
<part id="menu" flex="column" gap="5">
  <button id="new">New File</button>
  <button id="open">Open File</button>
  <button id="save">Save File</button>
  <button id="quit">Exit</button>
</part>
```

## See Also

- [Common Layout Properties](COMMON_LAYOUT_PROPERTIES.md) - Positioning, spacing, layout
- [`<text>` Element](XML_ELEMENT_TEXT.md) - Text display
- [`<part>` Element](XML_ELEMENT_PART.md) - Containers
- [Placeholder Substitution](DATASOURCE_PROPERTY_EXTRACTION.md) - Using placeholders
