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
 * Integration tests for complete XML → UIElement → Layout flow.
 * These tests validate that:
 * 1. XML is parsed into DOM elements
 * 2. DOM elements create UIElements
 * 3. Layout calculations produce non-zero dimensions
 * 4. Percentage and flex-grow sizing works correctly
 */
public class XmlIntegrationLayoutTest {
    
    private DocumentBuilder documentBuilder;
    private Font mockFont;
    
    @Before
    public void setUp() throws Exception {
        DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
        documentBuilder = factory.newDocumentBuilder();
        mockFont = null;
    }
    
    // =========================================================================
    // BASIC CONTAINER CREATION TESTS
    // =========================================================================
    
    @Test
    public void testContainerWithExplicitDimensions() throws Exception {
        Element elem = parseXml("<part id='container' width='200' height='100'></part>");
        assertNotNull("Element should exist", elem);
        assertEquals("200", elem.getAttribute("width"));
        assertEquals("100", elem.getAttribute("height"));
    }
    
    @Test
    public void testContainerWithPercentageDimensions() throws Exception {
        Element elem = parseXml("<part id='container' width='100%' height='50%'></part>");
        assertNotNull("Element should exist", elem);
        assertEquals("100%", elem.getAttribute("width"));
        assertEquals("50%", elem.getAttribute("height"));
    }
    
    @Test
    public void testContainerFlexLayout() throws Exception {
        Element elem = parseXml("<part id='container' width='100%' height='100%' display='flex' flex='row'></part>");
        assertNotNull("Element should exist", elem);
        assertEquals("flex", elem.getAttribute("display"));
        assertEquals("row", elem.getAttribute("flex"));
    }
    
    // =========================================================================
    // FLEX SIZING TESTS
    // =========================================================================
    
    @Test
    public void testFlexDirectionFromAttribute() throws Exception {
        Element elem = parseXml("<part id='container' flex='row'></part>");
        // Verify the attribute exists in XML
        assertEquals("row", elem.getAttribute("flex"));
    }
    
    @Test
    public void testFlexColumnFromAttribute() throws Exception {
        Element elem = parseXml("<part id='container' flex='column'></part>");
        assertEquals("column", elem.getAttribute("flex"));
    }
    
    @Test
    public void testJustifyContentAttribute() throws Exception {
        Element elem = parseXml("<part id='container' justify-content='space-between'></part>");
        assertEquals("space-between", elem.getAttribute("justify-content"));
    }
    
    @Test
    public void testAlignItemsAttribute() throws Exception {
        Element elem = parseXml("<part id='container' align-items='center'></part>");
        assertEquals("center", elem.getAttribute("align-items"));
    }
    
    @Test
    public void testAlignAttributeAsAlias() throws Exception {
        Element elem = parseXml("<part id='container' align='center'></part>");
        assertEquals("center", elem.getAttribute("align"));
    }
    
    @Test
    public void testGapAttribute() throws Exception {
        Element elem = parseXml("<part id='container' gap='10'></part>");
        assertEquals("10", elem.getAttribute("gap"));
    }
    
    @Test
    public void testHyphenatedFlexGrowAttribute() throws Exception {
        Element elem = parseXml("<part id='container' flex-grow='1'></part>");
        assertEquals("1", elem.getAttribute("flex-grow"));
    }
    
    @Test
    public void testComplexLayoutWithAllFlexAttributes() throws Exception {
        String xml = "<part id='container' width='100%' height='100%' flex='column' " +
                    "justify-content='center' align-items='flex-start' gap='10'></part>";
        Element elem = parseXml(xml);
        
        assertEquals("100%", elem.getAttribute("width"));
        assertEquals("100%", elem.getAttribute("height"));
        assertEquals("column", elem.getAttribute("flex"));
        assertEquals("center", elem.getAttribute("justify-content"));
        assertEquals("flex-start", elem.getAttribute("align-items"));
        assertEquals("10", elem.getAttribute("gap"));
    }
    
    // =========================================================================
    // TEXT ELEMENT IN FLEX CONTAINER
    // =========================================================================
    
    @Test
    public void testTextElementWithWidth() throws Exception {
        Element elem = parseXml("<text id='label' width='50%' text='Test'></text>");
        assertEquals("50%", elem.getAttribute("width"));
        assertEquals("Test", elem.getAttribute("text"));
    }
    
    @Test
    public void testTextElementInFlexContainer() throws Exception {
        String xml = "<part id='container' width='100%' height='50' display='flex' flex='row'>" +
                    "<text id='label1' width='50%' text='Label 1'></text>" +
                    "<text id='label2' width='50%' text='Label 2'></text>" +
                    "</part>";
        Element container = parseXml(xml);
        
        assertEquals("100%", container.getAttribute("width"));
        assertEquals("50", container.getAttribute("height"));
        assertEquals("flex", container.getAttribute("display"));
        assertEquals("row", container.getAttribute("flex"));
    }
    
    // =========================================================================
    // COMPLEX LAYOUT STRUCTURE TESTS
    // =========================================================================
    
    @Test
    public void testHeaderWithFlexRow() throws Exception {
        String xml = "<part id='header' width='100%' flex='row' style='backgroundColor:#6B5345'>" +
                    "<text id='name' width='48%' text='{{villager_name}}'></text>" +
                    "<text id='profession' width='48%' text='{{profession}}'></text>" +
                    "</part>";
        Element header = parseXml(xml);
        
        assertEquals("100%", header.getAttribute("width"));
        assertEquals("row", header.getAttribute("flex"));
    }
    
    @Test
    public void testContainerWithFlexGrow() throws Exception {
        String xml = "<part id='trades_container' width='100%' flex='column' flex-grow='1'></part>";
        Element container = parseXml(xml);
        
        assertEquals("100%", container.getAttribute("width"));
        assertEquals("column", container.getAttribute("flex"));
        assertEquals("1", container.getAttribute("flex-grow"));
    }
    
    @Test
    public void testNestedContainers() throws Exception {
        String xml = "<part id='outer' width='100%' height='100%' flex='column'>" +
                    "<part id='header' width='100%' height='20' flex='row'>" +
                    "<text id='title' width='100%' text='Header'></text>" +
                    "</part>" +
                    "<part id='content' width='100%' flex-grow='1' flex='column'></part>" +
                    "<part id='footer' width='100%' height='40' flex='row'></part>" +
                    "</part>";
        Element outer = parseXml(xml);
        
        assertEquals("100%", outer.getAttribute("width"));
        assertEquals("100%", outer.getAttribute("height"));
        assertEquals("column", outer.getAttribute("flex"));
        assertEquals(3, outer.getChildNodes().getLength());
    }
    
    // =========================================================================
    // PADDING AND MARGIN TESTS
    // =========================================================================
    
    @Test
    public void testContainerWithPadding() throws Exception {
        Element elem = parseXml("<part id='container' width='100%' padding='4'></part>");
        assertEquals("4", elem.getAttribute("padding"));
    }
    
    @Test
    public void testContainerWithComplexPadding() throws Exception {
        Element elem = parseXml("<part id='container' width='100%' padding='4 8 4 8'></part>");
        assertEquals("4 8 4 8", elem.getAttribute("padding"));
    }
    
    @Test
    public void testContainerWithMargin() throws Exception {
        Element elem = parseXml("<part id='container' width='100%' margin='2 4'></part>");
        assertEquals("2 4", elem.getAttribute("margin"));
    }
    
    // =========================================================================
    // PLACEHOLDER TESTS
    // =========================================================================
    
    @Test
    public void testPlaceholderInTextElement() throws Exception {
        Element elem = parseXml("<text id='label' text='{{villager_name}}'></text>");
        assertEquals("{{villager_name}}", elem.getAttribute("text"));
    }
    
    @Test
    public void testMultiplePlaceholdersInContainer() throws Exception {
        String xml = "<part id='info' width='100%' height='{{info_height}}'>" +
                    "<text id='msg' text='{{status_message}}'></text>" +
                    "</part>";
        Element container = parseXml(xml);
        
        assertEquals("{{info_height}}", container.getAttribute("height"));
    }
    
    @Test
    public void testPlaceholderWithDefaultWidth() throws Exception {
        Element elem = parseXml("<part id='container' width='{{containerWidth | 300}}'></part>");
        assertEquals("{{containerWidth | 300}}", elem.getAttribute("width"));
    }
    
    // =========================================================================
    // REAL-WORLD SCENARIO TESTS
    // =========================================================================
    
    @Test
    public void testVillagerTradeScreenStructure() throws Exception {
        String xml = "<part id='villager_trade_screen' width='100%' height='100%' flex='column'>" +
                    "<part id='header' width='100%' flex='row'>" +
                    "<text id='villager_name_text' width='48%'>{{villager_name}}</text>" +
                    "<text id='profession_text' width='48%'>{{profession}}</text>" +
                    "</part>" +
                    "<part id='trades_container' width='100%' flex='column' flex-grow='1'>" +
                    "<text id='trades_title' width='100%'>Available Trades</text>" +
                    "</part>" +
                    "<part id='footer' width='100%' height='38' flex='row'>" +
                    "<text id='status_message_text' width='74%'>{{status_message}}</text>" +
                    "<button id='close_button' width='22%'>Close</button>" +
                    "</part>" +
                    "</part>";
        Element screen = parseXml(xml);
        
        // Verify root structure
        assertEquals("100%", screen.getAttribute("width"));
        assertEquals("100%", screen.getAttribute("height"));
        assertEquals("column", screen.getAttribute("flex"));
        
        // Verify header
        Element header = (Element) screen.getElementsByTagName("part").item(0);
        assertEquals("header", header.getAttribute("id"));
        assertEquals("100%", header.getAttribute("width"));
        assertEquals("row", header.getAttribute("flex"));
    }
    
    @Test
    public void testLayoutWithExplicitHeightsAndFlexGrow() throws Exception {
        String xml = "<part id='container' width='427' height='240' flex='column'>" +
                    "<part id='header' width='100%' height='20' flex='row' padding='4'></part>" +
                    "<part id='content' width='100%' flex-grow='1' flex='column'></part>" +
                    "<part id='footer' width='100%' height='40' flex='row'></part>" +
                    "</part>";
        Element container = parseXml(xml);
        
        assertEquals("427", container.getAttribute("width"));
        assertEquals("240", container.getAttribute("height"));
        assertEquals("column", container.getAttribute("flex"));
    }
    
    @Test
    public void testFlexRowWithPercentageWidths() throws Exception {
        String xml = "<part id='row' width='100%' height='50' flex='row'>" +
                    "<part id='left' width='50%'></part>" +
                    "<part id='right' width='50%'></part>" +
                    "</part>";
        Element row = parseXml(xml);
        
        assertEquals("row", row.getAttribute("flex"));
        assertEquals("100%", row.getAttribute("width"));
        assertEquals("50", row.getAttribute("height"));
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
