# Getting Started - Implementation Example

This guide walks through creating and using a simple SLML layout with dynamic content.

## Complete Example: Trading Window

### Step 1: Create the XML Layout

Create the file: `src/main/resources/data/mymod/ui/trading_window.xml`

```xml
<?xml version="1.0" encoding="UTF-8"?>
<part xmlns="https://syren-dev-tech.com/slml" 
      id="trading_window" 
      flex="column" 
      width="400" 
      height="300"
      padding="10">
  
  <!-- Header -->
  <part id="header" flex="row" justify-content="space-between" align-items="center" width="100%" height="40">
    <text style="fontWeight:bold;fontSize:14">{{trader_name}}'s Trades</text>
    <button id="close_btn" vanilla="true" width="30" height="30">×</button>
  </part>
  
  <!-- Data Source Declaration -->
  <datasource id="trades" 
              path="mymod:data/trades.json" 
              property="available_trades" />
  
  <!-- Trades List -->
  <part id="trades_container" flex="column" flex-grow="1" gap="5" width="100%">
    <repeated datasource="trades">
      <part id="trade_{{trade_id}}" 
            flex="row" 
            gap="10" 
            align-items="center" 
            padding="5"
            width="100%" 
            height="40">
        
        <!-- Input Item -->
        <part flex="row" gap="5" width="40%">
          <item width="32" height="32">{{input_item}}</item>
          <text>×{{input_count}}</text>
        </part>
        
        <!-- Arrow -->
        <text>→</text>
        
        <!-- Output Item -->
        <part flex="row" gap="5" width="40%">
          <item width="32" height="32">{{output_item}}</item>
          <text>×{{output_count}}</text>
        </part>
      </part>
    </repeated>
  </part>
  
  <!-- Footer with Info -->
  <part id="footer" flex="row" justify-content="space-between" width="100%" height="30">
    <text>Level: {{trader_level}}</text>
    <text>Profession: {{profession}}</text>
  </part>
  
</part>
```

### Step 2: Create the Data File

Create the file: `src/main/resources/data/mymod/data/trades.json`

```json
{
  "available_trades": [
    {
      "trade_id": "1",
      "input_item": "minecraft:paper",
      "input_count": 24,
      "output_item": "minecraft:emerald",
      "output_count": 1
    },
    {
      "trade_id": "2",
      "input_item": "minecraft:book",
      "input_count": 4,
      "output_item": "minecraft:emerald",
      "output_count": 1
    },
    {
      "trade_id": "3",
      "input_item": "minecraft:written_book",
      "input_count": 2,
      "output_item": "minecraft:emerald",
      "output_count": 1
    }
  ]
}
```

### Step 3: Implement in Java

Create a method in your client event handler or screen manager:

```java
import com.github.syren_dev_tech.slml.CustomScreen;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.player.Player;

public class TradingScreenManager {
    
    /**
     * Open the trading window for a villager.
     * This creates a CustomScreen with the trading_window layout and sets up placeholders.
     */
    public static void openTradingWindow(Player player, String traderName, String profession, int level) {
        // 1. Create the custom screen with namespace and layout name
        // The layout file is resolved from: data/mymod/ui/trading_window.xml
        CustomScreen tradingScreen = new CustomScreen(player, "mymod", "trading_window");
        
        // 2. Set up placeholders for dynamic content
        // These will replace {{placeholder}} expressions in the XML
        tradingScreen.definePlaceholder("trader_name", traderName);
        tradingScreen.definePlaceholder("profession", profession);
        tradingScreen.definePlaceholder("trader_level", String.valueOf(level));
        
        // 3. Optional: Set up callbacks for user interactions
        
        // Called when the screen initializes (after layout is loaded)
        tradingScreen.setOnInitCallback(uiBuilder -> {
            // You can access UI elements by ID and add event listeners
            // For example, to handle the close button click:
            // uiBuilder.getElement("close_btn").ifPresent(element -> {
            //     // Add click handler
            // });
            return true;
        });
        
        // Called when the screen closes
        tradingScreen.setOnCloseCallback(minecraft -> {
            // Perform cleanup if needed
            return true;
        });
        
        // 4. Open the screen
        Minecraft.getInstance().setScreen(tradingScreen);
    }
}
```

### Step 4: Use in Your Code

Call the method from an event handler or command:

```java
// Example: Opening the trading window from a right-click event
public void onPlayerInteract(PlayerInteractEvent event) {
    Player player = event.getEntity();
    
    if (!player.level().isClientSide) {
        return;
    }
    
    // Open trading window for a Librarian villager
    TradingScreenManager.openTradingWindow(
        player,
        "Librarian Alex",           // trader_name
        "Librarian",                // profession
        2                           // trader_level
    );
}
```

## Understanding the Example

### Layout Structure

The XML layout demonstrates several key SLML features:

**Flexbox Layout:**
- Main container uses `flex="column"` for vertical arrangement
- Header uses `flex="row"` with `justify-content="space-between"` to space items apart
- Each trade row uses `flex="row"` with `gap` for spacing

**Dynamic Content:**
- `{{trader_name}}`, `{{profession}}`, and `{{trader_level}}` are runtime placeholders set from Java
- The `<datasource>` loads trade data from JSON
- The `<repeated>` element generates one trade row for each item in the datasource
- `{{trade_id}}`, `{{input_item}}`, etc. come from the data array

**Responsive Design:**
- `flex-grow="1"` on the trades container makes it expand to fill available space
- `width="100%"` makes items span the full width
- `gap` and `padding` provide consistent spacing

### Data Flow

1. **Java Side:** Sets placeholders (`trader_name`, `profession`, `trader_level`)
2. **XML Loading:** Parser loads the trading_window.xml layout
3. **Datasource Loading:** Parser loads trades.json and extracts `available_trades` property
4. **Repeated Generation:** For each trade in the array, creates a row with trade properties as placeholders
5. **Rendering:** Screen displays with all placeholders replaced

## Common Patterns Used

### Pattern 1: Flex Row with Items
```xml
<part flex="row" gap="10" align-items="center">
  <item width="32" height="32">{{item_id}}</item>
  <text>{{item_name}}</text>
</part>
```

### Pattern 2: Repeated List from Datasource
```xml
<datasource id="data" path="namespace:path/file.json" property="items" />
<part flex="column" gap="5">
  <repeated datasource="data">
    <text>{{property}}</text>
  </repeated>
</part>
```

### Pattern 3: Header/Content/Footer Layout
```xml
<part flex="column" height="300">
  <part id="header" height="40">Header</part>
  <part id="content" flex-grow="1">Content expands</part>
  <part id="footer" height="40">Footer</part>
</part>
```

## Next Steps

After running this example, you can:

1. **Modify the layout** - Add more UI elements or change the layout structure
2. **Add more data** - Expand the JSON file with additional properties
3. **Add event handlers** - Use callbacks to respond to user interactions
4. **Create components** - Use `<layout>` elements to build reusable UI parts
5. **Style the UI** - Add `style` attributes for colors and fonts

## See Also

- [Complete Element Documentation](XML_ELEMENT_PART.md) - All available XML elements
- [Common Layout Properties](COMMON_LAYOUT_PROPERTIES.md) - Detailed property reference
- [Datasource Documentation](XML_ELEMENT_DATASOURCE.md) - Working with data sources
- [Repeated Element Guide](XML_ELEMENT_REPEATED.md) - Dynamic list generation
