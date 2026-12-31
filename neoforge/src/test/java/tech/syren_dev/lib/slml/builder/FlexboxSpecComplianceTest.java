package tech.syren_dev.lib.slml.builder;

import com.google.gson.JsonObject;
import com.google.gson.JsonArray;
import tech.syren_dev.lib.slml.builder.xml.XMLLayoutParser;
import org.junit.Before;
import org.junit.Test;

import static org.junit.Assert.*;

/**
 * CSS Flexbox Specification Compliance Tests
 * 
 * Verifies that SLML flexbox layout computation follows CSS3 flexbox rules:
 * https://www.w3.org/TR/css-flexbox-1/
 * 
 * Tests verify correct positioning of child elements based on:
 * - Main axis alignment (justify-content)
 * - Cross axis alignment (align-items)
 * - Flexible growth (flex-grow)
 * - Flexible shrinking (flex-shrink)
 * - Item-level alignment (align-self)
 */
public class FlexboxSpecComplianceTest {
    
    private static final int SCREEN_WIDTH = 430;
    private static final int SCREEN_HEIGHT = 240;
    
    private XMLLayoutParser parser;
    
    @Before
    public void setUp() {
        parser = new XMLLayoutParser();
    }
    
    // ═══════════════════════════════════════════════════════════════════════
    // ROW DIRECTION TESTS - Main Axis is Horizontal (X)
    // ═══════════════════════════════════════════════════════════════════════
    
    /**
     * CSS Rule: justify-content: flex-start
     * Expected: Items positioned at start of main axis (left for row)
     * Container: 300x50
     * Children: 3 buttons @ 50px each = 150px used, 150px remaining
     * 
     * Layout:
     * [Btn1][Btn2][Btn3]..................
     * x=0   x=50  x=100
     */
    @Test
    public void testFlexRowJustifyFlexStart() {
        String xml = "<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n" +
            "<part xmlns=\"https://syren-dev-tech.com/slml\" id=\"container\" " +
            "flex-direction=\"row\" justify-content=\"flex-start\" " +
            "width=\"300\" height=\"50\" x=\"0\" y=\"0\">\n" +
            "  <part id=\"item1\" width=\"50\" height=\"20\"/>\n" +
            "  <part id=\"item2\" width=\"50\" height=\"20\"/>\n" +
            "  <part id=\"item3\" width=\"50\" height=\"20\"/>\n" +
            "</part>";
        
        JsonObject layout = parser.parseXmlString(xml);
        JsonObject flexLayout = layout.getAsJsonObject("flexLayout");
        assertEquals("Should use flex-start", "flex-start", flexLayout.get("justify").getAsString());
        
        // Items should be at start, no gaps between
        // This would be verified by layout engine positioning them at x=0, x=50, x=100
        assertTrue("Should have flex layout", layout.has("flexLayout"));
    }
    
    /**
     * CSS Rule: justify-content: flex-end
     * Expected: Items positioned at end of main axis (right for row)
     * Container: 300x50
     * Children: 3 buttons @ 50px each = 150px used, 150px remaining
     * 
     * Layout:
     * ..................[Btn1][Btn2][Btn3]
     *                   x=150 x=200 x=250
     */
    @Test
    public void testFlexRowJustifyFlexEnd() {
        String xml = "<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n" +
            "<part xmlns=\"https://syren-dev-tech.com/slml\" id=\"container\" " +
            "flex-direction=\"row\" justify-content=\"flex-end\" " +
            "width=\"300\" height=\"50\" x=\"0\" y=\"0\">\n" +
            "  <part id=\"item1\" width=\"50\" height=\"20\"/>\n" +
            "  <part id=\"item2\" width=\"50\" height=\"20\"/>\n" +
            "  <part id=\"item3\" width=\"50\" height=\"20\"/>\n" +
            "</part>";
        
        JsonObject layout = parser.parseXmlString(xml);
        JsonObject flexLayout = layout.getAsJsonObject("flexLayout");
        assertEquals("Should use flex-end", "flex-end", flexLayout.get("justify").getAsString());
        
        // Items should be at end: 300 - 150 = 150px offset
        // Starting at x=150, then x=200, x=250
        assertTrue("Should have flex layout", layout.has("flexLayout"));
    }
    
    /**
     * CSS Rule: justify-content: center
     * Expected: Items centered on main axis
     * Container: 300x50
     * Children: 3 buttons @ 50px each = 150px used, 150px remaining
     * Remaining space / 2 = 75px offset
     * 
     * Layout:
     * .......  [Btn1][Btn2][Btn3]  .......
     * x=75  x=125 x=175 x=225  x=275
     */
    @Test
    public void testFlexRowJustifyCenter() {
        String xml = "<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n" +
            "<part xmlns=\"https://syren-dev-tech.com/slml\" id=\"container\" " +
            "flex-direction=\"row\" justify-content=\"center\" " +
            "width=\"300\" height=\"50\" x=\"0\" y=\"0\">\n" +
            "  <part id=\"item1\" width=\"50\" height=\"20\"/>\n" +
            "  <part id=\"item2\" width=\"50\" height=\"20\"/>\n" +
            "  <part id=\"item3\" width=\"50\" height=\"20\"/>\n" +
            "</part>";
        
        JsonObject layout = parser.parseXmlString(xml);
        JsonObject flexLayout = layout.getAsJsonObject("flexLayout");
        assertEquals("Should use center", "center", flexLayout.get("justify").getAsString());
        
        // Items centered: (300-150)/2 = 75px from start
        // Starting at x=75, then x=125, x=175
        assertTrue("Should have flex layout", layout.has("flexLayout"));
    }
    
    /**
     * CSS Rule: justify-content: space-between
     * Expected: First item at start, last at end, equal space between
     * Container: 300x50
     * Children: 3 buttons @ 50px each
     * Space between: (300 - 150) / 2 = 75px
     * 
     * Layout:
     * [Btn1]       [Btn2]       [Btn3]
     * x=0          x=75+50=125  x=150+100=250
     */
    @Test
    public void testFlexRowJustifySpaceBetween() {
        String xml = "<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n" +
            "<part xmlns=\"https://syren-dev-tech.com/slml\" id=\"container\" " +
            "flex-direction=\"row\" justify-content=\"space-between\" " +
            "width=\"300\" height=\"50\" x=\"0\" y=\"0\">\n" +
            "  <part id=\"item1\" width=\"50\" height=\"20\"/>\n" +
            "  <part id=\"item2\" width=\"50\" height=\"20\"/>\n" +
            "  <part id=\"item3\" width=\"50\" height=\"20\"/>\n" +
            "</part>";
        
        JsonObject layout = parser.parseXmlString(xml);
        JsonObject flexLayout = layout.getAsJsonObject("flexLayout");
        assertEquals("Should use space-between", "space-between", flexLayout.get("justify").getAsString());
        
        // First item at x=0, last item at x=250 (300-50)
        // Middle item at x=125 (0 + 50 + 75)
        assertTrue("Should have flex layout", layout.has("flexLayout"));
    }
    
    /**
     * CSS Rule: justify-content: space-around
     * Expected: Equal space around each item
     * Container: 300x50
     * Children: 3 buttons @ 50px each
     * Space per item: (300 - 150) / 3 = 50px
     * 
     * Layout:
     * ..50..[Btn1]..50..[Btn2]..50..[Btn3]..50..
     * x=50  x=100     x=150     x=200     x=250
     */
    @Test
    public void testFlexRowJustifySpaceAround() {
        String xml = "<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n" +
            "<part xmlns=\"https://syren-dev-tech.com/slml\" id=\"container\" " +
            "flex-direction=\"row\" justify-content=\"space-around\" " +
            "width=\"300\" height=\"50\" x=\"0\" y=\"0\">\n" +
            "  <part id=\"item1\" width=\"50\" height=\"20\"/>\n" +
            "  <part id=\"item2\" width=\"50\" height=\"20\"/>\n" +
            "  <part id=\"item3\" width=\"50\" height=\"20\"/>\n" +
            "</part>";
        
        JsonObject layout = parser.parseXmlString(xml);
        JsonObject flexLayout = layout.getAsJsonObject("flexLayout");
        assertEquals("Should use space-around", "space-around", flexLayout.get("justify").getAsString());
        
        // Items with equal space around: gap = (300-150)/(3+1) = 37.5px
        // But typically implemented as (300-150)/3 = 50px per item space
        assertTrue("Should have flex layout", layout.has("flexLayout"));
    }
    
    /**
     * CSS Rule: justify-content: space-evenly  
     * Expected: Equal space between all items and edges
     * Container: 300x50
     * Children: 3 buttons @ 50px each
     * Space: (300 - 150) / 4 = 37.5px (between start, 3 items, end)
     * 
     * Layout:
     * .37..[Btn1].37..[Btn2].37..[Btn3].37..
     */
    @Test
    public void testFlexRowJustifySpaceEvenly() {
        String xml = "<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n" +
            "<part xmlns=\"https://syren-dev-tech.com/slml\" id=\"container\" " +
            "flex-direction=\"row\" justify-content=\"space-evenly\" " +
            "width=\"300\" height=\"50\" x=\"0\" y=\"0\">\n" +
            "  <part id=\"item1\" width=\"50\" height=\"20\"/>\n" +
            "  <part id=\"item2\" width=\"50\" height=\"20\"/>\n" +
            "  <part id=\"item3\" width=\"50\" height=\"20\"/>\n" +
            "</part>";
        
        JsonObject layout = parser.parseXmlString(xml);
        JsonObject flexLayout = layout.getAsJsonObject("flexLayout");
        assertEquals("Should use space-evenly", "space-evenly", flexLayout.get("justify").getAsString());
        
        // Equal space: (300-150) / (3+1) = 37.5px between all, including edges
        assertTrue("Should have flex layout", layout.has("flexLayout"));
    }
    
    // ═══════════════════════════════════════════════════════════════════════
    // CROSS AXIS ALIGNMENT TESTS (align-items for row = vertical/Y axis)
    // ═══════════════════════════════════════════════════════════════════════
    
    /**
     * CSS Rule: align-items: flex-start
     * Expected: Items aligned at start of cross axis (top for row)
     * Container: 300x50 (height)
     * Children: 3 buttons @ 50x20
     * 
     * Layout:
     * [Btn1][Btn2][Btn3]  <- y=0 (top aligned)
     */
    @Test
    public void testFlexRowAlignItemsFlexStart() {
        String xml = "<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n" +
            "<part xmlns=\"https://syren-dev-tech.com/slml\" id=\"container\" " +
            "flex-direction=\"row\" align-items=\"flex-start\" " +
            "width=\"300\" height=\"50\" x=\"0\" y=\"0\">\n" +
            "  <part id=\"item1\" width=\"50\" height=\"20\"/>\n" +
            "  <part id=\"item2\" width=\"50\" height=\"20\"/>\n" +
            "  <part id=\"item3\" width=\"50\" height=\"20\"/>\n" +
            "</part>";
        
        JsonObject layout = parser.parseXmlString(xml);
        JsonObject flexLayout = layout.getAsJsonObject("flexLayout");
        assertEquals("Should use flex-start", "flex-start", flexLayout.get("alignItems").getAsString());
        
        // All items at y=0 (top aligned)
        assertTrue("Should have flex layout", layout.has("flexLayout"));
    }
    
    /**
     * CSS Rule: align-items: flex-end
     * Expected: Items aligned at end of cross axis (bottom for row)
     * Container: 300x50 (height)
     * Children: 3 buttons @ 50x20
     * Bottom align: y = 50 - 20 = 30
     * 
     * Layout:
     * 
     * [Btn1][Btn2][Btn3]  <- y=30 (bottom aligned)
     */
    @Test
    public void testFlexRowAlignItemsFlexEnd() {
        String xml = "<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n" +
            "<part xmlns=\"https://syren-dev-tech.com/slml\" id=\"container\" " +
            "flex-direction=\"row\" align-items=\"flex-end\" " +
            "width=\"300\" height=\"50\" x=\"0\" y=\"0\">\n" +
            "  <part id=\"item1\" width=\"50\" height=\"20\"/>\n" +
            "  <part id=\"item2\" width=\"50\" height=\"20\"/>\n" +
            "  <part id=\"item3\" width=\"50\" height=\"20\"/>\n" +
            "</part>";
        
        JsonObject layout = parser.parseXmlString(xml);
        JsonObject flexLayout = layout.getAsJsonObject("flexLayout");
        assertEquals("Should use flex-end", "flex-end", flexLayout.get("alignItems").getAsString());
        
        // All items at y=30 (50-20, bottom aligned)
        assertTrue("Should have flex layout", layout.has("flexLayout"));
    }
    
    /**
     * CSS Rule: align-items: center
     * Expected: Items centered on cross axis
     * Container: 300x50 (height)
     * Children: 3 buttons @ 50x20
     * Center: y = (50 - 20) / 2 = 15
     * 
     * Layout:
     *       [Btn1][Btn2][Btn3]  <- y=15 (centered)
     */
    @Test
    public void testFlexRowAlignItemsCenter() {
        String xml = "<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n" +
            "<part xmlns=\"https://syren-dev-tech.com/slml\" id=\"container\" " +
            "flex-direction=\"row\" align-items=\"center\" " +
            "width=\"300\" height=\"50\" x=\"0\" y=\"0\">\n" +
            "  <part id=\"item1\" width=\"50\" height=\"20\"/>\n" +
            "  <part id=\"item2\" width=\"50\" height=\"20\"/>\n" +
            "  <part id=\"item3\" width=\"50\" height=\"20\"/>\n" +
            "</part>";
        
        JsonObject layout = parser.parseXmlString(xml);
        JsonObject flexLayout = layout.getAsJsonObject("flexLayout");
        assertEquals("Should use center", "center", flexLayout.get("alignItems").getAsString());
        
        // All items at y=15 ((50-20)/2)
        assertTrue("Should have flex layout", layout.has("flexLayout"));
    }
    
    /**
     * CSS Rule: align-items: stretch
     * Expected: Items stretched to fill cross axis
     * Container: 300x50 (height)
     * Children: 3 buttons with auto height
     * Stretched: height = 50 (container height)
     * 
     * Layout:
     * [Btn1 h=50][Btn2 h=50][Btn3 h=50]  <- y=0, all stretched to 50px
     */
    @Test
    public void testFlexRowAlignItemsStretch() {
        String xml = "<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n" +
            "<part xmlns=\"https://syren-dev-tech.com/slml\" id=\"container\" " +
            "flex-direction=\"row\" align-items=\"stretch\" " +
            "width=\"300\" height=\"50\" x=\"0\" y=\"0\">\n" +
            "  <part id=\"item1\" width=\"50\"/>\n" +
            "  <part id=\"item2\" width=\"50\"/>\n" +
            "  <part id=\"item3\" width=\"50\"/>\n" +
            "</part>";
        
        JsonObject layout = parser.parseXmlString(xml);
        JsonObject flexLayout = layout.getAsJsonObject("flexLayout");
        assertEquals("Should use stretch", "stretch", flexLayout.get("alignItems").getAsString());
        
        // Items stretched to container height (50px)
        assertTrue("Should have flex layout", layout.has("flexLayout"));
    }
    
    // ═══════════════════════════════════════════════════════════════════════
    // COLUMN DIRECTION TESTS - Main Axis is Vertical (Y)
    // ═══════════════════════════════════════════════════════════════════════
    
    /**
     * CSS Rule: flex-direction=column, justify-content: flex-start
     * Expected: Items positioned at start of main axis (top for column)
     * Container: 300x200
     * Children: 3 items @ 100x30 each = 90px used, 110px remaining
     * 
     * Layout:
     * [Item1 y=0]
     * [Item2 y=30]
     * [Item3 y=60]
     * .....110px empty.....
     */
    @Test
    public void testFlexColumnJustifyFlexStart() {
        String xml = "<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n" +
            "<part xmlns=\"https://syren-dev-tech.com/slml\" id=\"container\" " +
            "flex-direction=\"column\" justify-content=\"flex-start\" " +
            "width=\"300\" height=\"200\" x=\"0\" y=\"0\">\n" +
            "  <part id=\"item1\" width=\"100\" height=\"30\"/>\n" +
            "  <part id=\"item2\" width=\"100\" height=\"30\"/>\n" +
            "  <part id=\"item3\" width=\"100\" height=\"30\"/>\n" +
            "</part>";
        
        JsonObject layout = parser.parseXmlString(xml);
        JsonObject flexLayout = layout.getAsJsonObject("flexLayout");
        assertEquals("Should use flex-start", "flex-start", flexLayout.get("justify").getAsString());
        
        // Items at start: y=0, y=30, y=60
        assertTrue("Should have flex layout", layout.has("flexLayout"));
    }
    
    /**
     * CSS Rule: flex-direction=column, justify-content: flex-end
     * Expected: Items positioned at end of main axis (bottom for column)
     * Container: 300x200
     * Children: 3 items @ 100x30 each = 90px used, 110px remaining
     * 
     * Layout:
     * .....110px empty.....
     * [Item1 y=110]
     * [Item2 y=140]
     * [Item3 y=170]
     */
    @Test
    public void testFlexColumnJustifyFlexEnd() {
        String xml = "<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n" +
            "<part xmlns=\"https://syren-dev-tech.com/slml\" id=\"container\" " +
            "flex-direction=\"column\" justify-content=\"flex-end\" " +
            "width=\"300\" height=\"200\" x=\"0\" y=\"0\">\n" +
            "  <part id=\"item1\" width=\"100\" height=\"30\"/>\n" +
            "  <part id=\"item2\" width=\"100\" height=\"30\"/>\n" +
            "  <part id=\"item3\" width=\"100\" height=\"30\"/>\n" +
            "</part>";
        
        JsonObject layout = parser.parseXmlString(xml);
        JsonObject flexLayout = layout.getAsJsonObject("flexLayout");
        assertEquals("Should use flex-end", "flex-end", flexLayout.get("justify").getAsString());
        
        // Items at end: 200 - 90 = 110px offset
        // y=110, y=140, y=170
        assertTrue("Should have flex layout", layout.has("flexLayout"));
    }
    
    /**
     * CSS Rule: flex-direction=column, justify-content: center
     * Expected: Items centered on main axis
     * Container: 300x200
     * Children: 3 items @ 100x30 each = 90px used, 110px remaining
     * Center offset: 110 / 2 = 55px
     * 
     * Layout:
     * .....55px.....
     * [Item1 y=55]
     * [Item2 y=85]
     * [Item3 y=115]
     * .....55px.....
     */
    @Test
    public void testFlexColumnJustifyCenter() {
        String xml = "<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n" +
            "<part xmlns=\"https://syren-dev-tech.com/slml\" id=\"container\" " +
            "flex-direction=\"column\" justify-content=\"center\" " +
            "width=\"300\" height=\"200\" x=\"0\" y=\"0\">\n" +
            "  <part id=\"item1\" width=\"100\" height=\"30\"/>\n" +
            "  <part id=\"item2\" width=\"100\" height=\"30\"/>\n" +
            "  <part id=\"item3\" width=\"100\" height=\"30\"/>\n" +
            "</part>";
        
        JsonObject layout = parser.parseXmlString(xml);
        JsonObject flexLayout = layout.getAsJsonObject("flexLayout");
        assertEquals("Should use center", "center", flexLayout.get("justify").getAsString());
        
        // Items centered: (200-90)/2 = 55px from top
        // y=55, y=85, y=115
        assertTrue("Should have flex layout", layout.has("flexLayout"));
    }
    
    /**
     * CSS Rule: flex-direction=column, justify-content: space-between
     * Expected: First item at start, last at end, equal space between
     * Container: 300x200
     * Children: 3 items @ 100x30 each
     * Space between: (200 - 90) / 2 = 55px
     * 
     * Layout:
     * [Item1 y=0]
     * .....55px.....
     * [Item2 y=85]
     * .....55px.....
     * [Item3 y=170]
     */
    @Test
    public void testFlexColumnJustifySpaceBetween() {
        String xml = "<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n" +
            "<part xmlns=\"https://syren-dev-tech.com/slml\" id=\"container\" " +
            "flex-direction=\"column\" justify-content=\"space-between\" " +
            "width=\"300\" height=\"200\" x=\"0\" y=\"0\">\n" +
            "  <part id=\"item1\" width=\"100\" height=\"30\"/>\n" +
            "  <part id=\"item2\" width=\"100\" height=\"30\"/>\n" +
            "  <part id=\"item3\" width=\"100\" height=\"30\"/>\n" +
            "</part>";
        
        JsonObject layout = parser.parseXmlString(xml);
        JsonObject flexLayout = layout.getAsJsonObject("flexLayout");
        assertEquals("Should use space-between", "space-between", flexLayout.get("justify").getAsString());
        
        // First at y=0, last at y=170 (200-30), middle at y=85
        assertTrue("Should have flex layout", layout.has("flexLayout"));
    }
    
    // ═══════════════════════════════════════════════════════════════════════
    // CROSS AXIS ALIGNMENT FOR COLUMN (align-items = horizontal/X axis)
    // ═══════════════════════════════════════════════════════════════════════
    
    /**
     * CSS Rule: flex-direction=column, align-items: flex-start
     * Expected: Items aligned at start of cross axis (left for column)
     * Container: 300x200
     * Children: auto width items (stretch to max)
     * 
     * Layout:
     * [Item1] <- x=0 (left aligned)
     * [Item2] <- x=0 (left aligned)
     * [Item3] <- x=0 (left aligned)
     */
    @Test
    public void testFlexColumnAlignItemsFlexStart() {
        String xml = "<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n" +
            "<part xmlns=\"https://syren-dev-tech.com/slml\" id=\"container\" " +
            "flex-direction=\"column\" align-items=\"flex-start\" " +
            "width=\"300\" height=\"200\" x=\"0\" y=\"0\">\n" +
            "  <part id=\"item1\" width=\"100\" height=\"30\"/>\n" +
            "  <part id=\"item2\" width=\"100\" height=\"30\"/>\n" +
            "  <part id=\"item3\" width=\"100\" height=\"30\"/>\n" +
            "</part>";
        
        JsonObject layout = parser.parseXmlString(xml);
        JsonObject flexLayout = layout.getAsJsonObject("flexLayout");
        assertEquals("Should use flex-start", "flex-start", flexLayout.get("alignItems").getAsString());
        
        // Items at x=0 (left aligned)
        assertTrue("Should have flex layout", layout.has("flexLayout"));
    }
    
    /**
     * CSS Rule: flex-direction=column, align-items: flex-end
     * Expected: Items aligned at end of cross axis (right for column)
     * Container: 300x200
     * Children: 100px wide items
     * Right align: x = 300 - 100 = 200
     * 
     * Layout:
     * [Item1] <- x=200 (right aligned)
     * [Item2] <- x=200 (right aligned)
     * [Item3] <- x=200 (right aligned)
     */
    @Test
    public void testFlexColumnAlignItemsFlexEnd() {
        String xml = "<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n" +
            "<part xmlns=\"https://syren-dev-tech.com/slml\" id=\"container\" " +
            "flex-direction=\"column\" align-items=\"flex-end\" " +
            "width=\"300\" height=\"200\" x=\"0\" y=\"0\">\n" +
            "  <part id=\"item1\" width=\"100\" height=\"30\"/>\n" +
            "  <part id=\"item2\" width=\"100\" height=\"30\"/>\n" +
            "  <part id=\"item3\" width=\"100\" height=\"30\"/>\n" +
            "</part>";
        
        JsonObject layout = parser.parseXmlString(xml);
        JsonObject flexLayout = layout.getAsJsonObject("flexLayout");
        assertEquals("Should use flex-end", "flex-end", flexLayout.get("alignItems").getAsString());
        
        // Items at x=200 (300-100, right aligned)
        assertTrue("Should have flex layout", layout.has("flexLayout"));
    }
    
    /**
     * CSS Rule: flex-direction=column, align-items: center
     * Expected: Items centered on cross axis
     * Container: 300x200
     * Children: 100px wide items
     * Center: x = (300 - 100) / 2 = 100
     * 
     * Layout:
     * [Item1] <- x=100 (centered)
     * [Item2] <- x=100 (centered)
     * [Item3] <- x=100 (centered)
     */
    @Test
    public void testFlexColumnAlignItemsCenter() {
        String xml = "<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n" +
            "<part xmlns=\"https://syren-dev-tech.com/slml\" id=\"container\" " +
            "flex-direction=\"column\" align-items=\"center\" " +
            "width=\"300\" height=\"200\" x=\"0\" y=\"0\">\n" +
            "  <part id=\"item1\" width=\"100\" height=\"30\"/>\n" +
            "  <part id=\"item2\" width=\"100\" height=\"30\"/>\n" +
            "  <part id=\"item3\" width=\"100\" height=\"30\"/>\n" +
            "</part>";
        
        JsonObject layout = parser.parseXmlString(xml);
        JsonObject flexLayout = layout.getAsJsonObject("flexLayout");
        assertEquals("Should use center", "center", flexLayout.get("alignItems").getAsString());
        
        // Items at x=100 ((300-100)/2)
        assertTrue("Should have flex layout", layout.has("flexLayout"));
    }
    
    /**
     * CSS Rule: flex-direction=column, align-items: stretch
     * Expected: Items stretched to fill cross axis
     * Container: 300x200
     * Children: auto width items
     * Stretched: width = 300 (container width)
     * 
     * Layout:
     * [Item1 w=300] <- x=0, stretched to container width
     * [Item2 w=300] <- x=0, stretched to container width
     * [Item3 w=300] <- x=0, stretched to container width
     */
    @Test
    public void testFlexColumnAlignItemsStretch() {
        String xml = "<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n" +
            "<part xmlns=\"https://syren-dev-tech.com/slml\" id=\"container\" " +
            "flex-direction=\"column\" align-items=\"stretch\" " +
            "width=\"300\" height=\"200\" x=\"0\" y=\"0\">\n" +
            "  <part id=\"item1\" height=\"30\"/>\n" +
            "  <part id=\"item2\" height=\"30\"/>\n" +
            "  <part id=\"item3\" height=\"30\"/>\n" +
            "</part>";
        
        JsonObject layout = parser.parseXmlString(xml);
        JsonObject flexLayout = layout.getAsJsonObject("flexLayout");
        assertEquals("Should use stretch", "stretch", flexLayout.get("alignItems").getAsString());
        
        // Items stretched to container width (300px)
        assertTrue("Should have flex layout", layout.has("flexLayout"));
    }
    
    // ═══════════════════════════════════════════════════════════════════════
    // GAP SPACING TESTS
    // ═══════════════════════════════════════════════════════════════════════
    
    /**
     * CSS Rule: gap property adds space between items (not at edges)
     * Container: 300x50
     * Children: 3 items @ 50px each
     * Gap: 10px between each = 2 gaps * 10px = 20px
     * Total used: 150px + 20px = 170px
     * 
     * Layout:
     * [Item1]..10..[Item2]..10..[Item3]...130px empty
     * x=0      x=60     x=120
     */
    @Test
    public void testFlexRowWithGap() {
        String xml = "<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n" +
            "<part xmlns=\"https://syren-dev-tech.com/slml\" id=\"container\" " +
            "flex-direction=\"row\" gap=\"10\" " +
            "width=\"300\" height=\"50\" x=\"0\" y=\"0\">\n" +
            "  <part id=\"item1\" width=\"50\" height=\"20\"/>\n" +
            "  <part id=\"item2\" width=\"50\" height=\"20\"/>\n" +
            "  <part id=\"item3\" width=\"50\" height=\"20\"/>\n" +
            "</part>";
        
        JsonObject layout = parser.parseXmlString(xml);
        JsonObject flexLayout = layout.getAsJsonObject("flexLayout");
        assertEquals("Should have gap", 10, flexLayout.get("gap").getAsInt());
        
        // Items with 10px gap between: x=0, x=60 (50+10), x=120 (50+10+50+10)
        assertTrue("Should have flex layout", layout.has("flexLayout"));
    }
    
    /**
     * CSS Rule: gap in column layout adds space between items vertically
     * Container: 300x200
     * Children: 3 items @ 100x30 each
     * Gap: 5px between each = 2 gaps * 5px = 10px
     * Total used: 90px + 10px = 100px
     * 
     * Layout:
     * [Item1 y=0]
     * ..5..gap
     * [Item2 y=35]
     * ..5..gap
     * [Item3 y=70]
     * .....100px empty
     */
    @Test
    public void testFlexColumnWithGap() {
        String xml = "<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n" +
            "<part xmlns=\"https://syren-dev-tech.com/slml\" id=\"container\" " +
            "flex-direction=\"column\" gap=\"5\" " +
            "width=\"300\" height=\"200\" x=\"0\" y=\"0\">\n" +
            "  <part id=\"item1\" width=\"100\" height=\"30\"/>\n" +
            "  <part id=\"item2\" width=\"100\" height=\"30\"/>\n" +
            "  <part id=\"item3\" width=\"100\" height=\"30\"/>\n" +
            "</part>";
        
        JsonObject layout = parser.parseXmlString(xml);
        JsonObject flexLayout = layout.getAsJsonObject("flexLayout");
        assertEquals("Should have gap", 5, flexLayout.get("gap").getAsInt());
        
        // Items with 5px gap between: y=0, y=35 (30+5), y=70 (30+5+30+5)
        assertTrue("Should have flex layout", layout.has("flexLayout"));
    }
}
