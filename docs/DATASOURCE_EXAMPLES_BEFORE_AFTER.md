# Datasource Examples: Before & After

Real-world usage patterns for SLML datasources.

## Example 1: Villager Trading

### Before (Hardcoded in Java)

```java
public class TradeListScreen extends Screen {
    private List<Trade> trades;
    
    @Override
    public void render(GuiGraphics graphics, int x, int y, float partial) {
        this.renderBackground(graphics);
        
        int yPos = 10;
        for (Trade trade : trades) {
            drawString(graphics.guiGraphics, font, "Buy: " + trade.getBuyItem(), 10, yPos, 0xFFFFFF);
            drawString(graphics.guiGraphics, font, "Sell: " + trade.getSellItem(), 10, yPos + 10, 0xFFFFFF);
            yPos += 25;
        }
    }
}
```

### After (Using SLML with Datasources)

**Data file: `trades.json`**

```json
{
  "trades": [
    {
      "buy_item": "minecraft:emerald",
      "buy_count": 15,
      "sell_item": "minecraft:enchanted_book",
      "sell_count": 1,
      "enchantment": "Mending"
    },
    {
      "buy_item": "minecraft:book",
      "buy_count": 1,
      "sell_item": "minecraft:enchanted_book",
      "sell_count": 1,
      "enchantment": "Efficiency IV"
    }
  ]
}
```

**Layout file: `villager_trades.xml`**

```xml
<part xmlns="https://syren-dev-tech.com/slml"
      flex-direction="column" gap="12" padding="10">
  <text style="text-transform: uppercase;">Available Trades</text>
  
  <repeated datasource="trades">
    <part flex-direction="row" gap="4" padding="4" style="background-color: #222222;">
      <part flex-direction="column" gap="2" align-items="center">
        <item item="{{buy_item}}" count="{{buy_count}}"/>
        <text style="font-size: 10;">{{buy_count}}</text>
      </part>
      
      <texture texture="minecraft:textures/gui/icons.png" u="0" v="0" width="16" height="16"/>
      
      <part flex-direction="column" gap="2" align-items="center">
        <item item="{{sell_item}}" count="{{sell_count}}"/>
        <text style="font-size: 10;">{{enchantment}}</text>
      </part>
    </part>
  </repeated>
</part>
```

**Java integration:**

```java
public class VillagerTradeScreen extends CustomScreen {
    @Override
    protected void init() {
        super.init();
        UIBuilder builder = new UIBuilder(this.font);
        builder.loadFromDatapack(
            new ResourceLocation("mymod:ui/villager_trades"),
            this.width, this.height,
            this.minecraft.options.guiScale().get()
        );
    }
}
```

## Example 2: Inventory Management

### Before (Manual updates)

```java
public class InventoryScreen extends Screen {
    private Map<String, Integer> inventory;
    
    @Override
    public void render(GuiGraphics graphics, int x, int y, float partial) {
        this.renderBackground(graphics);
        
        int yPos = 10;
        for (Map.Entry<String, Integer> entry : inventory.entrySet()) {
            String itemName = getLocalizedName(entry.getKey());
            drawString(graphics.guiGraphics, font, itemName + " x" + entry.getValue(), 10, yPos, 0xFFFFFF);
            yPos += 12;
        }
    }
}
```

### After (Using SLML with dynamic datasource updates)

**Data structure:**

```json
{
  "inventory_slots": [
    {"item": "minecraft:iron_ingot", "count": 32},
    {"item": "minecraft:gold_ingot", "count": 16},
    {"item": "minecraft:diamond", "count": 5}
  ]
}
```

**Layout:**

```xml
<part xmlns="https://syren-dev-tech.com/slml"
      flex-direction="column" gap="4" width="200">
  <text style="text-transform: uppercase;">Inventory</text>
  
  <repeated datasource="inventory_slots">
    <part flex-direction="row" gap="4" padding="4" width="100%">
      <item item="{{item}}" count="{{count}}"/>
      <item-name item="{{item}}" width="100"/>
      <text style="text-align: right; width: 30;">x{{count}}</text>
    </part>
  </repeated>
</part>
```

**Java integration with updates:**

```java
public class InventoryScreen extends CustomScreen {
    @Override
    protected void init() {
        super.init();
        // ... initialize UI
    }
    
    @Override
    public void tick() {
        super.tick();
        // Update datasource with current inventory
        updateInventoryDisplay();
    }
    
    private void updateInventoryDisplay() {
        Map<String, Object> inventoryData = new HashMap<>();
        // Build from current player inventory
        inventoryData.put("inventory_slots", getPlayerInventoryList());
        uiBuilder.updateDatasource("inventory_slots", inventoryData);
    }
}
```

## See Also

- [Datasource API Reference](DATASOURCE_API_REFERENCE.md)
- [Datasource Property Extraction](DATASOURCE_PROPERTY_EXTRACTION.md)
- [Getting Started Guide](GETTING_STARTED.md)
