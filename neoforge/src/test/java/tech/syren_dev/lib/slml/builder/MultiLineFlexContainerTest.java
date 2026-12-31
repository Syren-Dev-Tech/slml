package tech.syren_dev.lib.slml.builder;

import org.junit.Test;
import tech.syren_dev.lib.slml.builder.xml.XMLLayoutParser;
import tech.syren_dev.lib.slml.elements.base.ContainerBase;

import static org.junit.Assert.*;

/** Measure nested parts: the root itself is always sized to the screen by UIBuilder. */
public class MultiLineFlexContainerTest {
    private ContainerBase measure(String attributes, String children) {
        var parser = new XMLLayoutParser();
        var builder = new UIBuilder(null, parser);
        String xml = "<part width='100%' height='100%' flex='column' align-items='flex-start'>"
                + "<part id='measured' " + attributes + ">" + children + "</part></part>";
        assertTrue(builder.loadFromXml(parser.parseXmlStringToElement(xml), 427, 240, 1));
        return (ContainerBase) builder.getElementById("measured");
    }

    private static final String TWO_LINES = "<text height='auto'>First</text><text height='auto'>Second</text>";

    @Test public void columnIncludesOneGapBetweenLines() {
        var header = measure("flex='column' width='100%' gap='3'", TWO_LINES);
        assertEquals(21, header.getHeight());
        assertEquals(12, header.getFlexChildren().get(1).getY());
    }

    @Test public void threeLinesHaveTwoGaps() {
        var column = measure("flex-direction='column' gap='2'", TWO_LINES + "<text>Third</text>");
        assertEquals(31, column.getHeight());
        assertEquals(22, column.getFlexChildren().get(2).getY());
    }

    @Test public void mixedChildrenContributeTheirActualHeights() {
        var dialog = measure("flex='column' gap='4'", "<text>Title</text><part height='50'/><text>Footer</text>");
        assertEquals(76, dialog.getHeight());
        assertEquals(67, dialog.getFlexChildren().get(2).getY());
    }

    @Test public void rowAutoWidthIncludesBothLabelsAndGap() {
        var row = measure("flex='row' gap='4' height='20'", TWO_LINES);
        var first = row.getFlexChildren().get(0);
        var second = row.getFlexChildren().get(1);
        assertTrue(first.getWidth() > 0 && second.getWidth() > 0);
        assertEquals(first.getWidth() + 4, second.getX());
        assertEquals(second.getX() + second.getWidth(), row.getWidth());
    }

    @Test public void nestedColumnsMeasureFromInsideOut() {
        var outer = measure("flex='column' gap='5'", "<text>Title</text><part flex='column' gap='3'>" + TWO_LINES + "</part>");
        var inner = outer.getFlexChildren().get(1);
        assertEquals(21, inner.getHeight());
        assertEquals(14, inner.getY());
        assertEquals(35, outer.getHeight());
    }

    @Test public void paddingSurroundsTheLines() {
        var column = measure("flex='column' padding='8' gap='3'", TWO_LINES);
        assertEquals(37, column.getHeight());
        assertEquals(8, column.getFlexChildren().get(0).getY());
        assertEquals(20, column.getFlexChildren().get(1).getY());
    }

    @Test public void marginsAreAdditionalToTheGap() {
        var column = measure("flex='column' gap='3'", "<text margin='2'>First</text><text margin='2'>Second</text>");
        assertEquals(29, column.getHeight());
        assertEquals(2, column.getFlexChildren().get(0).getY());
        assertEquals(18, column.getFlexChildren().get(1).getY());
    }

    @Test public void noImplicitGapBetweenLines() {
        var column = measure("flex='column'", TWO_LINES);
        assertEquals(18, column.getHeight());
        assertEquals(9, column.getFlexChildren().get(1).getY());
    }

    @Test public void villagerHeaderUsesStyledLineHeights() {
        var header = measure("flex='column' width='100%' gap='3'", """
                <text width="100%" style="fontSize:12;text-align:center">Villager</text>
                <text width="100%" style="fontSize:11;text-align:center">Cleric - Novice</text>
                """);
        assertEquals(26, header.getHeight());
        assertEquals(15, header.getFlexChildren().get(1).getY());
    }
}
