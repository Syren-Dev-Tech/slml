package tech.syren_dev.lib.slml.builder.xml;

import org.junit.Test;
import static org.junit.Assert.*;

/** Verify SLML normalization and substitution, not raw DOM attribute round trips. */
public class XmlLayoutAttributesTest {
    private final XMLLayoutParser parser = new XMLLayoutParser();

    @Test
    public void testFlexDirectionRow() {
        var elem = parser.parseXmlString("<part id='flex' flex-direction='row'></part>");
        assertEquals("row", elem.getAsJsonObject("flexLayout").get("direction").getAsString());
    }

    @Test
    public void testFlexDirectionColumn() {
        var elem = parser.parseXmlString("<part id='flex' flex-direction='column'></part>");
        assertEquals("column", elem.getAsJsonObject("flexLayout").get("direction").getAsString());
    }

    @Test
    public void testJustifyContentFlexStart() {
        var elem = parser.parseXmlString("<part justify-content='flex-start'></part>");
        assertEquals("flex-start", elem.getAsJsonObject("flexLayout").get("justify").getAsString());
    }

    @Test
    public void testJustifyContentFlexEnd() {
        var elem = parser.parseXmlString("<part justify-content='flex-end'></part>");
        assertEquals("flex-end", elem.getAsJsonObject("flexLayout").get("justify").getAsString());
    }

    @Test
    public void testJustifyContentCenter() {
        var elem = parser.parseXmlString("<part justify-content='center'></part>");
        assertEquals("center", elem.getAsJsonObject("flexLayout").get("justify").getAsString());
    }

    @Test
    public void testJustifyContentSpaceBetween() {
        var elem = parser.parseXmlString("<part justify-content='space-between'></part>");
        assertEquals("space-between", elem.getAsJsonObject("flexLayout").get("justify").getAsString());
    }

    @Test
    public void testJustifyContentSpaceAround() {
        var elem = parser.parseXmlString("<part justify-content='space-around'></part>");
        assertEquals("space-around", elem.getAsJsonObject("flexLayout").get("justify").getAsString());
    }

    @Test
    public void testJustifyContentSpaceEvenly() {
        var elem = parser.parseXmlString("<part justify-content='space-evenly'></part>");
        assertEquals("space-evenly", elem.getAsJsonObject("flexLayout").get("justify").getAsString());
    }

    @Test
    public void testAlignItemsFlexStart() {
        var elem = parser.parseXmlString("<part align-items='flex-start'></part>");
        assertEquals("flex-start", elem.getAsJsonObject("flexLayout").get("alignItems").getAsString());
    }

    @Test
    public void testAlignItemsFlexEnd() {
        var elem = parser.parseXmlString("<part align-items='flex-end'></part>");
        assertEquals("flex-end", elem.getAsJsonObject("flexLayout").get("alignItems").getAsString());
    }

    @Test
    public void testAlignItemsCenter() {
        var elem = parser.parseXmlString("<part align-items='center'></part>");
        assertEquals("center", elem.getAsJsonObject("flexLayout").get("alignItems").getAsString());
    }

    @Test
    public void testAlignItemsStretch() {
        var elem = parser.parseXmlString("<part align-items='stretch'></part>");
        assertEquals("stretch", elem.getAsJsonObject("flexLayout").get("alignItems").getAsString());
    }

    @Test
    public void testAlignItemsAuto() {
        var elem = parser.parseXmlString("<part align-items='auto'></part>");
        assertEquals("auto", elem.getAsJsonObject("flexLayout").get("alignItems").getAsString());
    }

    @Test
    public void testFlexWrapNowrap() {
        var elem = parser.parseXmlString("<part flex-wrap='nowrap'></part>");
        assertEquals("nowrap", elem.getAsJsonObject("flexLayout").get("wrap").getAsString());
    }

    @Test
    public void testFlexWrapWrap() {
        var elem = parser.parseXmlString("<part flex-wrap='wrap'></part>");
        assertEquals("wrap", elem.getAsJsonObject("flexLayout").get("wrap").getAsString());
    }

    @Test
    public void testFlexWrapWrapReverse() {
        var elem = parser.parseXmlString("<part flex-wrap='wrap-reverse'></part>");
        assertEquals("wrap-reverse", elem.getAsJsonObject("flexLayout").get("wrap").getAsString());
    }

    @Test
    public void testFlexGrowZero() {
        var elem = parser.parseXmlString("<part flex-grow='0'></part>");
        assertFalse(elem.has("flexGrow"));
    }

    @Test
    public void testFlexGrowOne() {
        var elem = parser.parseXmlString("<part flex-grow='1'></part>");
        assertEquals("1", elem.get("flexGrow").getAsString());
    }

    @Test
    public void testFlexGrowLarge() {
        var elem = parser.parseXmlString("<part flex-grow='10'></part>");
        assertEquals("10", elem.get("flexGrow").getAsString());
    }

    @Test
    public void testFlexShrink() {
        var elem = parser.parseXmlString("<part flex-shrink='1'></part>");
        assertEquals("1", elem.get("flex-shrink").getAsString());
    }

    @Test
    public void testFlexBasisAuto() {
        var elem = parser.parseXmlString("<part flex-basis='auto'></part>");
        assertEquals("auto", elem.get("flex-basis").getAsString());
    }

    @Test
    public void testFlexBasisPixels() {
        var elem = parser.parseXmlString("<part flex-basis='100'></part>");
        assertEquals("100", elem.get("flex-basis").getAsString());
    }

    @Test
    public void testFlexBasisPercent() {
        var elem = parser.parseXmlString("<part flex-basis='50%'></part>");
        assertEquals("50%", elem.get("flex-basis").getAsString());
    }

    @Test
    public void testGapUniform() {
        var elem = parser.parseXmlString("<part gap='10'></part>");
        assertEquals("10", elem.getAsJsonObject("flexLayout").get("gap").getAsString());
    }

    @Test
    public void testRowGap() {
        var elem = parser.parseXmlString("<part row-gap='10'></part>");
        assertEquals("10", elem.getAsJsonObject("flexLayout").get("rowGap").getAsString());
    }

    @Test
    public void testColumnGap() {
        var elem = parser.parseXmlString("<part column-gap='20'></part>");
        assertEquals("20", elem.getAsJsonObject("flexLayout").get("columnGap").getAsString());
    }

    // =========================================================================
    // GRID ATTRIBUTE TESTS
    // =========================================================================

    @Test
    public void testGridAutoColumn() {
        var elem = parser.parseXmlString("<part grid-template-columns='auto'></part>");
        assertEquals("auto", elem.getAsJsonObject("gridLayout").get("templateColumns").getAsString());
    }

    @Test
    public void testGridPixelColumn() {
        var elem = parser.parseXmlString("<part grid-template-columns='100px'></part>");
        assertEquals("100px", elem.getAsJsonObject("gridLayout").get("templateColumns").getAsString());
    }

    @Test
    public void testGridFrColumn() {
        var elem = parser.parseXmlString("<part grid-template-columns='1fr 2fr 1fr'></part>");
        assertEquals("1fr 2fr 1fr", elem.getAsJsonObject("gridLayout").get("templateColumns").getAsString());
    }

    @Test
    public void testGridRepeatColumn() {
        var elem = parser.parseXmlString("<part grid-template-columns='repeat(3, 1fr)'></part>");
        assertEquals("repeat(3, 1fr)", elem.getAsJsonObject("gridLayout").get("templateColumns").getAsString());
    }

    @Test
    public void testGridRows() {
        var elem = parser.parseXmlString("<part grid-template-rows='100 auto'></part>");
        assertEquals("100 auto", elem.getAsJsonObject("gridLayout").get("templateRows").getAsString());
    }

    @Test
    public void testGridAutoFlowRow() {
        var elem = parser.parseXmlString("<part grid-auto-flow='row'></part>");
        assertEquals("row", elem.getAsJsonObject("gridLayout").get("autoFlow").getAsString());
    }

    @Test
    public void testGridAutoFlowColumn() {
        var elem = parser.parseXmlString("<part grid-auto-flow='column'></part>");
        assertEquals("column", elem.getAsJsonObject("gridLayout").get("autoFlow").getAsString());
    }

    @Test
    public void testGridAutoFlowRowDense() {
        var elem = parser.parseXmlString("<part grid-auto-flow='row dense'></part>");
        assertEquals("row dense", elem.getAsJsonObject("gridLayout").get("autoFlow").getAsString());
    }

    @Test
    public void testGridAutoFlowColumnDense() {
        var elem = parser.parseXmlString("<part grid-auto-flow='column dense'></part>");
        assertEquals("column dense", elem.getAsJsonObject("gridLayout").get("autoFlow").getAsString());
    }

    @Test
    public void testGridColumnSimple() {
        var elem = parser.parseXmlString("<text grid-column='1'></text>");
        assertEquals("1", elem.get("grid-column").getAsString());
    }

    @Test
    public void testGridColumnRange() {
        var elem = parser.parseXmlString("<text grid-column='1/3'></text>");
        assertEquals("1/3", elem.get("grid-column").getAsString());
    }

    @Test
    public void testGridColumnSpan() {
        var elem = parser.parseXmlString("<text grid-column='1/span 2'></text>");
        assertEquals("1/span 2", elem.get("grid-column").getAsString());
    }

    @Test
    public void testGridColumnSpanOnly() {
        var elem = parser.parseXmlString("<text grid-column='span 3'></text>");
        assertEquals("span 3", elem.get("grid-column").getAsString());
    }

    @Test
    public void testGridRow() {
        var elem = parser.parseXmlString("<text grid-row='2'></text>");
        assertEquals("2", elem.get("grid-row").getAsString());
    }

    @Test
    public void testFlexContainerComplete() {
        String xml = "<part id='flex_container' display='flex' flex-direction='row' justify-content='space-between' align-items='center' flex-wrap='wrap' gap='10'></part>";
        var elem = parser.parseXmlString(xml);

        assertEquals("flex", elem.get("display").getAsString());
        assertEquals("row", elem.getAsJsonObject("flexLayout").get("direction").getAsString());
        assertEquals("space-between", elem.getAsJsonObject("flexLayout").get("justify").getAsString());
        assertEquals("center", elem.getAsJsonObject("flexLayout").get("alignItems").getAsString());
        assertEquals("wrap", elem.getAsJsonObject("flexLayout").get("wrap").getAsString());
        assertEquals("10", elem.getAsJsonObject("flexLayout").get("gap").getAsString());
    }

    @Test
    public void testGridContainerComplete() {
        String xml = "<part id='grid_container' display='grid' grid-template-columns='1fr 2fr 1fr' grid-template-rows='auto 100px' grid-auto-flow='row' grid-gap='10' justify-items='center'></part>";
        var elem = parser.parseXmlString(xml);

        assertTrue(elem.has("gridLayout"));
        assertEquals("1fr 2fr 1fr", elem.getAsJsonObject("gridLayout").get("templateColumns").getAsString());
        assertEquals("auto 100px", elem.getAsJsonObject("gridLayout").get("templateRows").getAsString());
        assertEquals("row", elem.getAsJsonObject("gridLayout").get("autoFlow").getAsString());
        assertEquals("10", elem.getAsJsonObject("gridLayout").get("gap").getAsString());
    }
}
