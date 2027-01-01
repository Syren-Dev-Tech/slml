package tech.syren_dev.lib.slml.builder.xml;

import net.minecraft.resources.ResourceLocation;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.InputStream;
import java.util.Map;

/**
 * Convenience loader that resolves SLML layouts from runtime overrides or packaged resources.
 *
 * <p>Resolution order:
 * <ol>
 *   <li>{@link RuntimeLayoutRegistry} override (if present)</li>
 *   <li>Classpath resource: {@code data/<namespace>/<path>.xml}</li>
 * </ol>
 */
public class XMLAwareLayoutLoader {
    private static final Logger LOGGER = LoggerFactory.getLogger("SLML:XMLAwareLayoutLoader");
    private final XMLLayoutParser xmlParser;

    /**
     * Creates a loader with an internal {@link XMLLayoutParser} instance.
     */
    public XMLAwareLayoutLoader() {
        this.xmlParser = new XMLLayoutParser();
    }

    /**
     * Sets or replaces a single parser placeholder value.
     *
     * @param key placeholder key used by template tokens
     * @param value replacement value injected during parser operations
     */
    public void setPlaceholder(String key, Object value) {
        xmlParser.setPlaceholder(key, value);
    }

    /**
     * Merges multiple placeholder values into the parser context.
     *
     * @param placeholders map of placeholder keys to runtime values
     */
    public void setPlaceholders(Map<String, Object> placeholders) {
        xmlParser.setPlaceholders(placeholders);
    }

    /**
     * Loads a layout as a parsed XML element.
     *
     * @param resourceLocation namespaced layout path (without {@code .xml})
     * @return parsed root element, or {@code null} if no matching layout can be resolved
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
     * Returns the parser used internally by this loader.
     *
     * @return shared parser instance associated with this loader
     */
    public XMLLayoutParser getXmlParser() {
        return xmlParser;
    }
}
