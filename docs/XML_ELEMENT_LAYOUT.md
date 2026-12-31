# `<layout>` Element

The `<layout>` element includes reusable layout components from external files.

## Basic Usage

```xml
<layout>example:ui/recipe</layout>
```

## Attributes

- **`xmlns:namespace`** - Namespace prefix for external layouts (e.g., `example` for `example:ui/recipe`)
- **Child text** - Namespace-prefixed resource location (format: `namespace:path/to/file`)

## Examples

### Including a Single Layout

```xml
<part xmlns="https://syren-dev-tech.com/slml">
  <text>Main content</text>
  <layout>mymod:ui/footer</layout>
</part>
```

### Including Multiple Layouts

```xml
<part xmlns="https://syren-dev-tech.com/slml" flex-direction="column">
  <layout>mymod:ui/header</layout>
  <layout>mymod:ui/content</layout>
  <layout>mymod:ui/footer</layout>
</part>
```

## Resource Location Format

Layouts are loaded from the data pack resource location:

```
data/[namespace]/ui/[path].xml
```

For example, `mymod:ui/footer` loads from:

```
data/mymod/ui/footer.xml
```

## Scoped Styling

Included layouts have their own stylesheets. Styles defined within an included layout only apply within that layout. Parent layout styles do not leak into included layouts.

## See Also

- [Getting Started Guide](GETTING_STARTED.md)
- [`<part>` Element](XML_ELEMENT_PART.md)
