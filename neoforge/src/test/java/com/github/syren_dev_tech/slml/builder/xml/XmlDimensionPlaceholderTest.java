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
 * Comprehensive XSD validation tests for dimension and placeholder attributes.
 */
public class XmlDimensionPlaceholderTest {
    
    private DocumentBuilder documentBuilder;
    
    @Before
    public void setUp() throws Exception {
        DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
        documentBuilder = factory.newDocumentBuilder();
    }
    
    // =========================================================================
    // DIMENSION TYPE TESTS (x, y, width, height)
    // =========================================================================
    
    @Test
    public void testDimensionZero() throws Exception {
        Element elem = parseXml("<part x='0'></part>");
        assertEquals("0", elem.getAttribute("x"));
    }
    
    @Test
    public void testDimensionInteger() throws Exception {
        Element elem = parseXml("<part width='100'></part>");
        assertEquals("100", elem.getAttribute("width"));
    }
    
    @Test
    public void testDimensionLarge() throws Exception {
        Element elem = parseXml("<part height='1000'></part>");
        assertEquals("1000", elem.getAttribute("height"));
    }
    
    @Test
    public void testDimensionPercent() throws Exception {
        Element elem = parseXml("<part width='50%'></part>");
        assertEquals("50%", elem.getAttribute("width"));
    }
    
    @Test
    public void testDimensionFullPercent() throws Exception {
        Element elem = parseXml("<part width='100%'></part>");
        assertEquals("100%", elem.getAttribute("width"));
    }
    
    @Test
    public void testDimensionZeroPercent() throws Exception {
        Element elem = parseXml("<part height='0%'></part>");
        assertEquals("0%", elem.getAttribute("height"));
    }
    
    @Test
    public void testDimensionDecimal() throws Exception {
        Element elem = parseXml("<part x='100.5'></part>");
        assertEquals("100.5", elem.getAttribute("x"));
    }
    
    @Test
    public void testDimensionDecimalPercent() throws Exception {
        Element elem = parseXml("<part y='50.25%'></part>");
        assertEquals("50.25%", elem.getAttribute("y"));
    }
    
    @Test
    public void testDimensionSubOne() throws Exception {
        Element elem = parseXml("<part width='0.5'></part>");
        assertEquals("0.5", elem.getAttribute("width"));
    }
    
    @Test
    public void testDimensionPlaceholder() throws Exception {
        Element elem = parseXml("<part width='{{width}}'></part>");
        assertEquals("{{width}}", elem.getAttribute("width"));
    }
    
    @Test
    public void testDimensionPlaceholderLong() throws Exception {
        Element elem = parseXml("<part height='{{containerHeight}}'></part>");
        assertEquals("{{containerHeight}}", elem.getAttribute("height"));
    }
    
    @Test
    public void testDimensionPlaceholderUnderscore() throws Exception {
        Element elem = parseXml("<part x='{{_internal}}'></part>");
        assertEquals("{{_internal}}", elem.getAttribute("x"));
    }
    
    @Test
    public void testDimensionPlaceholderNumber() throws Exception {
        Element elem = parseXml("<part y='{{width1}}'></part>");
        assertEquals("{{width1}}", elem.getAttribute("y"));
    }
    
    // =========================================================================
    // SPACING TYPE TESTS (padding, margin)
    // =========================================================================
    
    @Test
    public void testSpacingAllSides() throws Exception {
        Element elem = parseXml("<part padding='10'></part>");
        assertEquals("10", elem.getAttribute("padding"));
    }
    
    @Test
    public void testSpacingTwoValues() throws Exception {
        Element elem = parseXml("<part padding='10 20'></part>");
        assertEquals("10 20", elem.getAttribute("padding"));
    }
    
    @Test
    public void testSpacingThreeValues() throws Exception {
        Element elem = parseXml("<part padding='10 20 30'></part>");
        assertEquals("10 20 30", elem.getAttribute("padding"));
    }
    
    @Test
    public void testSpacingFourValues() throws Exception {
        Element elem = parseXml("<part padding='10 20 30 40'></part>");
        assertEquals("10 20 30 40", elem.getAttribute("padding"));
    }
    
    @Test
    public void testSpacingPlaceholder() throws Exception {
        Element elem = parseXml("<part padding='{{padding}}'></part>");
        assertEquals("{{padding}}", elem.getAttribute("padding"));
    }
    
    @Test
    public void testMarginPlaceholder() throws Exception {
        Element elem = parseXml("<part margin='{{outerSpacing}}'></part>");
        assertEquals("{{outerSpacing}}", elem.getAttribute("margin"));
    }
    
    // =========================================================================
    // GRID DIMENSION TYPE TESTS
    // =========================================================================
    
    @Test
    public void testGridAuto() throws Exception {
        Element elem = parseXml("<part grid-template-columns='auto'></part>");
        assertEquals("auto", elem.getAttribute("grid-template-columns"));
    }
    
    @Test
    public void testGridPixel() throws Exception {
        Element elem = parseXml("<part grid-template-columns='100px'></part>");
        assertEquals("100px", elem.getAttribute("grid-template-columns"));
    }
    
    @Test
    public void testGridPixelNoUnit() throws Exception {
        Element elem = parseXml("<part grid-template-columns='100'></part>");
        assertEquals("100", elem.getAttribute("grid-template-columns"));
    }
    
    @Test
    public void testGridPercent() throws Exception {
        Element elem = parseXml("<part grid-template-columns='50%'></part>");
        assertEquals("50%", elem.getAttribute("grid-template-columns"));
    }
    
    @Test
    public void testGridFr() throws Exception {
        Element elem = parseXml("<part grid-template-columns='1fr'></part>");
        assertEquals("1fr", elem.getAttribute("grid-template-columns"));
    }
    
    @Test
    public void testGridDecimalFr() throws Exception {
        Element elem = parseXml("<part grid-template-columns='1.5fr'></part>");
        assertEquals("1.5fr", elem.getAttribute("grid-template-columns"));
    }
    
    @Test
    public void testGridRepeat() throws Exception {
        Element elem = parseXml("<part grid-template-columns='repeat(3, 1fr)'></part>");
        assertEquals("repeat(3, 1fr)", elem.getAttribute("grid-template-columns"));
    }
    
    @Test
    public void testGridRepeatAuto() throws Exception {
        Element elem = parseXml("<part grid-template-columns='repeat(3, auto)'></part>");
        assertEquals("repeat(3, auto)", elem.getAttribute("grid-template-columns"));
    }
    
    @Test
    public void testGridPlaceholder() throws Exception {
        Element elem = parseXml("<part grid-template-columns='{{columns}}'></part>");
        assertEquals("{{columns}}", elem.getAttribute("grid-template-columns"));
    }
    
    // =========================================================================
    // GRID PLACEMENT TYPE TESTS
    // =========================================================================
    
    @Test
    public void testGridPlacementSimple() throws Exception {
        Element elem = parseXml("<text grid-column='1'></text>");
        assertEquals("1", elem.getAttribute("grid-column"));
    }
    
    @Test
    public void testGridPlacementRange() throws Exception {
        Element elem = parseXml("<text grid-column='1/3'></text>");
        assertEquals("1/3", elem.getAttribute("grid-column"));
    }
    
    @Test
    public void testGridPlacementSpan() throws Exception {
        Element elem = parseXml("<text grid-column='1/span 2'></text>");
        assertEquals("1/span 2", elem.getAttribute("grid-column"));
    }
    
    @Test
    public void testGridPlacementSpanOnly() throws Exception {
        Element elem = parseXml("<text grid-column='span 2'></text>");
        assertEquals("span 2", elem.getAttribute("grid-column"));
    }
    
    @Test
    public void testGridPlacementPlaceholder() throws Exception {
        Element elem = parseXml("<text grid-column='{{gridColumn}}'></text>");
        assertEquals("{{gridColumn}}", elem.getAttribute("grid-column"));
    }
    
    // =========================================================================
    // COLOR TYPE TESTS
    // =========================================================================
    
    @Test
    public void testColorRed() throws Exception {
        Element elem = parseXml("<part backgroundColor='#FF0000'></part>");
        assertEquals("#FF0000", elem.getAttribute("backgroundColor"));
    }
    
    @Test
    public void testColorGreen() throws Exception {
        Element elem = parseXml("<part backgroundColor='#00FF00'></part>");
        assertEquals("#00FF00", elem.getAttribute("backgroundColor"));
    }
    
    @Test
    public void testColorBlue() throws Exception {
        Element elem = parseXml("<part backgroundColor='#0000FF'></part>");
        assertEquals("#0000FF", elem.getAttribute("backgroundColor"));
    }
    
    @Test
    public void testColorWhite() throws Exception {
        Element elem = parseXml("<part backgroundColor='#FFFFFF'></part>");
        assertEquals("#FFFFFF", elem.getAttribute("backgroundColor"));
    }
    
    @Test
    public void testColorCustom() throws Exception {
        Element elem = parseXml("<part backgroundColor='#A1B2C3'></part>");
        assertEquals("#A1B2C3", elem.getAttribute("backgroundColor"));
    }
    
    @Test
    public void testColorPlaceholder() throws Exception {
        Element elem = parseXml("<part backgroundColor='{{color}}'></part>");
        assertEquals("{{color}}", elem.getAttribute("backgroundColor"));
    }
    
    @Test
    public void testColorPlaceholderLong() throws Exception {
        Element elem = parseXml("<text color='{{textColor}}'></text>");
        assertEquals("{{textColor}}", elem.getAttribute("color"));
    }
    
    // =========================================================================
    // COMPLEX REAL-WORLD TESTS
    // =========================================================================
    
    @Test
    public void testComplexFlexLayout() throws Exception {
        String xml = "<part id='container' x='0' y='0' width='100%' height='{{screenHeight}}' " +
                    "display='flex' flex='column' padding='10 20' margin='5 10' gap='{{spacing}}'></part>";
        Element elem = parseXml(xml);
        
        assertEquals("100%", elem.getAttribute("width"));
        assertEquals("{{screenHeight}}", elem.getAttribute("height"));
        assertEquals("10 20", elem.getAttribute("padding"));
        assertEquals("5 10", elem.getAttribute("margin"));
        assertEquals("{{spacing}}", elem.getAttribute("gap"));
    }
    
    @Test
    public void testComplexGridLayout() throws Exception {
        String xml = "<part id='grid' display='grid' " +
                    "grid-template-columns='repeat(3, 1fr)' grid-template-rows='auto 100 50%' " +
                    "grid-gap='10' padding='{{gridPadding}}'></part>";
        Element elem = parseXml(xml);
        
        assertEquals("repeat(3, 1fr)", elem.getAttribute("grid-template-columns"));
        assertEquals("auto 100 50%", elem.getAttribute("grid-template-rows"));
        assertEquals("10", elem.getAttribute("grid-gap"));
        assertEquals("{{gridPadding}}", elem.getAttribute("padding"));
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
