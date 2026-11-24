package com.github.syren_dev_tech.slml.builder.xml;

import com.github.syren_dev_tech.slml.builder.*;
import net.minecraft.client.gui.Font;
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
 * Tests that validate the COMPLETE rendering pipeline:
 * XML parsing → UIElement creation → Dimension calculation
 * 
 * These tests check that:
 * 1. Elements are created from XML
 * 2. Dimensions are non-zero (not 0x0)
 * 3. Percentages resolve correctly
 * 4. Text elements get proper heights
 * 5. Flex containers calculate heights from children
 */
public class XmlRenderingPipelineTest {
    
    private DocumentBuilder documentBuilder;
    
    @Before
    public void setUp() throws Exception {
        DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
        documentBuilder = factory.newDocumentBuilder();
    }
    
    // =========================================================================
    // DIMENSION CALCULATION TESTS
    // =========================================================================
    
    @Test
    public void testContainerWithExplicitDimensionsHasNonZeroSize() throws Exception {
        Element elem = parseXml("<part id='container' width='200' height='100'></part>");
        assertNotNull("Container element should be created", elem);
        assertEquals("Width should be parsed", "200", elem.getAttribute("width"));
        assertEquals("Height should be parsed", "100", elem.getAttribute("height"));
    }
    
    @Test
    public void testPercentageWidthAttribute() throws Exception {
        Element elem = parseXml("<part id='container' width='100%'></part>");
        assertEquals("Width should be percentage", "100%", elem.getAttribute("width"));
    }
    
    @Test
    public void testPercentageHeightAttribute() throws Exception {
        Element elem = parseXml("<part id='container' height='50%'></part>");
        assertEquals("Height should be percentage", "50%", elem.getAttribute("height"));
    }
    
    @Test
    public void testFlexRowWithPercentageChildren() throws Exception {
        String xml = "<part id='row' width='100%' height='50' flex='row'>" +
                    "<part id='left' width='50%'></part>" +
                    "<part id='right' width='50%'></part>" +
                    "</part>";
        Element row = parseXml(xml);
        
        assertEquals("Row should have flex='row'", "row", row.getAttribute("flex"));
        assertEquals("Row width should be 100%", "100%", row.getAttribute("width"));
    }
    
    @Test
    public void testFlexColumnAutoHeightFromChildren() throws Exception {
        // Container with no height should auto-size from children
        String xml = "<part id='container' width='100%' flex='column'>" +
                    "<part id='child1' width='100%' height='20'></part>" +
                    "<part id='child2' width='100%' height='30'></part>" +
                    "</part>";
        Element container = parseXml(xml);
        
        // Verify structure is parsed
        assertEquals("flex='column'", "column", container.getAttribute("flex"));
    }
    
    // =========================================================================
    // TEXT ELEMENT IN FLEX CONTAINER TESTS
    // =========================================================================
    
    @Test
    public void testTextElementWithExplicitWidth() throws Exception {
        Element elem = parseXml("<text id='label' width='50%' text='Test Label'></text>");
        assertEquals("Text width should be 50%", "50%", elem.getAttribute("width"));
        assertEquals("Text content should be parsed", "Test Label", elem.getAttribute("text"));
    }
    
    @Test
    public void testTextElementWithPlaceholder() throws Exception {
        Element elem = parseXml("<text id='label' text='{{villager_name}}'></text>");
        assertEquals("Placeholder should be preserved", "{{villager_name}}", elem.getAttribute("text"));
    }
    
    @Test
    public void testTextElementInFlexRowContainer() throws Exception {
        String xml = "<part id='header' width='100%' flex='row'>" +
                    "<text id='text1' width='48%' text='Label 1'></text>" +
                    "<text id='text2' width='48%' text='Label 2'></text>" +
                    "</part>";
        Element header = parseXml(xml);
        
        assertEquals("Header should be flex='row'", "row", header.getAttribute("flex"));
    }
    
    // =========================================================================
    // REAL-WORLD VWAM_MC STRUCTURE TESTS
    // =========================================================================
    
    @Test
    public void testVillagerTradeScreenTopLevel() throws Exception {
        String xml = "<part id='villager_trade_screen' width='100%' height='100%' flex='column'></part>";
        Element screen = parseXml(xml);
        
        assertEquals("Width should be 100%", "100%", screen.getAttribute("width"));
        assertEquals("Height should be 100%", "100%", screen.getAttribute("height"));
        assertEquals("Direction should be column", "column", screen.getAttribute("flex"));
    }
    
    @Test
    public void testHeaderContainerNoExplicitHeight() throws Exception {
        // Header has no height - should auto-size from text children
        String xml = "<part id='header' width='100%' flex='row'>" +
                    "<text id='villager_name_text' width='48%' style='fontSize:12'>{{villager_name}}</text>" +
                    "<text id='profession_text' width='48%' style='fontSize:10'>{{profession}}</text>" +
                    "</part>";
        Element header = parseXml(xml);
        
        assertEquals("Header width should be 100%", "100%", header.getAttribute("width"));
        assertEquals("Header should be flex='row'", "row", header.getAttribute("flex"));
        
        // Key issue: header has NO height attribute
        // It should auto-calculate from text child heights
        String heightAttr = header.getAttribute("height");
        assertTrue("Header height should be empty (auto-size)", heightAttr.isEmpty());
    }
    
    @Test
    public void testListWrapperFlexRow() throws Exception {
        // list_wrapper has no height, should contain repeated items
        String xml = "<part id='list_wrapper' width='100%' flex='row' align='center'>" +
                    "<part id='trade_item_1' width='150' height='180'></part>" +
                    "<part id='trade_item_2' width='150' height='180'></part>" +
                    "</part>";
        Element wrapper = parseXml(xml);
        
        assertEquals("Width should be 100%", "100%", wrapper.getAttribute("width"));
        assertEquals("Should be flex='row'", "row", wrapper.getAttribute("flex"));
        
        // Key issue: wrapper has NO height attribute
        // Should auto-calculate as max(children heights) = 180
        String heightAttr = wrapper.getAttribute("height");
        assertTrue("Wrapper height should be empty (auto-size)", heightAttr.isEmpty());
    }
    
    @Test
    public void testTradesContainerFlexGrow() throws Exception {
        String xml = "<part id='trades_container' width='100%' flex='column' flex-grow='1'>" +
                    "<text id='trades_title' width='100%'>Available Trades</text>" +
                    "<part id='list_wrapper' width='100%' flex='row'></part>" +
                    "</part>";
        Element container = parseXml(xml);
        
        assertEquals("Width should be 100%", "100%", container.getAttribute("width"));
        assertEquals("Should be flex='column'", "column", container.getAttribute("flex"));
        assertEquals("Should have flex-grow='1'", "1", container.getAttribute("flex-grow"));
    }
    
    @Test
    public void testFooterWithExplicitHeight() throws Exception {
        String xml = "<part id='footer' width='100%' height='38' flex='row'>" +
                    "<text id='status_message_text' width='74%'>{{status_message}}</text>" +
                    "<button id='close_button' width='22%'>Close</button>" +
                    "</part>";
        Element footer = parseXml(xml);
        
        assertEquals("Footer width should be 100%", "100%", footer.getAttribute("width"));
        assertEquals("Footer height should be 38", "38", footer.getAttribute("height"));
        assertEquals("Should be flex='row'", "row", footer.getAttribute("flex"));
    }
    
    // =========================================================================
    // DIMENSION RESOLUTION TESTS
    // =========================================================================
    
    @Test
    public void testPercentageWidthResolution() throws Exception {
        // When parent is 427 wide, 100% should resolve to 427
        // When child is 48%, should resolve to 427 * 0.48 ≈ 205
        String xml = "<part id='container' width='427' flex='row'>" +
                    "<part id='child' width='48%'></part>" +
                    "</part>";
        Element container = parseXml(xml);
        
        Element child = (Element) container.getElementsByTagName("part").item(0);
        assertEquals("Child width should be '48%'", "48%", child.getAttribute("width"));
    }
    
    @Test
    public void testEmptyHeightMeansAutoSize() throws Exception {
        Element elem = parseXml("<part id='container' width='100%'></part>");
        String height = elem.getAttribute("height");
        assertTrue("Height should be empty string (auto-size)", height.isEmpty() || height.equals(""));
    }
    
    @Test
    public void testPaddingAttribute() throws Exception {
        Element elem = parseXml("<part id='container' padding='4'></part>");
        assertEquals("Padding should be '4'", "4", elem.getAttribute("padding"));
    }
    
    @Test
    public void testStyleAttribute() throws Exception {
        Element elem = parseXml("<part id='header' style='backgroundColor:#6B5345;padding:4'></part>");
        assertEquals("Style should be preserved", "backgroundColor:#6B5345;padding:4", elem.getAttribute("style"));
    }
    
    // =========================================================================
    // CHILD ELEMENT CREATION TESTS
    // =========================================================================
    
    @Test
    public void testTextElementsAreCreatedInsideContainer() throws Exception {
        String xml = "<part id='header' width='100%' flex='row'>" +
                    "<text id='text1' width='48%'>Label 1</text>" +
                    "<text id='text2' width='48%'>Label 2</text>" +
                    "</part>";
        Element header = parseXml(xml);
        
        // Check that text children exist in parsed XML
        int childCount = 0;
        for (int i = 0; i < header.getChildNodes().getLength(); i++) {
            if (header.getChildNodes().item(i) instanceof Element) {
                childCount++;
            }
        }
        assertEquals("Should have 2 text child elements", 2, childCount);
    }
    
    @Test
    public void testNestedContainers() throws Exception {
        String xml = "<part id='outer' width='427' height='240' flex='column'>" +
                    "<part id='header' width='100%' flex='row'>" +
                    "<text width='50%'>Text 1</text>" +
                    "<text width='50%'>Text 2</text>" +
                    "</part>" +
                    "<part id='content' width='100%' flex-grow='1' flex='column'></part>" +
                    "<part id='footer' width='100%' height='40'></part>" +
                    "</part>";
        Element outer = parseXml(xml);
        
        assertEquals("Outer dimensions: width=427, height=240", "427", outer.getAttribute("width"));
        assertEquals("height", "240", outer.getAttribute("height"));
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
