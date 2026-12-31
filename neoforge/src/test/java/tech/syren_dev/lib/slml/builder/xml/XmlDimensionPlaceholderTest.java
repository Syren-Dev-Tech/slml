package tech.syren_dev.lib.slml.builder.xml;

import org.junit.Test;
import static org.junit.Assert.*;

/** Verify SLML normalization and substitution, not raw DOM attribute round trips. */
public class XmlDimensionPlaceholderTest {
    private final XMLLayoutParser parser = new XMLLayoutParser();

    @Test
    public void testDimensionZero() {
        var elem = parser.parseXmlString("<part x='0'></part>");
        assertEquals("0", elem.get("x").getAsString());
    }

    @Test
    public void testDimensionInteger() {
        var elem = parser.parseXmlString("<part width='100'></part>");
        assertEquals("100", elem.get("width").getAsString());
    }

    @Test
    public void testDimensionLarge() {
        var elem = parser.parseXmlString("<part height='1000'></part>");
        assertEquals("1000", elem.get("height").getAsString());
    }

    @Test
    public void testDimensionPercent() {
        var elem = parser.parseXmlString("<part width='50%'></part>");
        assertEquals("50%", elem.get("width").getAsString());
    }

    @Test
    public void testDimensionFullPercent() {
        var elem = parser.parseXmlString("<part width='100%'></part>");
        assertEquals("100%", elem.get("width").getAsString());
    }

    @Test
    public void testDimensionZeroPercent() {
        var elem = parser.parseXmlString("<part height='0%'></part>");
        assertEquals("0%", elem.get("height").getAsString());
    }

    @Test
    public void testDimensionDecimal() {
        var elem = parser.parseXmlString("<part x='100.5'></part>");
        assertEquals("100.5", elem.get("x").getAsString());
    }

    @Test
    public void testDimensionDecimalPercent() {
        var elem = parser.parseXmlString("<part y='50.25%'></part>");
        assertEquals("50.25%", elem.get("y").getAsString());
    }

    @Test
    public void testDimensionSubOne() {
        var elem = parser.parseXmlString("<part width='0.5'></part>");
        assertEquals("0.5", elem.get("width").getAsString());
    }

    @Test
    public void testDimensionPlaceholder() {
        parser.setPlaceholder("width", "123");
        var elem = parser.parseXmlString("<part width='{{width}}'></part>");
        assertEquals("123", elem.get("width").getAsString());
    }

    @Test
    public void testDimensionPlaceholderLong() {
        parser.setPlaceholder("containerHeight", "456");
        var elem = parser.parseXmlString("<part height='{{containerHeight}}'></part>");
        assertEquals("456", elem.get("height").getAsString());
    }

    @Test
    public void testDimensionPlaceholderUnderscore() {
        parser.setPlaceholder("_internal", "12");
        var elem = parser.parseXmlString("<part x='{{_internal}}'></part>");
        assertEquals("12", elem.get("x").getAsString());
    }

    @Test
    public void testDimensionPlaceholderNumber() {
        parser.setPlaceholder("width1", "98");
        var elem = parser.parseXmlString("<part y='{{width1}}'></part>");
        assertEquals("98", elem.get("y").getAsString());
    }

    // =========================================================================
    // SPACING TYPE TESTS (padding, margin)
    // =========================================================================

    @Test
    public void testSpacingAllSides() {
        var elem = parser.parseXmlString("<part padding='10'></part>");
        assertEquals("10", elem.get("padding").getAsString());
    }

    @Test
    public void testSpacingTwoValues() {
        var elem = parser.parseXmlString("<part padding='10 20'></part>");
        assertEquals("10 20", elem.get("padding").getAsString());
    }

    @Test
    public void testSpacingThreeValues() {
        var elem = parser.parseXmlString("<part padding='10 20 30'></part>");
        assertEquals("10 20 30", elem.get("padding").getAsString());
    }

    @Test
    public void testSpacingFourValues() {
        var elem = parser.parseXmlString("<part padding='10 20 30 40'></part>");
        assertEquals("10 20 30 40", elem.get("padding").getAsString());
    }

    @Test
    public void testSpacingPlaceholder() {
        parser.setPlaceholder("padding", "4 8");
        var elem = parser.parseXmlString("<part padding='{{padding}}'></part>");
        assertEquals("4 8", elem.get("padding").getAsString());
    }

    @Test
    public void testMarginPlaceholder() {
        parser.setPlaceholder("outerSpacing", "3");
        var elem = parser.parseXmlString("<part margin='{{outerSpacing}}'></part>");
        assertEquals("3", elem.get("margin").getAsString());
    }

    // =========================================================================
    // GRID DIMENSION TYPE TESTS
    // =========================================================================

    @Test
    public void testGridAuto() {
        var elem = parser.parseXmlString("<part grid-template-columns='auto'></part>");
        assertEquals("auto", elem.getAsJsonObject("gridLayout").get("templateColumns").getAsString());
    }

    @Test
    public void testGridPixel() {
        var elem = parser.parseXmlString("<part grid-template-columns='100px'></part>");
        assertEquals("100px", elem.getAsJsonObject("gridLayout").get("templateColumns").getAsString());
    }

    @Test
    public void testGridPixelNoUnit() {
        var elem = parser.parseXmlString("<part grid-template-columns='100'></part>");
        assertEquals("100", elem.getAsJsonObject("gridLayout").get("templateColumns").getAsString());
    }

    @Test
    public void testGridPercent() {
        var elem = parser.parseXmlString("<part grid-template-columns='50%'></part>");
        assertEquals("50%", elem.getAsJsonObject("gridLayout").get("templateColumns").getAsString());
    }

    @Test
    public void testGridFr() {
        var elem = parser.parseXmlString("<part grid-template-columns='1fr'></part>");
        assertEquals("1fr", elem.getAsJsonObject("gridLayout").get("templateColumns").getAsString());
    }

    @Test
    public void testGridDecimalFr() {
        var elem = parser.parseXmlString("<part grid-template-columns='1.5fr'></part>");
        assertEquals("1.5fr", elem.getAsJsonObject("gridLayout").get("templateColumns").getAsString());
    }

    @Test
    public void testGridRepeat() {
        var elem = parser.parseXmlString("<part grid-template-columns='repeat(3, 1fr)'></part>");
        assertEquals("repeat(3, 1fr)", elem.getAsJsonObject("gridLayout").get("templateColumns").getAsString());
    }

    @Test
    public void testGridRepeatAuto() {
        var elem = parser.parseXmlString("<part grid-template-columns='repeat(3, auto)'></part>");
        assertEquals("repeat(3, auto)", elem.getAsJsonObject("gridLayout").get("templateColumns").getAsString());
    }

    @Test
    public void testGridPlaceholder() {
        parser.setPlaceholder("columns", "2fr 1fr");
        var elem = parser.parseXmlString("<part grid-template-columns='{{columns}}'></part>");
        assertEquals("2fr 1fr", elem.getAsJsonObject("gridLayout").get("templateColumns").getAsString());
    }

    // =========================================================================
    // GRID PLACEMENT TYPE TESTS
    // =========================================================================

    @Test
    public void testGridPlacementSimple() {
        var elem = parser.parseXmlString("<text grid-column='1'></text>");
        assertEquals("1", elem.get("grid-column").getAsString());
    }

    @Test
    public void testGridPlacementRange() {
        var elem = parser.parseXmlString("<text grid-column='1/3'></text>");
        assertEquals("1/3", elem.get("grid-column").getAsString());
    }

    @Test
    public void testGridPlacementSpan() {
        var elem = parser.parseXmlString("<text grid-column='1/span 2'></text>");
        assertEquals("1/span 2", elem.get("grid-column").getAsString());
    }

    @Test
    public void testGridPlacementSpanOnly() {
        var elem = parser.parseXmlString("<text grid-column='span 2'></text>");
        assertEquals("span 2", elem.get("grid-column").getAsString());
    }

    @Test
    public void testGridPlacementPlaceholder() {
        parser.setPlaceholder("gridColumn", "1/3");
        var elem = parser.parseXmlString("<text grid-column='{{gridColumn}}'></text>");
        assertEquals("1/3", elem.get("grid-column").getAsString());
    }

    // =========================================================================
    // COLOR TYPE TESTS
    // =========================================================================

    @Test
    public void testColorRed() {
        var elem = parser.parseXmlString("<part style='backgroundColor:#FF0000'></part>");
        assertEquals("#FF0000", elem.getAsJsonObject("style").get("backgroundColor").getAsString());
    }

    @Test
    public void testColorGreen() {
        var elem = parser.parseXmlString("<part style='backgroundColor:#00FF00'></part>");
        assertEquals("#00FF00", elem.getAsJsonObject("style").get("backgroundColor").getAsString());
    }

    @Test
    public void testColorBlue() {
        var elem = parser.parseXmlString("<part style='backgroundColor:#0000FF'></part>");
        assertEquals("#0000FF", elem.getAsJsonObject("style").get("backgroundColor").getAsString());
    }

    @Test
    public void testColorWhite() {
        var elem = parser.parseXmlString("<part style='backgroundColor:#FFFFFF'></part>");
        assertEquals("#FFFFFF", elem.getAsJsonObject("style").get("backgroundColor").getAsString());
    }

    @Test
    public void testColorCustom() {
        var elem = parser.parseXmlString("<part style='backgroundColor:#A1B2C3'></part>");
        assertEquals("#A1B2C3", elem.getAsJsonObject("style").get("backgroundColor").getAsString());
    }

    @Test
    public void testColorPlaceholder() {
        parser.setPlaceholder("color", "#FF0000");
        var elem = parser.parseXmlString("<part style='backgroundColor:{{color}}'></part>");
        assertEquals("#FF0000", elem.getAsJsonObject("style").get("backgroundColor").getAsString());
    }

    @Test
    public void testColorPlaceholderLong() {
        parser.setPlaceholder("textColor", "#FFAABB");
        var elem = parser.parseXmlString("<text style='color:{{textColor}}'></text>");
        assertEquals("#FFAABB", elem.getAsJsonObject("style").get("color").getAsString());
    }

    // =========================================================================
    // COMPLEX REAL-WORLD TESTS
    // =========================================================================

    @Test
    public void testComplexFlexLayout() {
        String xml = "<part id='container' x='0' y='0' width='100%' height='{{screenHeight}}' " +
                    "display='flex' flex-direction='column' padding='10 20' margin='5 10' gap='{{spacing}}'></part>";
        parser.setPlaceholder("screenHeight", "240");
        parser.setPlaceholder("spacing", "6");
        var elem = parser.parseXmlString(xml);

        assertEquals("100%", elem.get("width").getAsString());
        assertEquals("240", elem.get("height").getAsString());
        var padding = elem.getAsJsonObject("flexLayout").getAsJsonObject("padding");
        assertEquals(10, padding.get("top").getAsInt());
        assertEquals(20, padding.get("right").getAsInt());
        assertEquals("5 10", elem.get("margin").getAsString());
        assertEquals("6", elem.getAsJsonObject("flexLayout").get("gap").getAsString());
    }

    @Test
    public void testComplexGridLayout() {
        String xml = "<part id='grid' display='grid' " +
                    "grid-template-columns='repeat(3, 1fr)' grid-template-rows='auto 100 50%' " +
                    "grid-gap='10' padding='{{gridPadding}}'></part>";
        parser.setPlaceholder("gridPadding", "8");
        var elem = parser.parseXmlString(xml);

        assertEquals("repeat(3, 1fr)", elem.getAsJsonObject("gridLayout").get("templateColumns").getAsString());
        assertEquals("auto 100 50%", elem.getAsJsonObject("gridLayout").get("templateRows").getAsString());
        assertEquals("10", elem.getAsJsonObject("gridLayout").get("gap").getAsString());
        assertEquals("8", elem.get("padding").getAsString());
    }
}
