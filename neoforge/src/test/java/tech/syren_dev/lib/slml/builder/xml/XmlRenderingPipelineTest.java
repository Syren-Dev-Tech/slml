package tech.syren_dev.lib.slml.builder.xml;

import org.junit.Test;
import tech.syren_dev.lib.slml.builder.UIBuilder;
import tech.syren_dev.lib.slml.elements.TextElement;
import tech.syren_dev.lib.slml.elements.base.ContainerBase;

import static org.junit.Assert.*;

/** Assert the measured SLML tree, not the attributes that the XML library just read. */
public class XmlRenderingPipelineTest {
    private UIBuilder layout(String xml) {
        var parser = new XMLLayoutParser();
        parser.setPlaceholder("villager_name", "Ada");
        var builder = new UIBuilder(null, parser);
        assertTrue(builder.loadFromXml(parser.parseXmlStringToElement(xml), 400, 240, 1));
        return builder;
    }

    @Test public void explicitAndPercentageDimensionsResolveAgainstTheParent() {
        var builder = layout("""
                <part width="100%" height="100%">
                  <part id="half" width="100%" height="50%">
                    <part id="panel" width="200" height="100">
                      <text id="label" width="50%" text="Test Label"/>
                    </part>
                  </part>
                </part>
                """);
        assertEquals(400, builder.getRootContainer().getWidth());
        assertEquals(240, builder.getRootContainer().getHeight());
        assertEquals(120, builder.getElementById("half").getHeight());
        assertEquals(200, builder.getElementById("panel").getWidth());
        assertEquals(100, builder.getElementById("panel").getHeight());
        var label = (TextElement) builder.getElementById("label");
        assertEquals("Test Label", label.getText());
        assertEquals(100, label.getWidth());
        assertEquals(9, label.getHeight());
    }

    @Test public void rowPlacesPercentageChildrenSideBySide() {
        var builder = layout("""
                <part width="100%" height="50" flex="row">
                  <part id="left" width="50%" height="20"/>
                  <part id="right" width="50%" height="20"/>
                </part>
                """);
        var left = builder.getElementById("left");
        var right = builder.getElementById("right");
        assertEquals(200, left.getWidth());
        assertEquals(200, right.getWidth());
        assertEquals(0, left.getX());
        assertEquals(200, right.getX());
        assertEquals(left.getY(), right.getY());
    }

    @Test public void bothColumnSpellingsAndExplicitOverrideStackChildren() {
        for (String direction : new String[]{"flex='column'", "flex-direction='column'", "flex-direction='column' flex='row'"}) {
            var builder = layout("""
                    <part width="100%%" height="100%%">
                      <part id="column" width="300" %s>
                        <part id="first" width="40" height="20"/>
                        <part id="second" width="40" height="30"/>
                      </part>
                    </part>
                    """.formatted(direction));
            var first = builder.getElementById("first");
            var second = builder.getElementById("second");
            assertEquals(direction, 50, builder.getElementById("column").getHeight());
            assertEquals(direction, first.getX(), second.getX());
            assertEquals(direction, 20, second.getY());
        }
    }

    @Test public void tradeScreenReservesHeaderAndFooterAndGrowsContent() {
        var builder = layout("""
                <part width="100%" height="100%" flex="column">
                  <part id="header" width="100%" flex-direction="row">
                    <text id="name" width="48%" style="fontSize:12">{{villager_name}}</text>
                    <text id="job" width="48%" style="fontSize:10">Farmer</text>
                  </part>
                  <part id="content" width="100%" flex-grow="1" flex-basis="0" flex="column">
                    <part id="list" width="100%" flex="row">
                      <part width="150" height="180"/>
                      <part id="card" width="150" height="160"/>
                    </part>
                  </part>
                  <part id="footer" width="100%" height="38" flex="row">
                    <text width="74%">Status</text>
                    <button id="close" width="22%">Close</button>
                  </part>
                </part>
                """);
        var header = (ContainerBase) builder.getElementById("header");
        assertEquals(2, header.getFlexChildren().size());
        assertEquals("Ada", ((TextElement) builder.getElementById("name")).getText());
        assertEquals(12, header.getHeight());
        assertEquals(192, builder.getElementById("job").getX());
        assertEquals(12, builder.getElementById("content").getY());
        assertEquals(190, builder.getElementById("content").getHeight());
        assertEquals(180, builder.getElementById("list").getHeight());
        assertEquals(150, builder.getElementById("card").getX());
        assertEquals(202, builder.getElementById("footer").getY());
        assertEquals(38, builder.getElementById("footer").getHeight());
        assertEquals(296, builder.getElementById("close").getX());
    }

    @Test public void paddingAndStyleAffectContentBounds() {
        var builder = layout("""
                <part width="100%" height="100%" padding="4" style="backgroundColor:#6B5345">
                  <text id="content" width="100%">Content</text>
                </part>
                """);
        var content = builder.getElementById("content");
        assertEquals(4, content.getX());
        assertEquals(4, content.getY());
        assertEquals(392, content.getWidth());
        assertEquals(0xFF6B5345, (int) builder.getRootContainer().getRenderStyle().getBackgroundColor());
    }
}
