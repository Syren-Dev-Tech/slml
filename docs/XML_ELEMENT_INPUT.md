# Input Elements

SLML provides several input elements for user interaction and data entry.

## `<input-text>` - Text Input Fields

Capture text input from users.

### Basic Usage

```xml
<input-text id="search" width="200" placeholder="Search..."/>
```

### Attributes

- **`id`** - Unique identifier
- **`width`** - Input field width
- **`height`** - Input field height (default: 20)
- **`placeholder`** - Placeholder text when empty
- **`max-length`** - Maximum characters allowed
- **`style`** - Inline style attributes

### Java Integration

```java
TextInputElement input = (TextInputElement) 
    uiBuilder.getElementRegistry().get("search");

if (input != null) {
    String value = input.getValue();
    input.setValue("new value");
    
    input.setOnChange((newValue) -> {
        // Handle value change
    });
}
```

## `<input-numeric>` - Numeric Input Fields

Capture numeric values from users.

### Basic Usage

```xml
<input-numeric id="quantity" width="100" min="1" max="64" value="1"/>
```

### Attributes

- **`id`** - Unique identifier
- **`width`** - Input field width
- **`height`** - Input field height (default: 20)
- **`min`** - Minimum value
- **`max`** - Maximum value
- **`value`** - Initial value
- **`step`** - Increment/decrement step
- **`style`** - Inline style attributes

### Java Integration

```java
NumericInputElement input = (NumericInputElement) 
    uiBuilder.getElementRegistry().get("quantity");

if (input != null) {
    int value = input.getIntValue();
    input.setValue(5);
    
    input.setOnChange((newValue) -> {
        // Handle value change
    });
}
```

## `<input-checkbox>` - Checkbox Controls

Toggle boolean values with checkboxes.

### Basic Usage

```xml
<input-checkbox id="enable-feature" label="Enable feature"/>
```

### Attributes

- **`id`** - Unique identifier
- **`label`** - Checkbox label text
- **`checked`** - Initial state (true/false)
- **`style`** - Inline style attributes

### Java Integration

```java
CheckboxElement checkbox = (CheckboxElement) 
    uiBuilder.getElementRegistry().get("enable-feature");

if (checkbox != null) {
    boolean isChecked = checkbox.isChecked();
    checkbox.setChecked(true);
    
    checkbox.setOnChange((newState) -> {
        // Handle state change
    });
}
```

## Complete Example

```xml
<part xmlns="https://syren-dev-tech.com/slml"
      flex-direction="column" gap="8" padding="12">
  <text>Settings</text>
  
  <!-- Text input -->
  <part flex-direction="column" gap="4">
    <text>Player Name</text>
    <input-text id="player-name" width="200" placeholder="Enter name"/>
  </part>
  
  <!-- Numeric input -->
  <part flex-direction="column" gap="4">
    <text>Quantity</text>
    <input-numeric id="quantity" width="100" min="1" max="64" value="1"/>
  </part>
  
  <!-- Checkbox -->
  <part flex-direction="row" gap="4">
    <input-checkbox id="use-defaults" label="Use default settings"/>
  </part>
  
  <!-- Submit button -->
  <button id="submit" width="100%">Save</button>
</part>
```

## See Also

- [Getting Started Guide](GETTING_STARTED.md)
- [`<button>` Element](XML_ELEMENT_BUTTON.md)
- [Common Layout Properties](COMMON_LAYOUT_PROPERTIES.md)
