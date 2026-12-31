# Datasource Property Extraction

Extract nested properties from JSON files and use them in your SLML layouts.

## Overview

SLML supports extracting properties from complex JSON structures using property extraction syntax. This allows you to work with nested data without flattening your JSON files.

## Basic Property Access

For a simple JSON object:

```json
{
  "player_name": "Steve",
  "stats": {
    "level": 42,
    "experience": 1250
  }
}
```

Access nested properties using dot notation in placeholders:

```xml
<text>{{player_name}}</text>
<text>Level: {{stats.level}}</text>
<text>XP: {{stats.experience}}</text>
```

## Array Access

For JSON arrays:

```json
{
  "items": [
    {"name": "Iron Ingot", "count": 32},
    {"name": "Diamond", "count": 5}
  ]
}
```

Use index notation with `<repeated>`:

```xml
<repeated datasource="items">
  <text>{{name}} x{{count}}</text>
</repeated>
```

## Complex Nesting

For deeply nested structures:

```json
{
  "merchants": [
    {
      "name": "Librarian",
      "trades": [
        {
          "cost": {"item": "emerald", "count": 15},
          "offer": {"item": "mending_book", "count": 1}
        }
      ]
    }
  ]
}
```

Extract using nested property syntax:

```xml
<repeated datasource="merchants">
  <text>{{name}}</text>
  <repeated datasource="trades">
    <text>Costs {{cost.item}} x{{cost.count}}</text>
  </repeated>
</repeated>
```

## Java Integration

```java
import tech.syren_dev.lib.slml.builder.UIBuilder;

// Register your JSON data
Map<String, Object> data = new HashMap<>();
data.put("stats", Map.of(
    "level", 42,
    "experience", 1250
));

uiBuilder.registerDatasource("player-stats", data);
```

## See Also

- [Datasource API Reference](DATASOURCE_API_REFERENCE.md)
- [Datasource Examples: Before & After](DATASOURCE_EXAMPLES_BEFORE_AFTER.md)
- [`<datasource>` Element](XML_ELEMENT_DATASOURCE.md)
