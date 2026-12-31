package tech.syren_dev.lib.slml.builder.xml;

import org.junit.Test;
import tech.syren_dev.lib.slml.builder.UIBuilder;
import tech.syren_dev.lib.slml.elements.base.UIElement;

import static org.junit.Assert.*;

public class XmlDefaultDimensionsTest {
    private UIElement measure(String child) {
        var parser = new XMLLayoutParser();
        var builder = new UIBuilder(null, parser);
        String xml = "<part width='100%' height='100%' flex='column' align-items='flex-start'>" + child + "</part>";
        assertTrue(builder.loadFromXml(parser.parseXmlStringToElement(xml), 400, 240, 1));
        var children = builder.getRootContainer().getFlexChildren();
        assertEquals(1, children.size());
        return children.getFirst();
    }

    @Test public void textHasDefaultLineHeight() {
        assertEquals(9, measure("<text text='Test Label'/>").getHeight());
    }

    @Test public void explicitTextHeightOverridesFontSize() {
        assertEquals(20, measure("<text height='20'>Test</text>").getHeight());
    }

    @Test public void textPercentageHeight() {
        assertEquals(240, measure("<text height='100%'>Test</text>").getHeight());
    }

    @Test public void textPercentageWidth() {
        assertEquals(200, measure("<text width='50%'>Test</text>").getWidth());
    }

    @Test public void buttonDefaultsFitLabel() {
        var button = measure("<button label='Click'/>");
        assertEquals(100, button.getWidth());
        assertEquals(9, button.getHeight());
    }

    @Test public void vanillaButtonUsesSpriteHeight() {
        assertEquals(20, measure("<button vanilla='true'>Click</button>").getHeight());
    }

    @Test public void fullWidthPart() {
        assertEquals(400, measure("<part width='100%'/>").getWidth());
    }

    @Test public void halfHeightPart() {
        assertEquals(120, measure("<part height='50%'/>").getHeight());
    }

    @Test public void childPercentageUsesNestedParent() {
        var parent = (tech.syren_dev.lib.slml.elements.base.ContainerBase) measure(
                "<part width='300'><part width='50%' height='20'/></part>");
        assertEquals(150, parent.getFlexChildren().getFirst().getWidth());
    }

    @Test public void rowUsesTallestChild() {
        var row = measure("<part flex='row'><part height='20'/><part height='30'/></part>");
        assertEquals(30, row.getHeight());
    }

    @Test public void columnSumsChildHeights() {
        var column = measure("<part flex='column'><part height='20'/><part height='30'/></part>");
        assertEquals(50, column.getHeight());
    }

    @Test public void headerSizesToText() {
        var header = measure("<part width='100%' flex='row'><text width='48%'>Name</text><text width='48%'>Job</text></part>");
        assertEquals(9, header.getHeight());
    }

    @Test public void listWrapperSizesToCards() {
        var wrapper = measure("<part width='100%' flex='row'><part width='150' height='180'/><part width='150' height='180'/></part>");
        assertEquals(180, wrapper.getHeight());
    }
}
