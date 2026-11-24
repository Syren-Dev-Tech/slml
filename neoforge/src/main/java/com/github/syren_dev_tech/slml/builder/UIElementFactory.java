package com.github.syren_dev_tech.slml.builder;

import com.google.gson.JsonObject;
import net.minecraft.client.gui.Font;
import net.minecraft.resources.ResourceLocation;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.w3c.dom.Element;

/**
 * Factory for creating UI elements from XML layout definitions.
 */
public class UIElementFactory {
    private UIElementFactory() {
        /* This utility class should not be instantiated */
    }

    private static final Logger LOGGER = LoggerFactory.getLogger("SLML:UIElementFactory");

    /**
     * Create a UI element from an XML element. The element must have a 'type' attribute indicating the element type.
     *
     * @param xmlElement The XML element defining the UI element
     * @param font The Minecraft font renderer
     * @return The created UIElement, or null if creation fails
     */
    public static UIElement createElementFromXml(Element xmlElement, Font font) {
        return createElementFromXml(xmlElement, font, null);
    }

    /**
     * Create a UI element from an XML element with optional XMLLayoutParser for processing <repeated> and <layout> elements.
     *
     * @param xmlElement The XML element defining the UI element
     * @param font The Minecraft font renderer
     * @param xmlParser Optional XMLLayoutParser for datasource management and special element processing
     * @return The created UIElement, or null if creation fails
     */
    public static UIElement createElementFromXml(Element xmlElement, Font font, com.github.syren_dev_tech.slml.builder.xml.XMLLayoutParser xmlParser) {
        String type = xmlElement.getAttribute("type");
        if (type.isEmpty()) {
            type = xmlElement.getTagName().toLowerCase();
        }

        try {
            UIElement element = switch (type) {
                case "text" -> TextElement.fromXml(xmlElement, font);
                case "button" -> ButtonElement.fromXml(xmlElement, font);
                case "texture" -> TextureElement.fromXml(xmlElement);
                case "item" -> ItemElement.fromXml(xmlElement, font);
                case "item-name" -> ItemNameElement.fromXml(xmlElement, font);
                case "container", "part" -> xmlParser != null ? 
                    ContainerElement.fromXml(xmlElement, font, xmlParser) : 
                    ContainerElement.fromXml(xmlElement, font);
                case "input-text", "input_text" -> TextInputElement.fromXml(xmlElement, font);
                case "input-numeric", "input_numeric" -> NumericInputElement.fromXml(xmlElement, font);
                case "input-checkbox", "input_checkbox" -> CheckboxElement.fromXml(xmlElement, font);
                default -> {
                    LOGGER.warn("Unknown UI element type from XML: {}", type);
                    yield null;
                }
            };

            // Apply ID to element if present in XML
            if (element != null) {
                String id = xmlElement.getAttribute("id");
                if (!id.isEmpty() && element instanceof BaseUIElement base) {
                    base.setId(id);
                    if (type.equals("button")) {
                        LOGGER.debug("Button registered with id='{}'", id);
                    }
                }

                // Apply padding and margin from XML
                SpacingParser.applySpacingToElementFromXml(xmlElement, element);
            }

            return element;
        } catch (Exception e) {
            LOGGER.error("Error creating UI element from XML of type '{}'", type, e);
            return null;
        }
    }

    /**
     * Apply ID from XML element to a UI element.
     */
    public static void applyIdToElementFromXml(Element xmlElement, UIElement element) {
        if (!(element instanceof BaseUIElement baseElement)) {
            return;
        }
        String id = xmlElement.getAttribute("id");
        if (!id.isEmpty()) {
            baseElement.setId(id);
        }
    }
}
