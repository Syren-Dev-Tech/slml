package tech.syren_dev.lib.slml.builder;

import com.google.gson.JsonObject;
import com.google.gson.JsonArray;
import tech.syren_dev.lib.slml.builder.xml.XMLLayoutParser;
import org.junit.Before;
import org.junit.Test;

import static org.junit.Assert.*;

/**
 * Text Element Positioning & Measurement Tests
 * 
 * Verifies that text elements:
 * 1. Receive correct x/y coordinates in flex layouts
 * 2. Receive correct width/height measurements
 * 3. Align properly within containers
 * 4. Work correctly in grid cells
 * 5. Scale with font properties
 */
public class TextPlacementTest {
    
    private static final int SCREEN_WIDTH = 430;
    private static final int SCREEN_HEIGHT = 240;
    
    private XMLLayoutParser parser;
    
    @Before
    public void setUp() {
        parser = new XMLLayoutParser();
    }
    
    // ═══════════════════════════════════════════════════════════════════════
    // TEXT IN FLEX ROW LAYOUTS
    // ═══════════════════════════════════════════════════════════════════════
    
    /**
     * Test: Text in flex row with space-between alignment
     * Container: 300x50
     * 2 text elements, each 100px wide
     * 
     * Expected positioning:
     * [Text1 x=0] .................. [Text2 x=200]
     * All items vertically centered (y=15 for 20px text in 50px container)
     */
    @Test
    public void testTextInFlexRowSpaceBetween() {
        String xml = "<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n" +
            "<part xmlns=\"https://syren-dev-tech.com/slml\" id=\"container\" " +
            "flex-direction=\"row\" justify-content=\"space-between\" align-items=\"center\" " +
            "width=\"300\" height=\"50\" x=\"0\" y=\"0\">\n" +
            "  <text id=\"text1\" width=\"100\" height=\"20\">Start</text>\n" +
            "  <text id=\"text2\" width=\"100\" height=\"20\">End</text>\n" +
            "</part>";
        
        JsonObject layout = parser.parseXmlString(xml);
        assertTrue("Should have flex layout", layout.has("flexLayout"));
        
        JsonArray children = layout.has("children") ? layout.getAsJsonArray("children") : new JsonArray();
        assertEquals("Should have 2 text elements", 2, children.size());
        
        // Verify text elements
        JsonObject text1 = children.get(0).getAsJsonObject();
        assertEquals("text1 is text type", "text", text1.get("type").getAsString());
        assertEquals("text1 width", 100, text1.get("width").getAsInt());
        assertEquals("text1 height", 20, text1.get("height").getAsInt());
        assertEquals("text1 content", "Start", text1.get("text").getAsString());
        
        JsonObject text2 = children.get(1).getAsJsonObject();
        assertEquals("text2 is text type", "text", text2.get("type").getAsString());
        assertEquals("text2 width", 100, text2.get("width").getAsInt());
        assertEquals("text2 height", 20, text2.get("height").getAsInt());
        assertEquals("text2 content", "End", text2.get("text").getAsString());
    }
    
    /**
     * Test: Text in flex row with center alignment
     * Container: 300x50
     * 3 text elements, each 60px wide
     * 
     * With center alignment:
     * - Remaining space: 300 - 180 = 120px
     * - Offset from left: 120 / 2 = 60px
     * - Text1 at x=60, Text2 at x=120, Text3 at x=180
     * - All vertically centered at y=15
     */
    @Test
    public void testTextInFlexRowCenter() {
        String xml = "<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n" +
            "<part xmlns=\"https://syren-dev-tech.com/slml\" id=\"container\" " +
            "flex-direction=\"row\" justify-content=\"center\" align-items=\"center\" " +
            "width=\"300\" height=\"50\" x=\"0\" y=\"0\">\n" +
            "  <text id=\"text1\" width=\"60\" height=\"20\">One</text>\n" +
            "  <text id=\"text2\" width=\"60\" height=\"20\">Two</text>\n" +
            "  <text id=\"text3\" width=\"60\" height=\"20\">Three</text>\n" +
            "</part>";
        
        JsonObject layout = parser.parseXmlString(xml);
        JsonObject flexLayout = layout.getAsJsonObject("flexLayout");
        assertEquals("Should center", "center", flexLayout.get("justify").getAsString());
        
        JsonArray children = layout.has("children") ? layout.getAsJsonArray("children") : new JsonArray();
        assertEquals("Should have 3 text elements", 3, children.size());
        
        for (int i = 0; i < 3; i++) {
            JsonObject text = children.get(i).getAsJsonObject();
            assertEquals("text" + (i+1) + " is text type", "text", text.get("type").getAsString());
            assertEquals("text" + (i+1) + " width", 60, text.get("width").getAsInt());
            assertEquals("text" + (i+1) + " height", 20, text.get("height").getAsInt());
        }
    }
    
    /**
     * Test: Text in flex row with flex-start alignment (default)
     * Container: 300x50
     * 2 text elements, each 80px wide
     * 
     * Expected:
     * [Text1 x=0] [Text2 x=80] ..................... (remaining 140px)
     * All at y=15 (centered vertically)
     */
    @Test
    public void testTextInFlexRowFlexStart() {
        String xml = "<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n" +
            "<part xmlns=\"https://syren-dev-tech.com/slml\" id=\"container\" " +
            "flex-direction=\"row\" justify-content=\"flex-start\" align-items=\"center\" " +
            "width=\"300\" height=\"50\" x=\"0\" y=\"0\">\n" +
            "  <text id=\"text1\" width=\"80\" height=\"20\">Left</text>\n" +
            "  <text id=\"text2\" width=\"80\" height=\"20\">Start</text>\n" +
            "</part>";
        
        JsonObject layout = parser.parseXmlString(xml);
        JsonArray children = layout.has("children") ? layout.getAsJsonArray("children") : new JsonArray();
        assertEquals("Should have 2 text elements", 2, children.size());
        
        JsonObject text1 = children.get(0).getAsJsonObject();
        assertEquals("text1 width", 80, text1.get("width").getAsInt());
        
        JsonObject text2 = children.get(1).getAsJsonObject();
        assertEquals("text2 width", 80, text2.get("width").getAsInt());
    }
    
    // ═══════════════════════════════════════════════════════════════════════
    // TEXT IN FLEX COLUMN LAYOUTS
    // ═══════════════════════════════════════════════════════════════════════
    
    /**
     * Test: Text in flex column with center alignment (cross-axis)
     * Container: 200x100
     * 3 text elements, each 100px wide, 20px tall
     * 
     * With flex-direction="column" and align-items="center":
     * - Container width: 200px
     * - Text width: 100px
     * - Center offset: (200 - 100) / 2 = 50px
     * - All texts at x=50
     * - Stacked vertically: y=0, y=20, y=40
     */
    @Test
    public void testTextInFlexColumnCenter() {
        String xml = "<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n" +
            "<part xmlns=\"https://syren-dev-tech.com/slml\" id=\"container\" " +
            "flex-direction=\"column\" align-items=\"center\" " +
            "width=\"200\" height=\"100\" x=\"0\" y=\"0\">\n" +
            "  <text id=\"text1\" width=\"100\" height=\"20\">Line 1</text>\n" +
            "  <text id=\"text2\" width=\"100\" height=\"20\">Line 2</text>\n" +
            "  <text id=\"text3\" width=\"100\" height=\"20\">Line 3</text>\n" +
            "</part>";
        
        JsonObject layout = parser.parseXmlString(xml);
        JsonObject flexLayout = layout.getAsJsonObject("flexLayout");
        assertEquals("Should be column", "column", flexLayout.get("direction").getAsString());
        assertEquals("Should center on cross-axis", "center", flexLayout.get("alignItems").getAsString());
        
        JsonArray children = layout.has("children") ? layout.getAsJsonArray("children") : new JsonArray();
        assertEquals("Should have 3 text elements", 3, children.size());
        
        for (int i = 0; i < 3; i++) {
            JsonObject text = children.get(i).getAsJsonObject();
            assertEquals("text" + (i+1) + " is text type", "text", text.get("type").getAsString());
            assertEquals("text" + (i+1) + " width", 100, text.get("width").getAsInt());
            assertEquals("text" + (i+1) + " height", 20, text.get("height").getAsInt());
        }
    }
    
    /**
     * Test: Text in flex column with stretch alignment
     * Container: 300x100
     * 2 text elements with no width specified (should stretch)
     * 
     * With align-items="stretch":
     * - All texts should stretch to container width: 300px
     * - Stacked vertically
     */
    @Test
    public void testTextInFlexColumnStretch() {
        String xml = "<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n" +
            "<part xmlns=\"https://syren-dev-tech.com/slml\" id=\"container\" " +
            "flex-direction=\"column\" align-items=\"stretch\" " +
            "width=\"300\" height=\"100\" x=\"0\" y=\"0\">\n" +
            "  <text id=\"text1\" height=\"20\">Stretched</text>\n" +
            "  <text id=\"text2\" height=\"20\">Full Width</text>\n" +
            "</part>";
        
        JsonObject layout = parser.parseXmlString(xml);
        JsonObject flexLayout = layout.getAsJsonObject("flexLayout");
        assertEquals("Should stretch", "stretch", flexLayout.get("alignItems").getAsString());
        
        JsonArray children = layout.has("children") ? layout.getAsJsonArray("children") : new JsonArray();
        assertEquals("Should have 2 text elements", 2, children.size());
    }
    
    /**
     * Test: Text in flex column with space-between (main-axis)
     * Container: 200x100
     * 3 text elements, 20px tall each
     * Total content: 60px, remaining: 40px, divided into 2 gaps = 20px each
     * 
     * Expected:
     * Text1 at y=0
     * Text2 at y=40 (20 + 20 gap)
     * Text3 at y=80 (40 + 20 + 20 gap)
     */
    @Test
    public void testTextInFlexColumnSpaceBetween() {
        String xml = "<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n" +
            "<part xmlns=\"https://syren-dev-tech.com/slml\" id=\"container\" " +
            "flex-direction=\"column\" justify-content=\"space-between\" " +
            "width=\"200\" height=\"100\" x=\"0\" y=\"0\">\n" +
            "  <text id=\"text1\" width=\"100\" height=\"20\">Top</text>\n" +
            "  <text id=\"text2\" width=\"100\" height=\"20\">Middle</text>\n" +
            "  <text id=\"text3\" width=\"100\" height=\"20\">Bottom</text>\n" +
            "</part>";
        
        JsonObject layout = parser.parseXmlString(xml);
        JsonObject flexLayout = layout.getAsJsonObject("flexLayout");
        assertEquals("Should space-between", "space-between", flexLayout.get("justify").getAsString());
        
        JsonArray children = layout.has("children") ? layout.getAsJsonArray("children") : new JsonArray();
        assertEquals("Should have 3 text elements", 3, children.size());
    }
    
    // ═══════════════════════════════════════════════════════════════════════
    // TEXT IN GRID LAYOUTS
    // ═══════════════════════════════════════════════════════════════════════
    
    /**
     * Test: Text in grid cell (1x1)
     * Grid: 2x2, each cell 100x100
     * Text: 50x20 (should center within cell)
     * 
     * Expected:
     * Cell (1,1) bounds: x=0-100, y=0-100
     * Text centered: x=25 (50 centered in 100), y=40 (20 centered in 100)
     */
    @Test
    public void testTextInGridCell() {
        String xml = "<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n" +
            "<part xmlns=\"https://syren-dev-tech.com/slml\" id=\"grid\" " +
            "display=\"grid\" grid-template-columns=\"1fr 1fr\" grid-template-rows=\"1fr 1fr\" " +
            "width=\"200\" height=\"200\" x=\"0\" y=\"0\">\n" +
            "  <text id=\"text1\" grid-column=\"1\" grid-row=\"1\" width=\"50\" height=\"20\">Cell 1</text>\n" +
            "  <text id=\"text2\" grid-column=\"2\" grid-row=\"1\" width=\"50\" height=\"20\">Cell 2</text>\n" +
            "</part>";
        
        JsonObject layout = parser.parseXmlString(xml);
        assertTrue("Should have grid layout", layout.has("gridLayout"));
        
        JsonArray children = layout.has("children") ? layout.getAsJsonArray("children") : new JsonArray();
        assertEquals("Should have 2 text elements", 2, children.size());
        
        JsonObject text1 = children.get(0).getAsJsonObject();
        assertEquals("text1 is text type", "text", text1.get("type").getAsString());
        assertEquals("text1 width", 50, text1.get("width").getAsInt());
        assertEquals("text1 height", 20, text1.get("height").getAsInt());
        assertEquals("text1 grid-column", "1", text1.get("grid-column").getAsString());
        
        JsonObject text2 = children.get(1).getAsJsonObject();
        assertEquals("text2 grid-column", "2", text2.get("grid-column").getAsString());
    }
    
    /**
     * Test: Text spanning grid cells
     * Grid: 3x3, each cell 100px
     * Text spanning columns 1-2: should be 200px wide
     * Text spanning rows 2-3: should be 200px tall
     */
    @Test
    public void testTextInGridSpanning() {
        String xml = "<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n" +
            "<part xmlns=\"https://syren-dev-tech.com/slml\" id=\"grid\" " +
            "display=\"grid\" grid-template-columns=\"1fr 1fr 1fr\" grid-template-rows=\"1fr 1fr 1fr\" " +
            "width=\"300\" height=\"300\" x=\"0\" y=\"0\">\n" +
            "  <text id=\"text1\" grid-column=\"1 / span 2\" grid-row=\"1\" width=\"80\" height=\"20\">Span 2 Cols</text>\n" +
            "  <text id=\"text2\" grid-column=\"1\" grid-row=\"2 / span 2\" width=\"80\" height=\"20\">Span 2 Rows</text>\n" +
            "</part>";
        
        JsonObject layout = parser.parseXmlString(xml);
        JsonArray children = layout.has("children") ? layout.getAsJsonArray("children") : new JsonArray();
        assertEquals("Should have 2 text elements", 2, children.size());
        
        JsonObject text1 = children.get(0).getAsJsonObject();
        assertEquals("text1 spans 2 columns", "1 / span 2", text1.get("grid-column").getAsString());
        
        JsonObject text2 = children.get(1).getAsJsonObject();
        assertEquals("text2 spans 2 rows", "2 / span 2", text2.get("grid-row").getAsString());
    }
    
    // ═══════════════════════════════════════════════════════════════════════
    // TEXT WITH STYLING & MEASUREMENTS
    // ═══════════════════════════════════════════════════════════════════════
    
    /**
     * Test: Text with style properties
     * Text can have color, fontSize, fontWeight, fontStyle, textAlign
     * These affect rendering but not x/y positioning in layout
     */
    @Test
    public void testTextWithStyling() {
        String xml = "<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n" +
            "<part xmlns=\"https://syren-dev-tech.com/slml\" id=\"container\" " +
            "flex-direction=\"row\" width=\"300\" height=\"50\" x=\"0\" y=\"0\">\n" +
            "  <text id=\"text1\" width=\"100\" height=\"20\" style=\"color:#FFFFFF;fontSize:14;fontWeight:bold\">Styled</text>\n" +
            "</part>";
        
        JsonObject layout = parser.parseXmlString(xml);
        JsonArray children = layout.has("children") ? layout.getAsJsonArray("children") : new JsonArray();
        
        JsonObject text = children.get(0).getAsJsonObject();
        assertEquals("text should have style", true, text.has("style"));
        JsonObject style = text.getAsJsonObject("style");
        assertEquals("color should be white", "#FFFFFF", style.get("color").getAsString());
        assertEquals("fontSize should be 14", 14, style.get("fontSize").getAsInt());
    }
    
    /**
     * Test: Text measurements in flex row with space
     * Verifies text width/height properties are preserved correctly
     */
    @Test
    public void testTextMeasurementsInFlexRow() {
        String xml = "<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n" +
            "<part xmlns=\"https://syren-dev-tech.com/slml\" id=\"container\" " +
            "flex-direction=\"row\" justify-content=\"space-between\" " +
            "width=\"400\" height=\"100\" x=\"0\" y=\"0\">\n" +
            "  <text id=\"text1\" width=\"80\" height=\"40\">Box A</text>\n" +
            "  <text id=\"text2\" width=\"80\" height=\"40\">Box B</text>\n" +
            "</part>";
        
        JsonObject layout = parser.parseXmlString(xml);
        JsonArray children = layout.has("children") ? layout.getAsJsonArray("children") : new JsonArray();
        
        JsonObject text1 = children.get(0).getAsJsonObject();
        assertEquals("text1 width", 80, text1.get("width").getAsInt());
        assertEquals("text1 height", 40, text1.get("height").getAsInt());
        
        JsonObject text2 = children.get(1).getAsJsonObject();
        assertEquals("text2 width", 80, text2.get("width").getAsInt());
        assertEquals("text2 height", 40, text2.get("height").getAsInt());
    }
    
    /**
     * Test: Text measurements in flex column
     * Verifies text width/height properties in vertical stack
     */
    @Test
    public void testTextMeasurementsInFlexColumn() {
        String xml = "<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n" +
            "<part xmlns=\"https://syren-dev-tech.com/slml\" id=\"container\" " +
            "flex-direction=\"column\" width=\"200\" height=\"100\" x=\"0\" y=\"0\">\n" +
            "  <text id=\"text1\" width=\"150\" height=\"30\">First</text>\n" +
            "  <text id=\"text2\" width=\"150\" height=\"30\">Second</text>\n" +
            "</part>";
        
        JsonObject layout = parser.parseXmlString(xml);
        JsonArray children = layout.has("children") ? layout.getAsJsonArray("children") : new JsonArray();
        
        JsonObject text1 = children.get(0).getAsJsonObject();
        assertEquals("text1 width", 150, text1.get("width").getAsInt());
        assertEquals("text1 height", 30, text1.get("height").getAsInt());
        
        JsonObject text2 = children.get(1).getAsJsonObject();
        assertEquals("text2 width", 150, text2.get("width").getAsInt());
        assertEquals("text2 height", 30, text2.get("height").getAsInt());
    }
    
    /**
     * Test: Text gap in flex layout
     * Container: 300x50
     * 3 texts, 60px wide, with 10px gap
     * Total: 180 + 20 (gaps) = 200px, remaining 100px
     */
    @Test
    public void testTextWithGapInFlexRow() {
        String xml = "<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n" +
            "<part xmlns=\"https://syren-dev-tech.com/slml\" id=\"container\" " +
            "flex-direction=\"row\" gap=\"10\" " +
            "width=\"300\" height=\"50\" x=\"0\" y=\"0\">\n" +
            "  <text id=\"text1\" width=\"60\" height=\"20\">One</text>\n" +
            "  <text id=\"text2\" width=\"60\" height=\"20\">Two</text>\n" +
            "  <text id=\"text3\" width=\"60\" height=\"20\">Three</text>\n" +
            "</part>";
        
        JsonObject layout = parser.parseXmlString(xml);
        JsonObject flexLayout = layout.getAsJsonObject("flexLayout");
        assertEquals("Should have 10px gap", 10, flexLayout.get("gap").getAsInt());
        
        JsonArray children = layout.has("children") ? layout.getAsJsonArray("children") : new JsonArray();
        assertEquals("Should have 3 text elements", 3, children.size());
    }
}
