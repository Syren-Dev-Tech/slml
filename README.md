# SLML - Screen Layout Markup Language

> Documentation in this project was made using a local LLM, meaning it's likely incorrect at times, and might be a bit wordy.
> I'm sorry in advance; it takes way too long to design, develop, and test this code.
> Documentation on top of that, besides inline comments, is low on the priority list.
>
> At some point in the future, these docs may be updated manually.
> They have been, however, manually reviewed for accuracy of implementation examples.
> I try and keep them as up-to-date as possible.

SLML (Screen Layout Markup Language) is a Minecraft modding library designed to simplify the creation of complex, dynamic user interfaces. Instead of hardcoding UI elements in Java, SLML allows developers to define their layouts in XML files, providing a much more intuitive and flexible workflow.

## Key Features

* **XML-based Layouts:** Define your UI structure, positioning, and styling in XML.
* **Dynamic Placeholders:** Easily inject dynamic data (like player names, item counts, etc.) into your UI using the `{{placeholder}}` syntax.
* **Powerful UI Builder:** A robust Java API for managing and interacting with your UI elements.
* **NeoForge Compatible:** Built specifically for modern Minecraft modding environments.

## Quick Start

New to SLML? Start with our **[Getting Started Guide](docs/GETTING_STARTED.md)**!

## Usage Examples

### Styling a Furnace or Crafting Screen

Learn how to create styled furnace and crafting interfaces with animations and progress tracking:

- **[Furnace Styling Example](docs/USAGE_FURNACE_STYLING.md)** - Complete example with XML, styling, and Java integration

### Text Wrapping

Handle text that exceeds available width:

- **[Text Wrapping Guide](docs/USAGE_TEXT_WRAPPING.md)** - Word and character wrapping examples

## Documentation

### Common Properties

These properties are shared across multiple elements:

- **[Common Layout Properties](docs/COMMON_LAYOUT_PROPERTIES.md)** - Positioning, sizing, flexbox, grid, spacing, and identification
  - Positioning: `x`, `y`, `width`, `height`
  - Flexbox: `flex`, `justify-content`, `align-items`, `gap`
  - Grid: `display`, `grid-template-columns`, `grid-template-rows`
  - Spacing: `padding`, `margin`

### XML Elements

#### Layout & Structure
- **[`<part>` Element](docs/XML_ELEMENT_PART.md)** - Container for grouping and laying out child elements
- **[`<layout>` Element](docs/XML_ELEMENT_LAYOUT.md)** - Include reusable layout components from external files
- **[`<datasource>` Element](docs/XML_ELEMENT_DATASOURCE.md)** - Declare data sources for dynamic content
- **[`<repeated>` Element](docs/XML_ELEMENT_REPEATED.md)** - Generate multiple elements from data

#### Content Display
- **[`<text>` Element](docs/XML_ELEMENT_TEXT.md)** - Display text with placeholder support
- **[`<button>` Element](docs/XML_ELEMENT_BUTTON.md)** - Interactive buttons
- **[`<item>` Element](docs/XML_ELEMENT_ITEM.md)** - Display Minecraft items
- **[`<item-name>` Element](docs/XML_ELEMENT_ITEM_NAME.md)** - Display translated item names
- **[`<texture>` Element](docs/XML_ELEMENT_TEXTURE.md)** - Display textures from resource packs

#### User Input
- **[Input Elements](docs/XML_ELEMENT_INPUT.md)** - Text, numeric, and checkbox inputs
  - `<input-text>` - Text input fields
  - `<input-numeric>` - Numeric input fields
  - `<input-checkbox>` - Checkbox controls

### Advanced Features

- **[Datasource Property Extraction](docs/DATASOURCE_PROPERTY_EXTRACTION.md)** - Extract nested properties from JSON files
- **[Datasource Examples: Before & After](docs/DATASOURCE_EXAMPLES_BEFORE_AFTER.md)** - Real-world usage patterns
- **[Datasource API Reference](docs/DATASOURCE_API_REFERENCE.md)** - Complete datasource API documentation
- **[Item Scaling Feature](docs/ITEM_SCALING_FEATURE.md)** - Scale items in UI
- **[Item Tooltip Feature](docs/ITEM_TOOLTIP_FEATURE.md)** - Display item tooltips

## Using SLML from GitHub Packages

SLML artifacts are published to **GitHub Packages**.

### 1) Add the GitHub Packages repository

```gradle
repositories {
    maven {
        url = uri("https://maven.pkg.github.com/syren-dev-tech/slml")
        credentials {
            username = project.findProperty("gpr.user") ?: System.getenv("GITHUB_ACTOR")
            password = project.findProperty("gpr.key") ?: System.getenv("GITHUB_TOKEN")
        }
    }
}
```

### 2) Add the dependency

For NeoForge builds:

```gradle
dependencies {
    implementation "tech.syren-dev.lib:slml_neoforge:1.0.0"
}
```

If you publish Forge or Fabric variants, the artifact IDs are:
- `slml_forge`
- `slml_fabric`
