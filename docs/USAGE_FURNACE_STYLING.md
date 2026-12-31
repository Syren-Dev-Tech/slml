# Styling a Furnace or Crafting Screen - Usage Example

This example demonstrates how to create a styled furnace or crafting screen UI using SLML with animations and progress tracking.

## Complete XML Layout

```xml
<part xmlns="https://syren-dev-tech.com/slml" id="furnace" flex-direction="row" gap="4">
  <styles>
    <style id="cook">
      shape: arrow-right; background-color: #555555;
      fill-color: #ffffff; direction: right;
    </style>
    <style id="fuel">shape: flame; fill-color: #ff9900; direction: up</style>
    <style id="title">
      text-transform: uppercase;
      animation: fade-in 300ms, slide-in 300ms 0 left 12, typewriter 1s, fade-out 500ms 3s;
    </style>
  </styles>
  <part flex-direction="column">
    <slot id="ingredient" index="0"/>
    <progress id="fuel" width="14" height="14" value="7" max="10"/>
    <slot index="1"/>
  </part>
  <progress id="cook" width="24" height="16" value="{{ticks}}" max="200"/>
  <slot id="result" index="2" style="border-color:#ffee99"/>
  <text id="title">Smelting iron</text>
</part>
```

## Key Features Explained

### Styling Rules

Rules match the exact `id` in the same XML document, including repeated templates. Separate declarations with semicolons; line breaks are whitespace. Later rules override earlier properties, and inline `style` wins. Included layouts have their own stylesheets.

### Slots

A `slot` is 18×18 by default. The `index` attribute reads the active Minecraft **menu slot**, not a player inventory offset.

**Without `index`:** Use an empty slot or a preview:
```xml
<slot item="minecraft:iron_ingot" count="3"/>
```

**Interacting with slots:**
Bind `ItemElement.setOnSlotClick((index, event) -> ...)` in the owning screen for transactions. Menu logic remains responsible for crafting, smelting and synchronization.

Example:
```java
ItemElement slotElement = (ItemElement) uiBuilder.getElementRegistry().get("ingredient");
if (slotElement != null) {
    slotElement.setOnSlotClick((index, event) -> {
        // Handle slot click
    });
}
```

### Progress Bars

`progress` elements default to 0 of 1. Update a running bar with `ProgressElement.setProgress(value, max)`.

**Direction attributes:**
- `direction: right`, `left`, `up`, or `down`

**Shape options:**
- `rectangle`, `ellipse`, `diamond`, `flame`
- `arrow-left`, `arrow-right`, `arrow-up`, `arrow-down`

**Example with arrow for crafting:**
```xml
<progress id="cook" width="24" height="16" value="{{ticks}}" max="200"/>
```

For crafting, arrange slots in rows and use a shape element before the result slot:
```xml
<shape width="24" height="16" style="shape:arrow-right;fill-color:#ffffff"/>
```

### Animations

Text and button labels support `text-transform: uppercase`, `lowercase`, `capitalize` or `none`.

Animation tracks start together on first draw and restart when the displayed text changes.

**Animation syntax:**
```
animation: effect duration [delay [direction [distance]]]
```

**Available effects:**
- `fade-in`, `fade-out`
- `slide-in`, `slide-out`
- `character-by-character` (or `typewriter`)
- `word-by-word`

**Time units:** `ms`, `s`, or bare milliseconds

**Example:**
```xml
<style id="title">
  text-transform: uppercase;
  animation: fade-in 300ms, slide-in 300ms 0 left 12, typewriter 1s, fade-out 500ms 3s;
</style>
```

**For slides:**
- Take a source or destination side: `left`, `right`, `top`, `bottom`
- Or an angle: `0deg` (right), `90deg` (down), etc.
- Plus a distance in GUI pixels

**Reveal animations** reserve the full label width from the start.

## Java Integration

```java
import tech.syren_dev.lib.slml.builder.UIBuilder;
import tech.syren_dev.lib.slml.elements.ProgressElement;
import net.minecraft.client.gui.GuiGraphics;

public class FurnaceScreen extends Screen {
    private UIBuilder uiBuilder;
    
    @Override
    protected void init() {
        super.init();
        uiBuilder = new UIBuilder(this.getMinecraft().font);
        uiBuilder.loadFromDatapack(
            new ResourceLocation("yourmodid:ui/furnace"),
            this.width, this.height,
            this.getMinecraft().options.guiScale().get()
        );
    }
    
    @Override
    public void render(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
        this.renderBackground(guiGraphics);
        super.render(guiGraphics, mouseX, mouseY, partialTick);
        
        // Update progress bars in real time
        if (uiBuilder.getRootContainer() != null) {
            ProgressElement cookProgress = (ProgressElement) 
                uiBuilder.getElementRegistry().get("cook");
            if (cookProgress != null) {
                cookProgress.setProgress(currentCookTime, maxCookTime);
            }
            
            ProgressElement fuelProgress = (ProgressElement) 
                uiBuilder.getElementRegistry().get("fuel");
            if (fuelProgress != null) {
                fuelProgress.setProgress(currentFuelTime, maxFuelTime);
            }
        }
    }
}
```

## Common Patterns

### Multi-line Furnace Layout

```xml
<part flex-direction="column" gap="8" padding="12">
  <text id="title">Furnace</text>
  
  <!-- Input and fuel row -->
  <part flex-direction="row" gap="12" justify-content="space-around">
    <part flex-direction="column" align-items="center">
      <text>Ingredient</text>
      <slot id="ingredient" index="0"/>
    </part>
    <part flex-direction="column" align-items="center">
      <text>Fuel</text>
      <slot id="fuel" index="1"/>
    </part>
  </part>
  
  <!-- Progress -->
  <part flex-direction="row" gap="4" align-items="center" justify-content="center">
    <progress id="burn-progress" width="40" height="8" style="shape:rectangle;fill-color:#ff9900"/>
    <progress id="cook-progress" width="40" height="8" style="shape:arrow-right;fill-color:#ffffff"/>
  </part>
  
  <!-- Output -->
  <part flex-direction="row" gap="4" justify-content="center">
    <text>Result:</text>
    <slot id="result" index="2"/>
  </part>
</part>
```

### Styled Crafting Grid

```xml
<part id="crafting" flex-direction="column" gap="4">
  <styles>
    <style id="slot-row">display: grid; grid-template-columns: 18px 18px 18px; gap: 4;</style>
  </styles>
  
  <text>Crafting Grid</text>
  <part id="slot-row">
    <slot index="0"/>
    <slot index="1"/>
    <slot index="2"/>
  </part>
  <part id="slot-row">
    <slot index="3"/>
    <slot index="4"/>
    <slot index="5"/>
  </part>
  <part id="slot-row">
    <slot index="6"/>
    <slot index="7"/>
    <slot index="8"/>
  </part>
</part>
```
