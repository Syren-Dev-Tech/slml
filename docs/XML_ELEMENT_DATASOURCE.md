# Element: `<datasource>`

The `<datasource>` element declares data sources for use in `<repeated>` elements, loading data from JSON files in the data pack.

## Overview

Datasources enable data-driven UI by loading JSON arrays and making them available for dynamic content generation. No Java code modification needed - all data paths are defined in XML.

## Attributes

| Attribute | Type | Required | Default | Description |
|-----------|------|----------|---------|-------------|
| `id` | identifier | Yes | - | Unique identifier for this datasource (referenced by `<repeated>`) |
| `path` | string | Yes | - | File path in format `namespace:path/to/file.json` or legacy `path/to/file.json` |
| `property` | string | No | - | Dot-notation path to extract nested property (e.g., `trades`, `professions.blacksmith.trades`) |
| `format` | enum | No | `json-array` | Data format: `json-array` or `json-object` |
| `cache` | boolean | No | `true` | Whether to cache loaded data in memory |

## Path Format

Datasources support two path resolution formats:

### Modern Format (Recommended)
```
namespace:path/to/file.json
```
Resolves to: `data/namespace/path/to/file.json`

Example: `vwam:professions/librarian.json` → `data/vwam/professions/librarian.json`

### Legacy Format
```
path/to/file.json
```
Resolves to: `data/path/to/file.json`

Example: `lists/trades.json` → `data/lists/trades.json`

## Placeholder Support

Both `path` and `property` attributes support `{{placeholder}}` substitution:

```xml
<!-- Dynamic file path -->
<datasource id="data" path="mymod:professions/{{profession}}.json" />

<!-- Dynamic property extraction -->
<datasource id="data" path="mymod:data.json" property="{{category}}.items" />

<!-- Both dynamic -->
<datasource id="data" 
            path="mymod:{{type}}/{{name}}.json" 
            property="{{section}}.{{subsection}}" />
```

## Property Extraction

The optional `property` attribute uses dot notation to extract nested values from JSON:

```json
{
  "professions": {
    "librarian": {
      "trades": [...]
    }
  }
}
```

Extract with: `property="professions.librarian.trades"`

## Examples

### Basic Array Datasource
```xml
<datasource id="items" path="mymod:data/items.json" />

<!-- Loads entire JSON array from items.json -->
```

Data file (`data/mymod/data/items.json`):
```json
[
  {"id": "1", "name": "Sword"},
  {"id": "2", "name": "Shield"}
]
```

### Nested Property Extraction
```xml
<datasource id="librarian_trades" 
            path="mymod:data/villagers.json" 
            property="professions.librarian.trades" />
```

Data file:
```json
{
  "professions": {
    "librarian": {
      "trades": [
        {"input": "paper", "output": "emerald"},
        {"input": "book", "output": "emerald"}
      ]
    }
  }
}
```

### Dynamic Path with Placeholder
```xml
<datasource id="profession_data" 
            path="mymod:professions/{{selected_profession}}.json" />
```

Usage in Java:
```java
parser.setPlaceholder("selected_profession", "blacksmith");
// Loads from mymod:professions/blacksmith.json
```

### Complete Real-World Example
```xml
<part id="trading_window" flex="column" width="400" height="300">
  
  <!-- Declare data source -->
  <datasource id="all_trades" 
              path="vwam:data/trades.json" 
              property="available_trades" />
  
  <!-- Use in repeated element -->
  <part id="trades_list" flex="column" flex-grow="1">
    <repeated datasource="all_trades">
      <part flex="row" width="100%" height="30" padding="5">
        <text>Input: {{input}}</text>
        <text>Output: {{output}}</text>
      </part>
    </repeated>
  </part>
  
</part>
```

## Usage Patterns

### Single File, Multiple Properties
Load different sections from the same file:

```xml
<datasource id="weapons" 
            path="mymod:data/shop.json" 
            property="categories.weapons" />
<datasource id="armor" 
            path="mymod:data/shop.json" 
            property="categories.armor" />
<datasource id="potions" 
            path="mymod:data/shop.json" 
            property="categories.potions" />
```

### Dynamic File Selection
Load different files based on context:

```xml
<datasource id="profession_trades" 
            path="mymod:professions/{{selected_profession}}.json" />
```

### Dynamic Property Extraction
Extract different properties based on context:

```xml
<datasource id="category_items" 
            path="mymod:data/shop.json" 
            property="categories.{{selected_category}}.items" />
```

## Error Handling

The system gracefully handles errors:

| Error Condition | Behavior | Logging |
|-----------------|----------|---------|
| Property not found | Datasource not loaded | ERROR |
| Property points to non-array | Datasource not loaded | ERROR |
| File not found | Datasource not loaded | WARN |
| Missing placeholder | Shows `MISSING_PLACEHOLDER:key` | WARN |
| Invalid JSON | Datasource not loaded | ERROR |

## Caching

Datasources are cached by default for performance:

- **Cache enabled** (`cache="true"`): Files loaded once, results reused
- **Cache disabled** (`cache="false"`): Files loaded every time
- **Different placeholders**: Different resolved paths create separate cache entries

## See Also

- [`<repeated>` Element](XML_ELEMENT_REPEATED.md) - Using datasources in repeated elements
- [Datasource Property Extraction](DATASOURCE_PROPERTY_EXTRACTION.md) - Property extraction guide
- [Datasource API Reference](DATASOURCE_API_REFERENCE.md) - Complete API reference
