package tech.syren_dev.lib.slml.builder;

import tech.syren_dev.lib.slml.builder.xml.XMLLayoutParser;
import tech.syren_dev.lib.slml.builder.events.MouseEvent;
import tech.syren_dev.lib.slml.elements.ButtonElement;
import tech.syren_dev.lib.slml.elements.TextElement;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.ResourceLocation;
import org.junit.Test;
import java.io.File;
import javax.xml.XMLConstants;
import javax.xml.transform.stream.StreamSource;
import javax.xml.validation.SchemaFactory;
import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class VillagerDialogRegressionTest {
    // Unmodified VWAM data pack input, not a translation to the preferred attribute spelling.
    private static final String DIALOG = "/data/slml/regression/villager_interaction_dialog.xml";

    @Test
    public void vwamDialogValidatesAgainstPublishedSchema() throws Exception {
        try (var stream = getClass().getResourceAsStream(DIALOG)) {
            assertNotNull(stream);
            SchemaFactory.newInstance(XMLConstants.W3C_XML_SCHEMA_NS_URI)
                    .newSchema(new File("schema/layout-schema.xsd"))
                    .newValidator().validate(new StreamSource(stream));
        }
    }

    @Test
    public void vwamDialogMeasuresBeforeRenderingAndDrawsClickableVanillaButtons() throws Exception {
        XMLLayoutParser parser = new XMLLayoutParser();
        parser.setPlaceholder("villager_name", "Villager");
        parser.setPlaceholder("profession", "Farmer");
        parser.setPlaceholder("profession_level", "Novice");
        parser.setPlaceholder("greeting_text", "Welcome!");
        parser.setPlaceholder("trade_disabled", false);
        parser.setPlaceholder("services_disabled", true);
        UIBuilder builder = new UIBuilder(null, parser);
        try (var stream = getClass().getResourceAsStream(DIALOG)) {
            assertNotNull(stream);
            assertTrue(builder.loadFromXml(parser.parseXmlStreamToElement(stream), 427, 240, 1));
        }
        var dialog = builder.getElementById("dialog_container");
        assertEquals(128, dialog.getX());
        assertEquals(45, dialog.getY());
        assertEquals(171, dialog.getWidth());
        assertEquals(28, builder.getElementById("header").getHeight());
        assertEquals(14, builder.getElementById("villager_name_text").getHeight());
        assertEquals(10, builder.getElementById("message").getHeight());
        TextElement title = (TextElement) builder.getElementById("villager_name_text");
        assertEquals(0xFFFFD700, title.getRenderStyle().getTextColor().intValue());
        assertEquals("Villager", title.getText());
        assertEquals(17, builder.getElementById("profession_text").getY());
        assertEquals(44, builder.getElementById("message").getY());
        assertEquals(62, builder.getElementById("button_container").getY());
        ButtonElement trade = (ButtonElement) builder.getElementById("trade_button");
        assertEquals(20, trade.getHeight());
        assertEquals(155, trade.getWidth());
        assertEquals(4, trade.getPadding().getTop());
        assertEquals(26, builder.getElementById("services_button").getY());
        Runnable clicked = mock(Runnable.class, withSettings().mockMaker("mock-maker-subclass"));
        trade.setOnClickCallback(clicked);
        GuiGraphics graphics = mock(GuiGraphics.class, withSettings().mockMaker("mock-maker-subclass"));
        builder.render(graphics, 0, 0, 0);
        // Screen coordinates, independent of the layout engine's computed offsets.
        int x = 136, y = 107;
        verify(graphics).blitSprite(ResourceLocation.withDefaultNamespace("widget/button"), x, y, 155, 20);
        verify(graphics).blitSprite(ResourceLocation.withDefaultNamespace("widget/button_disabled"), x, y + 26, 155, 20);
        verify(graphics).blitSprite(ResourceLocation.withDefaultNamespace("widget/button"), x, y + 52, 155, 20);
        assertFalse(builder.onMouseEvent(new MouseEvent("click", x + 5, y + 31, 0)));
        assertTrue(builder.onMouseEvent(new MouseEvent("click", x + 5, y + 5, 0)));
        verify(clicked).run();
        builder.render(graphics, 0, 0, 0);
        assertEquals(20, trade.getHeight());
        assertEquals(26, builder.getElementById("services_button").getY());
    }

    @Test
    public void styledTextCentersAndScalesTheMeasuredLabel() {
        var font = mock(net.minecraft.client.gui.Font.class, withSettings().mockMaker("mock-maker-subclass"));
        when(font.width(any(net.minecraft.network.chat.FormattedText.class))).thenReturn(36);
        TextElement text = (TextElement) UIElementFactory.createElementFromXml(
                new XMLLayoutParser().parseXmlStringToElement("<text x='10' y='20' width='100' style='fontSize:18;color:#FFD700;text-align:center;fontWeight:bold'>Title</text>"), font);
        text.updateComputedDimensions();
        assertEquals(18, text.getHeight());
        GuiGraphics graphics = mock(GuiGraphics.class, withSettings().mockMaker("mock-maker-subclass"));
        var pose = mock(com.mojang.blaze3d.vertex.PoseStack.class, withSettings().mockMaker("mock-maker-subclass"));
        when(graphics.pose()).thenReturn(pose);
        text.render(graphics, 0, 0, 0);
        verify(pose).translate(24, 20, 0);
        verify(pose).scale(2, 2, 1);
        verify(graphics).drawString(eq(font), argThat((net.minecraft.network.chat.Component c) -> c.getStyle().isBold()), eq(0), eq(0), eq(0xFFFFD700));
    }

    @Test
    public void disabledVanillaButtonUsesDisabledSpriteAndRejectsClicks() {
        ButtonElement button = (ButtonElement) UIElementFactory.createElementFromXml(
                new XMLLayoutParser().parseXmlStringToElement("<button vanilla='true' disabled='true' label='Disabled'/>"), null);
        button.updateComputedDimensions();
        GuiGraphics graphics = mock(GuiGraphics.class, withSettings().mockMaker("mock-maker-subclass"));
        button.render(graphics, 1, 1, 0);
        verify(graphics).blitSprite(ResourceLocation.withDefaultNamespace("widget/button_disabled"), 0, 0, 100, 20);
        assertFalse(button.onMouseEvent(new MouseEvent("click", 1, 1, 0)));
    }
}
