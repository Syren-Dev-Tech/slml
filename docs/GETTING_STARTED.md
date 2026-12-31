# Getting Started with SLML

This guide will walk you through creating a fully functional trading window UI with SLML, using dynamic content loaded from JSON data.

## Prerequisites

- NeoForge development environment set up
- Understanding of Minecraft screen/GUI development basics
- Familiar with XML and JSON formats

## Setup

Add SLML to your project's `build.gradle`:

```gradle
dependencies {
    implementation "tech.syren-dev.lib:slml_neoforge:1.0.0"
}
```

Configure the GitHub Packages repository in your `build.gradle`:

```gradle
repositories {
    maven {
        url = uri("https://maven.pkg.github.com/syren-dev-tech/slml")
        credentials {
            username = project.findProperty("gpr.user") ?: System.getenv("GITHUB_ACTOR")
            password = project.findProperty("gpr.key") ?: System.getenv("GITHUB_TOKEN")
        }
    }
}
```

## Creating Your First UI

### Step 1: Define the XML Layout

Create a new XML file at `src/main/resources/data/yourmodid/ui/trading_window.xml`:

```xml
<?xml version="1.0" encoding="UTF-8"?>
<part xmlns="https://syren-dev-tech.com/slml" id="trading-window" flex-direction="column" gap="8" padding="12">
  <styles>
    <style id="title">
      text-transform: uppercase;
      text-align: center;
      animation: fade-in 300ms, typewriter 1s;
    </style>
    <style id="trader-name">
      text-transform: capitalize;
    </style>
  </styles>
  
  <text id="title">Trading with {{trader_name}}</text>
  
  <part flex-direction="row" gap="12">
    <!-- Buy section -->
    <part flex-direction="column" gap="4">
      <text>Items Available</text>
      <part flex-direction="column" gap="4">
        <repeated datasource="available_items">
          <part flex-direction="row" gap="4">
            <item item="{{item_id}}" count="{{quantity}}"/>
            <text>{{item_name}}</text>
            <text style="color: #90EE90">{{price}} emeralds</text>
          </part>
        </repeated>
      </part>
    </part>
  </part>
</part>
```

### Step 2: Prepare Your Data

Create a JSON data file at `src/main/resources/data/yourmodid/ui/trading_data.json`:

```json
{
  "trader_name": "librarian",
  "available_items": [
    {
      "item_id": "minecraft:enchanted_book",
      "quantity": 1,
      "item_name": "Mending",
      "price": 24
    },
    {
      "item_id": "minecraft:enchanted_book",
      "quantity": 1,
      "item_name": "Efficiency IV",
      "price": 15
    },
    {
      "item_id": "minecraft:enchanted_book",
      "quantity": 1,
      "item_name": "Unbreaking III",
      "price": 20
    }
  ]
}
```

### Step 3: Implement the Screen

Create your custom screen class:

```java
import tech.syren_dev.lib.slml.CustomScreen;
import tech.syren_dev.lib.slml.builder.UIBuilder;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;

public class TradingScreen extends CustomScreen {
    
    public TradingScreen() {
        super(Component.literal("Trading Window"));
    }
    
    @Override
    protected void init() {
        super.init();
        
        // Create UI builder
        UIBuilder builder = new UIBuilder(this.getMinecraft().font);
        
        // Load the trading window UI from the XML layout
        ResourceLocation layoutId = new ResourceLocation("yourmodid:ui/trading_window");
        builder.loadFromDatapack(layoutId, this.width, this.height, this.getMinecraft().options.guiScale().get());
    }
    
    @Override
    public void render(GuiGraphics guiGraphics, int x, int y, float partialTick) {
        this.renderBackground(guiGraphics);
        super.render(guiGraphics, x, y, partialTick);
    }
}
```

## Common Patterns and Best Practices

### Using Placeholders

Placeholders allow you to inject dynamic data into your UI using the `{{placeholder}}` syntax:

```xml
<text>Welcome, {{player_name}}!</text>
<text>Level: {{player_level}}</text>
<progress id="xp-bar" value="{{current_xp}}" max="{{max_xp}}"/>
```

### Styling with CSS-like Rules

Use `<style>` elements to define reusable styles:

```xml
<styles>
  <style id="highlight">color: #FFD700; text-transform: uppercase;</style>
  <style id="warn">color: #FF4444; text-weight: bold;</style>
</styles>

<text id="highlight">Important Message</text>
<text id="warn">Warning</text>
```

### Flexbox Layouts

Arrange elements in rows or columns:

```xml
<!-- Horizontal layout -->
<part flex-direction="row" gap="4">
  <text>Item 1</text>
  <text>Item 2</text>
</part>

<!-- Vertical layout (default) -->
<part flex-direction="column" gap="4">
  <text>Item A</text>
  <text>Item B</text>
</part>
```

### Repeated Elements

Generate multiple UI elements from a data source:

```xml
<repeated datasource="items">
  <part flex-direction="row" gap="4">
    <item item="{{item_id}}"/>
    <text>{{item_name}}</text>
  </part>
</repeated>
```

## Next Steps

- Explore [XML Element Documentation](XML_ELEMENT_PART.md) for all available elements
- Learn about [Text Wrapping](USAGE_TEXT_WRAPPING.md)
- Check out [Furnace Styling Example](USAGE_FURNACE_STYLING.md)
- Review [Common Layout Properties](COMMON_LAYOUT_PROPERTIES.md)
- Dive into the [Datasource API Reference](DATASOURCE_API_REFERENCE.md)

## Troubleshooting

### UI not appearing?
- Check that your XML file is in the correct resource location
- Verify the namespace in the root element: `xmlns="https://syren-dev-tech.com/slml"`
- Ensure your JSON data file is properly formatted

### Data not loading?
- Verify that datasource names match between XML and Java
- Check that JSON property names match placeholder names in XML
- Look for errors in the game log file

### Layout issues?
- Use `flex-direction="row"` for horizontal layouts
- Use `flex-direction="column"` for vertical layouts
- Remember that `gap` creates space between children
- Use `padding` for internal spacing and `margin` for external spacing
