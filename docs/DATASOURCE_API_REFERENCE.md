# Datasource API Reference

Complete API documentation for working with datasources in SLML.

## Overview

Datasources provide dynamic data to your SLML layouts. They can be:
- Loaded from JSON files in your data pack
- Registered at runtime from Java code
- Updated dynamically as your application state changes

## Registering Datasources

### From XML Declaration

```xml
<datasource name="items" type="json" src="data/items.json"/>
```

### From Java Code

```java
import tech.syren_dev.lib.slml.builder.UIBuilder;
import java.util.HashMap;
import java.util.Map;

UIBuilder builder = new UIBuilder(font);

// Simple data
Map<String, Object> data = new HashMap<>();
data.put("player_name", "Steve");
data.put("level", 42);

builder.registerDatasource("player-info", data);
```

## Datasource Types

### JSON Type

```xml
<datasource name="recipes" type="json" src="data/recipes.json"/>
```

Loads data from a JSON file in your data pack.

### Runtime Type

```xml
<datasource name="dynamic-data" type="json"/>
```

Data is provided at runtime from Java:

```java
Map<String, Object> runtimeData = new HashMap<>();
runtimeData.put("current_time", System.currentTimeMillis());
builder.registerDatasource("dynamic-data", runtimeData);
```

## Accessing Datasource Data

### In XML - Direct Properties

```xml
<text>{{property_name}}</text>
```

### In XML - Nested Properties

```xml
<text>{{stats.level}}</text>
<text>{{inventory.items.0.name}}</text>
```

### In XML - Array Iteration

```xml
<repeated datasource="items">
  <text>{{name}} - {{price}}</text>
</repeated>
```

## Updating Datasources

### Runtime Updates

```java
Map<String, Object> updatedData = new HashMap<>();
updatedData.put("current_level", 50);
updatedData.put("new_property", "value");

builder.updateDatasource("player-info", updatedData);
```

### Java to Template Synchronization

```java
// Update data
playerStats.setLevel(50);
playerStats.setExperience(2500);

// Notify UI of changes
Map<String, Object> statsMap = new HashMap<>();
statsMap.put("level", playerStats.getLevel());
statsMap.put("experience", playerStats.getExperience());

builder.updateDatasource("player-stats", statsMap);
```

## Best Practices

### 1. Organize Data Hierarchically

**Good:**
```json
{
  "player": {
    "name": "Steve",
    "stats": {
      "level": 42,
      "experience": 1250
    }
  }
}
```

**Avoid:** Flattening everything into a single level.

### 2. Use Consistent Naming

```json
{
  "inventory_slots": [
    {"item_id": "minecraft:iron_ingot", "quantity": 32},
    {"item_id": "minecraft:gold_ingot", "quantity": 16}
  ]
}
```

Use consistent snake_case or camelCase throughout.

### 3. Provide Type Information

```json
{
  "stats": {
    "level": 42,
    "max_level": 100,
    "experience": 1250,
    "max_experience": 2000,
    "is_elite": true
  }
}
```

Include both values and maximums for progress tracking.

### 4. Update Efficiently

Only update changed data:

```java
// Don't re-register everything
Map<String, Object> changes = new HashMap<>();
changes.put("level", newLevel);
builder.updateDatasource("player-stats", changes);
```

### 5. Handle Missing Data Gracefully

Provide default values in your layouts:

```xml
<text>Level: {{stats.level}}</text>
<!-- Falls back to empty if stats.level is missing -->
```

## Common Patterns

### Conditional Rendering with Datasources

Use datasources with styling:

```xml
<text style="color: {{rare ? '#FFD700' : '#CCCCCC'}}">{{item_name}}</text>
```

### Grouped Lists

```json
{
  "categories": [
    {
      "name": "Tools",
      "items": [
        {"name": "Pickaxe", "rarity": "common"},
        {"name": "Diamond Pickaxe", "rarity": "rare"}
      ]
    }
  ]
}
```

```xml
<repeated datasource="categories">
  <text style="text-transform: uppercase;">{{name}}</text>
  <repeated datasource="items">
    <text>  - {{name}} ({{rarity}})</text>
  </repeated>
</repeated>
```

## See Also

- [Datasource Property Extraction](DATASOURCE_PROPERTY_EXTRACTION.md)
- [Datasource Examples: Before & After](DATASOURCE_EXAMPLES_BEFORE_AFTER.md)
- [`<datasource>` Element](XML_ELEMENT_DATASOURCE.md)
- [Getting Started Guide](GETTING_STARTED.md)
