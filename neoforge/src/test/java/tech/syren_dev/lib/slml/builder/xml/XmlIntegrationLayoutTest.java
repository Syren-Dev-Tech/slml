package tech.syren_dev.lib.slml.builder.xml;

import org.junit.Test;
import tech.syren_dev.lib.slml.builder.UIBuilder;
import tech.syren_dev.lib.slml.elements.TextElement;
import tech.syren_dev.lib.slml.elements.base.ContainerBase;

import static org.junit.Assert.*;

/** Exercise the same XML-to-screen path as a data pack with runtime placeholders. */
public class XmlIntegrationLayoutTest {
    private UIBuilder screen(String xml) {
        var parser = new XMLLayoutParser();
        parser.setPlaceholder("villager_name", "Ada");
        parser.setPlaceholder("profession", "Farmer");
        parser.setPlaceholder("info_height", 40);
        var builder = new UIBuilder(null, parser);
        assertTrue(builder.loadFromXml(parser.parseXmlStringToElement(xml), 400, 240, 1));
        return builder;
    }

    @Test public void nestedRowsAndColumnsKeepIndependentAxes() {
        var builder = screen("""
                <part display="flex" flex="column" width="100%" height="100%" gap="10">
                  <part id="header" flex-direction="row" width="100%" height="{{info_height}}"
                        justify-content="space-between" align-items="center">
                    <text id="name" width="40%" height="12">{{villager_name}}</text>
                    <text id="job" width="40%" height="10" text="{{profession}}"/>
                  </part>
                  <part id="trades" flex="column" width="100%" flex-grow="1" flex-basis="0"/>
                  <part id="footer" width="100%" height="30"/>
                </part>
                """);
        assertEquals(3, builder.getRootContainer().getFlexChildren().size());
        assertEquals(40, builder.getElementById("header").getHeight());
        var name = (TextElement) builder.getElementById("name");
        var job = (TextElement) builder.getElementById("job");
        assertEquals("Ada", name.getText());
        assertEquals("Farmer", job.getText());
        assertEquals(0, name.getX());
        assertEquals(14, name.getY());
        assertEquals(240, job.getX());
        assertEquals(15, job.getY());
        var trades = builder.getElementById("trades");
        assertEquals(50, trades.getY());
        assertEquals(150, trades.getHeight());
        assertEquals(210, builder.getElementById("footer").getY());
    }

    @Test public void centeredColumnIncludesGapInCombinedHeight() {
        var builder = screen("""
                <part width="100%" height="100%" flex="column" justify-content="center" align-items="center" gap="10">
                  <part id="first" width="200" height="50"/>
                  <part id="second" width="25%" height="20"/>
                </part>
                """);
        assertEquals(100, builder.getElementById("first").getX());
        assertEquals(80, builder.getElementById("first").getY());
        assertEquals(150, builder.getElementById("second").getX());
        assertEquals(140, builder.getElementById("second").getY());
    }

    @Test public void paddingAndMarginsContributeToNestedPositions() {
        var builder = screen("""
                <part width="100%" height="100%" flex-direction="column" padding="4 8 4 8">
                  <part id="panel" width="200" height="100" margin="2 4" padding="4">
                    <text id="label" width="50%">Test</text>
                  </part>
                </part>
                """);
        var panel = (ContainerBase) builder.getElementById("panel");
        assertEquals(12, panel.getX());
        assertEquals(6, panel.getY());
        assertEquals(208, panel.getTotalWidth());
        assertEquals(104, panel.getTotalHeight());
        var label = builder.getElementById("label");
        assertEquals(4, label.getX());
        assertEquals(4, label.getY());
        assertEquals(96, label.getWidth());
    }

    @Test public void explicitRowOverridesColumnShorthand() {
        var builder = screen("""
                <part flex="column" flex-direction="row" width="100%" height="100%" gap="10">
                  <part id="left" width="100" height="20"/>
                  <part id="right" width="100" height="20"/>
                </part>
                """);
        assertEquals(110, builder.getElementById("right").getX());
        assertEquals(builder.getElementById("left").getY(), builder.getElementById("right").getY());
    }
}
