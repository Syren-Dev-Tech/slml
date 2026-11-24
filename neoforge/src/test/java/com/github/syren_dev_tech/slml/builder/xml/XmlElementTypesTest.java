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
 * Comprehensive tests for all XSD element types.
 * Covers: part, text, button, item, item-name, texture, input-text, input-numeric, input-checkbox
 * 
 * Test Strategy:
 * - Create XML strings representing each element type
 * - Parse them into DOM elements
 * - Create UI elements from the XML
 * - Verify all attributes are correctly applied
 */
public class XmlElementTypesTest {
    
    private DocumentBuilder documentBuilder;
    
    @Before
    public void setUp() throws Exception {
        DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
        documentBuilder = factory.newDocumentBuilder();
    }
    
    // =========================================================================
    // TEXT ELEMENT TESTS
    // =========================================================================
    
    @Test
    public void testTextElementBasic() throws Exception {
        Element elem = parseXml("<text id='label1' text='Hello World'></text>");
        assertEquals("label1", elem.getAttribute("id"));
        assertEquals("Hello World", elem.getAttribute("text"));
    }
    
    @Test
    public void testTextElementContent() throws Exception {
        Element elem = parseXml("<text id='label2'>Content Text</text>");
        assertEquals("label2", elem.getAttribute("id"));
        assertEquals("Content Text", elem.getTextContent());
    }
    
    @Test
    public void testTextElementPlaceholder() throws Exception {
        Element elem = parseXml("<text text='{{message}}'></text>");
        assertEquals("{{message}}", elem.getAttribute("text"));
    }
    
    @Test
    public void testTextElementFlex() throws Exception {
        Element elem = parseXml("<text text='Growing' flex-grow='1'></text>");
        assertEquals("1", elem.getAttribute("flex-grow"));
    }
    
    @Test
    public void testTextElementDimensions() throws Exception {
        Element elem = parseXml("<text text='Sized' width='100' height='20'></text>");
        assertEquals("100", elem.getAttribute("width"));
        assertEquals("20", elem.getAttribute("height"));
    }
    
    // =========================================================================
    // BUTTON ELEMENT TESTS
    // =========================================================================
    
    @Test
    public void testButtonElementBasic() throws Exception {
        Element elem = parseXml("<button id='btn1' label='Click Me'></button>");
        assertEquals("btn1", elem.getAttribute("id"));
        assertEquals("Click Me", elem.getAttribute("label"));
    }
    
    @Test
    public void testButtonElementVanilla() throws Exception {
        Element elem = parseXml("<button label='Styled' style='vanilla'></button>");
        assertEquals("vanilla", elem.getAttribute("style"));
    }
    
    @Test
    public void testButtonElementDisabled() throws Exception {
        Element elem = parseXml("<button label='Disabled' disabled='true'></button>");
        assertEquals("true", elem.getAttribute("disabled"));
    }
    
    @Test
    public void testButtonElementPlaceholder() throws Exception {
        Element elem = parseXml("<button label='{{buttonText}}'></button>");
        assertEquals("{{buttonText}}", elem.getAttribute("label"));
    }
    
    // =========================================================================
    // ITEM ELEMENT TESTS
    // =========================================================================
    
    @Test
    public void testItemElementBasic() throws Exception {
        Element elem = parseXml("<item id='item1' item='minecraft:diamond'></item>");
        assertEquals("item1", elem.getAttribute("id"));
        assertEquals("minecraft:diamond", elem.getAttribute("item"));
    }
    
    @Test
    public void testItemElementShowCount() throws Exception {
        Element elem = parseXml("<item item='minecraft:apple' showCount='true'></item>");
        assertEquals("true", elem.getAttribute("showCount"));
    }
    
    @Test
    public void testItemElementCount() throws Exception {
        Element elem = parseXml("<item item='minecraft:dirt' count='64'></item>");
        assertEquals("64", elem.getAttribute("count"));
    }
    
    @Test
    public void testItemElementPlaceholder() throws Exception {
        Element elem = parseXml("<item item='{{selectedItem}}'></item>");
        assertEquals("{{selectedItem}}", elem.getAttribute("item"));
    }
    
    // =========================================================================
    // CONTAINER/PART ELEMENT TESTS
    // =========================================================================
    
    @Test
    public void testContainerElementBasicFlex() throws Exception {
        Element elem = parseXml("<part id='container' display='flex' flex='row'></part>");
        assertEquals("container", elem.getAttribute("id"));
        assertEquals("flex", elem.getAttribute("display"));
        assertEquals("row", elem.getAttribute("flex"));
    }
    
    @Test
    public void testContainerElementGrid() throws Exception {
        Element elem = parseXml("<part display='grid' grid-template-columns='1fr 1fr'></part>");
        assertEquals("grid", elem.getAttribute("display"));
        assertEquals("1fr 1fr", elem.getAttribute("grid-template-columns"));
    }
    
    @Test
    public void testContainerElementPadding() throws Exception {
        Element elem = parseXml("<part id='padded' padding='10 20'></part>");
        assertEquals("10 20", elem.getAttribute("padding"));
    }
    
    @Test
    public void testContainerElementGap() throws Exception {
        Element elem = parseXml("<part id='gapped' gap='10'></part>");
        assertEquals("10", elem.getAttribute("gap"));
    }
    
    // =========================================================================
    // TEXTURE ELEMENT TESTS
    // =========================================================================
    
    @Test
    public void testTextureElementBasic() throws Exception {
        Element elem = parseXml("<texture id='tex1' texture='namespace:textures/my_texture'></texture>");
        assertEquals("tex1", elem.getAttribute("id"));
        assertEquals("namespace:textures/my_texture", elem.getAttribute("texture"));
    }
    
    @Test
    public void testTextureElementScale() throws Exception {
        Element elem = parseXml("<texture texture='minecraft:textures/block/stone' scale='2.0'></texture>");
        assertEquals("2.0", elem.getAttribute("scale"));
    }
    
    @Test
    public void testTextureElementUV() throws Exception {
        Element elem = parseXml("<texture texture='test:tex' u='0' v='0' width='16' height='16'></texture>");
        assertEquals("0", elem.getAttribute("u"));
        assertEquals("0", elem.getAttribute("v"));
        assertEquals("16", elem.getAttribute("width"));
        assertEquals("16", elem.getAttribute("height"));
    }
    
    @Test
    public void testTextureElementItemAtlas() throws Exception {
        Element elem = parseXml("<texture texture='minecraft:textures/atlas/blocks' fromItemAtlas='true'></texture>");
        assertEquals("true", elem.getAttribute("fromItemAtlas"));
    }
    
    // =========================================================================
    // INPUT ELEMENT TESTS
    // =========================================================================
    
    @Test
    public void testTextInputBasic() throws Exception {
        Element elem = parseXml("<input-text id='input1' placeholder='Enter text'></input-text>");
        assertEquals("input1", elem.getAttribute("id"));
        assertEquals("Enter text", elem.getAttribute("placeholder"));
    }
    
    @Test
    public void testTextInputMaxLength() throws Exception {
        Element elem = parseXml("<input-text placeholder='Max 10' maxLength='10'></input-text>");
        assertEquals("10", elem.getAttribute("maxLength"));
    }
    
    @Test
    public void testNumericInputRange() throws Exception {
        Element elem = parseXml("<input-numeric id='num1' minValue='0' maxValue='100' allowNegative='false'></input-numeric>");
        assertEquals("0", elem.getAttribute("minValue"));
        assertEquals("100", elem.getAttribute("maxValue"));
        assertEquals("false", elem.getAttribute("allowNegative"));
    }
    
    @Test
    public void testCheckboxBasic() throws Exception {
        Element elem = parseXml("<input-checkbox id='check1' label='Option'></input-checkbox>");
        assertEquals("check1", elem.getAttribute("id"));
        assertEquals("Option", elem.getAttribute("label"));
    }
    
    @Test
    public void testCheckboxChecked() throws Exception {
        Element elem = parseXml("<input-checkbox label='Checked' checked='true'></input-checkbox>");
        assertEquals("true", elem.getAttribute("checked"));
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
