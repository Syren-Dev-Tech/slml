# Elements: Input Controls

This document covers three input elements used for user interaction and data entry.

## Input Elements Overview

SLML provides three types of input controls:
1. `<input-text>` - Text input fields
2. `<input-numeric>` - Numeric input fields  
3. `<input-checkbox>` - Checkbox controls

## Common Properties

All input elements share these properties:

| Property | Type | Description |
|----------|------|-------------|
| `id` | identifier | Unique identifier (required) |
| `x`, `y` | dimension | Position (default: 0) |
| `width`, `height` | dimension | Size |
| `flex-grow`, `flex-shrink`, `align-self` | flex | Flex item properties |
| `grid-column`, `grid-row` | grid | Grid item properties |
| `padding`, `margin` | spacing | Spacing properties |

---

## `<input-text>` Element

Text input field for user text entry.

### Attributes

| Attribute | Type | Default | Description |
|-----------|------|---------|-------------|
| `id` | identifier | - | Unique identifier (required) |
| `placeholder` | string | "" | Text shown when field is empty |
| `maxLength` | integer | 256 | Maximum characters allowed |
| Plus common properties | | | |

### Examples

```xml
<!-- Simple text input -->
<input-text id="name_input" placeholder="Enter name" />

<!-- With size -->
<input-text id="search" placeholder="Search..." width="200" height="20" />

<!-- With max length -->
<input-text id="username" placeholder="Username" maxLength="20" />

<!-- In layout -->
<part flex="column" gap="10">
  <text>Enter your name:</text>
  <input-text id="name" placeholder="Name" width="200" height="20" />
  <button id="submit">Submit</button>
</part>
```

---

## `<input-numeric>` Element

Numeric input field for numbers only.

### Attributes

| Attribute | Type | Default | Description |
|-----------|------|---------|-------------|
| `id` | identifier | - | Unique identifier (required) |
| `minValue` | integer | MIN_INT | Minimum allowed value |
| `maxValue` | integer | MAX_INT | Maximum allowed value |
| `allowNegative` | boolean | false | Allow negative numbers |
| `placeholder` | string | "" | Text shown when empty |
| Plus common properties | | | |

### Examples

```xml
<!-- Basic numeric input -->
<input-numeric id="count" />

<!-- With range -->
<input-numeric id="level" minValue="1" maxValue="30" />

<!-- No negatives -->
<input-numeric id="quantity" allowNegative="false" />

<!-- With placeholder -->
<input-numeric id="price" placeholder="Enter price" />

<!-- In a form -->
<part flex="column" gap="10" padding="10">
  <text>Enter quantity:</text>
  <input-numeric id="qty" minValue="1" maxValue="64" width="100" height="20" />
  
  <text>Enter price:</text>
  <input-numeric id="price" minValue="0" allowNegative="false" width="100" height="20" />
</part>
```

---

## `<input-checkbox>` Element

Checkbox control for boolean selection.

### Attributes

| Attribute | Type | Default | Description |
|-----------|------|---------|-------------|
| `id` | identifier | - | Unique identifier (required) |
| `label` | string | - | Label text to display (required) |
| `checked` | boolean | false | Initial checked state |
| Plus common properties | | | |

### Examples

```xml
<!-- Simple checkbox -->
<input-checkbox id="agree" label="I agree" />

<!-- Checked by default -->
<input-checkbox id="subscribe" label="Subscribe to updates" checked="true" />

<!-- In a form -->
<part flex="column" gap="10" padding="10">
  <input-checkbox id="opt1" label="Option 1" />
  <input-checkbox id="opt2" label="Option 2" />
  <input-checkbox id="opt3" label="Option 3" checked="true" />
</part>

<!-- Dynamic label -->
<input-checkbox id="enable" label="{{feature_name}}" />
```

---

## Combined Input Form Example

```xml
<part id="form" flex="column" gap="10" padding="20" width="300" height="auto">
  <text style="fontWeight:bold">Registration Form</text>
  
  <!-- Text inputs -->
  <part flex="column" gap="5">
    <text>Name:</text>
    <input-text id="name" placeholder="Full name" width="100%" height="20" />
  </part>
  
  <part flex="column" gap="5">
    <text>Email:</text>
    <input-text id="email" placeholder="Email address" width="100%" height="20" />
  </part>
  
  <!-- Numeric input -->
  <part flex="column" gap="5">
    <text>Age:</text>
    <input-numeric id="age" minValue="18" maxValue="120" width="100%" height="20" />
  </part>
  
  <!-- Checkboxes -->
  <part flex="column" gap="5">
    <text>Preferences:</text>
    <input-checkbox id="newsletter" label="Subscribe to newsletter" />
    <input-checkbox id="terms" label="I agree to terms" checked="true" />
  </part>
  
  <!-- Buttons -->
  <part flex="row" justify-content="flex-end" gap="10" margin-top="20">
    <button id="cancel">Cancel</button>
    <button id="submit">Register</button>
  </part>
</part>
```

---

## See Also

- [Common Layout Properties](COMMON_LAYOUT_PROPERTIES.md) - Positioning, spacing, layout
- [`<button>` Element](XML_ELEMENT_BUTTON.md) - Action buttons
- [`<text>` Element](XML_ELEMENT_TEXT.md) - Text labels
- [`<part>` Element](XML_ELEMENT_PART.md) - Containers
