package tech.syren_dev.lib.slml.builder.xml;

import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;
import org.w3c.dom.Element;
import org.w3c.dom.Node;
import tech.syren_dev.lib.slml.helpers.Constants;

/** Resolve document-local rules before templates are cloned or converted to UI elements. */
public final class StyleSheet {
    /**
     * Creates a new StyleSheet instance and initializes the internal state required for safe use by callers.
     * @param root the root input used by this operation
     */
    private StyleSheet() {}

    public static Element apply(Element root) {
        var blocks = root.getElementsByTagName("styles");

        if (blocks.getLength() == 0)
            return root;

        Map<String, Map<String, String>> rules = new HashMap<>();

        while (blocks.getLength() > 0) {
            Node block = blocks.item(0);

            for (Node node = block.getFirstChild(); node != null; node = node.getNextSibling()) {
                if (!(node instanceof Element rule))
                    continue;

                String id = rule.getAttribute("id").trim();

                if (!rule.getTagName().equals("style") || id.isEmpty())
                    throw new IllegalArgumentException("Expected <style id=\"...\"> in <styles>");

                merge(rules.computeIfAbsent(id, ignored -> new LinkedHashMap<>()), rule.getTextContent());
            }

            block.getParentNode().removeChild(block);
        }

        resolve(root, rules);

        var elements = root.getElementsByTagName("*");

        for (int i = 0; i < elements.getLength(); i++)
            resolve((Element) elements.item(i), rules);

        return root;
    }

    /**
     * Resolves and returns a computed value from runtime context.
     * @param element the element input used by this operation
     * @param rules the collection of values consumed by this operation
     */
    private static void resolve(Element element, Map<String, Map<String, String>> rules) {
        var rule = rules.get(element.getAttribute("id"));

        if (rule == null)
            return;

        var declarations = new LinkedHashMap<>(rule);

        merge(declarations, element.getAttribute("style"));

        element.setAttribute("style", String.join(";", declarations.values()));
    }

    /**
     * Performs the merge operation for this instance.
     * @param target the collection of values consumed by this operation
     * @param source the string value representing source
     */
    private static void merge(Map<String, String> target, String source) {
        for (String declaration : source.split(";")) {
            String[] pair = declaration.split(":", 2);

            if (pair.length != 2 || pair[0].isBlank() || pair[1].isBlank())
                continue;

            String name = pair[0].trim();
            var known = Constants.StyleValue.fromString(name);
            String key = known == Constants.StyleValue.UNKNOWN ? name.replace("-", "").toLowerCase(Locale.ROOT) : known.value;

            target.put(key, name + ":" + pair[1].trim());
        }
    }
}
