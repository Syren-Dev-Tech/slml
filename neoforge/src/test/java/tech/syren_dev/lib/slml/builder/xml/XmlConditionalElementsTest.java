package tech.syren_dev.lib.slml.builder.xml;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import org.junit.Test;
import tech.syren_dev.lib.slml.builder.UIBuilder;

import static org.junit.Assert.*;

/**
 * Tests XML conditional elements ({@code <if>}, {@code <else if="...">}, {@code <else>})
 * across parser and XML-first UI builder paths.
 */
public class XmlConditionalElementsTest {

    @Test
    public void parserEvaluatesIfElseIfElseWithPlaceholders() {
        XMLLayoutParser parser = new XMLLayoutParser();
        parser.setPlaceholder("VALUE", 2);

        String xml = """
                <part id='root' width='200' height='100'>
                  <if condition='{{.VALUE == 1}}'>
                    <text id='branch_one'>One</text>
                  </if>
                  <else if='{{.VALUE == 2}}'>
                    <text id='branch_two'>Two</text>
                  </else>
                  <else>
                    <text id='branch_other'>Other</text>
                  </else>
                </part>
                """;

        JsonObject layout = parser.parseXmlString(xml);
        assertNotNull(layout);
        JsonArray children = layout.getAsJsonArray("children");
        assertNotNull(children);
        assertEquals(1, children.size());

        JsonObject selected = children.get(0).getAsJsonObject();
        assertEquals("branch_two", selected.get("id").getAsString());
        assertEquals("Two", selected.get("text").getAsString());
    }

    @Test
    public void parserEvaluatesLayoutInsideConditionalBranch() {
        XMLLayoutParser parser = new XMLLayoutParser();
        parser.setPlaceholder("SHOW", true);
        parser.setPlaceholder("NAME", "trade-header");

        String xml = """
                <part id='root' width='200' height='100'>
                  <if condition='{{.SHOW}}'>
                    <layout>test:ui/conditional_true</layout>
                  </if>
                  <else>
                    <layout>test:ui/conditional_false</layout>
                  </else>
                </part>
                """;

        JsonObject layout = parser.parseXmlString(xml);
        assertNotNull(layout);
        JsonArray children = layout.getAsJsonArray("children");
        assertNotNull(children);
        assertEquals(1, children.size());

        JsonObject branch = children.get(0).getAsJsonObject();
        assertEquals("layout_true", branch.get("id").getAsString());

        JsonArray nested = branch.getAsJsonArray("children");
        assertNotNull(nested);
        assertEquals(1, nested.size());
        JsonObject nestedText = nested.get(0).getAsJsonObject();
        assertEquals("header_text_true", nestedText.get("id").getAsString());
        assertEquals("True trade_header", nestedText.get("text").getAsString());
    }

    @Test
    public void uiBuilderEvaluatesConditionalLayoutBeforeElementCreation() {
        XMLLayoutParser parser = new XMLLayoutParser();
        parser.setPlaceholder("SHOW", false);
        parser.setPlaceholder("NAME", "trade-header");

        String xml = """
                <part id='root' width='300' height='120'>
                  <if condition='{{.SHOW}}'>
                    <layout>test:ui/conditional_true</layout>
                  </if>
                  <else>
                    <layout>test:ui/conditional_false</layout>
                  </else>
                </part>
                """;

        UIBuilder builder = new UIBuilder(null, parser);
        assertTrue(builder.loadFromXml(parser.parseXmlStringToElement(xml), 300, 120, 1.0));

        assertNull(builder.getElementById("layout_true"));
        assertNotNull(builder.getElementById("layout_false"));
        assertNotNull(builder.getElementById("header_text_false"));
    }
}
