package tech.syren_dev.lib.slml.builder;

import java.io.File;
import java.io.StringReader;
import javax.xml.XMLConstants;
import javax.xml.transform.stream.StreamSource;
import javax.xml.validation.SchemaFactory;
import net.minecraft.client.gui.GuiGraphics;
import org.junit.Test;
import tech.syren_dev.lib.slml.builder.xml.XMLLayoutParser;
import tech.syren_dev.lib.slml.elements.ProgressElement;
import tech.syren_dev.lib.slml.elements.base.ContainerBase;
import tech.syren_dev.lib.slml.elements.items.ItemElement;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class WidgetStyleTest {
    private static final String XML = """
            <part xmlns="https://syren-dev-tech.com/slml" id="screen" flex-direction="row">
              <slot index="2"/>
              <progress id="cook" value="25" max="100" style="fillColor:#ffaa00"/>
              <shape style="shape:diamond"/>
              <styles>
                <style id="screen">background-color:#222222</style>
                <style id="cook">fill-color:#000000;
                  shape:diamond; direction:up;</style>
                <style id="cook">shape:arrow-right</style>
              </styles>
            </part>
            """;

    @Test public void cascadeReachesBothPipelines() throws Exception {
        SchemaFactory.newInstance(XMLConstants.W3C_XML_SCHEMA_NS_URI)
                .newSchema(new File("schema/layout-schema.xsd")).newValidator().validate(new StreamSource(new StringReader(XML)));
        var parser = new XMLLayoutParser();
        var children = parser.parseXmlString(XML).getAsJsonArray("children");
        assertEquals(3, children.size());
        var style = children.get(1).getAsJsonObject().getAsJsonObject("style");
        assertEquals("#ffaa00", style.get("fillColor").getAsString());
        assertFalse(style.has("fill-color"));
        var root = ContainerBase.fromXml(parser.parseXmlStringToElement(XML), null);
        assertEquals(0xFF222222, (int) root.getRenderStyle().getBackgroundColor());
        var widgets = root.getFlexChildren();
        var slot = (ItemElement) widgets.get(0);
        assertEquals(2, slot.getMenuIndex());
        assertEquals(18, slot.getWidth());
        var clicked = new java.util.concurrent.atomic.AtomicInteger(-1);
        slot.setOnSlotClick((index, event) -> clicked.set(index));
        assertTrue(slot.onMouseEvent(new tech.syren_dev.lib.slml.builder.events.MouseEvent("click", 1, 1, 0)));
        assertEquals(2, clicked.get());
        var progress = (ProgressElement) widgets.get(1);
        assertEquals(Shape.ARROW_RIGHT, progress.getRenderStyle().getShape());
        assertEquals(0xFFFFAA00, progress.getRenderStyle().getFillColor());
        assertEquals(0.25, progress.getFraction(), 0);
        var graphics = mock(GuiGraphics.class, withSettings().mockMaker("mock-maker-subclass"));
        progress.render(graphics, 0, 0, 0);
        verify(graphics).enableScissor(0, 6, 24, 8);
        verify(graphics).disableScissor();
        progress.setProgress(120, 100);
        assertEquals(1, progress.getFraction(), 0);
        progress.setProgress(1, 0);
        assertEquals(0, progress.getFraction(), 0);
        assertEquals(Shape.DIAMOND, ((ProgressElement) widgets.get(2)).getRenderStyle().getShape());
    }

    @Test public void screenAndRowValuesResolveBeforeWidgetConstruction() {
        var parser = new XMLLayoutParser();
        parser.setPlaceholder("amount", 4);
        parser.setDatasource("rows", com.google.gson.JsonParser.parseString("[{\"amount\":7}]").getAsJsonArray());
        var xml = parser.parseXmlStringToElement("""
                <part>
                  <styles><style id="row">shape:arrow-down</style></styles>
                  <progress value="{{amount}}" max="10"/>
                  <repeated datasource="rows"><progress id="row" value="{{amount}}" max="10"/></repeated>
                </part>
                """);
        var widgets = ContainerBase.fromXml(xml, null, parser).getFlexChildren();
        assertEquals(0.4, ((ProgressElement) widgets.get(0)).getFraction(), 0);
        var row = (ProgressElement) widgets.get(1);
        assertEquals(0.7, row.getFraction(), 0);
        assertEquals(Shape.ARROW_DOWN, row.getRenderStyle().getShape());
    }

    @Test public void requiresTargetId() {
        assertNull(new XMLLayoutParser().parseXmlStringToElement("<part><styles><style>color:#ffffff</style></styles></part>"));
    }

    @Test public void animationClockAndUnicode() {
        var animation = new TextAnimation("fade-in 1s, slide-in 1000ms 0 left 20, typewriter 1s, fade-out 1s 1s");
        String text = "🚀e\u0301";
        assertEquals("", animation.sample(text, -1, 300).text());
        var half = animation.sample(text, -1, 800);
        assertEquals("🚀", half.text());
        assertEquals(-10, half.x());
        assertEquals(128, half.color() >>> 24);
        assertEquals(text, animation.sample(text, -1, 1300).text());
        assertEquals(0, animation.sample(text, -1, 2300).color() >>> 24);
        assertEquals("", animation.sample("changed", -1, 2400).text());
        var words = new TextAnimation("word-by-word 1s, slide-out 1s 0 90deg 10");
        words.sample("one  two", -1, 0);
        var frame = words.sample("one  two", -1, 500);
        assertEquals("one", frame.text());
        assertEquals(5, frame.y());
        assertEquals("STRASSE", LabelStyle.parse("text-transform:uppercase").transform("Straße"));
    }
}
