# Datasource Property Extraction Feature

## Overview

The datasource system now supports:
1. **Extracting nested properties** from JSON files using dot notation
2. **Placeholder substitution** in both path and property attributes

This allows you to reference specific arrays within complex JSON structures and use dynamic file paths without having to modify your data files.

## Usage

### Basic Property Extraction

If you have a JSON file like `sources/trades.json`:

```json
{
  "trades": [
    {"id": "trade_1", "input": "wheat", "output": "emerald"},
    {"id": "trade_2", "input": "book", "output": "emerald"}
  ],
  "metadata": {
    "version": "1.0"
  }
}
```

You can extract just the `trades` array by specifying the `property` attribute:

```xml
<datasource id="trades" path="test:data/trades.json" property="trades" />
```

This will load only the `trades` array from the JSON file, making it available to `<repeated>` elements.

### Nested Property Extraction

For deeply nested structures, use dot notation to traverse the path. For example, with this JSON file at `data/professions.json`:

```json
{
  "professions": {
    "librarian": {
      "trades": [
        {"id": "librarian_1", "input": "paper", "output": "emerald"},
        {"id": "librarian_2", "input": "book", "output": "emerald"}
      ]
    },
    "blacksmith": {
      "trades": [
        {"id": "blacksmith_1", "input": "iron_ore", "output": "iron_ingot"},
        {"id": "blacksmith_2", "input": "coal", "output": "charcoal"}
      ]
    }
  }
}
```

You can extract specific profession trades:

```xml
<!-- Extract librarian trades -->
<datasource id="librarian_trades" path="test:data/professions.json" property="professions.librarian.trades" />

<!-- Extract blacksmith trades -->
<datasource id="blacksmith_trades" path="test:data/professions.json" property="professions.blacksmith.trades" />
```

### Using Placeholders in Paths

Both the `path` and `property` attributes support `{{placeholder}}` substitution. This allows you to load different files or extract different properties based on runtime values:

```xml
<!-- Using placeholder for file name -->
<datasource id="profession_trades" 
            path="vwam:professions/{{profession_name}}.json" 
            format="json-array" />
```

When you set the placeholder:
```java
parser.setPlaceholder("profession_name", "librarian");
```

It will load from `vwam:professions/librarian.json`.

### Combining Placeholders with Property Extraction

You can use placeholders in both the path and property:

```xml
<datasource id="items" 
            path="vwam:data/{{data_file}}.json" 
            property="shop.{{category}}.items" />
```

With placeholders set:
```java
parser.setPlaceholder("data_file", "inventory");
parser.setPlaceholder("category", "weapons");
```

This will load from `vwam:data/inventory.json` and extract `shop.weapons.items`.

## Syntax

### Datasource Element with Property

```xml
<datasource 
  id="datasource_id"
  path="namespace:path/to/file.json"
  property="dot.notation.path"
  format="json-array"
  cache="true"
/>
```

### Attributes

- **id** (required): Unique identifier for this datasource
- **path** (required): File path in format `namespace:path/to/file.json` or legacy `path/to/file.json`
  - Supports `{{placeholders}}` for dynamic file paths
- **property** (optional): Dot-notation path to extract from the JSON
  - Examples: `trades`, `professions.blacksmith.trades`, `data.items.expensive`
  - Supports `{{placeholders}}` for dynamic property extraction
  - If not specified, the entire file is used (must be a JSON array)
- **format** (optional): Data format, default is `json-array`
- **cache** (optional): Whether to cache the loaded data, default is `true`

## Complete Examples

### Example 1: Static Property Extraction
```xml
<?xml version="1.0" encoding="UTF-8"?>
<part xmlns="https://syren-dev-tech.com/slml" id="trading_window" 
      flex="column" width="430" height="240">
  
  <!-- Load the trades array from a nested JSON structure -->
  <datasource id="all_trades" 
              path="mymod:data/trading_data.json" 
              property="available_trades" />
  
  <part id="header" flex="row" height="40">
    <text>Available Trades</text>
  </part>
  
  <!-- Use the extracted trades in a repeated element -->
  <part id="content" flex="column" flex-grow="1">
    <repeated datasource="all_trades">
      <part flex="row" width="100%" height="30">
        <text>{{name}}: {{input}} → {{output}}</text>
      </part>
    </repeated>
  </part>
  
</part>
```

### Example 2: Dynamic File Path with Placeholder
```xml
<?xml version="1.0" encoding="UTF-8"?>
<part xmlns="https://syren-dev-tech.com/slml" id="main" flex="column" width="300" height="200">
  
  <!-- Load profession-specific data based on {{selected_profession}} -->
  <datasource id="profession_data" 
              path="mymod:data/professions/{{selected_profession}}.json" />
  
  <repeated datasource="profession_data">
    <text>{{name}}: {{description}}</text>
  </repeated>
  
</part>
```

Usage in Java:
```java
parser.setPlaceholder("selected_profession", "librarian");
// Loads from mymod:data/professions/librarian.json
```

### Example 3: Dynamic Property with Placeholder
```xml
<?xml version="1.0" encoding="UTF-8"?>
<part xmlns="https://syren-dev-tech.com/slml" id="main" flex="column" width="300" height="200">
  
  <!-- Extract different categories based on {{category_type}} -->
  <datasource id="items" 
              path="mymod:data/shop.json" 
              property="categories.{{category_type}}.items" />
  
  <repeated datasource="items">
    <text>{{item_name}}: {{price}}g</text>
  </repeated>
  
</part>
```

Usage in Java:
```java
parser.setPlaceholder("category_type", "weapons");
// Extracts from categories.weapons.items in shop.json
```

## Error Handling

The system will gracefully handle errors:

- **Property not found**: If the specified property path doesn't exist in the JSON file, the datasource will fail to load and log an error
- **Property is not an array**: If the property exists but points to an object instead of an array, the datasource will fail to load
- **Invalid JSON**: If the JSON file is malformed, it will fail to load as before
- **Missing placeholder**: If a placeholder used in path or property is not set, it will show `MISSING_PLACEHOLDER:key` in the error logs

All errors are logged at the ERROR level for debugging.

## Performance Considerations

- **Caching**: Loaded datasources are cached by default (controlled by `cache="true"`)
- **Property Extraction**: Property extraction happens during datasource loading, not during rendering
- **File I/O**: Files are only loaded once due to built-in caching, even if multiple datasources reference the same file with different properties
- **Placeholder Replacement**: Placeholders are replaced at datasource loading time, before file I/O

## Backward Compatibility

- Existing datasources without the `property` attribute work exactly as before
- The `property` attribute is completely optional
- Placeholders in paths are optional
- All existing code continues to function without changes

## Examples

### Example 1: Extract from Root-Level Property
```xml
<datasource id="items" path="mymod:data/items.json" property="items" />
```

### Example 2: Extract from Single-Level Nested Property
```xml
<datasource id="enchantments" path="mymod:data/magic.json" property="enchantments" />
```

### Example 3: Extract from Multi-Level Nested Property
```xml
<datasource id="rare_items" path="mymod:data/inventory.json" property="categories.rare.items" />
```

### Example 4: Use Placeholder in Path
```xml
<datasource id="trades" path="mymod:professions/{{profession}}.json" />
```

### Example 5: Use Placeholder in Property
```xml
<datasource id="items" path="mymod:data/shop.json" property="categories.{{type}}.items" />
```

### Example 6: Use in Repeated with Placeholders
```xml
<datasource id="trades" path="mymod:data/villagers.json" property="villager.{{job_type}}.trades" />
<repeated datasource="trades">
  <text>Buy {{input}} for {{output}}</text>
</repeated>
```
