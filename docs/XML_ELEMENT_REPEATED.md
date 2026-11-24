# Element: `<repeated>`

The `<repeated>` element generates multiple instances of child elements from data sources, enabling dynamic content generation.

## Overview

Repeated elements create lists of UI elements from data arrays. They support:
- Data-driven UI generation
- Both datasource and legacy dict attributes
- Dynamic placeholder substitution
- Nested layout composition

## Attributes

| Attribute | Type | Required | Description |
|-----------|------|----------|-------------|
| `datasource` | identifier | No* | References a `<datasource>` element by id (Recommended) |
| `dict` | string | No* | Legacy - Data source as `{{placeholder}}` or file path |

*One of datasource or dict is required

## Data Source Methods

### Method 1: Datasource Reference (Recommended)
Reference a declared `<datasource>` by ID:

```xml
<datasource id="items" path="mymod:data/items.json" />
<repeated datasource="items">
  <!-- template content -->
</repeated>
```

**Advantages:**
- Data paths declared in XML
- Cleaner separation of concerns
- Explicit data loading
- Better for complex structures

### Method 2: Placeholder Dictionary (Legacy)
Use a placeholder containing JSON array or file path:

```xml
<repeated dict="{{available_items}}">
  <!-- template content -->
</repeated>
```

**Note:** Deprecated - migrate to datasource for new code

## Child Elements

A `<repeated>` element can contain:
- **Direct UI elements** (Recommended): `<part>`, `<text>`, `<button>`, `<item>`, etc. These are repeated for each data item
- **Layout references**: `<layout>` elements that load reusable components

For each item in the datasource, all child elements are repeated.

## Placeholder Availability

Properties from each data item become available as `{{placeholder}}` in child elements:

Data item:
```json
{
  "id": "trade_1",
  "input": "wheat",
  "output": "emerald",
  "quantity": 64
}
```

Usage in template:
```xml
<repeated datasource="trades">
  <text>{{id}}: {{input}} (×{{quantity}}) → {{output}}</text>
</repeated>
```

Result: "trade_1: wheat (×64) → emerald"

## Examples

### Basic List
```xml
<datasource id="items" path="mymod:data/items.json" />
<repeated datasource="items">
  <part flex="row" width="100%" height="30">
    <text>{{name}}: {{price}}g</text>
  </part>
</repeated>
```

Data:
```json
[
  {"name": "Diamond", "price": 100},
  {"name": "Gold", "price": 50},
  {"name": "Iron", "price": 25}
]
```

### With Nested Property Extraction
```xml
<datasource id="weapons" 
            path="mymod:data/shop.json" 
            property="categories.weapons" />
<repeated datasource="weapons">
  <part flex="row" gap="10">
    <item width="32" height="32">{{item_id}}</item>
    <text flex-grow="1">{{name}}</text>
    <text>Damage: {{damage}}</text>
  </part>
</repeated>
```

### In Grid Layout
```xml
<datasource id="items" path="mymod:data/items.json" />
<part display="grid" grid-template-columns="repeat(3, 1fr)" grid-gap="10">
  <repeated datasource="items">
    <part flex="column" gap="5" align-items="center">
      <item width="32" height="32">{{item_id}}</item>
      <text>{{name}}</text>
    </part>
  </repeated>
</part>
```

### Complex Structure
```xml
<datasource id="trades" 
            path="mymod:data/villagers.json" 
            property="profession.trades" />
<repeated datasource="trades">
  <part id="trade_{{id}}" flex="column" gap="5" padding="10" width="300" height="auto">
    <text style="fontWeight:bold">Trade {{id}}</text>
    
    <!-- Input -->
    <part flex="row" gap="10" align-items="center">
      <text>Needs:</text>
      <item width="32" height="32">{{input_item}}</item>
      <item-name item="{{input_item}}" />
      <text>×{{input_count}}</text>
    </part>
    
    <!-- Output -->
    <part flex="row" gap="10" align-items="center">
      <text>Receives:</text>
      <item width="32" height="32">{{output_item}}</item>
      <item-name item="{{output_item}}" />
      <text>×{{output_count}}</text>
    </part>
  </part>
</repeated>
```

### With Layout Component
```xml
<datasource id="players" path="mymod:data/players.json" />
<part flex="column" gap="10" width="300">
  <repeated datasource="players">
    <layout>player_card</layout>
  </repeated>
</part>
```

Loads `data/slml/ui/player_card.xml` for each player in the datasource.

### Conditional Display Using Empty
```xml
<datasource id="items" path="mymod:data/items.json" />
<repeated datasource="items">
  <!-- If items array is empty, nothing renders -->
  <!-- If items array has data, renders for each item -->
  <text>{{name}}</text>
</repeated>
```

### Nested Repeated (Hierarchical Data)
```xml
<datasource id="categories" path="mymod:data/shop.json" property="categories" />
<repeated datasource="categories">
  <part flex="column" gap="5" padding="10" width="300">
    <text style="fontWeight:bold">{{category_name}}</text>
    
    <!-- Note: Nested repeated requires separate datasource per level -->
    <!-- This is a simplified example -->
    <text>Items: {{item_count}}</text>
  </part>
</repeated>
```

## Common Patterns

### Simple List
```xml
<datasource id="data" path="mymod:data.json" />
<part flex="column" gap="5">
  <repeated datasource="data">
    <text>{{item}}</text>
  </repeated>
</part>
```

### Grid of Items
```xml
<datasource id="data" path="mymod:data.json" />
<part display="grid" grid-template-columns="repeat(5, 1fr)" grid-gap="10">
  <repeated datasource="data">
    <item width="40" height="40">{{item_id}}</item>
  </repeated>
</part>
```

### Table-like Display
```xml
<datasource id="data" path="mymod:data.json" />
<part flex="column" gap="2">
  <repeated datasource="data">
    <part flex="row" width="100%" gap="10">
      <text width="100">{{column1}}</text>
      <text width="100">{{column2}}</text>
      <text width="100">{{column3}}</text>
    </part>
  </repeated>
</part>
```

## Error Handling

| Condition | Behavior |
|-----------|----------|
| Datasource not found | No items render, warning logged |
| Datasource not loaded | No items render, error logged |
| Empty array | No items render (normal) |
| Placeholder missing in data | Shows `MISSING_PLACEHOLDER:key` |

## See Also

- [`<datasource>` Element](XML_ELEMENT_DATASOURCE.md) - Data declarations
- [`<layout>` Element](XML_ELEMENT_LAYOUT.md) - Component inclusion
- [Datasource Property Extraction](DATASOURCE_PROPERTY_EXTRACTION.md) - Property extraction guide
- [Placeholder Substitution](DATASOURCE_PROPERTY_EXTRACTION.md) - Using placeholders
