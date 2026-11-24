# Datasource Property Extraction - API Reference

## XML Syntax

### Basic Datasource Element
```xml
<datasource 
  id="unique_id"
  path="namespace:path/to/file.json"
  property="optional.nested.property.path"
  format="json-array"
  cache="true"
/>
```

## Attributes

| Attribute | Type | Required | Default | Description |
|-----------|------|----------|---------|-------------|
| `id` | string | Yes | - | Unique identifier for this datasource |
| `path` | string | Yes | - | File path: `namespace:path` or legacy `path` |
| `property` | string | No | - | Dot-notation path to extract (e.g., `trades` or `a.b.c`) |
| `format` | string | No | `json-array` | Data format (currently only `json-array` supported) |
| `cache` | boolean | No | `true` | Whether to cache loaded data |

## Property Attribute Syntax

### Single Level
```xml
<datasource id="items" path="mymod:data/shop.json" property="items" />
```

### Multiple Levels
```xml
<datasource id="trades" path="mymod:data/data.json" property="professions.blacksmith.trades" />
```

### Deep Nesting
```xml
<datasource id="special" path="mymod:data/data.json" property="a.b.c.d.e.f" />
```

## Usage Patterns

### Pattern 1: Extract Root-Level Array
**JSON:**
```json
{
  "trades": [ {...}, {...} ]
}
```

**XML:**
```xml
<datasource id="trades" path="mymod:data.json" property="trades" />
```

---

### Pattern 2: Extract from Nested Object
**JSON:**
```json
{
  "config": {
    "items": [ {...}, {...} ]
  }
}
```

**XML:**
```xml
<datasource id="items" path="mymod:data.json" property="config.items" />
```

---

### Pattern 3: Extract from Deeply Nested Structure
**JSON:**
```json
{
  "world": {
    "biomes": {
      "forest": {
        "mobs": [ {...}, {...} ]
      }
    }
  }
}
```

**XML:**
```xml
<datasource id="forest_mobs" path="mymod:data.json" property="world.biomes.forest.mobs" />
```

---

### Pattern 4: Use in Repeated Elements
**XML:**
```xml
<datasource id="items" path="mymod:data.json" property="shop.items" />

<repeated datasource="items">
  <text>Name: {{name}}, Price: {{price}}</text>
</repeated>
```

---

### Pattern 5: Multiple Datasources from Same File
**XML:**
```xml
<datasource id="weapons" path="mymod:data.json" property="shop.weapons" />
<datasource id="armor" path="mymod:data.json" property="shop.armor" />
<datasource id="potions" path="mymod:data.json" property="shop.potions" />

<!-- Use different sections -->
<repeated datasource="weapons">...</repeated>
<repeated datasource="armor">...</repeated>
<repeated datasource="potions">...</repeated>
```

## Java API

### Getting Loaded Datasource
```java
XMLLayoutParser parser = new XMLLayoutParser();
// ... parse XML ...
JsonArray trades = parser.getDatasource("trades");
if (trades != null) {
  // Use the loaded data
}
```

### No Direct API for Property Extraction
Property extraction happens automatically during datasource parsing. There is no separate public API - the feature is entirely XML-driven.

## Error Conditions

### Missing Property
```
ERROR: Property 'nonexistent' not found in JSON file: test:data.json
Result: Datasource not loaded (null)
```

### Property Points to Object (Not Array)
```
ERROR: JSON element is not an array. Expected array, got: object
Result: Datasource not loaded (null)
```

### Invalid JSON File
```
WARN: JSON file not found or could not be parsed: data/invalid.json
Result: Datasource not loaded (null)
```

### Invalid Path Format
```
ERROR: Invalid datasource path format: invalid. Expected 'namespace:path'
Result: Datasource not loaded (null)
```

## Logging

### Success
```
INFO: Declared datasource 'trades' at path 'mymod:data.json' with property 'professions.blacksmith.trades' (format: json-array, cache: true)
DEBUG: Loaded datasource 'trades' with 5 items
```

### Failure - Property Not Found
```
ERROR: Property 'nonexistent' not found in JSON file: mymod:data.json
ERROR: Failed to load datasource 'trades' from path 'mymod:data.json' with property 'nonexistent'
```

### Failure - Non-Array Value
```
ERROR: JSON element is not an array. Expected array, got: object
ERROR: Failed to load datasource 'config' from path 'mymod:data.json' with property 'metadata'
```

## Complete Example

### Input JSON (data/villagers.json)
```json
{
  "version": "1.0",
  "professions": {
    "librarian": {
      "name": "Librarian",
      "trades": [
        {
          "id": "enchanted_book",
          "level": 1,
          "cost": 1,
          "item": "minecraft:enchanted_book"
        },
        {
          "id": "written_book",
          "level": 1,
          "cost": 10,
          "item": "minecraft:written_book"
        }
      ]
    },
    "blacksmith": {
      "name": "Blacksmith",
      "trades": [
        {
          "id": "iron_ingot",
          "level": 1,
          "cost": 7,
          "item": "minecraft:iron_ingot"
        }
      ]
    }
  }
}
```

### Input XML
```xml
<?xml version="1.0" encoding="UTF-8"?>
<part xmlns="https://syren-dev-tech.com/slml" id="main" flex="column" width="300" height="200">
  
  <!-- Load librarian trades -->
  <datasource id="librarian_trades" 
              path="mymod:data/villagers.json" 
              property="professions.librarian.trades" />
  
  <!-- Load blacksmith trades -->
  <datasource id="blacksmith_trades" 
              path="mymod:data/villagers.json" 
              property="professions.blacksmith.trades" />
  
  <!-- Render librarian trades -->
  <part id="librarian_section" flex="column" width="300" height="80">
    <text style="fontWeight:bold">Librarian Trades</text>
    <repeated datasource="librarian_trades">
      <text>  Level {{level}}: {{item}} ({{cost}} emeralds)</text>
    </repeated>
  </part>
  
  <!-- Render blacksmith trades -->
  <part id="blacksmith_section" flex="column" width="300" height="80">
    <text style="fontWeight:bold">Blacksmith Trades</text>
    <repeated datasource="blacksmith_trades">
      <text>  Level {{level}}: {{item}} ({{cost}} emeralds)</text>
    </repeated>
  </part>
  
</part>
```

### Result
Both sections are populated from a single JSON file, each using their respective nested property paths.

## Notes

- **Path Delimiter**: Properties must be separated by `.` (period)
- **Case Sensitive**: Property names are case-sensitive
- **Spaces**: Property names with spaces are not supported (don't use spaces in JSON keys if you plan to extract them)
- **Array Indexing**: Currently not supported (e.g., `trades[0]` won't work)
- **Wildcards**: Currently not supported
- **Performance**: Property extraction happens at load time, not render time, so performance impact is minimal

## Migration Guide

### From Flat to Nested

**Old (Flat File):**
```json
[
  {"id": "1", "name": "Item 1"},
  {"id": "2", "name": "Item 2"}
]
```

**New (Nested File):**
```json
{
  "items": [
    {"id": "1", "name": "Item 1"},
    {"id": "2", "name": "Item 2"}
  ]
}
```

**XML Changes:**
```xml
<!-- Before -->
<datasource id="items" path="mymod:data.json" />

<!-- After -->
<datasource id="items" path="mymod:data.json" property="items" />
```

## FAQ

**Q: Can I extract multiple arrays from one file?**
A: Yes! Create multiple datasources with different `property` attributes.

**Q: Will my old flat JSON files still work?**
A: Yes! Omit the `property` attribute and your code works unchanged.

**Q: Can I use dots in my property names?**
A: No, dots are reserved as the delimiter. Use underscores or hyphens instead.

**Q: What's the maximum nesting depth?**
A: Theoretically unlimited, but practically limited by JSON structure and performance.

**Q: Is property extraction cached?**
A: Yes, when `cache="true"` (the default). The entire file is cached, then property extraction happens at load time.
