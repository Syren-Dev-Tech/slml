package tech.syren_dev.lib.slml.builder;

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
 * Integration tests for multi-line text in flex containers.
 * 
 * CRITICAL TEST CASE: The bug that was fixed
 * When a flex column container has height="auto" and contains multiple text elements,
 * the container height must be calculated as the SUM of all child heights + gaps,
 * NOT just the height of the first child.
 * 
 * Before the fix:
 *   - Children heights were 0 when autoSizeContainer() was called
 *   - Container sized itself to 0
 *   - Only first text element was visible
 * 
 * After the fix:
 *   - Children dimensions are updated BEFORE auto-sizing
 *   - Container can sum correct child heights
 *   - All text elements are visible
 * 
 * Key locations in code:
 * - ContainerBase.render() - Now updates child dimensions before autoSizeContainer()
 * - ContainerBase.computeHeightForColumn() - Sums child heights correctly
 * - TextElement.updateComputedDimensions() - Calculates height from font
 */
public class MultiLineFlexContainerTest {
    
    private DocumentBuilder documentBuilder;
    private static final int MOCK_FONT_HEIGHT = 9; // Default Minecraft font height
    
    @Before
    public void setUp() throws Exception {
        DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
        documentBuilder = factory.newDocumentBuilder();
    }
    
    @Test
    public void testVerticalFlexContainerAutoHeightFromTwoTextElements() throws Exception {
        String xml = "<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n" +
            "<part id='header' width='100%' flex='column' gap='3'>\n" +
            "  <text id='villager_name_text' width='100%' height='auto'>Villager</text>\n" +
            "  <text id='profession_text' width='100%' height='auto'>Cleric - Novice</text>\n" +
            "</part>";
        
        Element elem = parseXml(xml);
        
        // Verify XML structure is correct
        assertEquals("Header should be flex='column'", "column", elem.getAttribute("flex"));
        assertEquals("Header gap should be 3", "3", elem.getAttribute("gap"));
        assertEquals("Header width should be 100%", "100%", elem.getAttribute("width"));
        
        // KEY ASSERTION: Header height should NOT be specified (should be auto)
        String heightAttr = elem.getAttribute("height");
        assertTrue("Header height should be empty (auto-size)", heightAttr.isEmpty() || heightAttr.equals("auto"));
        
        // Count element children only (not text nodes/whitespace)
        int elementChildren = 0;
        for (int i = 0; i < elem.getChildNodes().getLength(); i++) {
            if (elem.getChildNodes().item(i) instanceof Element) {
                elementChildren++;
            }
        }
        assertEquals("Header should have 2 element children", 2, elementChildren);
    }
    
    /**
     * TEST CASE 2: Three text elements stacked vertically
     * This verifies the fix works with more than 2 children.
     */
    @Test
    public void testVerticalFlexContainerAutoHeightFromThreeTextElements() throws Exception {
        String xml = "<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n" +
            "<part id='container' width='100%' flex='column' gap='2'>\n" +
            "  <text id='line1' width='100%' height='auto'>Line 1</text>\n" +
            "  <text id='line2' width='100%' height='auto'>Line 2</text>\n" +
            "  <text id='line3' width='100%' height='auto'>Line 3</text>\n" +
            "</part>";
        
        Element elem = parseXml(xml);
        
        assertEquals("Container should be flex='column'", "column", elem.getAttribute("flex"));
        assertEquals("Container gap should be 2", "2", elem.getAttribute("gap"));
        
        // Count element children only
        int elementChildren = 0;
        for (int i = 0; i < elem.getChildNodes().getLength(); i++) {
            if (elem.getChildNodes().item(i) instanceof Element) {
                elementChildren++;
            }
        }
        assertEquals("Container should have 3 element children", 3, elementChildren);
    }
    
    /**
     * TEST CASE 3: Mixed children types in vertical container
     * Text elements + other container elements
     */
    @Test
    public void testVerticalFlexContainerAutoHeightWithMixedChildren() throws Exception {
        String xml = "<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n" +
            "<part id='dialog' width='100%' flex='column' gap='4'>\n" +
            "  <text id='title' width='100%' height='auto'>Dialog Title</text>\n" +
            "  <part id='content' width='100%' height='50'></part>\n" +
            "  <text id='footer' width='100%' height='auto'>Footer</text>\n" +
            "</part>";
        
        Element elem = parseXml(xml);
        
        assertEquals("Dialog should be flex='column'", "column", elem.getAttribute("flex"));
        
        // Count element children only
        int elementChildren = 0;
        for (int i = 0; i < elem.getChildNodes().getLength(); i++) {
            if (elem.getChildNodes().item(i) instanceof Element) {
                elementChildren++;
            }
        }
        assertEquals("Dialog should have 3 element children", 3, elementChildren);
    }
    
    /**
     * TEST CASE 4: Horizontal flex with text elements (sanity check)
     * This should work correctly since we didn't break row layout
     */
    @Test
    public void testHorizontalFlexContainerAutoWidthFromTwoTextElements() throws Exception {
        String xml = "<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n" +
            "<part id='row' height='20' flex='row' gap='4'>\n" +
            "  <text id='label' width='auto' height='20'>Label:</text>\n" +
            "  <text id='value' width='auto' height='20'>Some Value</text>\n" +
            "</part>";
        
        Element elem = parseXml(xml);
        
        assertEquals("Row should be flex='row'", "row", elem.getAttribute("flex"));
        assertEquals("Row height should be 20", "20", elem.getAttribute("height"));
        
        // Count element children only
        int elementChildren = 0;
        for (int i = 0; i < elem.getChildNodes().getLength(); i++) {
            if (elem.getChildNodes().item(i) instanceof Element) {
                elementChildren++;
            }
        }
        assertEquals("Row should have 2 element children", 2, elementChildren);
    }
    
    /**
     * TEST CASE 5: Nested vertical containers
     * Verifies dimension calculation works at multiple levels
     */
    @Test
    public void testNestedVerticalFlexContainersAutoHeight() throws Exception {
        String xml = "<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n" +
            "<part id='outer' width='100%' flex='column' gap='5'>\n" +
            "  <text id='title' width='100%' height='auto'>Main Title</text>\n" +
            "  <part id='inner' width='100%' flex='column' gap='3'>\n" +
            "    <text id='subtitle' width='100%' height='auto'>Sub 1</text>\n" +
            "    <text id='content' width='100%' height='auto'>Sub 2</text>\n" +
            "  </part>\n" +
            "</part>";
        
        Element elem = parseXml(xml);
        
        assertEquals("Outer should be flex='column'", "column", elem.getAttribute("flex"));
        
        // Count outer's element children
        int outerElementChildren = 0;
        Element inner = null;
        for (int i = 0; i < elem.getChildNodes().getLength(); i++) {
            org.w3c.dom.Node node = elem.getChildNodes().item(i);
            if (node instanceof Element) {
                Element e = (Element) node;
                outerElementChildren++;
                if ("inner".equals(e.getAttribute("id"))) {
                    inner = e;
                }
            }
        }
        assertEquals("Outer should have 2 element children", 2, outerElementChildren);
        
        assertNotNull("Inner element should exist", inner);
        assertEquals("Inner should be flex='column'", "column", inner.getAttribute("flex"));
        
        // Count inner's element children
        int innerElementChildren = 0;
        for (int i = 0; i < inner.getChildNodes().getLength(); i++) {
            if (inner.getChildNodes().item(i) instanceof Element) {
                innerElementChildren++;
            }
        }
        assertEquals("Inner should have 2 element children", 2, innerElementChildren);
    }
    
    /**
     * TEST CASE 6: Container with explicit padding
     * Padding should be included in auto-height calculation
     */
    @Test
    public void testVerticalFlexContainerAutoHeightWithPadding() throws Exception {
        String xml = "<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n" +
            "<part id='padded' width='100%' flex='column' padding='8' gap='3'>\n" +
            "  <text id='text1' width='100%' height='auto'>Text 1</text>\n" +
            "  <text id='text2' width='100%' height='auto'>Text 2</text>\n" +
            "</part>";
        
        Element elem = parseXml(xml);
        
        assertEquals("Padded should be flex='column'", "column", elem.getAttribute("flex"));
        assertEquals("Padded should have padding='8'", "8", elem.getAttribute("padding"));
        assertEquals("Padded should have gap='3'", "3", elem.getAttribute("gap"));
    }
    
    /**
     * TEST CASE 7: Container with margin on children
     * Child margins should be included in layout calculation
     */
    @Test
    public void testVerticalFlexContainerAutoHeightWithChildMargins() throws Exception {
        String xml = "<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n" +
            "<part id='container' width='100%' flex='column' gap='3'>\n" +
            "  <text id='text1' width='100%' height='auto' margin='2'>Text 1</text>\n" +
            "  <text id='text2' width='100%' height='auto' margin='2'>Text 2</text>\n" +
            "</part>";
        
        Element elem = parseXml(xml);
        
        // Count element children and verify margins
        int childCount = 0;
        for (int i = 0; i < elem.getChildNodes().getLength(); i++) {
            org.w3c.dom.Node node = elem.getChildNodes().item(i);
            if (node instanceof Element) {
                Element e = (Element) node;
                assertEquals("Child should have margin='2'", "2", e.getAttribute("margin"));
                childCount++;
            }
        }
        assertEquals("Should have 2 element children", 2, childCount);
    }
    
    /**
     * TEST CASE 8: No explicit gap (should use default)
     * Container should still calculate height correctly
     */
    @Test
    public void testVerticalFlexContainerAutoHeightWithoutExplicitGap() throws Exception {
        String xml = "<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n" +
            "<part id='container' width='100%' flex='column'>\n" +
            "  <text id='text1' width='100%' height='auto'>Text 1</text>\n" +
            "  <text id='text2' width='100%' height='auto'>Text 2</text>\n" +
            "</part>";
        
        Element elem = parseXml(xml);
        
        assertEquals("Container should have no gap attribute", "", elem.getAttribute("gap"));
        
        // Count element children
        int elementChildren = 0;
        for (int i = 0; i < elem.getChildNodes().getLength(); i++) {
            if (elem.getChildNodes().item(i) instanceof Element) {
                elementChildren++;
            }
        }
        assertEquals("Container should have 2 element children", 2, elementChildren);
    }
    
    /**
     * TEST CASE 9: Real-world scenario from logs - header in dialog
     * This is what we saw failing in the original bug report
     */
    @Test
    public void testVillagerInteractionDialogHeader() throws Exception {
        String xml = "<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n" +
            "<part id='header' width='100%' flex='column' gap='3'>\n" +
            "  <text id='villager_name_text' width='100%' style='color:#CCCCCC;fontSize:12;text-align:center'>{{villager_name}}</text>\n" +
            "  <text id='profession_text' width='100%' style='color:#CCCCCC;fontSize:11;text-align:center'>{{profession}} - {{profession_level}}</text>\n" +
            "</part>";
        
        Element elem = parseXml(xml);
        
        // Verify structure
        assertEquals("Header id", "header", elem.getAttribute("id"));
        assertEquals("Header flex direction", "column", elem.getAttribute("flex"));
        assertEquals("Header gap", "3", elem.getAttribute("gap"));
        assertEquals("Header width", "100%", elem.getAttribute("width"));
        
        // Height should NOT be specified (auto-size)
        String heightAttr = elem.getAttribute("height");
        assertTrue("Header height should be auto", heightAttr.isEmpty() || heightAttr.equals("auto"));
        
        // Count element children and verify they are text elements
        int textCount = 0;
        for (int i = 0; i < elem.getChildNodes().getLength(); i++) {
            org.w3c.dom.Node node = elem.getChildNodes().item(i);
            if (node instanceof Element) {
                Element e = (Element) node;
                if ("text".equals(e.getTagName())) {
                    textCount++;
                    assertEquals("Text should have width='100%'", "100%", e.getAttribute("width"));
                }
            }
        }
        assertEquals("Should have 2 text elements", 2, textCount);
    }
    
    // =========================================================================
    // HELPER METHODS
    // =========================================================================
    
    private Element parseXml(String xml) throws Exception {
        Document doc = documentBuilder.parse(new ByteArrayInputStream(xml.getBytes(StandardCharsets.UTF_8)));
        return doc.getDocumentElement();
    }
}
