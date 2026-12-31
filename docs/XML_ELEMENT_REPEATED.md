# `<repeated>` Element

The `<repeated>` element generates multiple UI elements from a data source.

## Basic Usage

```xml
<repeated datasource="items">
  <part flex-direction="row" gap="4">
    <item item="{{item_id}}"/>
    <text>{{item_name}}</text>
  </part>
</repeated>
```

## Attributes

- **`datasource`** - Name of the datasource to iterate over (declared with `<datasource>`)

## Examples

### Simple List

```xml
<datasource name="recipes" type="json" src="data/recipes.json"/>

<repeated datasource="recipes">
  <text>Recipe: {{recipe_name}}</text>
</repeated>
```

### Complex Items

```xml
<repeated datasource="available_items">
  <part flex-direction="row" gap="4" padding="4" style="background-color: #222222;">
    <item item="{{item_id}}" count="{{quantity}}"/>
    <part flex-direction="column" gap="2">
      <text id="item-name" style="text-transform: capitalize;">{{item_name}}</text>
      <text style="color: #90EE90;">{{price}} emeralds</text>
    </part>
  </part>
</repeated>
```

### With Styling

```xml
<styles>
  <style id="list-item">padding: 4; gap: 4; flex-direction: row;</style>
</styles>

<repeated datasource="items">
  <part id="list-item">
    <text>{{item_name}}</text>
  </part>
</repeated>
```

## Data Source Expectations

The datasource should contain an array or collection of objects with properties that can be accessed as placeholders:

```json
{
  "items": [
    {"item_id": "minecraft:iron_ingot", "quantity": 5},
    {"item_id": "minecraft:gold_ingot", "quantity": 3}
  ]
}
```

## See Also

- [`<datasource>` Element](XML_ELEMENT_DATASOURCE.md)
- [Datasource API Reference](DATASOURCE_API_REFERENCE.md)
- [Getting Started Guide](GETTING_STARTED.md)
