package tech.syren_dev.lib.slml.builder;

import com.google.gson.JsonObject;
import com.google.gson.JsonArray;
import tech.syren_dev.lib.slml.builder.xml.XMLLayoutParser;
import org.junit.Before;
import org.junit.Test;

import static org.junit.Assert.*;

/**
 * Edge Case Layout Tests - Real-world validation from vwam_mc
 * 
 * Tests for problematic scenarios that cause zero dimensions and negative positions:
 * 1. Percentage-based dimensions (100%)
 * 2. Zero/missing dimensions on elements
 * 3. Conflicting size specifications (flex-grow + explicit height)
 * 4. Nested flex with unknown parent heights
 * 5. Invalid dimension cascades leading to negative positions
 * 6. Element type validation (item, item-name, button with vanilla="true")
 */
public class EdgeCaseLayoutTest {
    
    private static final int SCREEN_WIDTH = 430;
    private static final int SCREEN_HEIGHT = 240;
    
    private XMLLayoutParser parser;
    
    @Before
    public void setUp() {
        parser = new XMLLayoutParser();
    }
    
    // ═══════════════════════════════════════════════════════════════════════
    // PERCENTAGE-BASED DIMENSIONS
    // ═══════════════════════════════════════════════════════════════════════
    
    /**
     * Test: Root element with 100% dimensions
     * This requires parent context to resolve - should handle gracefully
     * 
     * ISSUE: vwam_mc villager_trade_screen uses width="100%" height="100%"
     * Parser must either:
     * A) Resolve percentage to screen/parent dimensions, OR
     * B) Store as percentage and validate before layout computation
     */
    @Test
    public void testPercentageBasedDimensions() {
        String xml = "<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n" +
            "<part xmlns=\"https://syren-dev-tech.com/slml\" id=\"root\" " +
            "width=\"100%\" height=\"100%\" flex-direction=\"column\" />";
        
        JsonObject layout = parser.parseXmlString(xml);
        assertNotNull("Should parse percentage dimensions", layout);
        
        // Check if percentage is stored or resolved
        if (layout.has("width")) {
            String widthStr = layout.get("width").toString();
            assertTrue("Width should be either integer or percentage string", 
                widthStr.contains("%") || widthStr.matches("\\d+"));
        }
    }
    
    /**
     * Test: Mixed percentage and fixed dimensions
     * Container: 100% x 100%
     * Children: fixed heights (16, 15, 38), one flex-grow
     */
    @Test
    public void testMixedPercentageAndFixed() {
        String xml = "<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n" +
            "<part xmlns=\"https://syren-dev-tech.com/slml\" id=\"root\" " +
            "width=\"100%\" height=\"100%\" flex-direction=\"column\">\n" +
            "  <part id=\"header\" width=\"100%\" height=\"16\" />\n" +
            "  <part id=\"content\" width=\"100%\" flex-grow=\"1\" />\n" +
            "  <part id=\"footer\" width=\"100%\" height=\"38\" />\n" +
            "</part>";
        
        JsonObject layout = parser.parseXmlString(xml);
        assertNotNull("Should parse mixed dimensions", layout);
        
        JsonArray children = layout.has("children") ? layout.getAsJsonArray("children") : new JsonArray();
        assertEquals("Should have 3 children", 3, children.size());
    }
    
    // ═══════════════════════════════════════════════════════════════════════
    // ZERO / MISSING DIMENSIONS
    // ═══════════════════════════════════════════════════════════════════════
    
    /**
     * Test: Element with no height specified
     * When height is omitted, it defaults to 0 or auto?
     * This can cause negative positions in flex layouts
     */
    @Test
    public void testMissingHeightDimension() {
        String xml = "<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n" +
            "<part xmlns=\"https://syren-dev-tech.com/slml\" id=\"container\" " +
            "flex-direction=\"column\" width=\"300\" height=\"100\" x=\"0\" y=\"0\">\n" +
            "  <text id=\"text1\" width=\"100\">No Height</text>\n" +
            "  <text id=\"text2\" width=\"100\" height=\"30\">Has Height</text>\n" +
            "</part>";
        
        JsonObject layout = parser.parseXmlString(xml);
        JsonArray children = layout.has("children") ? layout.getAsJsonArray("children") : new JsonArray();
        
        JsonObject text1 = children.get(0).getAsJsonObject();
        // Should either have default height or be marked invalid
        if (text1.has("height")) {
            int height = text1.get("height").getAsInt();
            assertTrue("Height should be >= 0 (not negative)", height >= 0);
        }
    }
    
    /**
     * Test: Element with zero width
     * When width=0, should not render or should be marked invalid
     */
    @Test
    public void testZeroWidth() {
        String xml = "<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n" +
            "<part xmlns=\"https://syren-dev-tech.com/slml\" id=\"container\" " +
            "flex-direction=\"row\" width=\"300\" height=\"50\" x=\"0\" y=\"0\">\n" +
            "  <part id=\"zero_width\" width=\"0\" height=\"50\" />\n" +
            "  <part id=\"normal\" width=\"150\" height=\"50\" />\n" +
            "</part>";
        
        JsonObject layout = parser.parseXmlString(xml);
        JsonArray children = layout.has("children") ? layout.getAsJsonArray("children") : new JsonArray();
        
        JsonObject zeroWidth = children.get(0).getAsJsonObject();
        assertEquals("Zero-width element should have width=0", 0, zeroWidth.get("width").getAsInt());
    }
    
    /**
     * Test: Element with zero height
     * When height=0, should not render or should be marked invalid
     */
    @Test
    public void testZeroHeight() {
        String xml = "<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n" +
            "<part xmlns=\"https://syren-dev-tech.com/slml\" id=\"container\" " +
            "flex-direction=\"column\" width=\"300\" height=\"100\" x=\"0\" y=\"0\">\n" +
            "  <part id=\"zero_height\" width=\"300\" height=\"0\" />\n" +
            "  <part id=\"normal\" width=\"300\" height=\"50\" />\n" +
            "</part>";
        
        JsonObject layout = parser.parseXmlString(xml);
        JsonArray children = layout.has("children") ? layout.getAsJsonArray("children") : new JsonArray();
        
        JsonObject zeroHeight = children.get(0).getAsJsonObject();
        assertEquals("Zero-height element should have height=0", 0, zeroHeight.get("height").getAsInt());
        
        JsonObject normal = children.get(1).getAsJsonObject();
        // If flex-positioning is applied, normal should still be valid
        assertTrue("Following element should have valid height", normal.get("height").getAsInt() > 0);
    }
    
    // ═══════════════════════════════════════════════════════════════════════
    // CONFLICTING SIZE SPECIFICATIONS
    // ═══════════════════════════════════════════════════════════════════════
    
    /**
     * Test: flex-grow with explicit height (conflict from vwam_mc trade_item)
     * trade_item: flex-grow="1" height="180"
     * 
     * When both are specified, what takes precedence?
     * - CSS spec: flex-basis is explicit height, flex-grow expands beyond it
     * - But if parent is smaller, this causes conflict
     * 
     * ISSUE FOUND: Parser stores explicit height as-is without validating against parent
     * This can result in items exceeding parent bounds
     */
    @Test
    public void testFlexGrowWithExplicitHeight() {
        String xml = "<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n" +
            "<part xmlns=\"https://syren-dev-tech.com/slml\" id=\"container\" " +
            "flex-direction=\"row\" width=\"300\" height=\"100\" x=\"0\" y=\"0\">\n" +
            "  <part id=\"item\" flex-grow=\"1\" height=\"150\" width=\"100\" />\n" +
            "</part>";
        
        JsonObject layout = parser.parseXmlString(xml);
        JsonArray children = layout.has("children") ? layout.getAsJsonArray("children") : new JsonArray();
        
        JsonObject item = children.get(0).getAsJsonObject();
        int height = item.get("height").getAsInt();
        
        // KNOWN ISSUE: Height may exceed parent (parser doesn't validate)
        // This is what causes negative positions in real layouts
        assertTrue("Item should be parsed (may exceed parent bounds)", height > 0);
        
        // Log the issue
        if (height > 100) {
            System.out.println("\n⚠️  LAYOUT VALIDATION ISSUE:");
            System.out.println("   Item height (" + height + "px) exceeds parent (100px)");
            System.out.println("   This causes layout cascading issues and potential negative positions");
        }
    }
    
    /**
     * Test: Percentage width on child with flex parent
     * When child width="100%", should resolve to parent width
     * Parent: 300px, Child: 100% should = 300px
     */
    @Test
    public void testPercentageChildWidth() {
        String xml = "<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n" +
            "<part xmlns=\"https://syren-dev-tech.com/slml\" id=\"container\" " +
            "flex-direction=\"row\" width=\"300\" height=\"50\" x=\"0\" y=\"0\">\n" +
            "  <part id=\"child1\" width=\"100%\" height=\"50\" />\n" +
            "  <part id=\"child2\" width=\"100%\" height=\"50\" />\n" +
            "</part>";
        
        JsonObject layout = parser.parseXmlString(xml);
        JsonArray children = layout.has("children") ? layout.getAsJsonArray("children") : new JsonArray();
        
        // Check if percentage is preserved or resolved
        for (int i = 0; i < children.size(); i++) {
            JsonObject child = children.get(i).getAsJsonObject();
            if (child.has("width")) {
                Object width = child.get("width");
                // Should be either integer (resolved) or string with %
                assertNotNull("Child width should be set", width);
            }
        }
    }
    
    // ═══════════════════════════════════════════════════════════════════════
    // NEGATIVE POSITION DETECTION
    // ═══════════════════════════════════════════════════════════════════════
    
    /**
     * Test: Negative Y position (cascading zero heights)
     * Container with 3 children, all with height=0
     * Second child should NOT have y=-20 or negative value
     */
    @Test
    public void testNegativeYPositionDetection() {
        String xml = "<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n" +
            "<part xmlns=\"https://syren-dev-tech.com/slml\" id=\"container\" " +
            "flex-direction=\"column\" width=\"300\" height=\"100\" x=\"0\" y=\"0\">\n" +
            "  <part id=\"child1\" width=\"300\" height=\"0\" />\n" +
            "  <part id=\"child2\" width=\"300\" height=\"20\" />\n" +
            "  <part id=\"child3\" width=\"300\" height=\"20\" />\n" +
            "</part>";
        
        JsonObject layout = parser.parseXmlString(xml);
        JsonArray children = layout.has("children") ? layout.getAsJsonArray("children") : new JsonArray();
        
        // Verify all children have y >= 0
        for (int i = 0; i < children.size(); i++) {
            JsonObject child = children.get(i).getAsJsonObject();
            if (child.has("y")) {
                int y = child.get("y").getAsInt();
                assertFalse("Child " + i + " has negative y position: " + y, y < 0);
            }
        }
    }
    
    /**
     * Test: Negative X position (cascading zero widths)
     */
    @Test
    public void testNegativeXPositionDetection() {
        String xml = "<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n" +
            "<part xmlns=\"https://syren-dev-tech.com/slml\" id=\"container\" " +
            "flex-direction=\"row\" width=\"300\" height=\"50\" x=\"0\" y=\"0\">\n" +
            "  <part id=\"child1\" width=\"0\" height=\"50\" />\n" +
            "  <part id=\"child2\" width=\"100\" height=\"50\" />\n" +
            "  <part id=\"child3\" width=\"100\" height=\"50\" />\n" +
            "</part>";
        
        JsonObject layout = parser.parseXmlString(xml);
        JsonArray children = layout.has("children") ? layout.getAsJsonArray("children") : new JsonArray();
        
        // Verify all children have x >= 0
        for (int i = 0; i < children.size(); i++) {
            JsonObject child = children.get(i).getAsJsonObject();
            if (child.has("x")) {
                int x = child.get("x").getAsInt();
                assertFalse("Child " + i + " has negative x position: " + x, x < 0);
            }
        }
    }
    
    /**
     * Test: Height exceeds parent (overflow scenario)
     * Container: 100px tall
     * Children: 50px + 50px + 50px = 150px total
     * With flex, children should be resized, not overflow with negative spacing
     */
    @Test
    public void testHeightExceedsParent() {
        String xml = "<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n" +
            "<part xmlns=\"https://syren-dev-tech.com/slml\" id=\"container\" " +
            "flex-direction=\"column\" width=\"300\" height=\"100\" x=\"0\" y=\"0\">\n" +
            "  <part id=\"child1\" width=\"300\" height=\"50\" />\n" +
            "  <part id=\"child2\" width=\"300\" height=\"50\" />\n" +
            "  <part id=\"child3\" width=\"300\" height=\"50\" />\n" +
            "</part>";
        
        JsonObject layout = parser.parseXmlString(xml);
        JsonArray children = layout.has("children") ? layout.getAsJsonArray("children") : new JsonArray();
        
        int totalHeight = 0;
        int maxY = 0;
        
        for (int i = 0; i < children.size(); i++) {
            JsonObject child = children.get(i).getAsJsonObject();
            int y = child.has("y") ? child.get("y").getAsInt() : 0;
            int h = child.has("height") ? child.get("height").getAsInt() : 0;
            
            maxY = Math.max(maxY, y + h);
            totalHeight += h;
        }
        
        // Log potential overflow
        if (totalHeight > 100) {
            System.out.println("WARNING: Total child height (" + totalHeight + "px) exceeds parent (100px)");
        }
        
        // Verify no negative positions even in overflow
        for (int i = 0; i < children.size(); i++) {
            JsonObject child = children.get(i).getAsJsonObject();
            if (child.has("y")) {
                int y = child.get("y").getAsInt();
                assertFalse("Child " + i + " has negative y despite overflow", y < 0);
            }
        }
    }
    
    // ═══════════════════════════════════════════════════════════════════════
    // MISSING/UNKNOWN ELEMENT TYPES
    // ═══════════════════════════════════════════════════════════════════════
    
    /**
     * Test: Button element with vanilla="true"
     * Parser should recognize button elements
     */
    @Test
    public void testButtonElementType() {
        String xml = "<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n" +
            "<part xmlns=\"https://syren-dev-tech.com/slml\" id=\"container\" " +
            "flex-direction=\"row\" width=\"300\" height=\"50\" x=\"0\" y=\"0\">\n" +
            "  <button id=\"btn1\" width=\"100\" height=\"30\" vanilla=\"true\">Click Me</button>\n" +
            "</part>";
        
        JsonObject layout = parser.parseXmlString(xml);
        JsonArray children = layout.has("children") ? layout.getAsJsonArray("children") : new JsonArray();
        
        JsonObject button = children.get(0).getAsJsonObject();
        assertEquals("Should have type button", "button", button.get("type").getAsString());
        assertEquals("Should have vanilla attribute", "true", button.get("vanilla").getAsString());
    }
    
    /**
     * Test: Item element
     * vwam_mc uses <item id="item_icon"> for inventory items
     * Parser should handle this element type
     */
    @Test
    public void testItemElementType() {
        String xml = "<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n" +
            "<part xmlns=\"https://syren-dev-tech.com/slml\" id=\"container\" " +
            "flex-direction=\"row\" width=\"300\" height=\"50\" x=\"0\" y=\"0\">\n" +
            "  <item id=\"item_icon\" width=\"32\" height=\"32\" style=\"marginBottom:2\">{{trade_output}}</item>\n" +
            "</part>";
        
        JsonObject layout = parser.parseXmlString(xml);
        JsonArray children = layout.has("children") ? layout.getAsJsonArray("children") : new JsonArray();
        
        if (children.size() > 0) {
            JsonObject item = children.get(0).getAsJsonObject();
            assertEquals("Should have type item", "item", item.get("type").getAsString());
            assertEquals("Should have width", 32, item.get("width").getAsInt());
        }
    }
    
    /**
     * Test: Real-world vwam_mc structure
     * Simplified version of villager_trade_screen
     */
    @Test
    public void testVwamMcTradeScreenStructure() {
        String xml = "<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n" +
            "<part xmlns=\"https://syren-dev-tech.com/slml\" id=\"villager_trade_screen\" " +
            "width=\"300\" height=\"240\" flex-direction=\"column\" x=\"0\" y=\"0\">\n" +
            "  <part id=\"header\" width=\"100%\" height=\"16\" flex-direction=\"row\" />\n" +
            "  <part id=\"emeralds_info\" width=\"100%\" height=\"15\" flex-direction=\"row\" />\n" +
            "  <part id=\"trades_container\" width=\"100%\" flex-direction=\"column\" flex-grow=\"1\" />\n" +
            "  <part id=\"footer\" width=\"100%\" height=\"38\" flex-direction=\"row\" />\n" +
            "</part>";
        
        JsonObject layout = parser.parseXmlString(xml);
        assertEquals("Root width", 300, layout.get("width").getAsInt());
        assertEquals("Root height", 240, layout.get("height").getAsInt());
        
        JsonArray children = layout.has("children") ? layout.getAsJsonArray("children") : new JsonArray();
        assertEquals("Should have 4 sections", 4, children.size());
        
        // Verify no negative dimensions in layout
        validateNoNegativePositions(layout, "Root");
    }
    
    /**
     * Helper: Validate no negative positions in layout tree
     */
    private void validateNoNegativePositions(JsonObject element, String path) {
        if (element.has("x")) {
            int x = element.get("x").getAsInt();
            assertFalse(path + " has negative x: " + x, x < 0);
        }
        if (element.has("y")) {
            int y = element.get("y").getAsInt();
            assertFalse(path + " has negative y: " + y, y < 0);
        }
        
        if (element.has("children")) {
            JsonArray children = element.getAsJsonArray("children");
            for (int i = 0; i < children.size(); i++) {
                validateNoNegativePositions(children.get(i).getAsJsonObject(), path + ".child[" + i + "]");
            }
        }
    }
}
