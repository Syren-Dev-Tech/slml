package tech.syren_dev.lib.slml.builder;

import com.google.gson.*;
import tech.syren_dev.lib.slml.builder.xml.XMLLayoutParser;
import tech.syren_dev.lib.slml.builder.events.ScrollEvent;
import tech.syren_dev.lib.slml.elements.TextElement;
import tech.syren_dev.lib.slml.elements.ButtonElement;
import tech.syren_dev.lib.slml.elements.base.*;
import org.junit.Test;
import static org.junit.Assert.*;

public class TradeScreenRegressionTest {
    private UIBuilder screen(int width, int count) throws Exception {
        XMLLayoutParser parser = new XMLLayoutParser();
        JsonArray rows = new JsonArray();
        for (int i = 0; i < count; i++) {
            JsonObject row = new JsonObject();
            row.addProperty("trade_level", i + 1);
            row.addProperty("stockpile_count", i * 3);
            row.addProperty("item_rarity_color", "#CCCCCC");
            row.addProperty("trade_output", "minecraft:stone");
            row.addProperty("item_count_per_emerald", 16);
            row.addProperty("trade_emerald_value", 1);
            row.addProperty("buy_disabled", i % 2 == 0);
            row.addProperty("sell_disabled", false);
            rows.add(row);
        }
        parser.setDatasource("available_trades", rows);
        UIBuilder builder = new UIBuilder(null, parser);
        try (var stream = getClass().getResourceAsStream("/data/vwam/ui/villager_trade_screen.xml")) {
            assertTrue(builder.loadFromXml(parser.parseXmlStreamToElement(stream), width, 240, 1));
        }
        return builder;
    }

    private BaseUIElement find(BaseUIElement root, String id) {
        if (id.equals(root.getId())) return root;
        for (BaseUIElement child : root.getChildren()) {
            BaseUIElement found = find(child, id);
            if (found != null) return found;
        }
        return null;
    }

    @Test
    public void wrapsAndScrollsBetweenFixedHeaderAndFooter() throws Exception {
        UIBuilder builder = screen(427, 12);
        var header = builder.getElementById("header");
        var footer = builder.getElementById("footer");
        ContainerBase viewport = (ContainerBase) builder.getElementById("trades_container");
        ContainerBase grid = (ContainerBase) builder.getElementById("trades_grid");
        assertEquals(6, header.getY());
        assertEquals(198, footer.getY());
        assertEquals(48, viewport.getY());
        assertEquals(144, viewport.getHeight());
        assertEquals(12, grid.getFlexChildren().size());
        var first = grid.getFlexChildren().get(0);
        var second = grid.getFlexChildren().get(1);
        var third = grid.getFlexChildren().get(2);
        assertEquals(160, first.getWidth());
        assertEquals(first.getY(), second.getY());
        assertTrue(second.getX() >= first.getX() + first.getWidth());
        assertTrue(third.getY() >= first.getY() + first.getHeight());
        assertTrue(grid.getHeight() > viewport.getHeight());
        assertTrue(viewport.getMaxScrollY() > 0);
        assertTrue(builder.onScrollEvent(new ScrollEvent(30, 80, 0, -1000)));
        assertEquals(viewport.getMaxScrollY(), viewport.getScrollY());
        assertEquals(6, header.getY());
        assertEquals(198, footer.getY());
        assertFalse(builder.onScrollEvent(new ScrollEvent(30, 10, 0, -1)));
        for (int i = 0; i < 12; i++) {
            BaseUIElement card = (BaseUIElement) grid.getFlexChildren().get(i);
            assertEquals(Integer.toString(i + 1), ((TextElement) find(card, "level_value")).getText());
            assertEquals(Integer.toString(i * 3), ((TextElement) find(card, "stockpile_value")).getText());
            assertEquals(i % 2 != 0, ((ButtonElement) find(card, "buy_btn")).isActive());
            var actions = find(card, "action_row");
            var buy = find(card, "buy_section");
            var emerald = find(card, "emerald_display");
            var sell = find(card, "sell_section");
            assertTrue(emerald.getX() >= buy.getX() + buy.getWidth());
            assertTrue(sell.getX() >= emerald.getX() + emerald.getWidth());
            assertTrue(sell.getX() + sell.getWidth() <= actions.getWidth());
        }
    }

    @Test
    public void narrowScreenWrapsToOneColumnAndEmptyScreenDoesNotScroll() throws Exception {
        UIBuilder narrow = screen(240, 3);
        ContainerBase grid = (ContainerBase) narrow.getElementById("trades_grid");
        assertTrue(grid.getFlexChildren().get(1).getY() > grid.getFlexChildren().get(0).getY());
        UIBuilder empty = screen(427, 0);
        assertEquals(0, ((ContainerBase) empty.getElementById("trades_container")).getMaxScrollY());
        assertEquals(198, empty.getElementById("footer").getY());
        narrow.updateScreenDimensions(600, 300, 1);
        assertEquals(258, narrow.getElementById("footer").getY());
        assertEquals(grid.getFlexChildren().get(0).getY(), grid.getFlexChildren().get(2).getY());
        narrow.updateScreenDimensions(240, 240, 1);
        assertTrue(grid.getFlexChildren().get(1).getY() > grid.getFlexChildren().get(0).getY());
        assertEquals(198, narrow.getElementById("footer").getY());
    }

    @Test
    public void inlineRepeatedTemplatesHaveIndependentTextAndAttributeValues() {
        XMLLayoutParser parser = new XMLLayoutParser();
        parser.setPlaceholder("prefix", "Level");
        parser.setDatasource("rows", JsonParser.parseString("[{\"value\":1,\"color\":\"#FF0000\"},{\"value\":2,\"color\":\"#00FF00\"}]").getAsJsonArray());
        UIBuilder builder = new UIBuilder(null, parser);
        assertTrue(builder.loadFromXml(parser.parseXmlStringToElement("""
                <part width="200" height="100" flex-direction="column">
                  <repeated datasource="rows"><text style="color:{{color}}">{{prefix}} {{value}}</text></repeated>
                </part>
                """), 200, 100, 1));
        var rows = builder.getRootContainer().getFlexChildren();
        assertEquals("Level 1", ((TextElement) rows.get(0)).getText());
        assertEquals("Level 2", ((TextElement) rows.get(1)).getText());
        assertEquals(0xFFFF0000, ((TextElement) rows.get(0)).getRenderStyle().getTextColor().intValue());
        assertEquals(0xFF00FF00, ((TextElement) rows.get(1)).getRenderStyle().getTextColor().intValue());
    }

    @Test
    public void clipsOnlyScrollableViewportAndClicksFollowScrollOffset() {
        XMLLayoutParser parser = new XMLLayoutParser();
        UIBuilder builder = new UIBuilder(null);
        assertTrue(builder.loadFromXml(parser.parseXmlStringToElement("""
                <part width="200" height="100" flex-direction="column">
                    <part id="viewport" width="100%" height="50" overflow="auto" padding="5" flex-direction="column">
                        <button id="a" width="100%" height="30"/>
                        <button id="b" width="100%" height="30"/>
                        <button id="c" width="100%" height="30"/>
                    </part>
                </part>
                """), 200, 100, 1));
        ContainerBase viewport = (ContainerBase) builder.getElementById("viewport");
        assertTrue(builder.onScrollEvent(new ScrollEvent(10, 10, 0, -100)));
        assertEquals(50, viewport.getScrollY());
        var graphics = org.mockito.Mockito.mock(net.minecraft.client.gui.GuiGraphics.class,
                org.mockito.Mockito.withSettings().mockMaker("mock-maker-subclass"));
        builder.render(graphics, 0, 0, 0);
        org.mockito.Mockito.verify(graphics).enableScissor(5, 5, 195, 45);
        org.mockito.Mockito.verify(graphics).disableScissor();
        int[] clicks = {0};
        ((ButtonElement) builder.getElementById("c")).setOnClickCallback(() -> clicks[0]++);
        assertTrue(builder.onMouseEvent(new tech.syren_dev.lib.slml.builder.events.MouseEvent("click", 10, 20, 0)));
        assertEquals(1, clicks[0]);
        assertEquals(65, builder.getElementById("c").getY());
    }
}
