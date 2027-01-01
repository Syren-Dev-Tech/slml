package tech.syren_dev.lib.slml.builder;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import org.junit.Test;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.junit.Assert.assertEquals;

/**
 * Tests for placeholder expression parsing and rendering behavior.
 */
public class PlaceholderEngineTest {

    @Test
    public void dotPathResolvesMapAndListValues() {
        Map<String, Object> context = new HashMap<>();
        context.put("KEY", List.of("first", "second"));

        String rendered = PlaceholderEngine.render("Value={{.KEY.0}}", context);

        assertEquals("Value=first", rendered);
    }

    @Test
    public void dotPathResolvesJsonArrayValues() {
        JsonObject payload = new JsonObject();
        JsonArray values = new JsonArray();
        values.add("alpha");
        values.add("beta");
        payload.add("KEY", values);

        Map<String, Object> context = new HashMap<>();
        context.put("DATA", payload);

        String rendered = PlaceholderEngine.render("{{.DATA.KEY.1}}", context);

        assertEquals("beta", rendered);
    }

    @Test
    public void replaceFilterTransformsResolvedValues() {
        Map<String, Object> context = new HashMap<>();
        context.put("KEY", "trade-item-name");

        String rendered = PlaceholderEngine.render("{{.KEY | replace '-' '_'}}", context);

        assertEquals("trade_item_name", rendered);
    }

    @Test
    public void inlineIfElseRendersExpectedBranch() {
        Map<String, Object> context = new HashMap<>();
        context.put("VALUE", 2);

        String rendered = PlaceholderEngine.render("{{if .VALUE == 1}}one{{else}}other{{end}}", context);

        assertEquals("other", rendered);
    }

    @Test
    public void inlineIfSupportsTruthyBareExpressions() {
        Map<String, Object> context = new HashMap<>();
        context.put("SHOW", true);

        String rendered = PlaceholderEngine.render("{{if .SHOW}}visible{{else}}hidden{{end}}", context);

        assertEquals("visible", rendered);
    }
}
