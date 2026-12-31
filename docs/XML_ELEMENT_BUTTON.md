# `<button>` Element

Interactive buttons for user interaction.

## Basic Usage

```xml
<button id="confirm">Click me</button>
```

## Attributes

- **`id`** - Unique identifier for styling and programmatic access
- **`width`** - Button width (pixels or percentage)
- **`height`** - Button height (pixels)
- **`style`** - Inline style attributes
- **`padding`** - Internal spacing
- **`margin`** - External spacing
- **`x`**, **`y`** - Position on screen

## Text Styling

Buttons support the same text styling as `<text>` elements:

```xml
<button style="text-transform: uppercase;">BUTTON LABEL</button>
```

Options:
- `text-transform: uppercase`, `lowercase`, `capitalize`, `none`
- `text-align: left`, `center`, `right`
- `text-wrap: none`, `word`, `character`

## Animations

Buttons support the same animations as `<text>` elements:

```xml
<button style="animation: fade-in 300ms, typewriter 1s;">Click me</button>
```

## Examples

### Simple Button

```xml
<button id="submit">Submit</button>
```

### Styled Button

```xml
<button id="confirm"
        width="100"
        height="20"
        style="text-transform: uppercase; color: #FFD700;">
  OK
</button>
```

### Button with Placeholder

```xml
<button id="action">{{action_label}}</button>
```

## Java Integration

```java
import tech.syren_dev.lib.slml.elements.ButtonElement;

ButtonElement buttonElement = (ButtonElement) 
    uiBuilder.getElementRegistry().get("submit");

if (buttonElement != null) {
    buttonElement.setOnClick(() -> {
        // Handle button click
    });
}
```

## Event Handling

Bind click handlers in your screen class:

```java
ButtonElement submitButton = (ButtonElement) 
    uiBuilder.getElementRegistry().get("submit");

if (submitButton != null) {
    submitButton.setOnClick(() -> {
        this.onSubmitClicked();
    });
}
```

## See Also

- [Common Layout Properties](COMMON_LAYOUT_PROPERTIES.md)
- [`<text>` Element](XML_ELEMENT_TEXT.md)
- [Getting Started Guide](GETTING_STARTED.md)
