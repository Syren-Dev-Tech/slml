# `<datasource>` Element

The `<datasource>` element declares data sources for dynamic content in your layouts.

## Basic Usage

```xml
<datasource name="items" type="json" src="data/items.json"/>
```

## Attributes

- **`name`** - Name of the datasource (used in `<repeated>` elements)
- **`type`** - Data format: `json`, `property-extraction`, etc.
- **`src`** - Path to the data source file (optional for runtime datasources)

## Examples

### JSON Data Source

```xml
<datasource name="recipes" type="json" src="data/recipes.json"/>
```

### Runtime Data Source

Declare without `src` and register at runtime in Java:

```xml
<datasource name="dynamic-items" type="json"/>
```

```java
// In your Java code
Map<String, Object> data = new HashMap<>();
data.put("items", Arrays.asList(...));
uiBuilder.registerDatasource("dynamic-items", data);
```

## Using with `<repeated>`

```xml
<datasource name="items" type="json" src="data/items.json"/>

<repeated datasource="items">
  <part flex-direction="row" gap="4">
    <item item="{{item_id}}"/>
    <text>{{item_name}}</text>
  </part>
</repeated>
```

## See Also

- [`<repeated>` Element](XML_ELEMENT_REPEATED.md)
- [Datasource API Reference](DATASOURCE_API_REFERENCE.md)
- [Getting Started Guide](GETTING_STARTED.md)
