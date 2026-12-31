package tech.syren_dev.lib.slml.builder;

import com.mojang.blaze3d.vertex.PoseStack;
import java.util.List;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.FormattedText;
import org.junit.Test;
import org.mockito.ArgumentCaptor;
import tech.syren_dev.lib.slml.builder.xml.XMLLayoutParser;
import tech.syren_dev.lib.slml.elements.TextElement;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class TextWrapTest {
    private final Font font = mock(Font.class, withSettings().mockMaker("mock-maker-subclass"));
    private final GuiGraphics graphics = mock(GuiGraphics.class, withSettings().mockMaker("mock-maker-subclass"));
    private final PoseStack pose = mock(PoseStack.class, withSettings().mockMaker("mock-maker-subclass"));

    private UIBuilder layout(int width, String xml) {
        when(graphics.pose()).thenReturn(pose);
        when(font.width(any(FormattedText.class))).thenAnswer(call -> {
            String text = call.<FormattedText>getArgument(0).getString();
            return text.codePoints().map(c -> c == 'W' ? 8 : c == ' ' ? 2 : 4).sum();
        });
        var parser = new XMLLayoutParser();
        var builder = new UIBuilder(font, parser);
        var root = parser.parseXmlStringToElement("<part flex='column' width='100%' height='100%'>" + xml + "</part>");
        assertTrue(builder.loadFromXml(root, width, 240, 1));
        return builder;
    }

    private void assertDrawn(UIBuilder builder, String... expected) {
        builder.render(graphics, 0, 0, 0);
        var lines = ArgumentCaptor.forClass(Component.class);
        verify(graphics, times(expected.length)).drawString(eq(font), lines.capture(), eq(0), eq(0), anyInt());
        assertEquals(List.of(expected), lines.getAllValues().stream().map(Component::getString).toList());
    }

    @Test public void wordWrapUsesContentBoxAndMovesFollowingControls() {
        var builder = layout(40, """
                <styles><style id="message">text-wrap: word; text-align: right;</style></styles>
                <part id="panel" width="100%" padding="3" flex="column" gap="2">
                  <text id="message" padding="2" margin="0 3">one two three</text>
                  <part id="next" height="10"/>
                </part>
                """);
        var message = builder.getElementById("message");
        assertEquals(28, message.getWidth());
        assertEquals(31, message.getHeight());
        assertEquals(36, builder.getElementById("next").getY());
        assertEquals(49, builder.getElementById("panel").getHeight());
        assertDrawn(builder, "one", "two", "three");
        verify(pose).translate(20, 5, 0);
        verify(pose).translate(20, 14, 0);
        verify(pose).translate(12, 23, 0);
    }

    @Test public void characterWrapUsesTransformedScaledGlyphWidths() {
        var builder = layout(80, """
                <text id="label" width="30%" style="textWrap:character; text-transform:uppercase; font-size:18">wabcd</text>
                """);
        assertEquals(36, builder.getElementById("label").getHeight());
        assertDrawn(builder, "WA", "BCD");
        verify(pose).translate(0, 18, 0);
    }

    @Test public void oversizedWordsFallBackToGraphemesAndHardBreaksKeepBlankLines() {
        var builder = layout(12, "<text id='label' style='text-wrap:word'>abcdefg\n\nhi</text>");
        assertEquals(45, builder.getElementById("label").getHeight());
        assertDrawn(builder, "abc", "def", "g", "hi");
        verify(pose).translate(0, 36, 0);
    }

    @Test public void characterWrapNeverSplitsCombiningMarksOrSurrogatePairs() {
        var builder = layout(8, "<text style='text-wrap:character'>a🚀e\u0301b</text>");
        assertDrawn(builder, "a🚀", "e\u0301", "b");
    }

    @Test public void rowReservesFixedSiblingAndGap() {
        var builder = layout(32, """
                <part id="row" width="100%" flex="row" gap="4">
                  <part width="12" height="10"/>
                  <text id="label" style="text-wrap:word">four five</text>
                </part>
                """);
        var label = builder.getElementById("label");
        assertEquals(16, label.getX());
        assertEquals(16, label.getWidth());
        assertEquals(18, builder.getElementById("row").getHeight());
        assertDrawn(builder, "four", "five");
    }

    @Test public void nestedAutoWidthRespondsToResizeAndTextChanges() {
        var builder = layout(16, """
                <part id="panel" flex="column"><text id="label" style="text-wrap:word">four five</text></part>
                <part id="next" height="10"/>
                """);
        var label = (TextElement) builder.getElementById("label");
        var next = builder.getElementById("next");
        assertEquals(16, builder.getElementById("panel").getWidth());
        assertEquals(18, next.getY());
        builder.updateScreenDimensions(40, 240, 1);
        builder.render(graphics, 0, 0, 0);
        assertEquals(9, next.getY());
        label.setText("four five six");
        builder.render(graphics, 0, 0, 0);
        assertEquals(18, next.getY());
        assertEquals("four five six", label.getText());
    }

    @Test public void buttonsUseTheSameLineLayout() {
        var builder = layout(20, "<button id='action' style='text-wrap:word' padding='2'>four five</button>");
        assertEquals(20, builder.getElementById("action").getWidth());
        assertEquals(22, builder.getElementById("action").getHeight());
        assertDrawn(builder, "four", "five");
    }

    @Test public void fixedHeightClipsAndDoesNotShiftTheNextElement() {
        var builder = layout(12, """
                <text id="label" width="100" height="12" style="text-wrap:character">abcdefghi</text>
                <part id="next" height="20"/>
                """);
        assertEquals(12, builder.getElementById("label").getWidth());
        assertEquals(12, builder.getElementById("next").getY());
        assertDrawn(builder, "abc", "def");
        verify(graphics).enableScissor(0, 9, 12, 12);
        verify(graphics).disableScissor();
    }

    @Test public void growingLabelUsesFinalWidthForAutoHeight() {
        var builder = layout(50, """
                <part id="row" width="100%" flex="row" gap="4">
                  <part width="12" height="10"/>
                  <text id="label" flex-grow="1" flex-basis="0" style="text-wrap:word">four five</text>
                </part>
                """);
        assertEquals(34, builder.getElementById("label").getWidth());
        assertEquals(10, builder.getElementById("row").getHeight());
        assertDrawn(builder, "four five");
    }

    @Test public void wrappingIsOptInAndInlineNoneOverridesStylesheet() {
        var builder = layout(12, """
                <styles><style id="label">text-wrap:word</style></styles>
                <text id="label" style="text-wrap:none">one two</text>
                <text id="other">three four</text>
                """);
        assertEquals(9, builder.getElementById("label").getHeight());
        assertEquals(9, builder.getElementById("other").getHeight());
        assertDrawn(builder, "one two", "three four");
    }
}
