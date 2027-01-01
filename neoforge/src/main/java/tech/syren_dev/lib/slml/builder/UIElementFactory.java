package tech.syren_dev.lib.slml.builder;

import com.google.gson.JsonObject;
import tech.syren_dev.lib.slml.elements.ButtonElement;
import tech.syren_dev.lib.slml.elements.PartElement;
import tech.syren_dev.lib.slml.elements.TextElement;
import tech.syren_dev.lib.slml.elements.TextureElement;
import tech.syren_dev.lib.slml.elements.base.BaseUIElement;
import tech.syren_dev.lib.slml.elements.base.ContainerBase;
import tech.syren_dev.lib.slml.elements.base.UIElement;
import tech.syren_dev.lib.slml.elements.inputs.CheckboxElement;
import tech.syren_dev.lib.slml.elements.inputs.NumericInputElement;
import tech.syren_dev.lib.slml.elements.inputs.TextInputElement;
import tech.syren_dev.lib.slml.elements.items.ItemElement;
import tech.syren_dev.lib.slml.elements.items.ItemNameElement;
import tech.syren_dev.lib.slml.helpers.Constants;
import net.minecraft.client.gui.Font;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.w3c.dom.Element;

/**
 * Factory responsible for converting XML nodes into concrete {@link UIElement} instances.
 *
 * <p>Creation flow:
 * <ol>
 *   <li>Resolve element type from {@code type} attribute or tag name.</li>
 *   <li>Instantiate the matching SLML element class.</li>
 *   <li>Apply shared metadata (ID, spacing, flex hints, render style).</li>
 * </ol>
 */
public class UIElementFactory {
    /**
     * Utility holder; not meant to be instantiated.
     */
    private UIElementFactory() {
        
    }

    private static final Logger LOGGER = LoggerFactory.getLogger("SLML:UIElementFactory");

    /**
     * Creates a UI element from XML without parser-backed datasource support.
     *
     * @param xmlElement XML node describing the element and its attributes
     * @param font Minecraft font renderer used by text-based elements
     * @return created element instance, or {@code null} if the type is unsupported or invalid
     */
    public static UIElement createElementFromXml(Element xmlElement, Font font) {
        return createElementFromXml(xmlElement, font, null);
    }

    /**
     * Creates a UI element from XML and applies common shared attributes.
     *
     * <p>After type-specific construction, this method applies ID, spacing, flex settings,
     * and render style when the element supports those features.
     *
     * @param xmlElement XML node describing the element and its attributes
     * @param font Minecraft font renderer used by text-based elements
     * @param xmlParser parser instance used when creating parser-aware container nodes
     * @return created element instance, or {@code null} on failure
     */
    public static UIElement createElementFromXml(Element xmlElement, Font font, tech.syren_dev.lib.slml.builder.xml.XMLLayoutParser xmlParser) {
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
                case ITEM, SLOT -> ItemElement.fromXml(xmlElement);
                case PROGRESS, SHAPE -> new tech.syren_dev.lib.slml.elements.ProgressElement(xmlElement, tag == Constants.ElementTag.SHAPE);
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

            
            if (element != null) {
                String id = xmlElement.getAttribute(Constants.PROP_ID);
                if (!id.isEmpty() && element instanceof BaseUIElement base) {
                    base.setId(id);
                }

                
                SpacingParser.applySpacingToElementFromXml(xmlElement, element);

                
                if (element instanceof BaseUIElement base) {
                    if (xmlElement.hasAttribute("flex-grow"))
                        base.setFlexGrow(Integer.parseInt(xmlElement.getAttribute("flex-grow")));
                    if (xmlElement.hasAttribute("flex-shrink"))
                        base.setFlexShrink(Integer.parseInt(xmlElement.getAttribute("flex-shrink")));
                    if (xmlElement.hasAttribute("flex-basis"))
                        base.setFlexBasis(xmlElement.getAttribute("flex-basis"));
                    String styleStr = xmlElement.getAttribute(Constants.PROP_STYLE);
                    if (!styleStr.isEmpty()) {
                        base.setRenderStyle(RenderStyle.fromString(styleStr));
                    }
                }
            }

            return element;
        } catch (Exception e) {
            LOGGER.error("Error creating UI element from XML of type '{}'", type, e);
            return null;
        }
    }

    /**
     * Applies an {@code id} attribute from XML onto a {@link BaseUIElement}.
     *
     * @param xmlElement source XML node that may contain an ID
     * @param element runtime element instance to mutate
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
