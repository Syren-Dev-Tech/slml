package tech.syren_dev.lib.slml.builder.xml;

import net.minecraft.resources.ResourceLocation;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.InputStream;
import java.util.Map;

/**
 * Layout loader for SLML UI system. Supports XML format with optional JSON format for backward compatibility.
 */
public class XMLAwareLayoutLoader {
    private static final Logger LOGGER = LoggerFactory.getLogger("SLML:XMLAwareLayoutLoader");
    private final XMLLayoutParser xmlParser;

    public XMLAwareLayoutLoader() {
        this.xmlParser = new XMLLayoutParser();
    }

    /**
     * Set a placeholder value that will be used when parsing XML layouts.
     *
     * @param key The placeholder key
     * @param value The value to substitute for {{key}}
     */
    public void setPlaceholder(String key, Object value) {
        xmlParser.setPlaceholder(key, value);
    }

    /**
     * Set multiple placeholders at once.
     *
     * @param placeholders Map of placeholder keys to values
     */
    public void setPlaceholders(Map<String, Object> placeholders) {
        xmlParser.setPlaceholders(placeholders);
    }

    /**
     * Load a layout from resources and parse it to an XML Element. Supports XML format only.
     *
     * @param resourceLocation The resource location (e.g., "slml:ui/trade_element_layout")
     * @return The parsed Element, or null if not found
     */
    public org.w3c.dom.Element loadLayoutAsElement(ResourceLocation resourceLocation) {
        try {
            var runtimeXml = RuntimeLayoutRegistry.get(resourceLocation).orElse(null);
            if (runtimeXml != null && !runtimeXml.isBlank()) {
                return xmlParser.parseXmlStringToElement(runtimeXml);
            }

            ClassLoader loader = XMLAwareLayoutLoader.class.getClassLoader();
            String resourcePath = String.format("data/%s/%s.xml", resourceLocation.getNamespace(), resourceLocation.getPath());

            try (InputStream inputStream = loader.getResourceAsStream(resourcePath)) {
                if (inputStream != null) {
                    return xmlParser.parseXmlStreamToElement(inputStream);
                }
            }
        } catch (Exception e) {
            LOGGER.error("Failed to load layout as element", e);
        }

        return null;
    }

    /**
     * Get the underlying XMLLayoutParser for advanced usage.
     */
    public XMLLayoutParser getXmlParser() {
        return xmlParser;
    }
}
