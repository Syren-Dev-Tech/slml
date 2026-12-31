package tech.syren_dev.lib.slml.builder.xml;

import com.google.gson.JsonObject;
import com.google.gson.JsonArray;
import org.junit.Before;
import org.junit.Test;

import java.io.IOException;

import static org.junit.Assert.*;

/**
 * Tests for XML layout parsing with 430x240 screen size.
 * Verifies that XML is correctly parsed into JSON layout structures.
 */
public class XMLLayoutParserTest {
    
    private static final int SCREEN_WIDTH = 430;
    private static final int SCREEN_HEIGHT = 240;
    
    private XMLLayoutParser parser;
    
    @Before
    public void setUp() {
        parser = new XMLLayoutParser();
    }
    
    @Test
    public void testParseSimpleContainer() {
        String xml = "<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n" +
            "<part xmlns=\"https://syren-dev-tech.com/slml\" id=\"container\" " +
            "width=\"200\" height=\"100\"/>";
        
        JsonObject layout = parser.parseXmlString(xml);
        
        assertNotNull("Should parse successfully", layout);
        assertEquals("Should be container type", "container", layout.get("type").getAsString());
        assertEquals("Should have correct id", "container", layout.get("id").getAsString());
        assertEquals("Width should be 200", 200, layout.get("width").getAsInt());
        assertEquals("Height should be 100", 100, layout.get("height").getAsInt());
    }
    
    @Test
    public void testParseFlexRow() {
        String xml = "<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n" +
            "<part xmlns=\"https://syren-dev-tech.com/slml\" id=\"flexrow\" " +
            "flex-direction=\"row\" justify-content=\"space-between\" align-items=\"center\" " +
            "width=\"300\" height=\"40\"/>";
        
        JsonObject layout = parser.parseXmlString(xml);
        
        JsonObject flex = layout.getAsJsonObject("flexLayout");
        assertEquals("row", flex.get("direction").getAsString());
        assertEquals("space-between", flex.get("justify").getAsString());
        assertEquals("center", flex.get("alignItems").getAsString());
    }
    
    @Test
    public void testParseFlexColumn() {
        String xml = "<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n" +
            "<part xmlns=\"https://syren-dev-tech.com/slml\" id=\"flexcol\" " +
            "flex-direction=\"column\" align-items=\"center\" gap=\"10\" " +
            "width=\"150\" height=\"200\"/>";
        
        JsonObject layout = parser.parseXmlString(xml);
        
        JsonObject flex = layout.getAsJsonObject("flexLayout");
        assertEquals("column", flex.get("direction").getAsString());
        assertEquals(10, flex.get("gap").getAsInt());
    }

    @Test
    public void flexShorthandAloneAndExplicitDirectionPrecedence() {
        JsonObject row = parser.parseXmlString("<part flex='row'/>");
        assertEquals("row", row.getAsJsonObject("flexLayout").get("direction").getAsString());
        assertFalse(row.has("flex"));
        JsonObject column = parser.parseXmlString("<part flex-direction='column' flex='row'/>");
        assertEquals("column", column.getAsJsonObject("flexLayout").get("direction").getAsString());
    }
    
    
    @Test
    public void testParseGridWithPlacement() {
        String xml = "<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n" +
            "<part xmlns=\"https://syren-dev-tech.com/slml\" id=\"grid\" " +
            "display=\"grid\" grid-template-columns=\"1fr 1fr\" grid-template-rows=\"1fr 1fr\" " +
            "width=\"200\" height=\"200\">\n" +
            "  <part id=\"item1\" grid-column=\"1\" grid-row=\"1\"/>\n" +
            "  <part id=\"item2\" grid-column=\"2\" grid-row=\"1 / span 2\"/>\n" +
            "</part>";
        
        JsonObject layout = parser.parseXmlString(xml);
        
        assertTrue("Should have children", layout.has("children"));
        JsonArray children = layout.getAsJsonArray("children");
        assertEquals("Should have 2 children", 2, children.size());
        
        JsonObject child1 = children.get(0).getAsJsonObject();
        assertEquals("First child at column 1", "1", child1.get("grid-column").getAsString());
        
        JsonObject child2 = children.get(1).getAsJsonObject();
        assertEquals("Second child at column 2", "2", child2.get("grid-column").getAsString());
        assertEquals("Second child spans 2 rows", "1 / span 2", child2.get("grid-row").getAsString());
    }
    
    @Test
    public void testParseTextContent() {
        String xml = "<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n" +
            "<part xmlns=\"https://syren-dev-tech.com/slml\" id=\"container\" width=\"200\" height=\"100\">\n" +
            "  <text>Hello World</text>\n" +
            "</part>";
        
        JsonObject layout = parser.parseXmlString(xml);
        
        assertTrue("Should have children", layout.has("children"));
        JsonArray children = layout.getAsJsonArray("children");
        assertTrue("Should have at least one child", children.size() > 0);
        
        JsonObject text = children.get(0).getAsJsonObject();
        assertEquals("Should be text type", "text", text.get("type").getAsString());
        assertEquals("Text content should match", "Hello World", text.get("text").getAsString());
    }
    
    @Test
    public void testParsePlaceholderInText() {
        String xml = "<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n" +
            "<part xmlns=\"https://syren-dev-tech.com/slml\" id=\"container\" width=\"200\" height=\"100\">\n" +
            "  <text>Welcome {{playerName}}</text>\n" +
            "</part>";
        
        parser.setPlaceholder("playerName", "Steve");
        
        JsonObject layout = parser.parseXmlString(xml);
        
        assertTrue("Should have children", layout.has("children"));
        JsonArray children = layout.getAsJsonArray("children");
        JsonObject text = children.get(0).getAsJsonObject();
        assertEquals("Placeholder should be substituted", "Welcome Steve", text.get("text").getAsString());
    }
    
    @Test
    public void testParsePlaceholderInDimensions() {
        String xml = "<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n" +
            "<part xmlns=\"https://syren-dev-tech.com/slml\" id=\"flexible\" " +
            "width=\"{{containerWidth}}\" height=\"{{containerHeight}}\"/>";
        
        parser.setPlaceholder("containerWidth", SCREEN_WIDTH);
        parser.setPlaceholder("containerHeight", SCREEN_HEIGHT);
        
        JsonObject layout = parser.parseXmlString(xml);
        
        assertEquals("Width should be substituted", SCREEN_WIDTH, layout.get("width").getAsInt());
        assertEquals("Height should be substituted", SCREEN_HEIGHT, layout.get("height").getAsInt());
    }
    
    @Test
    public void testParsePlaceholderInStyle() {
        String xml = "<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n" +
            "<part xmlns=\"https://syren-dev-tech.com/slml\" id=\"styled\" " +
            "width=\"100\" height=\"50\" " +
            "style=\"backgroundColor:{{bgColor}};color:{{textColor}};fontSize:{{fontSize}}\"/>";
        
        parser.setPlaceholder("bgColor", "#8B7355");
        parser.setPlaceholder("textColor", "#FFFFFF");
        parser.setPlaceholder("fontSize", 14);
        
        JsonObject layout = parser.parseXmlString(xml);
        
        assertTrue("Should have style object", layout.has("style"));
        JsonObject style = layout.getAsJsonObject("style");
        assertEquals("Background color should match", "#8B7355", style.get("backgroundColor").getAsString());
        assertEquals("Text color should match", "#FFFFFF", style.get("color").getAsString());
        assertEquals("Font size should match", 14, style.get("fontSize").getAsInt());
    }
    
    @Test
    public void testParseFullScreenLayout() {
        String xml = "<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n" +
            "<part xmlns=\"https://syren-dev-tech.com/slml\" id=\"fullscreen\" " +
            "flex-direction=\"column\" width=\"" + SCREEN_WIDTH + "\" height=\"" + SCREEN_HEIGHT + "\">\n" +
            "  <part id=\"header\" flex-direction=\"row\" justify-content=\"space-between\" " +
            "width=\"" + SCREEN_WIDTH + "\" height=\"40\"/>\n" +
            "  <part id=\"content\" flex-direction=\"column\" flex-grow=\"1\" width=\"" + SCREEN_WIDTH + "\"/>\n" +
            "  <part id=\"footer\" flex-direction=\"row\" justify-content=\"flex-end\" " +
            "width=\"" + SCREEN_WIDTH + "\" height=\"30\"/>\n" +
            "</part>";
        
        JsonObject layout = parser.parseXmlString(xml);
        
        assertEquals("Width should match screen", SCREEN_WIDTH, layout.get("width").getAsInt());
        assertEquals("Height should match screen", SCREEN_HEIGHT, layout.get("height").getAsInt());
        
        assertTrue("Should have children", layout.has("children"));
        JsonArray children = layout.getAsJsonArray("children");
        assertEquals("Should have 3 children (header, content, footer)", 3, children.size());
    }
    
    @Test
    public void testParseDatasource() {
        String xml = "<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n" +
            "<part xmlns=\"https://syren-dev-tech.com/slml\" id=\"list\" width=\"300\" height=\"200\">\n" +
            "  <datasource id=\"items\" path=\"test:data/items.json\" format=\"json-array\" cache=\"true\"/>\n" +
            "</part>";
        
        JsonObject layout = parser.parseXmlString(xml);
        
        assertNotNull("Should parse without errors", layout);
        assertEquals("Should create container", "container", layout.get("type").getAsString());
    }
    
    @Test
    public void testParseNestedLayout() {
        String xml = "<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n" +
            "<part xmlns=\"https://syren-dev-tech.com/slml\" id=\"main\" " +
            "flex-direction=\"column\" width=\"300\" height=\"200\">\n" +
            "  <part id=\"section1\" flex-direction=\"row\" width=\"300\" height=\"50\"/>\n" +
            "  <part id=\"section2\" flex-direction=\"column\" flex-grow=\"1\" width=\"300\"/>\n" +
            "</part>";
        
        JsonObject layout = parser.parseXmlString(xml);
        
        assertTrue("Should have children", layout.has("children"));
        JsonArray children = layout.getAsJsonArray("children");
        assertEquals("Should have 2 children", 2, children.size());
        
        JsonObject section1 = children.get(0).getAsJsonObject();
        assertEquals("First child should be section1", "section1", section1.get("id").getAsString());
    }
    
    @Test
    public void testScreenSizeConstants() {
        assertEquals("Screen width constant", 430, SCREEN_WIDTH);
        assertEquals("Screen height constant", 240, SCREEN_HEIGHT);
    }
    
    @Test
    public void testLoadLayoutFromFile() throws IOException {
        try (var stream = getClass().getResourceAsStream("/test_layout.xml")) {
            assertNotNull("Missing test_layout.xml fixture", stream);
            JsonObject layout = parser.parseXmlStream(stream);
            
            assertNotNull("Should load and parse test layout file", layout);
            assertEquals("Should create container", "container", layout.get("type").getAsString());
            assertEquals("Root should have id 'root'", "root", layout.get("id").getAsString());
            assertEquals("Width should be 430", 430, layout.get("width").getAsInt());
            assertEquals("Height should be 240", 240, layout.get("height").getAsInt());
        }
    }
    
    @Test
    public void testParseLayoutElement() {
        String xml = "<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n" +
            "<part xmlns=\"https://syren-dev-tech.com/slml\" id=\"container\" width=\"200\" height=\"100\">\n" +
            "  <layout>slml:ui/header_component</layout>\n" +
            "</part>";
        
        JsonObject layout = parser.parseXmlString(xml);
        
        var header = layout.getAsJsonArray("children").get(0).getAsJsonObject();
        assertEquals("header_component", header.get("id").getAsString());
        assertEquals("header_close_btn", header.getAsJsonArray("children").get(1).getAsJsonObject().get("id").getAsString());
    }
    
    @Test
    public void testParseRepeatedWithDatasource() {
        String xml = "<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n" +
            "<part xmlns=\"https://syren-dev-tech.com/slml\" id=\"list\" width=\"300\" height=\"200\">\n" +
            "  <datasource id=\"items\" path=\"test:data/items.json\" format=\"json-array\" cache=\"true\"/>\n" +
            "  <repeated datasource=\"items\">\n" +
            "    <layout>slml:ui/item_row</layout>\n" +
            "  </repeated>\n" +
            "</part>";
        
        JsonObject layout = parser.parseXmlString(xml);
        
        var rows = layout.getAsJsonArray("children");
        assertEquals(3, rows.size());
        String[] names = {"Diamond Sword", "Iron Helmet", "Gold Ring"};
        for (int i = 0; i < names.length; i++) {
            var row = rows.get(i).getAsJsonObject();
            assertEquals("item_row", row.get("id").getAsString());
            assertEquals(names[i], row.getAsJsonArray("children").get(0).getAsJsonObject().get("text").getAsString());
        }
    }
    
    @Test
    public void testParseComplexWithMultipleLayouts() {
        String xml = "<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n" +
            "<part xmlns=\"https://syren-dev-tech.com/slml\" id=\"main\" " +
            "flex-direction=\"column\" width=\"430\" height=\"240\">\n" +
            "  <layout>slml:ui/header_component</layout>\n" +
            "  <part id=\"content\" flex-direction=\"column\" flex-grow=\"1\" width=\"430\">\n" +
            "    <datasource id=\"trades\" path=\"test:data/items.json\"/>\n" +
            "    <repeated datasource=\"trades\">\n" +
            "      <layout>slml:ui/item_row</layout>\n" +
            "    </repeated>\n" +
            "  </part>\n" +
            "  <part id=\"footer\"/>\n" +
            "</part>";
        
        JsonObject layout = parser.parseXmlString(xml);
        
        var children = layout.getAsJsonArray("children");
        assertEquals(3, children.size());
        assertEquals("header_component", children.get(0).getAsJsonObject().get("id").getAsString());
        assertEquals(3, children.get(1).getAsJsonObject().getAsJsonArray("children").size());
        assertEquals("footer", children.get(2).getAsJsonObject().get("id").getAsString());
        assertEquals("column", layout.getAsJsonObject("flexLayout").get("direction").getAsString());
    }
    
    @Test
    public void testParseNestedLayoutsInContainer() {
        parser.setPlaceholder("name", "Iron Helmet");
        String xml = "<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n" +
            "<part xmlns=\"https://syren-dev-tech.com/slml\" id=\"outer\" width=\"300\" height=\"200\">\n" +
            "  <part id=\"inner1\" width=\"150\" height=\"100\">\n" +
            "    <layout>slml:ui/header_component</layout>\n" +
            "  </part>\n" +
            "  <part id=\"inner2\" width=\"150\" height=\"100\">\n" +
            "    <layout>slml:ui/item_template</layout>\n" +
            "  </part>\n" +
            "</part>";
        
        JsonObject layout = parser.parseXmlString(xml);
        
        assertTrue("Should have children", layout.has("children"));
        JsonArray children = layout.getAsJsonArray("children");
        assertEquals("Should have 2 children", 2, children.size());
        var first = children.get(0).getAsJsonObject().getAsJsonArray("children");
        var second = children.get(1).getAsJsonObject().getAsJsonArray("children");
        assertEquals("header_component", first.get(0).getAsJsonObject().get("id").getAsString());
        assertEquals("item_template", second.get(0).getAsJsonObject().get("id").getAsString());
    }
    
    @Test
    public void testParseButtonWithText() {
        String xml = "<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n" +
            "<part xmlns=\"https://syren-dev-tech.com/slml\" id=\"container\" width=\"200\" height=\"100\">\n" +
            "  <button id=\"btn1\" width=\"80\" height=\"30\">Click Me</button>\n" +
            "  <button id=\"btn2\" width=\"80\" height=\"30\">{{actionName}}</button>\n" +
            "</part>";
        
        parser.setPlaceholder("actionName", "Submit");
        
        JsonObject layout = parser.parseXmlString(xml);
        
        assertTrue("Should have children", layout.has("children"));
        JsonArray children = layout.getAsJsonArray("children");
        
        JsonObject btn1 = children.get(0).getAsJsonObject();
        assertEquals("First button should have label", "Click Me", btn1.get("label").getAsString());
        
        JsonObject btn2 = children.get(1).getAsJsonObject();
        assertEquals("Second button label should have substituted placeholder", "Submit", btn2.get("label").getAsString());
    }
    
    @Test
    public void testParseItemElement() {
        String xml = "<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n" +
            "<part xmlns=\"https://syren-dev-tech.com/slml\" id=\"container\" width=\"200\" height=\"100\">\n" +
            "  <item id=\"item1\">minecraft:diamond</item>\n" +
            "  <item id=\"item2\">{{trade_output}}</item>\n" +
            "</part>";
        
        parser.setPlaceholder("trade_output", "minecraft:emerald");
        
        JsonObject layout = parser.parseXmlString(xml);
        
        assertTrue("Should have children", layout.has("children"));
        JsonArray children = layout.getAsJsonArray("children");
        assertEquals("Should have 2 items", 2, children.size());
        
        JsonObject item1 = children.get(0).getAsJsonObject();
        assertEquals("First item should reference diamond", "minecraft:diamond", item1.get("item").getAsString());
        
        JsonObject item2 = children.get(1).getAsJsonObject();
        assertEquals("Second item should have substituted placeholder", "minecraft:emerald", item2.get("item").getAsString());
    }
    
    @Test
    public void testParseItemNameElement() {
        String xml = "<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n" +
            "<part xmlns=\"https://syren-dev-tech.com/slml\" id=\"container\" width=\"200\" height=\"100\">\n" +
            "  <item-name id=\"name1\" item=\"minecraft:diamond\"/>\n" +
            "  <item-name id=\"name2\" item=\"{{itemId}}\"/>\n" +
            "</part>";
        
        parser.setPlaceholder("itemId", "minecraft:gold_ingot");
        
        JsonObject layout = parser.parseXmlString(xml);
        
        assertTrue("Should have children", layout.has("children"));
        JsonArray children = layout.getAsJsonArray("children");
        assertEquals("Should have 2 item-name elements", 2, children.size());
        
        JsonObject name1 = children.get(0).getAsJsonObject();
        assertEquals("First item-name type", "item-name", name1.get("type").getAsString());
        assertEquals("First item-name should reference diamond", "minecraft:diamond", name1.get("item").getAsString());
        
        JsonObject name2 = children.get(1).getAsJsonObject();
        assertEquals("Second item-name should have substituted placeholder", "minecraft:gold_ingot", name2.get("item").getAsString());
    }
    
    @Test
    public void testParseComplexWithAllElements() {
        String xml = "<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n" +
            "<part xmlns=\"https://syren-dev-tech.com/slml\" id=\"root\" " +
            "flex-direction=\"column\" width=\"430\" height=\"240\">\n" +
            "  <datasource id=\"items\" path=\"test:data/items.json\"/>\n" +
            "  <part id=\"header\" flex-direction=\"row\" justify-content=\"space-between\" height=\"40\">\n" +
            "    <text>Title</text>\n" +
            "    <button id=\"close_btn\">X</button>\n" +
            "  </part>\n" +
            "  <part id=\"content\" display=\"grid\" " +
            "grid-template-columns=\"1fr 2fr 1fr\" flex-grow=\"1\">\n" +
            "    <repeated datasource=\"items\">\n" +
            "      <layout>slml:ui/item_row</layout>\n" +
            "    </repeated>\n" +
            "  </part>\n" +
            "  <part id=\"footer\" flex-direction=\"row\" justify-content=\"flex-end\" gap=\"10\" height=\"30\">\n" +
            "    <button id=\"cancel\">Cancel</button>\n" +
            "    <button id=\"ok\">OK</button>\n" +
            "  </part>\n" +
            "</part>";
        
        JsonObject layout = parser.parseXmlString(xml);
        
        assertNotNull("Should parse complete layout", layout);
        assertEquals("Root should be container", "container", layout.get("type").getAsString());
        assertEquals("Root width", 430, layout.get("width").getAsInt());
        assertEquals("Root height", 240, layout.get("height").getAsInt());
        assertTrue("Should have flexLayout", layout.has("flexLayout"));
        var grid = layout.getAsJsonArray("children").get(1).getAsJsonObject();
        assertTrue(grid.has("gridLayout"));
        assertEquals(3, grid.getAsJsonArray("children").size());
    }
    
    @Test
    public void testParseDatasourceWithPropertyExtraction() {
        String xml = "<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n" +
            "<part xmlns=\"https://syren-dev-tech.com/slml\" id=\"list\" width=\"300\" height=\"200\">\n" +
            "  <datasource id=\"trades\" path=\"test:data/trades_nested.json\" property=\"trades\" format=\"json-array\" cache=\"true\"/>\n" +
            "</part>";
        
        JsonObject layout = parser.parseXmlString(xml);
        
        assertNotNull("Should parse without errors", layout);
        // Verify the datasource was loaded
        JsonArray trades = parser.getDatasource("trades");
        assertNotNull("Datasource should be loaded", trades);
        assertEquals("Should have 3 trades", 3, trades.size());
        assertEquals("First trade ID should be trade_1", "trade_1", trades.get(0).getAsJsonObject().get("id").getAsString());
    }
    
    @Test
    public void testParseDatasourceWithNestedPropertyPath() {
        String xml = "<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n" +
            "<part xmlns=\"https://syren-dev-tech.com/slml\" id=\"list\" width=\"300\" height=\"200\">\n" +
            "  <datasource id=\"blacksmith_trades\" path=\"test:data/professions.json\" property=\"professions.blacksmith.trades\" format=\"json-array\" cache=\"true\"/>\n" +
            "</part>";
        
        JsonObject layout = parser.parseXmlString(xml);
        
        assertNotNull("Should parse without errors", layout);
        // Verify the datasource was loaded with nested property extraction
        JsonArray blacksmithTrades = parser.getDatasource("blacksmith_trades");
        assertNotNull("Blacksmith trades datasource should be loaded", blacksmithTrades);
        assertEquals("Should have 2 blacksmith trades", 2, blacksmithTrades.size());
        assertEquals("First trade ID should be blacksmith_trade_1", "blacksmith_trade_1", 
            blacksmithTrades.get(0).getAsJsonObject().get("id").getAsString());
    }
    
    @Test
    public void testParseDatasourceWithPropertyInRepeated() {
        String xml = "<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n" +
            "<part xmlns=\"https://syren-dev-tech.com/slml\" id=\"list\" width=\"300\" height=\"200\">\n" +
            "  <datasource id=\"trades\" path=\"test:data/trades_nested.json\" property=\"trades\"/>\n" +
            "  <repeated datasource=\"trades\">\n" +
            "    <text>{{id}}: {{input}} -> {{output}}</text>\n" +
            "  </repeated>\n" +
            "</part>";
        
        JsonObject layout = parser.parseXmlString(xml);
        
        assertNotNull("Should parse repeated with property-extracted datasource", layout);
        // Verify that the datasource was properly loaded with property extraction
        JsonArray trades = parser.getDatasource("trades");
        assertNotNull("Trades datasource should be loaded", trades);
        assertEquals("Should have 3 trades", 3, trades.size());
    }
    
    @Test
    public void testParseDatasourceWithMissingProperty() {
        String xml = "<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n" +
            "<part xmlns=\"https://syren-dev-tech.com/slml\" id=\"list\" width=\"300\" height=\"200\">\n" +
            "  <datasource id=\"invalid\" path=\"test:data/trades_nested.json\" property=\"nonexistent.property\" format=\"json-array\" cache=\"true\"/>\n" +
            "</part>";
        
        JsonObject layout = parser.parseXmlString(xml);
        
        assertNotNull("Should parse without crashing", layout);
        // Verify that the datasource failed to load
        JsonArray invalid = parser.getDatasource("invalid");
        assertNull("Datasource with missing property should not be loaded", invalid);
    }
    
    @Test
    public void testParseDatasourceWithPlaceholderInPath() {
        String xml = "<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n" +
            "<part xmlns=\"https://syren-dev-tech.com/slml\" id=\"list\" width=\"300\" height=\"200\">\n" +
            "  <datasource id=\"trades\" path=\"test:data/{{data_file}}.json\" />\n" +
            "</part>";
        
        // Set placeholder for the data file name
        parser.setPlaceholder("data_file", "items");
        
        JsonObject layout = parser.parseXmlString(xml);
        
        assertNotNull("Should parse without errors", layout);
        assertEquals(3, parser.getDatasource("trades").size());
        assertEquals("Diamond Sword", parser.getDatasource("trades").get(0).getAsJsonObject().get("name").getAsString());
    }
    
    @Test
    public void testParseDatasourceWithPlaceholderInPathAndProperty() {
        String xml = "<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n" +
            "<part xmlns=\"https://syren-dev-tech.com/slml\" id=\"list\" width=\"300\" height=\"200\">\n" +
            "  <datasource id=\"trades\" path=\"test:data/trades_nested.json\" property=\"{{property_name}}\" />\n" +
            "</part>";
        
        // Set placeholder for the property name
        parser.setPlaceholder("property_name", "trades");
        
        JsonObject layout = parser.parseXmlString(xml);
        
        assertNotNull("Should parse without errors", layout);
        // Verify the datasource was loaded
        JsonArray trades = parser.getDatasource("trades");
        assertNotNull("Datasource should be loaded with placeholder property", trades);
        assertEquals("Should have 3 trades", 3, trades.size());
    }
}
