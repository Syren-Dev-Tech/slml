package com.github.syren_dev_tech.slml.builder;

import com.google.gson.JsonObject;
import com.github.syren_dev_tech.slml.elements.ButtonElement;
import com.github.syren_dev_tech.slml.elements.PartElement;
import com.github.syren_dev_tech.slml.elements.TextElement;
import com.github.syren_dev_tech.slml.elements.TextureElement;
import com.github.syren_dev_tech.slml.elements.base.BaseUIElement;
import com.github.syren_dev_tech.slml.elements.base.ContainerBase;
import com.github.syren_dev_tech.slml.elements.base.UIElement;
import com.github.syren_dev_tech.slml.elements.inputs.CheckboxElement;
import com.github.syren_dev_tech.slml.elements.inputs.NumericInputElement;
import com.github.syren_dev_tech.slml.elements.inputs.TextInputElement;
import com.github.syren_dev_tech.slml.elements.items.ItemElement;
import com.github.syren_dev_tech.slml.elements.items.ItemNameElement;
import com.github.syren_dev_tech.slml.helpers.Constants;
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
        Constants.ElementTag tag = Constants.ElementTag.fromString(type);

        try {
            UIElement element = switch (tag) {
                case Constants.ElementTag.TEXT -> TextElement.fromXml(xmlElement, font);
                case Constants.ElementTag.BUTTON -> ButtonElement.fromXml(xmlElement, font);
                case Constants.ElementTag.TEXTURE -> TextureElement.fromXml(xmlElement);
                case Constants.ElementTag.ITEM -> ItemElement.fromXml(xmlElement, font);
                case Constants.ElementTag.ITEM_NAME -> ItemNameElement.fromXml(xmlElement, font);
                case Constants.ElementTag.CONTAINER -> xmlParser != null ? ContainerBase.fromXml(xmlElement, font, xmlParser) : ContainerBase.fromXml(xmlElement, font);
                case Constants.ElementTag.PART -> PartElement.fromXml(xmlElement, font);
                case Constants.ElementTag.INPUT_TEXT -> TextInputElement.fromXml(xmlElement, font);
                case Constants.ElementTag.INPUT_NUMERIC -> NumericInputElement.fromXml(xmlElement, font);
                case Constants.ElementTag.INPUT_CHECKBOX -> CheckboxElement.fromXml(xmlElement, font);
                default -> {
                    LOGGER.warn("Unknown UI element type from XML: {}", type);
                    yield null;
                }
            };

            // Apply ID to element if present in XML
            if (element != null) {
                String id = xmlElement.getAttribute(Constants.PROP_ID);
                if (!id.isEmpty() && element instanceof BaseUIElement base) {
                    base.setId(id);
                    if (tag.equals(Constants.ElementTag.BUTTON)) {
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
