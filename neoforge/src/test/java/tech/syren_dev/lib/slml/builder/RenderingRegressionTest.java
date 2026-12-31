package tech.syren_dev.lib.slml.builder;

import tech.syren_dev.lib.slml.builder.xml.XMLLayoutParser;
import tech.syren_dev.lib.slml.elements.base.ContainerBase;
import net.minecraft.client.gui.GuiGraphics;
import org.junit.Test;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class RenderingRegressionTest {
    private ContainerBase container(String attributes, String children) {
        return (ContainerBase) UIElementFactory.createElementFromXml(
                new XMLLayoutParser().parseXmlStringToElement(
                        "<part id='root' " + attributes + ">" + children + "</part>"), null);
    }

    @Test
    public void stylesDoNotOverwriteBackgroundWithUnrelatedProperties() {
        RenderStyle style = RenderStyle.fromString(
                "backgroundColor:#123456;borderColor:#FEDCBA;borderWidth:2;padding:8;fontSize:12");
        assertEquals(0xFF123456, style.getBackgroundColor().intValue());
        assertEquals(0xFFFEDCBA, style.getBorderColor().intValue());
        assertEquals(2, style.getBorderWeight());
        assertFalse(RenderStyle.fromString("padding:8").hasBackgroundColor());
    }

    @Test
    public void acceptsFullArgbRangeAndHyphenatedStyleNames() {
        RenderStyle style = RenderStyle.fromString(
                "background-color:#80123456;border-color:#FFFFFFFF;border-width:3");
        assertEquals(0x80123456, style.getBackgroundColor().intValue());
        assertEquals(0xFFFFFFFF, style.getBorderColor().intValue());
        assertEquals(3, style.getBorderWeight());
        assertEquals(0x00123456, TextStyle.parseHexColor("#00123456"));
    }

    @Test
    public void centeredRowIncludesGapsAndXmlPadding() {
        ContainerBase root = container("width='200' height='100' flex-direction='row' padding='10 20' gap='10' justify-content='center' align-items='flex-start'",
                "<part width='20' height='20'/><part width='20' height='20'/>");
        root.applyFlexLayout();
        assertEquals(75, root.getFlexChildren().get(0).getX());
        assertEquals(105, root.getFlexChildren().get(1).getX());
        assertEquals(10, root.getFlexChildren().get(0).getY());
    }

    @Test
    public void singleSpaceBetweenItemStaysAtStart() {
        ContainerBase root = container("width='200' height='100' flex-direction='row' justify-content='space-between'",
                "<part width='20' height='20'/>");
        root.applyFlexLayout();
        assertEquals(0, root.getFlexChildren().get(0).getX());
    }

    @Test
    public void rendersParsedBackgroundAndBorder() {
        ContainerBase root = container("width='80' height='40' style='backgroundColor:#80123456;borderColor:#FFFFFF;borderWidth:1;padding:4'", "");
        GuiGraphics graphics = mock(GuiGraphics.class, withSettings().mockMaker("mock-maker-subclass"));
        root.render(graphics, 0, 0, 0);
        verify(graphics).fill(0, 0, 80, 40, 0x80123456);
        verify(graphics).fill(0, 0, 80, 1, 0xFFFFFFFF);
        verify(graphics).fill(0, 39, 80, 40, 0xFFFFFFFF);
        verify(graphics).fill(0, 0, 1, 40, 0xFFFFFFFF);
        verify(graphics).fill(79, 0, 80, 40, 0xFFFFFFFF);
    }
}
