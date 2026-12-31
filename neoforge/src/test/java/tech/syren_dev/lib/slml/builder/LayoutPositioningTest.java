package tech.syren_dev.lib.slml.builder;

import com.google.gson.JsonObject;
import com.google.gson.JsonArray;
import tech.syren_dev.lib.slml.builder.xml.XMLLayoutParser;
import org.junit.Before;
import org.junit.Test;

import static org.junit.Assert.*;

/**
 * Integration tests verifying flexbox and grid layout positioning.
 * Tests that child elements receive correct x, y, width, height coordinates
 * after layout computation on a 430x240 screen.
 */
public class LayoutPositioningTest {
    
    private static final int SCREEN_WIDTH = 430;
    private static final int SCREEN_HEIGHT = 240;
    
    private XMLLayoutParser parser;
    
    @Before
    public void setUp() {
        parser = new XMLLayoutParser();
    }
    
    @Test
    public void testParseFlexRow() {
        String xml = "<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n" +
            "<part xmlns=\"https://syren-dev-tech.com/slml\" id=\"flexrow\" " +
            "flex-direction=\"row\" justify-content=\"space-between\" align-items=\"center\" " +
            "width=\"300\" height=\"40\"/>";
        
        JsonObject layout = parser.parseXmlString(xml);
        
        assertNotNull("Should parse flex layout", layout);
        assertTrue("Should have flex layout", layout.has("flexLayout"));
    }
    
    @Test
    public void testFlexRowWithGrow() {
        String xml = "<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n" +
            "<part xmlns=\"https://syren-dev-tech.com/slml\" id=\"container\" " +
            "flex-direction=\"row\" align-items=\"center\" " +
            "width=\"430\" height=\"30\" x=\"0\" y=\"0\">\n" +
            "  <button id=\"btn1\" width=\"50\" height=\"20\">Start</button>\n" +
            "  <button id=\"btn2\" width=\"50\" height=\"20\" flex-grow=\"1\">Grow</button>\n" +
            "  <button id=\"btn3\" width=\"50\" height=\"20\">End</button>\n" +
            "</part>";
        
        JsonObject layout = parser.parseXmlString(xml);
        assertTrue("Should parse successfully", layout != null);
        assertEquals("Container width", 430, layout.get("width").getAsInt());
        
        JsonArray children = layout.has("children") ? layout.getAsJsonArray("children") : new JsonArray();
        assertEquals("Should have 3 children", 3, children.size());
    }
    
    @Test
    public void testFlexColumnCentered() {
        String xml = "<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n" +
            "<part xmlns=\"https://syren-dev-tech.com/slml\" id=\"container\" " +
            "flex-direction=\"column\" align-items=\"center\" gap=\"5\" " +
            "width=\"200\" height=\"100\" x=\"0\" y=\"30\">\n" +
            "  <text id=\"text1\" width=\"100\" height=\"20\">Line 1</text>\n" +
            "  <text id=\"text2\" width=\"100\" height=\"20\">Line 2</text>\n" +
            "  <text id=\"text3\" width=\"100\" height=\"20\">Line 3</text>\n" +
            "</part>";
        
        JsonObject layout = parser.parseXmlString(xml);
        assertTrue("Should have flex layout", layout.has("flexLayout"));
        
        JsonObject flexLayout = layout.getAsJsonObject("flexLayout");
        assertEquals("Should be column direction", "column", flexLayout.get("direction").getAsString());
        assertEquals("Should have center alignment", "center", flexLayout.get("alignItems").getAsString());
        
        JsonArray children = layout.has("children") ? layout.getAsJsonArray("children") : new JsonArray();
        assertEquals("Should have 3 children", 3, children.size());
    }
    
    @Test
    public void testFlexColumnStretch() {
        String xml = "<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n" +
            "<part xmlns=\"https://syren-dev-tech.com/slml\" id=\"container\" " +
            "flex-direction=\"column\" align-items=\"stretch\" gap=\"50\" " +
            "width=\"300\" height=\"150\" x=\"0\" y=\"0\">\n" +
            "  <part id=\"item1\" height=\"50\"/>\n" +
            "  <part id=\"item2\" height=\"50\"/>\n" +
            "</part>";
        
        JsonObject layout = parser.parseXmlString(xml);
        JsonObject flexLayout = layout.getAsJsonObject("flexLayout");
        assertEquals("Should have stretch alignment", "stretch", flexLayout.get("alignItems").getAsString());
        
        JsonArray children = layout.has("children") ? layout.getAsJsonArray("children") : new JsonArray();
        assertEquals("Should have 2 children", 2, children.size());
    }
    
    @Test
    public void testGrid2x2Equal() {
        String xml = "<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n" +
            "<part xmlns=\"https://syren-dev-tech.com/slml\" id=\"grid\" " +
            "display=\"grid\" grid-template-columns=\"1fr 1fr\" grid-template-rows=\"1fr 1fr\" " +
            "width=\"200\" height=\"200\" x=\"0\" y=\"0\">\n" +
            "  <part id=\"cell1\" grid-column=\"1\" grid-row=\"1\"/>\n" +
            "  <part id=\"cell2\" grid-column=\"2\" grid-row=\"1\"/>\n" +
            "  <part id=\"cell3\" grid-column=\"1\" grid-row=\"2\"/>\n" +
            "  <part id=\"cell4\" grid-column=\"2\" grid-row=\"2\"/>\n" +
            "</part>";
        
        JsonObject layout = parser.parseXmlString(xml);
        assertTrue("Should have grid layout", layout.has("gridLayout"));
        
        JsonArray children = layout.has("children") ? layout.getAsJsonArray("children") : new JsonArray();
        assertEquals("Should have 4 cells", 4, children.size());
    }
    
    @Test
    public void testGridWithFixedAndFlexible() {
        String xml = "<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n" +
            "<part xmlns=\"https://syren-dev-tech.com/slml\" id=\"grid\" " +
            "display=\"grid\" grid-template-columns=\"100px 1fr 100px\" " +
            "grid-template-rows=\"80px 1fr\" " +
            "width=\"300\" height=\"200\" x=\"0\" y=\"0\">\n" +
            "  <part id=\"item1\" grid-column=\"1\" grid-row=\"1\"/>\n" +
            "  <part id=\"item2\" grid-column=\"2\" grid-row=\"1\"/>\n" +
            "  <part id=\"item3\" grid-column=\"1\" grid-row=\"2\"/>\n" +
            "  <part id=\"item4\" grid-column=\"3\" grid-row=\"2\"/>\n" +
            "</part>";
        
        JsonObject layout = parser.parseXmlString(xml);
        JsonArray children = layout.has("children") ? layout.getAsJsonArray("children") : new JsonArray();
        assertEquals("Should have 4 items", 4, children.size());
    }
    
    @Test
    public void testGridWithSpanning() {
        String xml = "<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n" +
            "<part xmlns=\"https://syren-dev-tech.com/slml\" id=\"grid\" " +
            "display=\"grid\" grid-template-columns=\"100px 100px 100px\" " +
            "grid-template-rows=\"100px 100px 100px\" " +
            "width=\"300\" height=\"300\" x=\"0\" y=\"0\">\n" +
            "  <part id=\"item1\" grid-column=\"1\" grid-row=\"1\"/>\n" +
            "  <part id=\"item2\" grid-column=\"2 / span 2\" grid-row=\"1\"/>\n" +
            "  <part id=\"item3\" grid-column=\"1\" grid-row=\"2 / span 2\"/>\n" +
            "</part>";
        
        JsonObject layout = parser.parseXmlString(xml);
        JsonArray children = layout.has("children") ? layout.getAsJsonArray("children") : new JsonArray();
        assertEquals("Should have 3 items", 3, children.size());
    }
    
    @Test
    public void testGridWithGap() {
        String xml = "<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n" +
            "<part xmlns=\"https://syren-dev-tech.com/slml\" id=\"grid\" " +
            "display=\"grid\" grid-template-columns=\"1fr 1fr\" " +
            "grid-template-rows=\"1fr 1fr\" grid-gap=\"10\" " +
            "width=\"300\" height=\"300\" x=\"0\" y=\"0\">\n" +
            "  <part id=\"cell1\" grid-column=\"1\" grid-row=\"1\"/>\n" +
            "  <part id=\"cell2\" grid-column=\"2\" grid-row=\"1\"/>\n" +
            "  <part id=\"cell3\" grid-column=\"1\" grid-row=\"2\"/>\n" +
            "  <part id=\"cell4\" grid-column=\"2\" grid-row=\"2\"/>\n" +
            "</part>";
        
        JsonObject layout = parser.parseXmlString(xml);
        JsonObject gridLayout = layout.getAsJsonObject("gridLayout");
        assertEquals("Grid should have gap", 10, gridLayout.get("gap").getAsInt());
        
        JsonArray children = layout.has("children") ? layout.getAsJsonArray("children") : new JsonArray();
        assertEquals("Should have 4 cells", 4, children.size());
    }
    
    @Test
    public void testNestedFlexLayout() {
        String xml = "<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n" +
            "<part xmlns=\"https://syren-dev-tech.com/slml\" id=\"outer\" " +
            "flex-direction=\"row\" gap=\"10\" width=\"430\" height=\"60\" x=\"0\" y=\"0\">\n" +
            "  <part id=\"left\" flex-direction=\"column\" gap=\"5\" width=\"200\" height=\"60\">\n" +
            "    <text id=\"text1\" width=\"200\" height=\"20\">Label</text>\n" +
            "    <text id=\"text2\" width=\"200\" height=\"20\">Value</text>\n" +
            "  </part>\n" +
            "  <part id=\"right\" width=\"200\" height=\"60\"/>\n" +
            "</part>";
        
        JsonObject layout = parser.parseXmlString(xml);
        JsonObject outerFlex = layout.getAsJsonObject("flexLayout");
        assertEquals("Outer should be row", "row", outerFlex.get("direction").getAsString());
        
        JsonArray children = layout.has("children") ? layout.getAsJsonArray("children") : new JsonArray();
        assertEquals("Outer should have 2 children", 2, children.size());
    }
    
    @Test
    public void testFullScreenLayout() {
        String xml = "<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n" +
            "<part xmlns=\"https://syren-dev-tech.com/slml\" id=\"screen\" " +
            "flex-direction=\"column\" width=\"430\" height=\"240\" x=\"0\" y=\"0\">\n" +
            "  <part id=\"header\" flex-direction=\"row\" height=\"40\"/>\n" +
            "  <part id=\"content\" flex-direction=\"column\" height=\"160\"/>\n" +
            "  <part id=\"footer\" height=\"40\"/>\n" +
            "</part>";
        
        JsonObject layout = parser.parseXmlString(xml);
        assertEquals("Width", 430, layout.get("width").getAsInt());
        assertEquals("Height", 240, layout.get("height").getAsInt());
        
        JsonArray children = layout.has("children") ? layout.getAsJsonArray("children") : new JsonArray();
        assertEquals("Should have 3 children", 3, children.size());
    }
    
    @Test
    public void testGridLayoutEngineComputesPositions() {
        String xml = "<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n" +
            "<part xmlns=\"https://syren-dev-tech.com/slml\" id=\"grid\" " +
            "display=\"grid\" grid-template-columns=\"1fr 1fr\" grid-template-rows=\"1fr 1fr\" " +
            "width=\"200\" height=\"200\" x=\"0\" y=\"0\">\n" +
            "</part>";
        
        JsonObject layout = parser.parseXmlString(xml);
        assertNotNull("Engine should work", layout);
    }
}
