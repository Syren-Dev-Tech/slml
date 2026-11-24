# Element: `<layout>`

The `<layout>` element includes and renders a reusable layout component from an external XML file.

## Overview

Layout elements enable component composition and code reuse by:
- Including external XML layout files
- Supporting modular UI development
- Inheriting parent placeholders and datasources
- Enabling template patterns

## Attributes

None - the layout reference is specified as element text content.

## Layout Reference Format

The element text content specifies which layout file to load:

### Modern Format (Recommended)
```
namespace:path/to/component
```
Resolves to: `data/namespace/path/to/component.xml`

Example: `mymod:ui/trade_item` → `data/mymod/ui/trade_item.xml`

### Legacy Format
```
component_name
```
Resolves to: `data/slml/ui/component_name.xml`

Example: `header` → `data/slml/ui/header.xml`

## Component Requirements

Each layout file must have:
- Root element: `<part>` with unique id
- Valid XML structure
- Optional: Declare its own `<datasource>` elements
- Optional: Use parent placeholders and datasources

## Placeholder & Datasource Inheritance

Child components inherit from their parent:
- Parent placeholders available in component
- Parent datasources available in component
- Component can declare additional datasources
- Repeated context placeholders available in components within repeated

## Usage Contexts

### In Static Layout
```xml
<layout>header_component</layout>
```
Loads the component once.

### In Repeated Element
```xml
<repeated datasource="items">
  <layout>item_template</layout>
</repeated>
```
Loads the component for each data item, with item properties as placeholders.

## Examples

### Basic Component Inclusion
```xml
<!-- Layout file: data/slml/ui/header.xml -->
<part id="header" flex="row" justify-content="space-between" width="100%" height="40">
  <text>Application</text>
  <button id="close">×</button>
</part>

<!-- Using the component -->
<part id="main" flex="column" width="400" height="300">
  <layout>header</layout>
  <part id="content" flex-grow="1">Main content</part>
</part>
```

### Namespace-based Component
```xml
<part id="trading_window" flex="column" width="300" height="400">
  <layout>mymod:ui/trade_header</layout>
  <part id="trades" flex-grow="1">
    <datasource id="trades" path="mymod:data/trades.json" />
  </part>
  <layout>mymod:ui/trade_footer</layout>
</part>
```

### Component with Inheritance
```xml
<!-- Component: data/mymod/ui/player_card.xml -->
<part id="player_card" flex="column" padding="10" width="200" height="100">
  <text>Player: {{player_name}}</text>
  <text>Level: {{level}}</text>
  <text>Experience: {{experience}}</text>
</part>

<!-- Parent layout -->
<part id="player_list" flex="column" gap="10" width="300" height="400">
  <datasource id="players" path="mymod:data/players.json" />
  <repeated datasource="players">
    <layout>mymod:ui/player_card</layout>
  </repeated>
</part>
```

### Complex Dashboard
```xml
<!-- Main layout -->
<part id="dashboard" flex="column" width="600" height="400">
  <layout>mymod:ui/navbar</layout>
  
  <part id="content" flex="row" flex-grow="1" gap="10">
    <layout>mymod:ui/sidebar</layout>
    <layout>mymod:ui/main_content</layout>
    <layout>mymod:ui/right_panel</layout>
  </part>
  
  <layout>mymod:ui/statusbar</layout>
</part>

<!-- Component: data/mymod/ui/navbar.xml -->
<part id="navbar" flex="row" justify-content="space-between" width="100%" height="40" padding="5">
  <text style="fontWeight:bold">{{app_title}}</text>
  <part flex="row" gap="10">
    <button id="file">File</button>
    <button id="edit">Edit</button>
    <button id="help">Help</button>
  </part>
</part>

<!-- Component: data/mymod/ui/sidebar.xml -->
<part id="sidebar" flex="column" width="150" gap="5" padding="5">
  <button id="nav1">Navigation 1</button>
  <button id="nav2">Navigation 2</button>
  <button id="nav3">Navigation 3</button>
</part>
```

### Modal Dialog Component
```xml
<!-- Component: data/mymod/ui/dialog.xml -->
<part id="dialog" flex="column" padding="10" width="300" height="auto">
  <text style="fontWeight:bold">{{dialog_title}}</text>
  <text>{{dialog_message}}</text>
  <part id="buttons" flex="row" justify-content="flex-end" gap="10" margin-top="20">
    <button id="cancel">Cancel</button>
    <button id="ok">OK</button>
  </part>
</part>

<!-- Using the component -->
<layout>mymod:ui/dialog</layout>
```

### Reusable Item Card
```xml
<!-- Component: data/mymod/ui/item_card.xml -->
<part id="item_card" flex="column" padding="5" width="100" height="auto">
  <item width="80" height="80">{{item_id}}</item>
  <text>{{item_name}}</text>
  <text>Price: {{price}}</text>
</part>

<!-- Using in repeated list -->
<part id="shop" display="grid" grid-template-columns="repeat(5, 1fr)" grid-gap="10">
  <datasource id="items" path="mymod:data/shop.json" />
  <repeated datasource="items">
    <layout>mymod:ui/item_card</layout>
  </repeated>
</part>
```

## Common Patterns

### Three-Part Layout
```xml
<part id="layout" flex="column" width="400" height="300">
  <layout>header</layout>
  <part flex-grow="1">Content</part>
  <layout>footer</layout>
</part>
```

### Dashboard with Sections
```xml
<part id="dashboard" flex="column" width="600" height="400">
  <layout>top_banner</layout>
  <part id="main" flex="row" flex-grow="1" gap="10">
    <layout>left_sidebar</layout>
    <part flex-grow="1">Main content</part>
  </part>
</part>
```

### List Item Template
```xml
<part flex="column" gap="5">
  <datasource id="items" path="mymod:data.json" />
  <repeated datasource="items">
    <layout>list_item</layout>
  </repeated>
</part>
```

## Component Organization Best Practices

**Recommended directory structure:**
```
data/mymod/ui/
  ├── layouts/
  │   ├── main.xml
  │   ├── header.xml
  │   ├── footer.xml
  │   └── sidebar.xml
  ├── components/
  │   ├── item_card.xml
  │   ├── player_card.xml
  │   └── dialog.xml
  └── templates/
      ├── list_item.xml
      ├── grid_item.xml
      └── modal.xml
```

## See Also

- [`<repeated>` Element](XML_ELEMENT_REPEATED.md) - Using layouts in repeated elements
- [`<part>` Element](XML_ELEMENT_PART.md) - Container elements
- [Placeholder Substitution](DATASOURCE_PROPERTY_EXTRACTION.md) - Using placeholders in components
- [`<datasource>` Element](XML_ELEMENT_DATASOURCE.md) - Data in components
