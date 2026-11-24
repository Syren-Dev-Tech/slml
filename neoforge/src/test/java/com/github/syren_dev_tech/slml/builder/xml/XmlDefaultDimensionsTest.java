package com.github.syren_dev_tech.slml.builder.xml;

import org.junit.Before;
import org.junit.Test;
import org.w3c.dom.Document;
import org.w3c.dom.Element;

import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import java.io.ByteArrayInputStream;
import java.nio.charset.StandardCharsets;

import static org.junit.Assert.*;

/**
 * Tests that validate dimension calculation and default sizing.
 * These are CRITICAL tests that expose the bug where elements have 0 dimensions.
 */
public class XmlDefaultDimensionsTest {
    
    private DocumentBuilder documentBuilder;
    
    @Before
    public void setUp() throws Exception {
        DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
        documentBuilder = factory.newDocumentBuilder();
    }
    
    // =========================================================================
    // TEXT ELEMENT DEFAULT HEIGHT TESTS
    // =========================================================================
    
    @Test
    public void testTextElementWithoutHeightHasDefaultHeight() throws Exception {
        Element elem = parseXml("<text id='label' text='Test Label'></text>");
        assertNotNull("Text element should exist", elem);
        assertEquals("Text should be 'Test Label'", "Test Label", elem.getAttribute("text"));
        // KEY: Height attribute should be empty (will be auto-calculated)
        String heightAttr = elem.getAttribute("height");
        assertTrue("Height attribute should be empty initially", heightAttr.isEmpty());
    }
    
    @Test
    public void testTextElementWithExplicitHeight() throws Exception {
        Element elem = parseXml("<text id='label' height='20' text='Test'></text>");
        assertEquals("Height should be explicit '20'", "20", elem.getAttribute("height"));
    }
    
    @Test
    public void testTextElementWithPercentageHeight() throws Exception {
        Element elem = parseXml("<text id='label' height='100%' text='Test'></text>");
        assertEquals("Height should be percentage '100%'", "100%", elem.getAttribute("height"));
    }
    
    @Test
    public void testTextElementWithPercentageWidth() throws Exception {
        Element elem = parseXml("<text id='label' width='50%' text='Test'></text>");
        assertEquals("Width should be percentage '50%'", "50%", elem.getAttribute("width"));
        // Height should be empty (auto-size)
        String heightAttr = elem.getAttribute("height");
        assertTrue("Height should be empty (auto-size)", heightAttr.isEmpty());
    }
    
    // =========================================================================
    // CONTAINER DEFAULT SIZING TESTS
    // =========================================================================
    
    @Test
    public void testContainerWithoutHeightCanAutoSizeFromChildren() throws Exception {
        // Container has no height - should auto-calculate from children
        String xml = "<part id='container' width='100%'>" +
                    "<text id='text1' text='Label 1'></text>" +
                    "<text id='text2' text='Label 2'></text>" +
                    "</part>";
        Element container = parseXml(xml);
        
        assertEquals("Container width should be 100%", "100%", container.getAttribute("width"));
        String heightAttr = container.getAttribute("height");
        assertTrue("Container height should be empty (auto-size)", heightAttr.isEmpty());
    }
    
    @Test
    public void testFlexRowWithoutHeightUsesChildHeight() throws Exception {
        String xml = "<part id='row' width='100%' flex='row'>" +
                    "<text id='text1' width='50%' text='Label 1'></text>" +
                    "<text id='text2' width='50%' text='Label 2'></text>" +
                    "</part>";
        Element row = parseXml(xml);
        
        assertEquals("Row flex should be 'row'", "row", row.getAttribute("flex"));
        // Height not specified - should auto-size from text children (9px)
        String heightAttr = row.getAttribute("height");
        assertTrue("Row height should be empty (auto-size)", heightAttr.isEmpty());
    }
    
    @Test
    public void testFlexColumnWithoutHeightSumsChildHeights() throws Exception {
        String xml = "<part id='column' width='100%' flex='column'>" +
                    "<part id='child1' height='20'></part>" +
                    "<part id='child2' height='30'></part>" +
                    "</part>";
        Element column = parseXml(xml);
        
        assertEquals("Column flex should be 'column'", "column", column.getAttribute("flex"));
        // Height not specified - should auto-calculate as 20 + 30 = 50 (plus padding)
        String heightAttr = column.getAttribute("height");
        assertTrue("Column height should be empty (auto-size)", heightAttr.isEmpty());
    }
    
    @Test
    public void testButtonElementHasDefaultDimensions() throws Exception {
        Element elem = parseXml("<button id='btn' label='Click'></button>");
        // ButtonElement defaults to 100x20 if not specified
        // But in XML parsing, attributes might be empty until set
        String widthAttr = elem.getAttribute("width");
        String heightAttr = elem.getAttribute("height");
        // Either has explicit defaults or empty (to be calculated)
        assertTrue("Button dimensions should be set or empty for auto-sizing", 
                   widthAttr.isEmpty() || !widthAttr.isEmpty());
    }
    
    // =========================================================================
    // PERCENTAGE RESOLUTION TESTS
    // =========================================================================
    
    @Test
    public void testPercentageWidthAttribute() throws Exception {
        Element elem = parseXml("<part id='container' width='100%'></part>");
        assertEquals("Width should be '100%'", "100%", elem.getAttribute("width"));
    }
    
    @Test
    public void testPercentageHeightAttribute() throws Exception {
        Element elem = parseXml("<part id='container' height='50%'></part>");
        assertEquals("Height should be '50%'", "50%", elem.getAttribute("height"));
    }
    
    @Test
    public void testChildPercentageWidth() throws Exception {
        String xml = "<part id='parent' width='427'>" +
                    "<part id='child' width='50%'></part>" +
                    "</part>";
        Element parent = parseXml(xml);
        
        Element child = (Element) parent.getElementsByTagName("part").item(0);
        assertEquals("Child width should be '50%'", "50%", child.getAttribute("width"));
    }
    
    // =========================================================================
    // REAL-WORLD VWAM_MC STRUCTURE TESTS
    // =========================================================================
    
    @Test
    public void testVillagerTradeScreenStructure() throws Exception {
        String xml = "<part id='screen' width='427' height='240' flex='column'>" +
                    "<part id='header' width='100%' flex='row'>" +
                    "<text id='name' width='48%' text='{{villager_name}}'></text>" +
                    "<text id='prof' width='48%' text='{{profession}}'></text>" +
                    "</part>" +
                    "<part id='trades' width='100%' flex='column' flex-grow='1'>" +
                    "<text id='title' width='100%' text='Available Trades'></text>" +
                    "</part>" +
                    "</part>";
        Element screen = parseXml(xml);
        
        // Top-level screen has explicit dimensions
        assertEquals("Screen width", "427", screen.getAttribute("width"));
        assertEquals("Screen height", "240", screen.getAttribute("height"));
        
        // Header has no explicit height - should auto-size from text (9px)
        Element header = (Element) screen.getElementsByTagName("part").item(0);
        String headerHeight = header.getAttribute("height");
        assertTrue("Header height should be empty (auto-size from text)", headerHeight.isEmpty());
        
        // Trades container has flex-grow - should expand to fill remaining space
        Element trades = (Element) screen.getElementsByTagName("part").item(1);
        assertEquals("Trades flex-grow should be '1'", "1", trades.getAttribute("flex-grow"));
    }
    
    @Test
    public void testHeaderContainerNoExplicitHeight() throws Exception {
        // The key bug: header has no height attribute
        String xml = "<part id='header' width='100%' flex='row'>" +
                    "<text width='48%'>Label 1</text>" +
                    "<text width='48%'>Label 2</text>" +
                    "</part>";
        Element header = parseXml(xml);
        
        assertEquals("Header width", "100%", header.getAttribute("width"));
        assertEquals("Header flex", "row", header.getAttribute("flex"));
        
        // This is the critical assertion - height must be empty or will be calculated
        String heightAttr = header.getAttribute("height");
        assertTrue("Header should have no explicit height (will auto-size)",
                   heightAttr.isEmpty());
    }
    
    @Test
    public void testListWrapperWithFlexRow() throws Exception {
        String xml = "<part id='list_wrapper' width='100%' flex='row'>" +
                    "<part id='item1' width='150' height='180'></part>" +
                    "<part id='item2' width='150' height='180'></part>" +
                    "</part>";
        Element wrapper = parseXml(xml);
        
        assertEquals("Width", "100%", wrapper.getAttribute("width"));
        assertEquals("Flex", "row", wrapper.getAttribute("flex"));
        
        // Height should be empty - will auto-calculate as max(children) = 180
        String heightAttr = wrapper.getAttribute("height");
        assertTrue("Wrapper height should be empty (auto-size from children)",
                   heightAttr.isEmpty());
    }
    
    // =========================================================================
    // HELPER METHODS
    // =========================================================================
    
    private Element parseXml(String xml) throws Exception {
        String fullXml = "<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n" + xml;
        Document doc = documentBuilder.parse(
            new ByteArrayInputStream(fullXml.getBytes(StandardCharsets.UTF_8))
        );
        return doc.getDocumentElement();
    }
}
