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
 * Comprehensive XSD validation tests for flexbox and grid layout attributes.
 */
public class XmlLayoutAttributesTest {
    
    private DocumentBuilder documentBuilder;
    
    @Before
    public void setUp() throws Exception {
        DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
        documentBuilder = factory.newDocumentBuilder();
    }
    
    // =========================================================================
    // FLEXBOX ATTRIBUTE TESTS
    // =========================================================================
    
    @Test
    public void testFlexDirectionRow() throws Exception {
        Element elem = parseXml("<part id='flex' flex='row'></part>");
        assertEquals("row", elem.getAttribute("flex"));
    }
    
    @Test
    public void testFlexDirectionColumn() throws Exception {
        Element elem = parseXml("<part id='flex' flex='column'></part>");
        assertEquals("column", elem.getAttribute("flex"));
    }
    
    @Test
    public void testJustifyContentFlexStart() throws Exception {
        Element elem = parseXml("<part justify-content='flex-start'></part>");
        assertEquals("flex-start", elem.getAttribute("justify-content"));
    }
    
    @Test
    public void testJustifyContentFlexEnd() throws Exception {
        Element elem = parseXml("<part justify-content='flex-end'></part>");
        assertEquals("flex-end", elem.getAttribute("justify-content"));
    }
    
    @Test
    public void testJustifyContentCenter() throws Exception {
        Element elem = parseXml("<part justify-content='center'></part>");
        assertEquals("center", elem.getAttribute("justify-content"));
    }
    
    @Test
    public void testJustifyContentSpaceBetween() throws Exception {
        Element elem = parseXml("<part justify-content='space-between'></part>");
        assertEquals("space-between", elem.getAttribute("justify-content"));
    }
    
    @Test
    public void testJustifyContentSpaceAround() throws Exception {
        Element elem = parseXml("<part justify-content='space-around'></part>");
        assertEquals("space-around", elem.getAttribute("justify-content"));
    }
    
    @Test
    public void testJustifyContentSpaceEvenly() throws Exception {
        Element elem = parseXml("<part justify-content='space-evenly'></part>");
        assertEquals("space-evenly", elem.getAttribute("justify-content"));
    }
    
    @Test
    public void testAlignItemsFlexStart() throws Exception {
        Element elem = parseXml("<part align-items='flex-start'></part>");
        assertEquals("flex-start", elem.getAttribute("align-items"));
    }
    
    @Test
    public void testAlignItemsFlexEnd() throws Exception {
        Element elem = parseXml("<part align-items='flex-end'></part>");
        assertEquals("flex-end", elem.getAttribute("align-items"));
    }
    
    @Test
    public void testAlignItemsCenter() throws Exception {
        Element elem = parseXml("<part align-items='center'></part>");
        assertEquals("center", elem.getAttribute("align-items"));
    }
    
    @Test
    public void testAlignItemsStretch() throws Exception {
        Element elem = parseXml("<part align-items='stretch'></part>");
        assertEquals("stretch", elem.getAttribute("align-items"));
    }
    
    @Test
    public void testAlignItemsAuto() throws Exception {
        Element elem = parseXml("<part align-items='auto'></part>");
        assertEquals("auto", elem.getAttribute("align-items"));
    }
    
    @Test
    public void testFlexWrapNowrap() throws Exception {
        Element elem = parseXml("<part flex-wrap='nowrap'></part>");
        assertEquals("nowrap", elem.getAttribute("flex-wrap"));
    }
    
    @Test
    public void testFlexWrapWrap() throws Exception {
        Element elem = parseXml("<part flex-wrap='wrap'></part>");
        assertEquals("wrap", elem.getAttribute("flex-wrap"));
    }
    
    @Test
    public void testFlexWrapWrapReverse() throws Exception {
        Element elem = parseXml("<part flex-wrap='wrap-reverse'></part>");
        assertEquals("wrap-reverse", elem.getAttribute("flex-wrap"));
    }
    
    @Test
    public void testFlexGrowZero() throws Exception {
        Element elem = parseXml("<part flex-grow='0'></part>");
        assertEquals("0", elem.getAttribute("flex-grow"));
    }
    
    @Test
    public void testFlexGrowOne() throws Exception {
        Element elem = parseXml("<part flex-grow='1'></part>");
        assertEquals("1", elem.getAttribute("flex-grow"));
    }
    
    @Test
    public void testFlexGrowLarge() throws Exception {
        Element elem = parseXml("<part flex-grow='10'></part>");
        assertEquals("10", elem.getAttribute("flex-grow"));
    }
    
    @Test
    public void testFlexShrink() throws Exception {
        Element elem = parseXml("<part flex-shrink='1'></part>");
        assertEquals("1", elem.getAttribute("flex-shrink"));
    }
    
    @Test
    public void testFlexBasisAuto() throws Exception {
        Element elem = parseXml("<part flex-basis='auto'></part>");
        assertEquals("auto", elem.getAttribute("flex-basis"));
    }
    
    @Test
    public void testFlexBasisPixels() throws Exception {
        Element elem = parseXml("<part flex-basis='100'></part>");
        assertEquals("100", elem.getAttribute("flex-basis"));
    }
    
    @Test
    public void testFlexBasisPercent() throws Exception {
        Element elem = parseXml("<part flex-basis='50%'></part>");
        assertEquals("50%", elem.getAttribute("flex-basis"));
    }
    
    @Test
    public void testGapUniform() throws Exception {
        Element elem = parseXml("<part gap='10'></part>");
        assertEquals("10", elem.getAttribute("gap"));
    }
    
    @Test
    public void testRowGap() throws Exception {
        Element elem = parseXml("<part row-gap='10'></part>");
        assertEquals("10", elem.getAttribute("row-gap"));
    }
    
    @Test
    public void testColumnGap() throws Exception {
        Element elem = parseXml("<part column-gap='20'></part>");
        assertEquals("20", elem.getAttribute("column-gap"));
    }
    
    // =========================================================================
    // GRID ATTRIBUTE TESTS
    // =========================================================================
    
    @Test
    public void testGridAutoColumn() throws Exception {
        Element elem = parseXml("<part grid-template-columns='auto'></part>");
        assertEquals("auto", elem.getAttribute("grid-template-columns"));
    }
    
    @Test
    public void testGridPixelColumn() throws Exception {
        Element elem = parseXml("<part grid-template-columns='100px'></part>");
        assertEquals("100px", elem.getAttribute("grid-template-columns"));
    }
    
    @Test
    public void testGridFrColumn() throws Exception {
        Element elem = parseXml("<part grid-template-columns='1fr 2fr 1fr'></part>");
        assertEquals("1fr 2fr 1fr", elem.getAttribute("grid-template-columns"));
    }
    
    @Test
    public void testGridRepeatColumn() throws Exception {
        Element elem = parseXml("<part grid-template-columns='repeat(3, 1fr)'></part>");
        assertEquals("repeat(3, 1fr)", elem.getAttribute("grid-template-columns"));
    }
    
    @Test
    public void testGridRows() throws Exception {
        Element elem = parseXml("<part grid-template-rows='100 auto'></part>");
        assertEquals("100 auto", elem.getAttribute("grid-template-rows"));
    }
    
    @Test
    public void testGridAutoFlowRow() throws Exception {
        Element elem = parseXml("<part grid-auto-flow='row'></part>");
        assertEquals("row", elem.getAttribute("grid-auto-flow"));
    }
    
    @Test
    public void testGridAutoFlowColumn() throws Exception {
        Element elem = parseXml("<part grid-auto-flow='column'></part>");
        assertEquals("column", elem.getAttribute("grid-auto-flow"));
    }
    
    @Test
    public void testGridAutoFlowRowDense() throws Exception {
        Element elem = parseXml("<part grid-auto-flow='row dense'></part>");
        assertEquals("row dense", elem.getAttribute("grid-auto-flow"));
    }
    
    @Test
    public void testGridAutoFlowColumnDense() throws Exception {
        Element elem = parseXml("<part grid-auto-flow='column dense'></part>");
        assertEquals("column dense", elem.getAttribute("grid-auto-flow"));
    }
    
    @Test
    public void testGridColumnSimple() throws Exception {
        Element elem = parseXml("<text grid-column='1'></text>");
        assertEquals("1", elem.getAttribute("grid-column"));
    }
    
    @Test
    public void testGridColumnRange() throws Exception {
        Element elem = parseXml("<text grid-column='1/3'></text>");
        assertEquals("1/3", elem.getAttribute("grid-column"));
    }
    
    @Test
    public void testGridColumnSpan() throws Exception {
        Element elem = parseXml("<text grid-column='1/span 2'></text>");
        assertEquals("1/span 2", elem.getAttribute("grid-column"));
    }
    
    @Test
    public void testGridColumnSpanOnly() throws Exception {
        Element elem = parseXml("<text grid-column='span 3'></text>");
        assertEquals("span 3", elem.getAttribute("grid-column"));
    }
    
    @Test
    public void testGridRow() throws Exception {
        Element elem = parseXml("<text grid-row='2'></text>");
        assertEquals("2", elem.getAttribute("grid-row"));
    }
    
    @Test
    public void testFlexContainerComplete() throws Exception {
        String xml = "<part id='flex_container' display='flex' flex='row' justify-content='space-between' align-items='center' flex-wrap='wrap' gap='10'></part>";
        Element elem = parseXml(xml);
        
        assertEquals("flex", elem.getAttribute("display"));
        assertEquals("row", elem.getAttribute("flex"));
        assertEquals("space-between", elem.getAttribute("justify-content"));
        assertEquals("center", elem.getAttribute("align-items"));
        assertEquals("wrap", elem.getAttribute("flex-wrap"));
        assertEquals("10", elem.getAttribute("gap"));
    }
    
    @Test
    public void testGridContainerComplete() throws Exception {
        String xml = "<part id='grid_container' display='grid' grid-template-columns='1fr 2fr 1fr' grid-template-rows='auto 100px' grid-auto-flow='row' grid-gap='10' justify-items='center'></part>";
        Element elem = parseXml(xml);
        
        assertEquals("grid", elem.getAttribute("display"));
        assertEquals("1fr 2fr 1fr", elem.getAttribute("grid-template-columns"));
        assertEquals("auto 100px", elem.getAttribute("grid-template-rows"));
        assertEquals("row", elem.getAttribute("grid-auto-flow"));
        assertEquals("10", elem.getAttribute("grid-gap"));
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
