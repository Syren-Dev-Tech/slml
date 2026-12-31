package tech.syren_dev.lib.slml.builder;

import org.junit.Before;
import org.junit.Test;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import tech.syren_dev.lib.slml.elements.base.ContainerBase;
import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import java.io.ByteArrayInputStream;
import java.nio.charset.StandardCharsets;

import static org.junit.Assert.*;

/**
 * Tests that verify the auto-sizing fix for containers without explicit dimensions. This test suite verifies that elements with missing width/height attributes correctly default to \"auto\" mode instead of 0x0.
 */
public class ContainerAutoSizingTest {

    private DocumentBuilder documentBuilder;

    @Before
    public void setUp() throws Exception {
        DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
        documentBuilder = factory.newDocumentBuilder();
    }

    /**
     * Test that container without explicit height defaults to auto (not 0).
     */
    @Test
    public void testContainerWithoutHeightDefaultsToAuto() throws Exception {
        String xml = "<part id='header' width='100%' flex-direction='row'>" + "<text width='48%'>Label 1</text>" + "<text width='48%'>Label 2</text>" + "</part>";
        Element elem = parseXml(xml);

        // Parse container dimensions
        Dimension[] dims = DimensionParser.parseAllDimensionsFromXmlWithAutoDefaults(elem, 0, 0);
        Dimension width = dims[2];
        Dimension height = dims[3];

        // KEY FIX: Height should be AUTO, not absolute 0
        assertTrue("Height should be auto", height.isAuto());
        assertEquals("Width should be percentage 100%", 100f, width.getPercentageValue(), 0.01f);
    }

    /**
     * Test that container without explicit width defaults to auto (not 0).
     */
    @Test
    public void testContainerWithoutWidthDefaultsToAuto() throws Exception {
        String xml = "<part id='sidebar' height='240' flex-direction='column'></part>";
        Element elem = parseXml(xml);

        Dimension[] dims = DimensionParser.parseAllDimensionsFromXmlWithAutoDefaults(elem, 0, 0);
        Dimension width = dims[2];
        Dimension height = dims[3];

        // KEY FIX: Width should be AUTO
        assertTrue("Width should be auto", width.isAuto());
        assertEquals("Height should be absolute 240", 240, height.getAbsoluteValue());
    }

    /**
     * Test that explicit dimensions are still respected.
     */
    @Test
    public void testContainerWithExplicitDimensionsIsRespected() throws Exception {
        String xml = "<part id='fixed' width='430' height='240'></part>";
        Element elem = parseXml(xml);

        Dimension[] dims = DimensionParser.parseAllDimensionsFromXmlWithAutoDefaults(elem, 0, 0);
        Dimension width = dims[2];
        Dimension height = dims[3];

        assertEquals("Width should be 430", 430, width.getAbsoluteValue());
        assertEquals("Height should be 240", 240, height.getAbsoluteValue());
    }

    /**
     * Test percentage dimensions work correctly.
     */
    @Test
    public void testContainerWithPercentageDimensions() throws Exception {
        String xml = "<part id='full' width='100%' height='100%'></part>";
        Element elem = parseXml(xml);

        Dimension[] dims = DimensionParser.parseAllDimensionsFromXmlWithAutoDefaults(elem, 0, 0);
        Dimension width = dims[2];
        Dimension height = dims[3];

        assertTrue("Width should be percentage", width.isPercentage());
        assertTrue("Height should be percentage", height.isPercentage());
        assertEquals("Width should be 100%", 100f, width.getPercentageValue(), 0.01f);
        assertEquals("Height should be 100%", 100f, height.getPercentageValue(), 0.01f);
    }

    /**
     * Test that \"auto\" keyword in XML is preserved.
     */
    @Test
    public void testContainerWithExplicitAutoKeyword() throws Exception {
        String xml = "<part id='flex' width='auto' height='auto'></part>";
        Element elem = parseXml(xml);

        Dimension[] dims = DimensionParser.parseAllDimensionsFromXmlWithAutoDefaults(elem, 0, 0);
        Dimension width = dims[2];
        Dimension height = dims[3];

        assertTrue("Width should be auto", width.isAuto());
        assertTrue("Height should be auto", height.isAuto());
    }

    /**
     * Real-world test: VillagerTradeScreen header structure. This matches the structure that was failing in the logs.
     */
    @Test
    public void testVillagerScreenHeaderAutoSizing() throws Exception {
        // This is the exact structure from the logs that was generating warnings
        String xml = "<part id='header' width='100%' flex-direction='row'>" + "<text id='name' width='48%' text='{{villager_name}}'></text>" + "<text id='prof' width='48%' text='{{profession}}'></text>" + "</part>";
        Element elem = parseXml(xml);

        Dimension[] dims = DimensionParser.parseAllDimensionsFromXmlWithAutoDefaults(elem, 0, 0);
        Dimension width = dims[2];
        Dimension height = dims[3];

        // BEFORE FIX: height would be absolute 0 (broken)
        // AFTER FIX: height is auto (correct)
        assertTrue("Header height should be AUTO (auto-size from text content), not 0x0", height.isAuto());
        assertTrue("Header width should be percentage 100%", width.isPercentage());
    }

    // =========================================================================
    // HELPER METHODS
    // =========================================================================

    private Element parseXml(String xml) throws Exception {
        String fullXml = "<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n" + xml;
        Document doc = documentBuilder.parse(new ByteArrayInputStream(fullXml.getBytes(StandardCharsets.UTF_8)));
        return doc.getDocumentElement();
    }
}
