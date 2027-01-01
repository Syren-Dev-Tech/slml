package tech.syren_dev.lib.slml.elements.base;

import tech.syren_dev.lib.slml.builder.layout.GridLayoutConfig;
import tech.syren_dev.lib.slml.builder.layout.GridLayoutEngine;
import tech.syren_dev.lib.slml.builder.xml.XMLLayoutParser;
import tech.syren_dev.lib.slml.builder.RenderStyle;
import tech.syren_dev.lib.slml.elements.TextElement;
import tech.syren_dev.lib.slml.builder.Dimension;
import tech.syren_dev.lib.slml.builder.DimensionParser;
import tech.syren_dev.lib.slml.builder.Spacing;
import tech.syren_dev.lib.slml.builder.UIElementFactory;
import tech.syren_dev.lib.slml.builder.PlaceholderEngine;
import tech.syren_dev.lib.slml.builder.events.*;
import tech.syren_dev.lib.slml.helpers.Constants;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.Font;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.w3c.dom.Element;
import org.w3c.dom.Node;
import org.w3c.dom.NodeList;

import java.util.ArrayList;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;

/**
 * A container element that can hold child elements and support scrolling.
 */
public class ContainerBase extends BaseUIElement {

    private static final Logger LOGGER = LoggerFactory.getLogger("SLML:ContainerElement");

    
    
    private final List<UIElement> flexChildren = new ArrayList<>();

    private int scrollY;
    private boolean scrollable;
    private final Map<UIElement, Dimension[]> declaredSizes = new IdentityHashMap<>();
    private int maxScrollY;
    private int contentHeight;
    private static final int SCROLL_SPEED = 10;

    
    
    private int computedWidth = 0;
    private int computedHeight = 0;
    private int computedX = 0;
    private int computedY = 0;

    /**
     * Updates internal state based on the provided inputs and current configuration.
     */
    public void updateComputedDimensions() {
        
        
        computedX = getX();
        computedY = getY();
        
        
        if (computedWidth == 0) {
            computedWidth = getWidth();
        }
        if (computedHeight == 0) {
            computedHeight = getHeight();
        }
    }

    /**
     * Returns the current width stored on this instance.
     * @return the current width value
     */
    @Override
    public int getWidth() {
        return !getWidthDimension().isPercentage() && super.getWidth() == 0 ? computedWidth : super.getWidth();
    }

    /**
     * Returns the current height stored on this instance.
     * @return the current height value
     */
    @Override
    public int getHeight() {
        return !getHeightDimension().isPercentage() && super.getHeight() == 0 ? computedHeight : super.getHeight();
    }

    /**
     * Returns the current computed width stored on this instance.
     * @return the current computed width value
     */
    public int getComputedWidth() {
        return getWidth();
    }

    /**
     * Returns the current computed height stored on this instance.
     * @return the current computed height value
     */
    public int getComputedHeight() {
        return getHeight();
    }

    /**
     * Returns the current computed x stored on this instance.
     * @return the current computed x value
     */
    private int getComputedX() {
        return computedX != 0 ? computedX : getX();
    }

    /**
     * Returns the current computed y stored on this instance.
     * @return the current computed y value
     */
    private int getComputedY() {
        return computedY != 0 ? computedY : getY();
    }

    /**
     * Updates the computed width setting used by this instance in subsequent operations.
     * @param width the width in pixels for the target region
     */
    private void setComputedWidth(int width) {
        this.computedWidth = width;
        setWidth(width);
    }

    /**
     * Updates the computed height setting used by this instance in subsequent operations.
     * @param height the height in pixels for the target region
     */
    private void setComputedHeight(int height) {
        this.computedHeight = height;
        setHeight(height);
    }

    
    public FlexLayoutConfig flexLayout;
    public final Map<UIElement, ChildFlowFlags> childFlowFlags = new IdentityHashMap<>();

    
    public GridLayoutConfig gridLayout;

    
    protected static class FlexLayoutConfig {
        Constants.FlexDirectionValue direction = Constants.FlexDirectionValue.COLUMN;
        Constants.JustifyContentValue justify = Constants.JustifyContentValue.FLEX_START;
        Constants.AlignItemsValue alignItems = Constants.AlignItemsValue.STRETCH;
        Constants.AlignContentValue alignContent = Constants.AlignContentValue.STRETCH;
        Constants.FlexWrapValue wrap = Constants.FlexWrapValue.NOWRAP;

        int gap = 0;
        int rowGap = -1; 
        int columnGap = -1; 
        int paddingTop = 0;
        int paddingRight = 0;
        int paddingBottom = 0;
        int paddingLeft = 0;
    }

    protected static class ChildFlowFlags {
        final boolean autoX;
        final boolean autoY;

        /**
         * Creates a new ChildFlowFlags instance and initializes the internal state required for safe use by callers.
         * @param autoX true to enable auto x; false to disable it
         * @param autoY true to enable auto y; false to disable it
         */
        ChildFlowFlags(boolean autoX, boolean autoY) {
            this.autoX = autoX;
            this.autoY = autoY;
        }
    }

    /**
     * Creates a new ContainerBase instance and initializes the internal state required for safe use by callers.
     * @param x the horizontal coordinate in pixels
     * @param y the vertical coordinate in pixels
     * @param width the width in pixels for the target region
     * @param height the height in pixels for the target region
     */
    public ContainerBase(int x, int y, int width, int height) {
        super(x, y, width, height);

        this.scrollY = 0;
        this.maxScrollY = 0;
        this.contentHeight = 0;
        this.flexLayout = null;
        this.gridLayout = null;
    }

    /**
     * Creates a new ContainerBase instance and initializes the internal state required for safe use by callers.
     * @param x the horizontal coordinate in pixels
     * @param y the vertical coordinate in pixels
     * @param width the width in pixels for the target region
     * @param height the height in pixels for the target region
     */
    public ContainerBase(Dimension x, Dimension y, Dimension width, Dimension height) {
        super(x, y, width, height);

        this.scrollY = 0;
        this.maxScrollY = 0;
        this.contentHeight = 0;
        this.flexLayout = null;
        this.gridLayout = null;
    }

    /**
     * Creates and returns an instance from the provided xml source data.
     * @param xmlElement the XML element that provides source attributes and child nodes
     * @param font the font renderer used to measure and draw text
     * @return the computed result produced by this operation
     */
    public static ContainerBase fromXml(Element xmlElement, Font font) {
        if (xmlElement == xmlElement.getOwnerDocument().getDocumentElement()) {
            tech.syren_dev.lib.slml.builder.xml.StyleSheet.apply(xmlElement);
        }
        resolveConditionalBlocks(xmlElement, java.util.Collections.emptyMap());

        ContainerBase container = createContainerWithDimensions(xmlElement);
        LOGGER.trace("Creating container: x={} y={} w={} h={}", container.x, container.y, container.width, container.height);

        container.scrollable = "auto".equals(xmlElement.getAttribute("overflow")) || "scroll".equals(xmlElement.getAttribute("overflow"));
        parseContainerId(xmlElement, container);
        parseFlexGrow(xmlElement, container);
        parseRenderStyle(xmlElement, container);
        parseFlexLayout(xmlElement, container);
        tech.syren_dev.lib.slml.builder.SpacingParser.applySpacingToElementFromXml(xmlElement, container);
        parseGridLayout(xmlElement, container);
        loadContainerChildren(xmlElement, font, container);

        
        
        
        return container;
    }

    /**
     * Creates and returns a configured object using the provided inputs.
     * @param xmlElement the XML element that provides source attributes and child nodes
     * @return the computed result produced by this operation
     */
    private static ContainerBase createContainerWithDimensions(Element xmlElement) {
        Dimension[] dims = DimensionParser.parseAllDimensionsFromXmlWithAutoDefaults(xmlElement, 0, 0);
        return new ContainerBase(dims[0], dims[1], dims[2], dims[3]);
    }

    /**
     * Parses the provided input value into the internal type expected by this API.
     * @param xmlElement the XML element that provides source attributes and child nodes
     * @param container the container input used by this operation
     */
    private static void parseContainerId(Element xmlElement, ContainerBase container) {
        String id = xmlElement.getAttribute(Constants.PROP_ID);
        if (!id.isEmpty()) {
            container.setId(id);
            LOGGER.trace("Container ID set: {}", id);
        }
    }

    /**
     * Parses the provided input value into the internal type expected by this API.
     * @param xmlElement the XML element that provides source attributes and child nodes
     * @param container the container input used by this operation
     */
    private static void parseFlexGrow(Element xmlElement, ContainerBase container) {
        parseFlexGrowAttribute(xmlElement, container, Constants.PROP_FLEX_GROW_INTERNAL, "Container " + Constants.PROP_FLEX_GROW_INTERNAL + " set: {}");
        parseFlexGrowAttribute(xmlElement, container, Constants.PROP_FLEX_GROW, "Container " + Constants.PROP_FLEX_GROW + " set: {}");
    }

    /**
     * Parses the provided input value into the internal type expected by this API.
     * @param xmlElement the XML element that provides source attributes and child nodes
     * @param container the container input used by this operation
     * @param attrName the string value representing attr name
     * @param logMsg the string value representing log msg
     */
    private static void parseFlexGrowAttribute(Element xmlElement, ContainerBase container, String attrName, String logMsg) {
        String flexGrowStr = xmlElement.getAttribute(attrName);
        if (!flexGrowStr.isEmpty()) {
            try {
                int flexGrow = Integer.parseInt(flexGrowStr);
                container.setFlexGrow(flexGrow);
                LOGGER.trace(logMsg, flexGrow);
            } catch (NumberFormatException e) {
                LOGGER.warn("Failed to parse {}: {}", attrName, flexGrowStr);
            }
        }
    }

    /**
     * Parses the provided input value into the internal type expected by this API.
     * @param xmlElement the XML element that provides source attributes and child nodes
     * @param container the container input used by this operation
     */
    private static void parseRenderStyle(Element xmlElement, ContainerBase container) {
        String styleStr = xmlElement.getAttribute(Constants.PROP_STYLE);
        if (!styleStr.isEmpty()) {
            RenderStyle style = RenderStyle.fromString(styleStr);
            container.setRenderStyle(style);
            LOGGER.trace("Container renderStyle parsed");
        }
    }

    /**
     * Parses the provided input value into the internal type expected by this API.
     * @param xmlElement the XML element that provides source attributes and child nodes
     * @param container the container input used by this operation
     */
    private static void parseFlexLayout(Element xmlElement, ContainerBase container) {
        Element flexLayoutElem = getFirstChildElementByName(xmlElement, "flexLayout");
        if (flexLayoutElem != null) {
            container.flexLayout = parseFlexLayoutFromXml(flexLayoutElem);
            LOGGER.trace("Container flexLayout loaded: direction={}, gap={}", container.flexLayout.direction, container.flexLayout.gap);
        } else {
            parseFlexLayoutAttributes(xmlElement, container);
        }
    }

    /**
     * Parses the provided input value into the internal type expected by this API.
     * @param xmlElement the XML element that provides source attributes and child nodes
     * @param container the container input used by this operation
     */
    private static void parseFlexLayoutAttributes(Element xmlElement, ContainerBase container) {
        if (container.flexLayout == null) {
            container.flexLayout = new FlexLayoutConfig();
        }

        parseFlexDirection(xmlElement, container);
        parseJustifyContent(xmlElement, container);
        parseAlignItems(xmlElement, container);
        parseAlignContent(xmlElement, container);
        parseGapAttributes(xmlElement, container);
        parseFlexWrap(xmlElement, container);
        parseFlexLayoutPaddingFromStyle(xmlElement, container);
    }

    /**
     * Parses the provided input value into the internal type expected by this API.
     * @param xmlElement the XML element that provides source attributes and child nodes
     * @param container the container input used by this operation
     */
    private static void parseFlexDirection(Element xmlElement, ContainerBase container) {
        String flexDir = XMLLayoutParser.flexDirection(xmlElement);
        container.flexLayout.direction = Constants.FlexDirectionValue.fromString(flexDir);
    }

    /**
     * Parses the provided input value into the internal type expected by this API.
     * @param xmlElement the XML element that provides source attributes and child nodes
     * @param container the container input used by this operation
     */
    private static void parseJustifyContent(Element xmlElement, ContainerBase container) {
        String justify = xmlElement.getAttribute(Constants.PROP_JUSTIFY_CONTENT);
        container.flexLayout.justify = Constants.JustifyContentValue.fromString(justify);
    }

    /**
     * Parses the provided input value into the internal type expected by this API.
     * @param xmlElement the XML element that provides source attributes and child nodes
     * @param container the container input used by this operation
     */
    private static void parseAlignItems(Element xmlElement, ContainerBase container) {
        String alignItems = xmlElement.getAttribute(Constants.PROP_ALIGN_ITEMS);
        container.flexLayout.alignItems = Constants.AlignItemsValue.fromString(alignItems);
    }

    /**
     * Parses the provided input value into the internal type expected by this API.
     * @param xmlElement the XML element that provides source attributes and child nodes
     * @param container the container input used by this operation
     */
    private static void parseAlignContent(Element xmlElement, ContainerBase container) {
        String alignContent = xmlElement.getAttribute(Constants.PROP_ALIGN_CONTENT);
        if (alignContent.isEmpty()) {
            alignContent = xmlElement.getAttribute("alignContent");
        }
        container.flexLayout.alignContent = Constants.AlignContentValue.fromString(alignContent);
    }

    /**
     * Parses the provided input value into the internal type expected by this API.
     * @param xmlElement the XML element that provides source attributes and child nodes
     * @param container the container input used by this operation
     */
    private static void parseGapAttributes(Element xmlElement, ContainerBase container) {
        parseGapAttribute(xmlElement, container, Constants.PROP_GAP, "gap", "Container gap set: {}");
        parseGapAttribute(xmlElement, container, Constants.PROP_ROW_GAP, "rowGap", null);
        parseGapAttribute(xmlElement, container, Constants.PROP_COLUMN_GAP, "columnGap", null);
    }

    /**
     * Parses the provided input value into the internal type expected by this API.
     * @param xmlElement the XML element that provides source attributes and child nodes
     * @param container the container input used by this operation
     * @param attrName the string value representing attr name
     * @param fieldName the string value representing field name
     * @param logMsg the string value representing log msg
     */
    private static void parseGapAttribute(Element xmlElement, ContainerBase container, String attrName, String fieldName, String logMsg) {
        String gapStr = xmlElement.getAttribute(attrName);
        if (!gapStr.isEmpty()) {
            try {
                if (container.flexLayout == null) {
                    container.flexLayout = new FlexLayoutConfig();
                }
                int gapValue = Integer.parseInt(gapStr);
                setGapField(container.flexLayout, fieldName, gapValue);
                if (logMsg != null) {
                    LOGGER.trace(logMsg, gapValue);
                }
            } catch (NumberFormatException e) {
                LOGGER.warn("Failed to parse {}: {}", attrName, gapStr);
            }
        }
    }

    /**
     * Updates the gap field setting used by this instance in subsequent operations.
     * @param flexLayout the flex layout input used by this operation
     * @param fieldName the string value representing field name
     * @param value the value to assign, parse, or otherwise process
     */
    private static void setGapField(FlexLayoutConfig flexLayout, String fieldName, int value) {
        switch (fieldName) {
            case "gap" -> flexLayout.gap = value;
            case "rowGap" -> flexLayout.rowGap = value;
            case "columnGap" -> flexLayout.columnGap = value;
        }
    }

    /**
     * Parses the provided input value into the internal type expected by this API.
     * @param xmlElement the XML element that provides source attributes and child nodes
     * @param container the container input used by this operation
     */
    private static void parseFlexWrap(Element xmlElement, ContainerBase container) {
        String wrap = xmlElement.getAttribute(Constants.PROP_FLEX_WRAP);
        if (wrap.isEmpty()) {
            wrap = xmlElement.getAttribute("wrap");
        }
        container.flexLayout.wrap = Constants.FlexWrapValue.fromString(wrap);
    }

    /**
     * Parses the provided input value into the internal type expected by this API.
     * @param xmlElement the XML element that provides source attributes and child nodes
     * @param container the container input used by this operation
     */
    private static void parseFlexLayoutPaddingFromStyle(Element xmlElement, ContainerBase container) {
        String styleStr = xmlElement.getAttribute(Constants.PROP_STYLE);
        if (styleStr.isEmpty() || container.flexLayout == null) {
            return;
        }

        
        String paddingPattern = "padding:\\s*(\\d+(?:\\s+\\d+)*)";
        java.util.regex.Pattern pattern = java.util.regex.Pattern.compile(paddingPattern);
        java.util.regex.Matcher matcher = pattern.matcher(styleStr);

        if (matcher.find()) {
            String paddingValue = matcher.group(1).trim();
            String[] parts = paddingValue.split("\\s+");

            try {
                if (parts.length == 1) {
                    
                    int padding = Integer.parseInt(parts[0]);
                    container.flexLayout.paddingTop = padding;
                    container.flexLayout.paddingRight = padding;
                    container.flexLayout.paddingBottom = padding;
                    container.flexLayout.paddingLeft = padding;
                } else if (parts.length == 2) {
                    
                    int vertical = Integer.parseInt(parts[0]);
                    int horizontal = Integer.parseInt(parts[1]);
                    container.flexLayout.paddingTop = vertical;
                    container.flexLayout.paddingBottom = vertical;
                    container.flexLayout.paddingLeft = horizontal;
                    container.flexLayout.paddingRight = horizontal;
                } else if (parts.length == 4) {
                    
                    container.flexLayout.paddingTop = Integer.parseInt(parts[0]);
                    container.flexLayout.paddingRight = Integer.parseInt(parts[1]);
                    container.flexLayout.paddingBottom = Integer.parseInt(parts[2]);
                    container.flexLayout.paddingLeft = Integer.parseInt(parts[3]);
                }
                LOGGER.trace("Container padding from style: top={}, right={}, bottom={}, left={}", container.flexLayout.paddingTop, container.flexLayout.paddingRight, container.flexLayout.paddingBottom, container.flexLayout.paddingLeft);
            } catch (NumberFormatException e) {
                LOGGER.warn("Failed to parse padding value from style: {}", paddingValue);
            }
        }
    }

    /**
     * Parses the provided input value into the internal type expected by this API.
     * @param xmlElement the XML element that provides source attributes and child nodes
     * @param container the container input used by this operation
     */
    private static void parseGridLayout(Element xmlElement, ContainerBase container) {
        Element gridLayoutElem = getFirstChildElementByName(xmlElement, "gridLayout");
        if (gridLayoutElem != null) {
            container.gridLayout = GridLayoutConfig.fromXml(gridLayoutElem);
            LOGGER.trace("Container gridLayout loaded: columns={}, rows={}", container.gridLayout.getTemplateColumns(), container.gridLayout.getTemplateRows());
        }
    }

    /**
     * Loads and prepares runtime data from the provided source context.
     * @param xmlElement the XML element that provides source attributes and child nodes
     * @param font the font renderer used to measure and draw text
     * @param container the container input used by this operation
     */
    private static void loadContainerChildren(Element xmlElement, Font font, ContainerBase container) {
        NodeList childNodes = xmlElement.getChildNodes();
        LOGGER.trace("Found {} child nodes", childNodes.getLength());

        int childCount = 0;
        for (int i = 0; i < childNodes.getLength(); i++) {
            if (childNodes.item(i) instanceof Element childElem) {
                if (processContainerChild(childElem, font, container)) {
                    childCount++;
                }
            }
        }

        LOGGER.trace("Successfully loaded {} child elements", childCount);
    }

    /**
     * Computes and returns the process container child operation for this instance.
     * @param childElem the child elem input used by this operation
     * @param font the font renderer used to measure and draw text
     * @param container the container input used by this operation
     * @return true if the requested condition is met; otherwise, false
     */
    private static boolean processContainerChild(Element childElem, Font font, ContainerBase container) {
        String tagName = childElem.getTagName();
        Constants.ElementTag tag = Constants.ElementTag.fromString(tagName);

        if (Constants.ElementTag.isStructural(tag)) {
            LOGGER.trace("Skipping special element: {}", tagName);
            return false;
        }

        UIElement child = UIElementFactory.createElementFromXml(childElem, font);
        if (child == null) {
            LOGGER.trace("Skipped non-renderable element: {} (this is normal for templates)", childElem.getTagName());
            return false;
        }

        applyGridPlacementIfNeeded(childElem, container, child);
        addChildToContainer(childElem, container, child);
        return true;
    }

    /**
     * Applies the requested transformation to this object and related child state.
     * @param childElem the child elem input used by this operation
     * @param container the container input used by this operation
     * @param child the child input used by this operation
     */
    private static void applyGridPlacementIfNeeded(Element childElem, ContainerBase container, UIElement child) {
        if (!(child instanceof BaseUIElement baseChild) || container.gridLayout == null) {
            return;
        }

        String gridColumn = childElem.getAttribute(Constants.PROP_GRID_COLUMN);
        if (!gridColumn.isEmpty()) {
            baseChild.setGridColumn(gridColumn);
        }
        String gridRow = childElem.getAttribute(Constants.PROP_GRID_ROW);
        if (!gridRow.isEmpty()) {
            baseChild.setGridRow(gridRow);
        }
    }

    /**
     * Adds the provided value to this object and updates dependent state.
     * @param childElem the child elem input used by this operation
     * @param container the container input used by this operation
     * @param child the child input used by this operation
     */
    private static void addChildToContainer(Element childElem, ContainerBase container, UIElement child) {
        boolean autoX = container.flexLayout != null && childElem.getAttribute(Constants.PROP_X).isEmpty();
        boolean autoY = container.flexLayout != null && childElem.getAttribute(Constants.PROP_Y).isEmpty();
        container.addChild(child, autoX, autoY);
    }

    /**
     * Creates and returns an instance from the provided xml source data.
     * @param xmlElement the XML element that provides source attributes and child nodes
     * @param font the font renderer used to measure and draw text
     * @param xmlParser the xml parser input used by this operation
     * @return the computed result produced by this operation
     */
    public static ContainerBase fromXml(Element xmlElement, Font font, XMLLayoutParser xmlParser) {
        if (xmlParser != null) {
            xmlElement = (Element) xmlElement.cloneNode(true);
            tech.syren_dev.lib.slml.builder.xml.StyleSheet.apply(xmlElement);
            java.util.Map<String, Object> placeholders = getPlaceholderValues(xmlParser);
            substituteXmlAttributePlaceholders(xmlElement, placeholders);
            resolveConditionalBlocks(xmlElement, placeholders);
        }
        ContainerBase container = fromXml(xmlElement, font);

        if (container == null) {
            LOGGER.error("Failed to load base container from XML");
            return null;
        }

        
        if (xmlParser != null) {
            try {
                processRepeatedElementsRecursive(xmlElement, font, xmlParser, container);
                
                markAllContainersDirty(container);
                LOGGER.trace("Marked all containers dirty after processing repeated elements");
            } catch (Exception e) {
                LOGGER.error("Error processing special elements (<repeated>/<layout>): {}", e.getMessage());
            }
        }

        return container;
    }

    /**
     * Marks state as dirty so dependent layout or caches are recomputed later.
     * @param element the element input used by this operation
     */
    private static void markAllContainersDirty(BaseUIElement element) {
        if (element instanceof ContainerBase container) {
            int childCount = container.getFlexChildren().size();
            LOGGER.trace("Marking container '{}' as dirty (has {} children)", container.getId() != null ? container.getId() : "unnamed", childCount);
            container.markLayoutDirty("processRepeatedElements");
            for (UIElement child : container.getFlexChildren()) {
                if (child instanceof BaseUIElement baseChild) {
                    markAllContainersDirty(baseChild);
                }
            }
        }
    }

    /**
     * Performs the process repeated elements recursive operation for this instance.
     * @param xmlElement the XML element that provides source attributes and child nodes
     * @param font the font renderer used to measure and draw text
     * @param xmlParser the xml parser input used by this operation
     * @param container the container input used by this operation
     */
    private static void processRepeatedElementsRecursive(Element xmlElement, Font font, XMLLayoutParser xmlParser, ContainerBase container) {
        NodeList childNodes = xmlElement.getChildNodes();
        for (int i = 0; i < childNodes.getLength(); i++) {
            if (childNodes.item(i) instanceof Element childElem) {
                processXmlChild(childElem, font, xmlParser, container);
            }
        }
    }

    /**
     * Performs the process xml child operation for this instance.
     * @param childElem the child elem input used by this operation
     * @param font the font renderer used to measure and draw text
     * @param xmlParser the xml parser input used by this operation
     * @param container the container input used by this operation
     */
    private static void processXmlChild(Element childElem, Font font, XMLLayoutParser xmlParser, ContainerBase container) {
        String tagName = childElem.getTagName();
        Constants.ElementTag tag = Constants.ElementTag.fromString(tagName);

        switch (tag) {
            case Constants.ElementTag.REPEATED: {
                LOGGER.debug("Processing <repeated> element");
                processRepeatedElement(childElem, font, xmlParser, container);
                break;
            }
            case Constants.ElementTag.LAYOUT: {
                LOGGER.debug("Processing <layout> element");
                processLayoutElement(childElem, font, xmlParser, container);
                break;
            }
            default: {
                if (Constants.ElementTag.isContainer(tag)) {
                    processChildContainer(childElem, font, xmlParser, container);
                }
                break;
            }
        }
    }

    /**
     * Performs the process child container operation for this instance.
     * @param childElem the child elem input used by this operation
     * @param font the font renderer used to measure and draw text
     * @param xmlParser the xml parser input used by this operation
     * @param container the container input used by this operation
     */
    private static void processChildContainer(Element childElem, Font font, XMLLayoutParser xmlParser, ContainerBase container) {
        String childId = childElem.getAttribute("id");
        if (childId.isEmpty()) {
            return;
        }

        ContainerBase childContainer = findChildContainerById(container, childId);
        if (childContainer != null) {
            LOGGER.debug("Recursing into child container '{}' to process its <repeated> elements", childId);
            processRepeatedElementsRecursive(childElem, font, xmlParser, childContainer);
        }
    }

    /**
     * Finds and returns the first matching value for the requested criteria.
     * @param container the container input used by this operation
     * @param id the string value representing id
     * @return the matching child container by id value, or null when no match is available
     */
    private static ContainerBase findChildContainerById(ContainerBase container, String id) {
        if (container.flexChildren == null || container.flexChildren.isEmpty()) {
            return null;
        }
        for (UIElement child : container.flexChildren) {
            if (child instanceof ContainerBase childContainer && childContainer.id != null && childContainer.id.equals(id)) {
                return childContainer;
            }
        }
        return null;
    }

    /**
     * Performs the process repeated element operation for this instance.
     * @param repeatedElem the repeated elem input used by this operation
     * @param font the font renderer used to measure and draw text
     * @param xmlParser the xml parser input used by this operation
     * @param container the container input used by this operation
     */
    private static void processRepeatedElement(Element repeatedElem, Font font, XMLLayoutParser xmlParser, ContainerBase container) {
        String datasourceId = repeatedElem.getAttribute(Constants.PROP_DATASOURCE);
        if (!validateDatasourceId(datasourceId)) {
            return;
        }

        com.google.gson.JsonArray datasource = xmlParser.getDatasource(datasourceId);
        if (!validateDatasource(datasource, datasourceId, xmlParser)) {
            return;
        }

        LOGGER.debug("Expanding <repeated> with datasource '{}' containing {} items", datasourceId, datasource.size());
        expandRepeatedItems(repeatedElem, font, xmlParser, container, datasource);
    }

    /**
     * Validates the current state and enforces the expected constraints.
     * @param datasourceId the identifier for datasource
     * @return true if the requested condition is met; otherwise, false
     */
    private static boolean validateDatasourceId(String datasourceId) {
        if (datasourceId == null || datasourceId.isEmpty()) {
            LOGGER.warn("<repeated> element has no datasource attribute");
            return false;
        }
        LOGGER.debug("Processing <repeated> element with datasource='{}'", datasourceId);
        return true;
    }

    /**
     * Validates the current state and enforces the expected constraints.
     * @param datasource the datasource input used by this operation
     * @param datasourceId the identifier for datasource
     * @param xmlParser the xml parser input used by this operation
     * @return true if the requested condition is met; otherwise, false
     */
    private static boolean validateDatasource(com.google.gson.JsonArray datasource, String datasourceId, XMLLayoutParser xmlParser) {
        if (datasource == null) {
            LOGGER.warn("Datasource '{}' not found in parser", datasourceId);
            LOGGER.warn("Available datasources: {}", xmlParser.getLoadedDatasources().keySet());
            return false;
        }

        if (datasource.size() == 0) {
            LOGGER.debug("Datasource '{}' is empty, no items to repeat", datasourceId);
            return false;
        }

        return true;
    }

    /**
     * Performs the expand repeated items operation for this instance.
     * @param repeatedElem the repeated elem input used by this operation
     * @param font the font renderer used to measure and draw text
     * @param xmlParser the xml parser input used by this operation
     * @param container the container input used by this operation
     * @param datasource the datasource input used by this operation
     */
    private static void expandRepeatedItems(Element repeatedElem, Font font, XMLLayoutParser xmlParser, ContainerBase container, com.google.gson.JsonArray datasource) {
        for (int itemIdx = 0; itemIdx < datasource.size(); itemIdx++) {
            com.google.gson.JsonElement itemElement = datasource.get(itemIdx);
            processRepeatedItemChildren(repeatedElem, font, xmlParser, container, itemElement, itemIdx);
        }
    }

    /**
     * Performs the process repeated item children operation for this instance.
     * @param repeatedElem the repeated elem input used by this operation
     * @param font the font renderer used to measure and draw text
     * @param xmlParser the xml parser input used by this operation
     * @param container the container input used by this operation
     * @param itemElement the item element input used by this operation
     * @param itemIdx the numeric item idx value used during computation
     */
    private static void processRepeatedItemChildren(Element repeatedElem, Font font, XMLLayoutParser xmlParser, ContainerBase container, com.google.gson.JsonElement itemElement, int itemIdx) {
        NodeList childNodes = repeatedElem.getChildNodes();
        for (int i = 0; i < childNodes.getLength(); i++) {
            if (childNodes.item(i) instanceof Element childElem) {
                processRepeatedChild(childElem, font, xmlParser, container, itemElement, itemIdx);
            }
        }
    }

    /**
     * Performs the process repeated child operation for this instance.
     * @param childElem the child elem input used by this operation
     * @param font the font renderer used to measure and draw text
     * @param xmlParser the xml parser input used by this operation
     * @param container the container input used by this operation
     * @param itemElement the item element input used by this operation
     * @param itemIdx the numeric item idx value used during computation
     */
    private static void processRepeatedChild(Element childElem, Font font, XMLLayoutParser xmlParser, ContainerBase container, com.google.gson.JsonElement itemElement, int itemIdx) {
        String childTagName = childElem.getTagName().toLowerCase();
        Constants.ElementTag childTag = Constants.ElementTag.fromString(childTagName);

        if (shouldSkipRepeatedChild(childTag)) {
            return;
        }

        if (Constants.ElementTag.LAYOUT.equals(childTag)) {
            processRepeatedLayout(childElem, font, xmlParser, container, itemElement, itemIdx);
        } else {
            Element copy = (Element) childElem.cloneNode(true);
            substituteXmlAttributePlaceholders(copy, getPlaceholderValues(createItemParser(xmlParser, itemElement)));
            processRepeatedDirectElement(copy, font, container, itemElement);
        }
    }

    /**
     * Computes and returns the should skip repeated child operation for this instance.
     * @param childTag the child tag input used by this operation
     * @return true if the requested condition is met; otherwise, false
     */
    private static boolean shouldSkipRepeatedChild(Constants.ElementTag childTag) {
        return childTag.equals(Constants.ElementTag.DATASOURCE) || childTag.equals(Constants.ElementTag.REPEATED);
    }

    /**
     * Performs the process repeated layout operation for this instance.
     * @param childElem the child elem input used by this operation
     * @param font the font renderer used to measure and draw text
     * @param xmlParser the xml parser input used by this operation
     * @param container the container input used by this operation
     * @param itemElement the item element input used by this operation
     * @param itemIdx the numeric item idx value used during computation
     */
    private static void processRepeatedLayout(Element childElem, Font font, XMLLayoutParser xmlParser, ContainerBase container, com.google.gson.JsonElement itemElement, int itemIdx) {
        String layoutRef = childElem.getTextContent().trim();
        if (layoutRef.isEmpty()) {
            return;
        }

        UIElement layoutElement = loadLayoutForRepeatedItem(layoutRef, font, xmlParser, itemElement);
        if (layoutElement != null) {
            addRepeatedChildToContainer(container, layoutElement, childElem);
            LOGGER.trace("Added repeated item from layout '{}' (item {})", layoutRef, itemIdx);
        }
    }

    /**
     * Performs the process repeated direct element operation for this instance.
     * @param childElem the child elem input used by this operation
     * @param font the font renderer used to measure and draw text
     * @param container the container input used by this operation
     * @param itemElement the item element input used by this operation
     */
    private static void processRepeatedDirectElement(Element childElem, Font font, ContainerBase container, com.google.gson.JsonElement itemElement) {
        logItemPlaceholders(itemElement);

        try {
            UIElement childElement = UIElementFactory.createElementFromXml(childElem, font);
            if (childElement != null) {
                addRepeatedChildToContainer(container, childElement, childElem);
            }
        } catch (Exception e) {
            LOGGER.warn("Failed to create repeated child element: {}", e.getMessage());
        }
    }

    /**
     * Performs the log item placeholders operation for this instance.
     * @param itemElement the item element input used by this operation
     */
    private static void logItemPlaceholders(com.google.gson.JsonElement itemElement) {
        if (itemElement.isJsonObject()) {
            com.google.gson.JsonObject itemObj = itemElement.getAsJsonObject();
            for (String key : itemObj.keySet()) {
                com.google.gson.JsonElement value = itemObj.get(key);
                if (value != null && value.isJsonPrimitive()) {
                    String strValue = value.getAsString();
                    LOGGER.trace("  Item placeholder: {} = {}", key, strValue);
                }
            }
        }
    }

    /**
     * Adds the provided value to this object and updates dependent state.
     * @param container the container input used by this operation
     * @param childElement the child element input used by this operation
     * @param childElem the child elem input used by this operation
     */
    private static void addRepeatedChildToContainer(ContainerBase container, UIElement childElement, Element childElem) {
        boolean autoX = container.flexLayout != null && childElem.getAttribute("x").isEmpty();
        boolean autoY = container.flexLayout != null && childElem.getAttribute("y").isEmpty();
        container.addChild(childElement, autoX, autoY);
    }

    /**
     * Performs the process layout element operation for this instance.
     * @param layoutElem the layout elem input used by this operation
     * @param font the font renderer used to measure and draw text
     * @param xmlParser the xml parser input used by this operation
     * @param container the container input used by this operation
     */
    private static void processLayoutElement(Element layoutElem, Font font, XMLLayoutParser xmlParser, ContainerBase container) {
        String layoutRef = layoutElem.getTextContent().trim();
        if (layoutRef.isEmpty()) {
            LOGGER.warn("<layout> element has no content");
            return;
        }

        LOGGER.trace("Processing single <layout> element: {}", layoutRef);
        UIElement layoutElement = loadLayoutElement(layoutRef, font, xmlParser);
        if (layoutElement != null) {
            
            boolean autoX = container.flexLayout != null && layoutElem.getAttribute("x").isEmpty();
            boolean autoY = container.flexLayout != null && layoutElem.getAttribute("y").isEmpty();
            container.addChild(layoutElement, autoX, autoY);
            LOGGER.trace("Added layout element from '{}'", layoutRef);
        }
    }

    /**
     * Loads and prepares runtime data from the provided source context.
     * @param layoutRef the string value representing layout ref
     * @param font the font renderer used to measure and draw text
     * @param xmlParser the xml parser input used by this operation
     * @return the computed result produced by this operation
     */
    private static UIElement loadLayoutElement(String layoutRef, Font font, XMLLayoutParser xmlParser) {
        try {
            LOGGER.trace("Loading layout element: {}", layoutRef);

            org.w3c.dom.Element layoutElem = xmlParser.loadLayoutElement(layoutRef);
            if (layoutElem == null) {
                LOGGER.warn("Failed to resolve layout XML for reference: {}", layoutRef);
                return null;
            }

            substituteXmlAttributePlaceholders(layoutElem, getPlaceholderValues(xmlParser));
            UIElement element = UIElementFactory.createElementFromXml(layoutElem, font);
            LOGGER.trace("Loaded layout element from reference: {}", layoutRef);
            return element;
        } catch (Exception e) {
            LOGGER.error("Error loading layout element '{}': {}", layoutRef, e.getMessage());
            return null;
        }
    }

    /**
     * Loads and prepares runtime data from the provided source context.
     * @param layoutRef the string value representing layout ref
     * @param font the font renderer used to measure and draw text
     * @param xmlParser the xml parser input used by this operation
     * @param itemElement the item element input used by this operation
     * @return the computed result produced by this operation
     */
    private static UIElement loadLayoutForRepeatedItem(String layoutRef, Font font, XMLLayoutParser xmlParser, com.google.gson.JsonElement itemElement) {
        try {
            LOGGER.trace("Loading layout '{}' for repeated item", layoutRef);

            String resourcePath = parseLayoutReference(layoutRef);
            if (resourcePath == null) {
                return null;
            }

            org.w3c.dom.Element layoutElem = loadLayoutXml(resourcePath, xmlParser);
            if (layoutElem == null) {
                return null;
            }

            XMLLayoutParser itemParser = createItemParser(xmlParser, itemElement);
            java.util.Map<String, Object> placeholders = getPlaceholderValues(itemParser);

            substituteXmlAttributePlaceholders(layoutElem, placeholders);

            return createAndProcessElement(layoutElem, font, placeholders, layoutRef);
        } catch (Exception e) {
            LOGGER.error("Error loading repeated layout '{}': {}", layoutRef, e.getMessage());
            return null;
        }
    }

    /**
     * Parses the provided input value into the internal type expected by this API.
     * @param layoutRef the string value representing layout ref
     * @return the parsed value produced from the provided input
     */
    private static String parseLayoutReference(String layoutRef) {
        return layoutRef;
    }

    /**
     * Loads and prepares runtime data from the provided source context.
     * @param layoutRef the string value representing layout ref
     * @param xmlParser the xml parser input used by this operation
     * @return the computed result produced by this operation
     */
    private static org.w3c.dom.Element loadLayoutXml(String layoutRef, XMLLayoutParser xmlParser) {
        org.w3c.dom.Element layoutElem = xmlParser.loadLayoutElement(layoutRef);
        if (layoutElem == null) {
            LOGGER.warn("Failed to resolve layout XML for reference: {}", layoutRef);
            return null;
        }
        return layoutElem;
    }

    /**
     * Creates and returns a configured object using the provided inputs.
     * @param xmlParser the xml parser input used by this operation
     * @param itemElement the item element input used by this operation
     * @return the computed result produced by this operation
     */
    private static XMLLayoutParser createItemParser(XMLLayoutParser xmlParser, com.google.gson.JsonElement itemElement) {
        XMLLayoutParser itemParser = new XMLLayoutParser();
        itemParser.setPlaceholders(xmlParser.getPlaceholders());

        if (itemElement.isJsonObject()) {
            addItemPropertiesToParser(itemElement.getAsJsonObject(), itemParser);
        }

        return itemParser;
    }

    /**
     * Adds the provided value to this object and updates dependent state.
     * @param itemObj the item obj input used by this operation
     * @param itemParser the item parser input used by this operation
     */
    private static void addItemPropertiesToParser(com.google.gson.JsonObject itemObj, XMLLayoutParser itemParser) {
        for (String key : itemObj.keySet()) {
            com.google.gson.JsonElement value = itemObj.get(key);
            if (value != null && value.isJsonPrimitive()) {
                String strValue = value.getAsString();
                itemParser.setPlaceholder(key, strValue);
                LOGGER.trace("Placeholder for item: {} = {}", key, strValue);
            }
        }
    }

    private static java.util.Map<String, Object> getPlaceholderValues(XMLLayoutParser itemParser) {
        java.util.Map<String, Object> placeholders = new java.util.HashMap<>(itemParser.getPlaceholders());

        LOGGER.debug("Before placeholder substitution in XML");
        LOGGER.debug("  Placeholders available: {}", placeholders.keySet());

        return placeholders;
    }

    /**
     * Creates and returns a configured object using the provided inputs.
     * @param layoutElem the layout elem input used by this operation
     * @param font the font renderer used to measure and draw text
     * @param placeholders the collection of values consumed by this operation
     * @param resourcePath the string value representing resource path
     * @return the computed result produced by this operation
     */
    private static UIElement createAndProcessElement(org.w3c.dom.Element layoutElem, Font font, java.util.Map<String, Object> placeholders, String resourcePath) {
        LOGGER.debug("After placeholder substitution in XML");
        LOGGER.debug("Creating UI element from parsed layout");

        UIElement element = UIElementFactory.createElementFromXml(layoutElem, font);
        LOGGER.debug("  Result: {}", element != null ? element.getClass().getSimpleName() : "null");

        if (element != null) {
            applyPlaceholdersToElement(element, placeholders);
        }

        LOGGER.trace("Loaded repeated layout element from: {}", resourcePath);
        return element;
    }

    /**
     * Resolves XML conditional blocks ({@code <if>}, {@code <else if="...">}, {@code <else>}) in-place.
     *
     * <p>Branches are evaluated in order. The first truthy {@code if}/{@code else if} branch is kept;
     * otherwise the {@code else} branch is used when present.
     *
     * @param root root element whose descendants may contain conditional blocks
     * @param placeholders placeholder context used for condition evaluation
     */
    private static void resolveConditionalBlocks(Element root, java.util.Map<String, Object> placeholders) {
        if (root == null) {
            return;
        }

        resolveConditionalBlocksInParent(root, placeholders);

        NodeList children = root.getChildNodes();
        java.util.List<Element> recurseTargets = new java.util.ArrayList<>();
        for (int i = 0; i < children.getLength(); i++) {
            if (children.item(i) instanceof Element childElement) {
                recurseTargets.add(childElement);
            }
        }

        for (Element child : recurseTargets) {
            resolveConditionalBlocks(child, placeholders);
        }
    }

    /**
     * Resolves direct conditional child chains for a single parent element.
     *
     * @param parent parent element whose direct children are evaluated
     * @param placeholders placeholder context used for condition evaluation
     */
    private static void resolveConditionalBlocksInParent(Element parent, java.util.Map<String, Object> placeholders) {
        java.util.List<Node> snapshot = new java.util.ArrayList<>();
        NodeList children = parent.getChildNodes();
        for (int i = 0; i < children.getLength(); i++) {
            snapshot.add(children.item(i));
        }

        for (int i = 0; i < snapshot.size(); i++) {
            Node node = snapshot.get(i);
            if (!(node instanceof Element ifElement) || !"if".equalsIgnoreCase(ifElement.getTagName())) {
                continue;
            }

            int chainEnd = i;
            java.util.List<Element> branchChain = new java.util.ArrayList<>();
            branchChain.add(ifElement);

            int scan = chainEnd + 1;
            while (scan < snapshot.size()) {
                Node candidate = snapshot.get(scan);
                if (!(candidate instanceof Element candidateElement)) {
                    scan++;
                    continue;
                }
                if (!isElseBranchTag(candidateElement)) {
                    break;
                }
                branchChain.add(candidateElement);
                chainEnd = scan;
                scan++;
            }

            Element selected = selectConditionalBranch(branchChain, placeholders);
            if (selected != null) {
                java.util.List<Node> branchChildren = new java.util.ArrayList<>();
                NodeList selectedChildren = selected.getChildNodes();
                for (int c = 0; c < selectedChildren.getLength(); c++) {
                    Node child = selectedChildren.item(c);
                    if (child instanceof Element) {
                        branchChildren.add(child.cloneNode(true));
                    }
                }

                for (Node branchChild : branchChildren) {
                    parent.insertBefore(branchChild, ifElement);
                }
            }

            for (Element branch : branchChain) {
                parent.removeChild(branch);
            }

            i = chainEnd;
        }
    }

    /**
     * Returns whether the element is a valid conditional continuation branch.
     *
     * @param element candidate branch element
     * @return {@code true} when the element is {@code <else>} or {@code <else-if>}
     */
    private static boolean isElseBranchTag(Element element) {
        String tagName = element.getTagName();
        if ("else-if".equalsIgnoreCase(tagName) || "elseif".equalsIgnoreCase(tagName)) {
            return true;
        }
        if (!"else".equalsIgnoreCase(tagName)) {
            return false;
        }

        return true;
    }

    /**
     * Selects the winning branch from an {@code if -> else if* -> else?} chain.
     *
     * @param chain ordered branch list
     * @param placeholders placeholder context used for condition evaluation
     * @return selected branch element, or {@code null} if no branch should render
     */
    private static Element selectConditionalBranch(java.util.List<Element> chain, java.util.Map<String, Object> placeholders) {
        for (int i = 0; i < chain.size(); i++) {
            Element branch = chain.get(i);
            String tagName = branch.getTagName().toLowerCase(java.util.Locale.ROOT);

            if ("if".equals(tagName)) {
                if (evaluateBranchCondition(branch, placeholders, "condition")) {
                    return branch;
                }
                continue;
            }

            if ("else-if".equals(tagName) || "elseif".equals(tagName) || ("else".equals(tagName) && branch.hasAttribute("if"))) {
                if (evaluateBranchCondition(branch, placeholders, "if")) {
                    return branch;
                }
                continue;
            }

            if ("else".equals(tagName)) {
                return branch;
            }
        }

        return null;
    }

    /**
     * Evaluates a branch condition with placeholder support.
     *
     * @param branch branch element containing condition attributes
     * @param placeholders placeholder context
     * @param defaultAttribute preferred attribute name when present
     * @return {@code true} when the condition evaluates to truthy
     */
    private static boolean evaluateBranchCondition(Element branch, java.util.Map<String, Object> placeholders, String defaultAttribute) {
        String condition = branch.getAttribute(defaultAttribute);
        if (condition == null || condition.isBlank()) {
            if (branch.hasAttribute("condition")) {
                condition = branch.getAttribute("condition");
            } else if (branch.hasAttribute("test")) {
                condition = branch.getAttribute("test");
            } else if (branch.hasAttribute("if")) {
                condition = branch.getAttribute("if");
            }
        }

        String trimmed = condition == null ? "" : condition.trim();
        if (trimmed.startsWith("{{") && trimmed.endsWith("}}") && trimmed.length() > 4) {
            String expression = trimmed.substring(2, trimmed.length() - 2).trim();
            return PlaceholderEngine.evaluateConditionExpression(expression, placeholders);
        }

        String rendered = PlaceholderEngine.render(condition, placeholders);
        return PlaceholderEngine.evaluateConditionExpression(rendered, placeholders);
    }

    /**
     * Performs the substitute xml attribute placeholders operation for this instance.
     * @param elem the elem input used by this operation
     * @param placeholders the placeholder values used to replace template tokens
     */
    private static void substituteXmlAttributePlaceholders(Element elem, java.util.Map<String, Object> placeholders) {
        
        if (placeholders.isEmpty() || "repeated".equals(elem.getTagName()))
            return;

        
        org.w3c.dom.NamedNodeMap attrs = elem.getAttributes();
        for (int i = 0; i < attrs.getLength(); i++) {
            org.w3c.dom.Attr attr = (org.w3c.dom.Attr) attrs.item(i);
            String value = attr.getValue();
            String substituted = PlaceholderEngine.render(value, placeholders);
            if (!substituted.equals(value)) {
                attr.setValue(substituted);
            }
        }

        
        NodeList children = elem.getChildNodes();
        for (int i = 0; i < children.getLength(); i++) {
            if (children.item(i) instanceof Element childElem) {
                substituteXmlAttributePlaceholders(childElem, placeholders);
            } else if (children.item(i).getNodeType() == org.w3c.dom.Node.TEXT_NODE || children.item(i).getNodeType() == org.w3c.dom.Node.CDATA_SECTION_NODE) {
                String text = children.item(i).getNodeValue();
                children.item(i).setNodeValue(PlaceholderEngine.render(text, placeholders));
            }
        }
    }

    /**
     * Applies the requested transformation to this object and related child state.
     * @param element the element input used by this operation
     * @param placeholders the placeholder values used to replace template tokens
     */
    private static void applyPlaceholdersToElement(UIElement element, java.util.Map<String, Object> placeholders) {
        if (element instanceof TextElement textElem) {
            String text = textElem.getText();
            if (text != null) {
                String rendered = PlaceholderEngine.render(text, placeholders);
                textElem.setText(rendered);
                LOGGER.trace("Text element: {}", rendered);
            }
        } else if (element instanceof ContainerBase containerElem && containerElem.flexChildren != null) {
            for (UIElement child : containerElem.flexChildren) {
                applyPlaceholdersToElement(child, placeholders);
            }
        }

        
    }

    /**
     * Returns the current first child element by name stored on this instance.
     * @param parent the parent input used by this operation
     * @param tagName the string value representing tag name
     * @return the current first child element by name value
     */
    private static Element getFirstChildElementByName(Element parent, String tagName) {
        NodeList nodes = parent.getChildNodes();
        for (int i = 0; i < nodes.getLength(); i++) {
            if (nodes.item(i) instanceof Element elem && elem.getTagName().equals(tagName)) {
                return elem;
            }
        }

        return null;
    }

    /**
     * Parses the provided input value into the internal type expected by this API.
     * @param flexElem the flex elem input used by this operation
     * @return the parsed value produced from the provided input
     */
    private static FlexLayoutConfig parseFlexLayoutFromXml(Element flexElem) {
        FlexLayoutConfig config = new FlexLayoutConfig();

        String direction = flexElem.getAttribute("direction");
        if (direction.isEmpty()) {
            direction = flexElem.getAttribute("flex-direction");
        }
        config.direction = Constants.FlexDirectionValue.fromString(direction);

        String justify = flexElem.getAttribute("justify");
        if (justify.isEmpty()) {
            justify = flexElem.getAttribute("justify-content");
        }
        config.justify = Constants.JustifyContentValue.fromString(justify);

        String alignItems = flexElem.getAttribute("alignItems");
        if (alignItems.isEmpty()) {
            alignItems = flexElem.getAttribute("align-items");
        }
        config.alignItems = Constants.AlignItemsValue.fromString(alignItems);

        String alignContent = flexElem.getAttribute("alignContent");
        if (alignContent.isEmpty()) {
            alignContent = flexElem.getAttribute("align-content");
        }
        config.alignContent = Constants.AlignContentValue.fromString(alignContent);

        String gapStr = flexElem.getAttribute("gap");
        if (!gapStr.isEmpty()) {
            try {
                config.gap = Integer.parseInt(gapStr);
            } catch (NumberFormatException e) {
                
            }
        }

        String rowGapStr = flexElem.getAttribute("row-gap");
        if (!rowGapStr.isEmpty()) {
            try {
                config.rowGap = Integer.parseInt(rowGapStr);
            } catch (NumberFormatException e) {
                
            }
        }

        String columnGapStr = flexElem.getAttribute("column-gap");
        if (!columnGapStr.isEmpty()) {
            try {
                config.columnGap = Integer.parseInt(columnGapStr);
            } catch (NumberFormatException e) {
                
            }
        }

        String wrap = flexElem.getAttribute("wrap");
        if (wrap.isEmpty()) {
            wrap = flexElem.getAttribute("flex-wrap");
        }
        config.wrap = Constants.FlexWrapValue.fromString(wrap);

        
        Element paddingElem = getFirstChildElementByName(flexElem, Constants.PROP_PADDING);
        if (paddingElem != null) {
            String topStr = paddingElem.getAttribute(Constants.PROP_TOP);
            if (!topStr.isEmpty()) {
                try {
                    config.paddingTop = Integer.parseInt(topStr);
                } catch (NumberFormatException e) {
                    
                }
            }
            String rightStr = paddingElem.getAttribute(Constants.PROP_RIGHT);
            if (!rightStr.isEmpty()) {
                try {
                    config.paddingRight = Integer.parseInt(rightStr);
                } catch (NumberFormatException e) {
                    
                }
            }
            String bottomStr = paddingElem.getAttribute(Constants.PROP_BOTTOM);
            if (!bottomStr.isEmpty()) {
                try {
                    config.paddingBottom = Integer.parseInt(bottomStr);
                } catch (NumberFormatException e) {
                    
                }
            }
            String leftStr = paddingElem.getAttribute(Constants.PROP_LEFT);
            if (!leftStr.isEmpty()) {
                try {
                    config.paddingLeft = Integer.parseInt(leftStr);
                } catch (NumberFormatException e) {
                    
                }
            }
        }

        return config;
    }

    /**
     * Performs the auto size container operation for this instance.
     */
    private void autoSizeContainer() {
        String containerId = getId() != null ? getId() : "(root)";
        int currentWidth = getWidth();
        int currentHeight = getHeight();
        LOGGER.trace("autoSizeContainer [{}]: width={} height={} flexLayout={} children={}", containerId, currentWidth, currentHeight, flexLayout != null, flexChildren.size());

        if (flexLayout == null || flexChildren.isEmpty()) {
            LOGGER.trace("autoSizeContainer [{}]: skipping (flexLayout={} children={})", containerId, flexLayout != null, flexChildren.size());
            return;
        }

        logChildDimensions();

        boolean isRow = flexLayout.direction == Constants.FlexDirectionValue.ROW;

        
        
        Dimension widthDim = getWidthDimension();
        Dimension heightDim = getHeightDimension();
        boolean shouldAutoSizeWidth = widthDim.isAuto() || (widthDim.getAbsoluteValue() == 0 && !widthDim.isPercentage());
        boolean shouldAutoSizeHeight = heightDim.isAuto() || (heightDim.getAbsoluteValue() == 0 && !heightDim.isPercentage());

        LOGGER.trace("autoSizeContainer [{}]: shouldAutoSizeWidth={} shouldAutoSizeHeight={}", containerId, shouldAutoSizeWidth, shouldAutoSizeHeight);

        int computedWidth = shouldAutoSizeWidth ? computeWidth(isRow) : currentWidth;
        int computedHeight = shouldAutoSizeHeight ? computeHeight(isRow) : currentHeight;

        if (containerId.contains("trade")) {
            LOGGER.trace("  [TRADE AUTOSIZE] Container [{}]: isRow={} width: {} -> {} (shouldAutoSize={}), height: {} -> {} (shouldAutoSize={})", containerId, isRow, currentWidth, computedWidth, shouldAutoSizeWidth, currentHeight, computedHeight, shouldAutoSizeHeight);
        }

        LOGGER.trace("autoSizeContainer [{}]: computed {}x{}", containerId, computedWidth, computedHeight);

        updateDimensionsIfChanged(containerId, computedWidth, computedHeight);
    }

    /**
     * Performs the log child dimensions operation for this instance.
     */
    private void logChildDimensions() {
        for (int c = 0; c < flexChildren.size(); c++) {
            UIElement child = flexChildren.get(c);
            LOGGER.trace("  child[{}] {}x{}", c, child.getWidth(), child.getHeight());
        }
    }

    /**
     * Computes and returns the compute width operation for this instance.
     * @param isRow true to enable row; false to disable it
     * @return the computed result produced by this operation
     */
    private int computeWidth(boolean isRow) {
        LOGGER.trace("autoSizeContainer [{}]: calculating getComputedWidth() from children", getId() != null ? getId() : "(root)");
        int computedWidth = flexLayout.paddingLeft + flexLayout.paddingRight;
        if (isRow) {
            computedWidth += computeWidthForRow();
        } else if (isColumnWrapEnabled() && getHeight() > 0) {
            computedWidth += computeWrappedColumnContentWidth();
        } else {
            computedWidth = computeWidthForColumn(computedWidth);
        }
        return computedWidth;
    }

    /**
     * Computes and returns the compute width for row operation for this instance.
     * @return the computed result produced by this operation
     */
    private int computeWidthForRow() {
        int width = 0;
        int gapCount = 0;

        for (int i = 0; i < flexChildren.size(); i++) {
            UIElement child = flexChildren.get(i);

            
            if (child instanceof BaseUIElement baseElement && baseElement.getFlexGrow() > 0) {
                LOGGER.trace("Skipping flex-grow child [{}] in width calculation", baseElement.getId());
                
                continue;
            }

            
            
            if (child instanceof BaseUIElement base) {
                width += base.getTotalWidth();
                LOGGER.trace("  Row width contribution from [{}]: {}", base.getId(), base.getTotalWidth());
            } else {
                width += child.getWidth();
                LOGGER.trace("  Row width contribution from child: {}", child.getWidth());
            }
            gapCount++;
        }

        
        if (gapCount > 1) {
            width += getMainAxisGap() * (gapCount - 1);
            LOGGER.trace("  Row gap width: {} gaps × {} = {}", gapCount - 1, getMainAxisGap(), getMainAxisGap() * (gapCount - 1));
        }

        return width;
    }

    /**
     * Computes and returns the compute width for column operation for this instance.
     * @param baseWidth the numeric base width value used during computation
     * @return the computed result produced by this operation
     */
    private int computeWidthForColumn(int baseWidth) {
        int maxWidth = baseWidth;
        for (UIElement child : flexChildren) {
            
            if (child instanceof BaseUIElement base) {
                maxWidth = Math.max(maxWidth, flexLayout.paddingLeft + base.getTotalWidth() + flexLayout.paddingRight);
                LOGGER.trace("  Column max width updated to: {} (child {})", maxWidth, base.getId());
            } else {
                maxWidth = Math.max(maxWidth, flexLayout.paddingLeft + child.getWidth() + flexLayout.paddingRight);
            }
        }
        return maxWidth;
    }

    /**
     * Computes and returns the compute height operation for this instance.
     * @param isRow true to enable row; false to disable it
     * @return the computed result produced by this operation
     */
    private int computeHeight(boolean isRow) {
        String containerId = getId() != null ? getId() : "(root)";
        LOGGER.trace("computeHeight [{}]: calculating from children (direction={}, isRow={})", containerId, flexLayout.direction, isRow);
        int computedHeight = flexLayout.paddingTop + flexLayout.paddingBottom;
        if (isRow) {
            computedHeight = computeHeightForRow(computedHeight);
        } else {
            int columnHeight = computeHeightForColumn();
            LOGGER.trace("computeHeight [{}]: column height={}, padding={}+{}", containerId, columnHeight, flexLayout.paddingTop, flexLayout.paddingBottom);
            computedHeight += columnHeight;
        }
        LOGGER.trace("computeHeight [{}]: final computed height = {}", containerId, computedHeight);
        return computedHeight;
    }

    /**
     * Computes and returns the compute height for row operation for this instance.
     * @param baseHeight the numeric base height value used during computation
     * @return the computed result produced by this operation
     */
    private int computeHeightForRow(int baseHeight) {
        String containerId = getId() != null ? getId() : "(unnamed)";
        if (containerId.contains("trade")) {
            LOGGER.trace("  [TRADE HEIGHT] Container [{}]: computeHeightForRow starting with baseHeight={}, isRowWrapEnabled={}, getComputedWidth={}", containerId, baseHeight, isRowWrapEnabled(), getComputedWidth());
        }

        if (isRowWrapEnabled() && getComputedWidth() > 0) {
            int wrappedHeight = computeWrappedRowContentHeight();
            int totalHeight = baseHeight + wrappedHeight;
            if (containerId.contains("trade")) {
                LOGGER.trace("  [TRADE HEIGHT] Container [{}]: using wrapped height calculation: base={} + wrapped={} = {}", containerId, baseHeight, wrappedHeight, totalHeight);
            }
            return totalHeight;
        }

        int maxHeight = baseHeight;
        for (UIElement child : flexChildren) {
            
            if (child instanceof BaseUIElement baseElement && baseElement.getFlexGrow() > 0) {
                LOGGER.trace("Skipping flex-grow child in row height calculation");
                continue;
            }
            
            if (child instanceof BaseUIElement base) {
                maxHeight = Math.max(maxHeight, flexLayout.paddingTop + base.getTotalHeight() + flexLayout.paddingBottom);
                LOGGER.trace("  Row max height updated to: {} (child {})", maxHeight, base.getId());
            } else {
                maxHeight = Math.max(maxHeight, flexLayout.paddingTop + child.getHeight() + flexLayout.paddingBottom);
            }
        }
        if (containerId.contains("trade")) {
            LOGGER.trace("  [TRADE HEIGHT] Container [{}]: using non-wrapped height: {}", containerId, maxHeight);
        }
        return maxHeight;
    }

    /**
     * Computes and returns the compute wrapped row content height operation for this instance.
     * @return the computed result produced by this operation
     */
    private int computeWrappedRowContentHeight() {
        String containerId = getId() != null ? getId() : "(unnamed)";
        int innerWidth = Math.max(0, getComputedWidth() - flexLayout.paddingLeft - flexLayout.paddingRight);
        if (innerWidth <= 0) {
            if (containerId.contains("trade")) {
                LOGGER.trace("  [TRADE WRAP] Container [{}]: innerWidth <= 0 ({}), returning 0", containerId, innerWidth);
            }
            return 0;
        }

        int totalContentHeight = 0;
        int lineWidth = 0;
        int lineHeight = 0;
        int lineCount = 0;

        for (UIElement child : flexChildren) {
            if (child instanceof BaseUIElement baseElement && baseElement.getFlexGrow() > 0) {
                continue;
            }

            Spacing margin = child instanceof BaseUIElement base ? base.getMargin() : new Spacing();
            
            int childWidth = getChildWidthForLayout(child);
            int childHeight = getChildHeightForLayout(child);
            int childOuterWidth = Math.max(0, childWidth) + margin.getLeft() + margin.getRight();
            int childOuterHeight = Math.max(0, childHeight) + margin.getTop() + margin.getBottom();

            if (containerId.contains("trade")) {
                LOGGER.trace("  [TRADE WRAP] Container [{}]: child [{}] width={} height={} (outer: {}x{})", containerId, child instanceof BaseUIElement ? ((BaseUIElement) child).getId() : "?", childWidth, childHeight, childOuterWidth, childOuterHeight);
            }

            boolean lineHasItems = lineWidth > 0;
            int requiredWidth = lineHasItems ? (lineWidth + getMainAxisGap() + childOuterWidth) : childOuterWidth;

            if (lineHasItems && requiredWidth > innerWidth) {
                totalContentHeight += lineHeight;
                lineCount++;
                lineWidth = 0;
                lineHeight = 0;
                lineHasItems = false;
            }

            if (lineHasItems) {
                lineWidth += getMainAxisGap();
            }
            lineWidth += childOuterWidth;
            lineHeight = Math.max(lineHeight, childOuterHeight);
        }

        if (lineWidth > 0 || lineHeight > 0) {
            totalContentHeight += lineHeight;
            lineCount++;
        }

        if (lineCount > 1) {
            totalContentHeight += getCrossAxisGap() * (lineCount - 1);
        }

        if (containerId.contains("trade")) {
            LOGGER.trace("  [TRADE WRAP] Container [{}]: computed wrapped height {} (lines={}, innerWidth={})", containerId, totalContentHeight, lineCount, innerWidth);
        }

        return totalContentHeight;
    }

    /**
     * Checks whether wrapped is currently enabled or satisfied.
     * @return true if the requested condition is met; otherwise, false
     */
    private boolean isWrapped() {
        return flexLayout != null && flexLayout.wrap != null && flexLayout.wrap != Constants.FlexWrapValue.NOWRAP;
    }

    /**
     * Checks whether row wrap enabled is currently enabled or satisfied.
     * @return true if the requested condition is met; otherwise, false
     */
    private boolean isRowWrapEnabled() {
        return flexLayout != null && flexLayout.direction == Constants.FlexDirectionValue.ROW && isWrapped();
    }

    /**
     * Checks whether column wrap enabled is currently enabled or satisfied.
     * @return true if the requested condition is met; otherwise, false
     */
    private boolean isColumnWrapEnabled() {
        return flexLayout != null && flexLayout.direction == Constants.FlexDirectionValue.COLUMN && isWrapped();
    }

    /**
     * Returns the current main axis gap stored on this instance.
     * @return the current main axis gap value
     */
    private int getMainAxisGap() {
        if (flexLayout == null) {
            return 0;
        }

        if (flexLayout.direction == Constants.FlexDirectionValue.ROW) {
            return flexLayout.columnGap >= 0 ? flexLayout.columnGap : flexLayout.gap;
        }

        return flexLayout.rowGap >= 0 ? flexLayout.rowGap : flexLayout.gap;
    }

    /**
     * Returns the current cross axis gap stored on this instance.
     * @return the current cross axis gap value
     */
    private int getCrossAxisGap() {
        if (flexLayout == null) {
            return 0;
        }

        if (flexLayout.direction == Constants.FlexDirectionValue.ROW) {
            return flexLayout.rowGap >= 0 ? flexLayout.rowGap : flexLayout.gap;
        }

        return flexLayout.columnGap >= 0 ? flexLayout.columnGap : flexLayout.gap;
    }

    /**
     * Computes and returns the compute height for column operation for this instance.
     * @return the computed result produced by this operation
     */
    private int computeHeightForColumn() {
        String containerId = getId() != null ? getId() : "(root)";
        int height = 0;
        for (int i = 0; i < flexChildren.size(); i++) {
            UIElement child = flexChildren.get(i);

            
            if (child instanceof BaseUIElement baseElement && baseElement.getFlexGrow() > 0) {
                LOGGER.trace("Skipping flex-grow child [{}] in height calculation", baseElement.getId());
                continue;
            }

            
            if (child instanceof BaseUIElement base) {
                int childHeight = base.getTotalHeight();
                height += childHeight;
                LOGGER.trace("  [{}] child height contribution from [{}]: {} (total so far: {})", containerId, base.getId(), childHeight, height);
            } else {
                int childHeight = child.getHeight();
                height += childHeight;
                LOGGER.trace("  [{}] child height contribution: {} (total so far: {})", containerId, childHeight, height);
            }

            if (i < flexChildren.size() - 1) {
                int gap = getMainAxisGap();
                height += gap;
                LOGGER.trace("  [{}] adding gap: {} (total so far: {})", containerId, gap, height);
            }
        }
        LOGGER.trace("computeHeightForColumn [{}]: final height = {}", containerId, height);
        return height;
    }

    /**
     * Computes and returns the compute wrapped column content width operation for this instance.
     * @return the computed result produced by this operation
     */
    private int computeWrappedColumnContentWidth() {
        int innerHeight = Math.max(0, getComputedHeight() - flexLayout.paddingTop - flexLayout.paddingBottom);
        if (innerHeight <= 0) {
            return 0;
        }

        List<List<UIElement>> columns = buildWrappedColumns(flexChildren, innerHeight);
        if (columns.isEmpty()) {
            return 0;
        }

        int total = 0;
        for (int i = 0; i < columns.size(); i++) {
            total += getColumnWidth(columns.get(i));
            if (i < columns.size() - 1) {
                total += getCrossAxisGap();
            }
        }
        return total;
    }

    /**
     * Updates internal state based on the provided inputs and current configuration.
     * @param containerId the identifier for container
     * @param computedWidth the numeric computed width value used during computation
     * @param computedHeight the numeric computed height value used during computation
     */
    private void updateDimensionsIfChanged(String containerId, int computedWidth, int computedHeight) {
        
        RenderStyle renderStyle = getRenderStyle();
        if (renderStyle != null) {
            if (renderStyle.hasMinWidth()) {
                computedWidth = Math.max(computedWidth, renderStyle.getMinWidth());
            }
            if (renderStyle.hasMinHeight()) {
                computedHeight = Math.max(computedHeight, renderStyle.getMinHeight());
            }
        }

        int currentComputedWidth = getComputedWidth();
        int currentComputedHeight = getComputedHeight();

        if (computedWidth != currentComputedWidth || computedHeight != currentComputedHeight) {
            
            
            
            this.computedWidth = computedWidth;
            this.computedHeight = computedHeight;
            LOGGER.trace("autoSizeContainer [{}]: updated computed size to {}x{}", containerId, computedWidth, computedHeight);
        }
    }

    /**
     * Applies the requested transformation to this object and related child state.
     */
    private void applyFlexGrowToChildren() {
        if (flexLayout == null || flexChildren.isEmpty()) {
            return;
        }

        boolean isRow = flexLayout.direction == Constants.FlexDirectionValue.ROW;
        FlexGrowData flexData = collectFlexGrowChildren();

        if (flexData.flexGrowChildren.isEmpty()) {
            return; 
        }

        if (isRow) {
            applyFlexGrowRow(flexData);
        } else {
            applyFlexGrowColumn(flexData);
        }
    }

    /**
     * Computes and returns the collect flex grow children operation for this instance.
     * @return the computed result produced by this operation
     */
    private FlexGrowData collectFlexGrowChildren() {
        List<BaseUIElement> flexGrowChildren = new ArrayList<>();
        int totalFlexGrow = 0;

        for (UIElement child : flexChildren) {
            if (child instanceof BaseUIElement baseElement && baseElement.getFlexGrow() > 0) {
                flexGrowChildren.add(baseElement);
                totalFlexGrow += baseElement.getFlexGrow();
            }
        }

        return new FlexGrowData(flexGrowChildren, totalFlexGrow);
    }

    /**
     * Applies the requested transformation to this object and related child state.
     * @param flexData the flex data input used by this operation
     */
    private void applyFlexGrowRow(FlexGrowData flexData) {
        int occupiedSpace = flexLayout.paddingLeft + flexLayout.paddingRight;
        int gap = getMainAxisGap() * Math.max(0, flexChildren.size() - 1);

        for (UIElement child : flexChildren) {
            if (!isFlexGrowChild(child)) {
                occupiedSpace += child.getWidth();
            }
        }

        int availableWidth = Math.max(0, getComputedWidth() - occupiedSpace - gap);
        distributeFlexGrowWidth(flexData, availableWidth);
    }

    /**
     * Applies the requested transformation to this object and related child state.
     * @param flexData the flex data input used by this operation
     */
    private void applyFlexGrowColumn(FlexGrowData flexData) {
        int occupiedSpace = flexLayout.paddingTop + flexLayout.paddingBottom;
        int gap = getMainAxisGap() * Math.max(0, flexChildren.size() - 1);

        for (UIElement child : flexChildren) {
            if (!isFlexGrowChild(child)) {
                occupiedSpace += getChildHeightForLayout(child);
            }
        }

        int availableHeight = Math.max(0, getComputedHeight() - occupiedSpace - gap);
        distributeFlexGrowHeight(flexData, availableHeight);
    }

    /**
     * Checks whether flex grow child is currently enabled or satisfied.
     * @param child the child input used by this operation
     * @return true if the requested condition is met; otherwise, false
     */
    private boolean isFlexGrowChild(UIElement child) {
        return child instanceof BaseUIElement baseElement && baseElement.getFlexGrow() > 0;
    }

    /**
     * Performs the distribute flex grow width operation for this instance.
     * @param flexData the flex data input used by this operation
     * @param availableWidth the numeric available width value used during computation
     */
    private void distributeFlexGrowWidth(FlexGrowData flexData, int availableWidth) {
        for (BaseUIElement flexChild : flexData.flexGrowChildren) {
            int childFlexGrow = flexChild.getFlexGrow();
            int extraWidth = (int) ((long) availableWidth * childFlexGrow / flexData.totalFlexGrow);
            flexChild.setSize(Dimension.parse(flexChild.getWidthDimension().resolve(getComputedWidth()) + extraWidth), flexChild.getHeightDimension());
            LOGGER.trace("Applied flex-grow={} to child (row): extra width={}", childFlexGrow, extraWidth);
        }
    }

    /**
     * Performs the distribute flex grow height operation for this instance.
     * @param flexData the flex data input used by this operation
     * @param availableHeight the numeric available height value used during computation
     */
    private void distributeFlexGrowHeight(FlexGrowData flexData, int availableHeight) {
        for (BaseUIElement flexChild : flexData.flexGrowChildren) {
            int childFlexGrow = flexChild.getFlexGrow();
            int extraHeight = (int) ((long) availableHeight * childFlexGrow / flexData.totalFlexGrow);
            flexChild.setSize(flexChild.getWidthDimension(), Dimension.parse(flexChild.getHeightDimension().resolve(getComputedHeight()) + extraHeight));
            LOGGER.trace("Applied flex-grow={} to child (column): extra height={}", childFlexGrow, extraHeight);
        }
    }

    private static class FlexGrowData {
        final List<BaseUIElement> flexGrowChildren;
        final int totalFlexGrow;

        /**
         * Creates a new FlexGrowData instance and initializes the internal state required for safe use by callers.
         * @param flexGrowChildren the collection of values consumed by this operation
         * @param totalFlexGrow the numeric total flex grow value used during computation
         */
        FlexGrowData(List<BaseUIElement> flexGrowChildren, int totalFlexGrow) {
            this.flexGrowChildren = flexGrowChildren;
            this.totalFlexGrow = totalFlexGrow;
        }
    }

    /**
     * Updates the padding setting used by this instance in subsequent operations.
     * @param value the value to assign, parse, or otherwise process
     */
    @Override
    public void setPadding(Object value) {
        super.setPadding(value);
        Spacing padding = getPadding();
        if (flexLayout != null) {
            flexLayout.paddingTop = padding.getTop();
            flexLayout.paddingRight = padding.getRight();
            flexLayout.paddingBottom = padding.getBottom();
            flexLayout.paddingLeft = padding.getLeft();
        }
    }

    /**
     * Applies the requested transformation to this object and related child state.
     */
    private void applyFlowLayout() {
        if (flexLayout == null) {
            return;
        }

        
        boolean hasWrappedLabels = false;
        boolean hasGrowingLabel = false;
        for (UIElement child : flexChildren) {
            Dimension[] declared = declaredSizes.get(child);
            if (declared != null && child instanceof BaseUIElement base) {
                Dimension w = declared[0].isPercentage() ? Dimension.parse(declared[0].resolve(Math.max(0, getWidth() - getPadding().getLeft() - getPadding().getRight()))) : base.getWidthDimension();
                Dimension h = declared[1].isPercentage() ? Dimension.parse(declared[1].resolve(Math.max(0, getHeight() - getPadding().getTop() - getPadding().getBottom()))) : base.getHeightDimension();
                if (declared[0].isPercentage() || declared[1].isPercentage())
                    base.setSize(w, h);
            }
            if (child instanceof LabelElement label && label.wrapsText()) {
                hasWrappedLabels = true;
                hasGrowingLabel |= label.getFlexGrow() > 0;
                int limit = availableLabelWidth() - label.getMargin().getHorizontal();
                var flags = childFlowFlags.get(child);
                if (flags != null && !flags.autoX)
                    limit -= Math.max(0, label.getX());
                label.measureWithin(limit, declared == null ? label.getWidthDimension() : declared[0]);
            } else {
                ensureChildDimensionsComputed(child);
            }
        }
        boolean isRow = flexLayout.direction == Constants.FlexDirectionValue.ROW;
        List<UIElement> participatingChildren = collectParticipatingChildren(isRow);
        if (hasWrappedLabels && isRow && !isRowWrapEnabled()) {
            fitRowLabels(participatingChildren);
        }
        autoSizeContainer();

        int innerX = flexLayout.paddingLeft;
        int innerY = flexLayout.paddingTop;
        int innerWidth = Math.max(0, getComputedWidth() - flexLayout.paddingLeft - flexLayout.paddingRight);
        int innerHeight = Math.max(0, getComputedHeight() - flexLayout.paddingTop - flexLayout.paddingBottom);

        if (participatingChildren.isEmpty()) {
            return;
        }

        if (isRow && isRowWrapEnabled()) {
            positionChildrenRowWrap(participatingChildren, innerX, innerY, innerWidth, innerHeight, flexLayout.justify);
            return;
        }
        if (!isRow && isColumnWrapEnabled()) {
            positionChildrenColumnWrap(participatingChildren, innerX, innerY, innerWidth, innerHeight, flexLayout.justify);
            return;
        }

        distributeMainAxisSpace(participatingChildren, isRow, isRow ? innerWidth : innerHeight);
        if (hasGrowingLabel && isRow) {
            for (UIElement child : participatingChildren) {
                if (child instanceof LabelElement label && label.wrapsText() && label.getFlexGrow() > 0) {
                    label.measureLabelHeight();
                }
            }
            autoSizeContainer();
            innerHeight = Math.max(0, getComputedHeight() - flexLayout.paddingTop - flexLayout.paddingBottom);
        }
        int totalChildSize = calculateTotalChildSize(participatingChildren, isRow);
        int numChildren = participatingChildren.size();
        int availableSpace = (isRow ? innerWidth : innerHeight) - totalChildSize - Math.max(0, numChildren - 1) * getMainAxisGap();
        int startPos = isRow ? innerX : innerY;

        FlowLayoutState state = new FlowLayoutState(startPos, availableSpace, numChildren, getMainAxisGap());
        calculateJustifyGap(state, flexLayout.justify);

        positionChildren(participatingChildren, isRow, innerX, innerY, innerWidth, innerHeight, state);
    }

    
    /**
     * Computes and returns the available label width operation for this instance.
     * @return the computed result produced by this operation
     */
    private int availableLabelWidth() {
        int width = getWidth();
        if (getWidthDimension().isAuto()) {
            width = parent instanceof ContainerBase container ? container.availableLabelWidth() - getMargin().getHorizontal() : Integer.MAX_VALUE;
        }
        return Math.max(0, width - getPadding().getHorizontal());
    }

    
    /**
     * Performs the fit row labels operation for this instance.
     * @param children the collection of values consumed by this operation
     */
    private void fitRowLabels(List<UIElement> children) {
        int remaining = availableLabelWidth() - Math.max(0, children.size() - 1) * getMainAxisGap();
        int requested = 0;
        for (UIElement child : children) {
            if (child instanceof BaseUIElement base)
                remaining -= base.getMargin().getHorizontal();
            if (child instanceof LabelElement label && label.wrapsText())
                requested += label.getWidth();
            else
                remaining -= child.getWidth();
        }
        if (requested <= remaining || requested == 0)
            return;
        for (UIElement child : children) {
            if (child instanceof LabelElement label && label.wrapsText() && label.getWidth() > 0) {
                int width = (int) ((long) Math.max(0, remaining) * label.getWidth() / requested);
                requested -= label.getWidth();
                remaining -= width;
                label.measureWithin(width, Dimension.parse(width));
            }
        }
    }

    /**
     * Performs the distribute main axis space operation for this instance.
     * @param children the collection of values consumed by this operation
     * @param row true to enable row; false to disable it
     * @param available the numeric available value used during computation
     */
    private void distributeMainAxisSpace(List<UIElement> children, boolean row, int available) {
        int used = Math.max(0, children.size() - 1) * getMainAxisGap();
        int totalGrow = 0;
        Map<BaseUIElement, Integer> bases = new IdentityHashMap<>();
        for (UIElement child : children) {
            if (!(child instanceof BaseUIElement base))
                continue;
            Dimension[] declared = declaredSizes.get(child);
            Dimension basis = declared == null ? (row ? base.getWidthDimension() : base.getHeightDimension()) : declared[row ? 0 : 1];
            if (row && base instanceof LabelElement label && label.wrapsText())
                basis = label.getWidthDimension();
            if (!"auto".equals(base.getFlexBasis()))
                basis = Dimension.parse(base.getFlexBasis());
            int size = basis.isAuto() ? (row ? child.getWidth() : child.getHeight()) : basis.resolve(available);
            
            bases.put(base, size);
            used += size + (row ? base.getMargin().getLeft() + base.getMargin().getRight() : base.getMargin().getTop() + base.getMargin().getBottom());
            totalGrow += base.getFlexGrow();
        }
        int free = Math.max(0, available - used);
        for (var entry : bases.entrySet()) {
            BaseUIElement child = entry.getKey();
            if (child.getFlexGrow() == 0 || totalGrow == 0)
                continue;
            int size = entry.getValue() + (int) ((long) free * child.getFlexGrow() / totalGrow);
            child.setSize(row ? Dimension.parse(size) : child.getWidthDimension(), row ? child.getHeightDimension() : Dimension.parse(size));
        }
    }

    /**
     * Performs the position children row wrap operation for this instance.
     * @param participatingChildren the collection of values consumed by this operation
     * @param innerX the numeric inner x value used during computation
     * @param innerY the numeric inner y value used during computation
     * @param innerWidth the numeric inner width value used during computation
     * @param innerHeight the numeric inner height value used during computation
     * @param justify the justify input used by this operation
     */
    private void positionChildrenRowWrap(List<UIElement> participatingChildren, int innerX, int innerY, int innerWidth, int innerHeight, Constants.JustifyContentValue justify) {
        List<List<UIElement>> lines = buildWrappedLines(participatingChildren, innerWidth);
        if (lines.isEmpty()) {
            return;
        }

        int lineCount = lines.size();
        int[] lineHeights = new int[lineCount];
        calculateLineHeights(lines, lineHeights);

        int baseCrossGap = getCrossAxisGap();
        int totalBlockHeight = calculateTotalBlockHeight(lineHeights, lineCount, baseCrossGap);
        int freeCrossSpace = Math.max(0, innerHeight - totalBlockHeight);

        CrossAxisState crossAxisState = calculateCrossAxisAlignment(lineCount, freeCrossSpace, baseCrossGap, lineHeights);
        int[] lineTops = calculateLineTops(lineCount, innerY, lineHeights, crossAxisState.startOffset, crossAxisState.effectiveGap);

        boolean wrapReverse = flexLayout.wrap == Constants.FlexWrapValue.WRAP_REVERSE;
        positionRowWrappedLines(lines, lineHeights, lineTops, innerX, innerY, innerWidth, innerHeight, justify, wrapReverse);
    }

    /**
     * Calculates a derived result using the provided values and existing state.
     * @param lines the collection of values consumed by this operation
     * @param lineHeights the line heights input used by this operation
     */
    private void calculateLineHeights(List<List<UIElement>> lines, int[] lineHeights) {
        for (int i = 0; i < lines.size(); i++) {
            lineHeights[i] = getLineHeight(lines.get(i));
        }
    }

    /**
     * Calculates a derived result using the provided values and existing state.
     * @param lineHeights the line heights input used by this operation
     * @param lineCount the numeric line count value used during computation
     * @param baseCrossGap the numeric base cross gap value used during computation
     * @return the computed result produced by this operation
     */
    private int calculateTotalBlockHeight(int[] lineHeights, int lineCount, int baseCrossGap) {
        int totalLineHeights = 0;
        for (int height : lineHeights) {
            totalLineHeights += height;
        }
        int totalCrossGap = Math.max(0, lineCount - 1) * baseCrossGap;
        return totalLineHeights + totalCrossGap;
    }

    /**
     * Calculates a derived result using the provided values and existing state.
     * @param lineCount the numeric line count value used during computation
     * @param freeCrossSpace the numeric free cross space value used during computation
     * @param baseCrossGap the numeric base cross gap value used during computation
     * @param lineHeights the line heights input used by this operation
     * @return the computed result produced by this operation
     */
    private CrossAxisState calculateCrossAxisAlignment(int lineCount, int freeCrossSpace, int baseCrossGap, int[] lineHeights) {
        int startOffset = 0;
        int effectiveGap = baseCrossGap;
        Constants.AlignContentValue alignContent = flexLayout.alignContent != null ? flexLayout.alignContent : Constants.AlignContentValue.STRETCH;

        switch (alignContent) {
            case Constants.AlignContentValue.CENTER:
                startOffset = freeCrossSpace / 2;
                break;
            case Constants.AlignContentValue.FLEX_END:
                startOffset = freeCrossSpace;
                break;
            case Constants.AlignContentValue.SPACE_BETWEEN:
                if (lineCount > 1) {
                    effectiveGap = baseCrossGap + (freeCrossSpace / (lineCount - 1));
                }
                break;
            case Constants.AlignContentValue.SPACE_AROUND:
                int slots = Math.max(1, lineCount * 2);
                int halfGap = freeCrossSpace / slots;
                startOffset = halfGap;
                effectiveGap = baseCrossGap + (halfGap * 2);
                break;
            case Constants.AlignContentValue.SPACE_EVENLY:
                int slot = freeCrossSpace / (lineCount + 1);
                startOffset = slot;
                effectiveGap = baseCrossGap + slot;
                break;
            case Constants.AlignContentValue.STRETCH:
                stretchLineHeights(lineHeights, freeCrossSpace);
                break;
            default:
        }
        return new CrossAxisState(startOffset, effectiveGap);
    }

    /**
     * Performs the stretch line heights operation for this instance.
     * @param lineHeights the line heights input used by this operation
     * @param freeCrossSpace the numeric free cross space value used during computation
     */
    private void stretchLineHeights(int[] lineHeights, int freeCrossSpace) {
        if (lineHeights.length > 0) {
            int extraPerLine = freeCrossSpace / lineHeights.length;
            int remainder = freeCrossSpace % lineHeights.length;
            for (int i = 0; i < lineHeights.length; i++) {
                lineHeights[i] += extraPerLine + (i < remainder ? 1 : 0);
            }
        }
    }

    /**
     * Calculates a derived result using the provided values and existing state.
     * @param lineCount the numeric line count value used during computation
     * @param innerY the numeric inner y value used during computation
     * @param lineHeights the line heights input used by this operation
     * @param startOffset the numeric start offset value used during computation
     * @param effectiveGap the numeric effective gap value used during computation
     * @return the computed result produced by this operation
     */
    private int[] calculateLineTops(int lineCount, int innerY, int[] lineHeights, int startOffset, int effectiveGap) {
        int[] lineTops = new int[lineCount];
        int cursorY = innerY + startOffset;
        for (int i = 0; i < lineCount; i++) {
            lineTops[i] = cursorY;
            cursorY += lineHeights[i];
            if (i < lineCount - 1) {
                cursorY += effectiveGap;
            }
        }
        return lineTops;
    }

    /**
     * Performs the position row wrapped lines operation for this instance.
     * @param lines the collection of values consumed by this operation
     * @param lineHeights the line heights input used by this operation
     * @param lineTops the line tops input used by this operation
     * @param innerX the numeric inner x value used during computation
     * @param innerY the numeric inner y value used during computation
     * @param innerWidth the numeric inner width value used during computation
     * @param innerHeight the numeric inner height value used during computation
     * @param justify the justify input used by this operation
     * @param wrapReverse true to enable wrap reverse; false to disable it
     */
    private void positionRowWrappedLines(List<List<UIElement>> lines, int[] lineHeights, int[] lineTops, int innerX, int innerY, int innerWidth, int innerHeight, Constants.JustifyContentValue justify, boolean wrapReverse) {
        for (int lineIndex = 0; lineIndex < lines.size(); lineIndex++) {
            List<UIElement> line = lines.get(lineIndex);
            int lineHeight = lineHeights[lineIndex];

            int lineTop = lineTops[lineIndex];
            if (wrapReverse) {
                lineTop = innerY + innerHeight - (lineTop - innerY) - lineHeight;
            }

            positionChildrenInRowLine(line, lineTop, lineHeight, innerX, innerWidth, justify);
        }
    }

    /**
     * Performs the position children in row line operation for this instance.
     * @param line the collection of values consumed by this operation
     * @param lineTop the numeric line top value used during computation
     * @param lineHeight the numeric line height value used during computation
     * @param innerX the numeric inner x value used during computation
     * @param innerWidth the numeric inner width value used during computation
     * @param justify the justify input used by this operation
     */
    private void positionChildrenInRowLine(List<UIElement> line, int lineTop, int lineHeight, int innerX, int innerWidth, Constants.JustifyContentValue justify) {
        int lineWidth = getLineWidth(line);
        int availableSpace = Math.max(0, innerWidth - lineWidth);
        FlowLayoutState lineState = new FlowLayoutState(innerX, availableSpace, line.size(), getMainAxisGap());
        calculateJustifyGap(lineState, justify);

        for (int i = 0; i < line.size(); i++) {
            UIElement child = line.get(i);
            positionRowWrappedChild(child, lineTop, lineHeight, lineState, i, line.size());
        }
    }

    /**
     * Performs the position row wrapped child operation for this instance.
     * @param child the child input used by this operation
     * @param lineTop the numeric line top value used during computation
     * @param lineHeight the numeric line height value used during computation
     * @param lineState the line state input used by this operation
     * @param childIndex the numeric child index value used during computation
     * @param lineSize the numeric line size value used during computation
     */
    private void positionRowWrappedChild(UIElement child, int lineTop, int lineHeight, FlowLayoutState lineState, int childIndex, int lineSize) {
        Spacing childMargin = child instanceof BaseUIElement base ? base.getMargin() : new Spacing();

        
        int childX = lineState.cursor + childMargin.getLeft();
        int childY = calculateRowWrappedChildY(child, lineTop, lineHeight, childMargin);

        positionChildInLayout(child, childX, childY);
        lineState.cursor = childX + getChildWidthForLayout(child) + childMargin.getRight();
        if (childIndex < lineSize - 1) {
            lineState.cursor += lineState.mainAxisGap;
        }
    }

    /**
     * Calculates a derived result using the provided values and existing state.
     * @param child the child input used by this operation
     * @param lineTop the numeric line top value used during computation
     * @param lineHeight the numeric line height value used during computation
     * @param childMargin the child margin input used by this operation
     * @return the computed result produced by this operation
     */
    private int calculateRowWrappedChildY(UIElement child, int lineTop, int lineHeight, Spacing childMargin) {
        int childY = child.getY();
        ChildFlowFlags flags = childFlowFlags.get(child);
        if (flags != null && flags.autoY) {
            int availableLineHeight = Math.max(0, lineHeight - childMargin.getTop() - childMargin.getBottom());
            childY = calculateChildYPosition(child, lineTop, availableLineHeight, childMargin);
        }
        return childY;
    }

    /**
     * Calculates a derived result using the provided values and existing state.
     * @param child the child input used by this operation
     * @param lineTop the numeric line top value used during computation
     * @param availableLineHeight the numeric available line height value used during computation
     * @param childMargin the child margin input used by this operation
     * @return the computed result produced by this operation
     */
    private int calculateChildYPosition(UIElement child, int lineTop, int availableLineHeight, Spacing childMargin) {
        if (child instanceof BaseUIElement baseElement) {
            Dimension heightDim = baseElement.getHeightDimension();
            if (shouldStretchCrossAxis(baseElement, true, availableLineHeight)) {
                baseElement.setSize(baseElement.getWidthDimension(), Dimension.parse(availableLineHeight));
                return lineTop + childMargin.getTop();
            } else if (heightDim.isPercentage()) {
                int childHeight = heightDim.resolve(availableLineHeight);
                baseElement.setSize(baseElement.getWidthDimension(), Dimension.parse(childHeight));
                return alignCrossAxisY(lineTop + childMargin.getTop(), availableLineHeight, childHeight);
            }
        }
        return alignCrossAxisY(lineTop + childMargin.getTop(), availableLineHeight, child.getHeight());
    }

    private static class CrossAxisState {
        final int startOffset;
        final int effectiveGap;

        /**
         * Creates a new CrossAxisState instance and initializes the internal state required for safe use by callers.
         * @param startOffset the numeric start offset value used during computation
         * @param effectiveGap the numeric effective gap value used during computation
         */
        CrossAxisState(int startOffset, int effectiveGap) {
            this.startOffset = startOffset;
            this.effectiveGap = effectiveGap;
        }
    }

    /**
     * Performs the position children column wrap operation for this instance.
     * @param participatingChildren the collection of values consumed by this operation
     * @param innerX the numeric inner x value used during computation
     * @param innerY the numeric inner y value used during computation
     * @param innerWidth the numeric inner width value used during computation
     * @param innerHeight the numeric inner height value used during computation
     * @param justify the justify input used by this operation
     */
    private void positionChildrenColumnWrap(List<UIElement> participatingChildren, int innerX, int innerY, int innerWidth, int innerHeight, Constants.JustifyContentValue justify) {
        List<List<UIElement>> columns = buildWrappedColumns(participatingChildren, innerHeight);
        if (columns.isEmpty()) {
            return;
        }

        int columnCount = columns.size();
        int[] columnWidths = new int[columnCount];
        int totalColumnWidths = 0;
        for (int i = 0; i < columnCount; i++) {
            columnWidths[i] = getColumnWidth(columns.get(i));
            totalColumnWidths += columnWidths[i];
        }

        int baseCrossGap = getCrossAxisGap();
        int totalCrossGap = Math.max(0, columnCount - 1) * baseCrossGap;
        int totalBlockWidth = totalColumnWidths + totalCrossGap;
        int freeCrossSpace = Math.max(0, innerWidth - totalBlockWidth);

        int startOffset = 0;
        int effectiveCrossGap = baseCrossGap;
        Constants.AlignContentValue alignContent = flexLayout.alignContent != null ? flexLayout.alignContent : Constants.AlignContentValue.STRETCH;

        switch (alignContent) {
            case Constants.AlignContentValue.CENTER: {
                startOffset = freeCrossSpace / 2;
                break;
            }
            case Constants.AlignContentValue.FLEX_END: {
                startOffset = freeCrossSpace;
                break;
            }
            case Constants.AlignContentValue.SPACE_BETWEEN: {
                if (columnCount > 1) {
                    effectiveCrossGap = baseCrossGap + (freeCrossSpace / (columnCount - 1));
                }
                break;
            }
            case Constants.AlignContentValue.SPACE_AROUND: {
                int slots = Math.max(1, columnCount * 2);
                int halfGap = freeCrossSpace / slots;
                startOffset = halfGap;
                effectiveCrossGap = baseCrossGap + (halfGap * 2);
                break;
            }
            case Constants.AlignContentValue.SPACE_EVENLY: {
                int slot = freeCrossSpace / (columnCount + 1);
                startOffset = slot;
                effectiveCrossGap = baseCrossGap + slot;
                break;
            }
            case Constants.AlignContentValue.STRETCH: {
                if (columnCount > 0) {
                    int extraPerColumn = freeCrossSpace / columnCount;
                    int remainder = freeCrossSpace % columnCount;
                    for (int i = 0; i < columnCount; i++) {
                        columnWidths[i] += extraPerColumn + (i < remainder ? 1 : 0);
                    }
                }
                break;
            }
            default:
        }

        int[] columnLefts = new int[columnCount];
        int cursorX = innerX + startOffset;
        for (int i = 0; i < columnCount; i++) {
            columnLefts[i] = cursorX;
            cursorX += columnWidths[i];
            if (i < columnCount - 1) {
                cursorX += effectiveCrossGap;
            }
        }

        boolean wrapReverse = flexLayout.wrap == Constants.FlexWrapValue.WRAP_REVERSE;

        for (int colIndex = 0; colIndex < columnCount; colIndex++) {
            List<UIElement> column = columns.get(colIndex);
            int columnWidth = columnWidths[colIndex];
            int columnHeight = getColumnHeight(column);

            int columnLeft = columnLefts[colIndex];
            if (wrapReverse) {
                columnLeft = innerX + innerWidth - (columnLeft - innerX) - columnWidth;
            }

            int availableSpace = Math.max(0, innerHeight - columnHeight);
            FlowLayoutState columnState = new FlowLayoutState(innerY, availableSpace, column.size(), getMainAxisGap());
            calculateJustifyGap(columnState, justify);

            for (int i = 0; i < column.size(); i++) {
                UIElement child = column.get(i);
                Spacing childMargin = child instanceof BaseUIElement base ? base.getMargin() : new Spacing();

                int childY = Math.max(innerY, columnState.cursor + childMargin.getTop());
                int childX = child.getX();

                ChildFlowFlags flags = childFlowFlags.get(child);
                if (flags != null && flags.autoX) {
                    int availableColumnWidth = Math.max(0, columnWidth - childMargin.getLeft() - childMargin.getRight());
                    if (child instanceof BaseUIElement baseElement) {
                        Dimension widthDim = baseElement.getWidthDimension();
                        if (shouldStretchCrossAxis(baseElement, false, availableColumnWidth)) {
                            baseElement.setSize(Dimension.parse(availableColumnWidth), baseElement.getHeightDimension());
                            childX = columnLeft + childMargin.getLeft();
                        } else if (widthDim.isPercentage()) {
                            int childWidth = widthDim.resolve(availableColumnWidth);
                            baseElement.setSize(Dimension.parse(childWidth), baseElement.getHeightDimension());
                            childX = alignCrossAxisX(columnLeft + childMargin.getLeft(), availableColumnWidth, childWidth);
                        } else {
                            childX = alignCrossAxisX(columnLeft + childMargin.getLeft(), availableColumnWidth, child.getWidth());
                        }
                    } else {
                        childX = alignCrossAxisX(columnLeft + childMargin.getLeft(), availableColumnWidth, child.getWidth());
                    }
                }

                positionChildInLayout(child, childX, childY);
                columnState.cursor = childY + getChildHeightForLayout(child) + childMargin.getBottom();
                if (i < column.size() - 1) {
                    columnState.cursor += columnState.mainAxisGap;
                }
            }
        }
    }

    /**
     * Builds and returns a derived value from the supplied parameters.
     * @param childrenToWrap the collection of values consumed by this operation
     * @param innerWidth the numeric inner width value used during computation
     * @return the computed result produced by this operation
     */
    private List<List<UIElement>> buildWrappedLines(List<UIElement> childrenToWrap, int innerWidth) {
        List<List<UIElement>> lines = new ArrayList<>();
        if (innerWidth <= 0) {
            lines.add(new ArrayList<>(childrenToWrap));
            return lines;
        }

        List<UIElement> currentLine = new ArrayList<>();
        int currentLineWidth = 0;

        for (UIElement child : childrenToWrap) {
            Spacing margin = child instanceof BaseUIElement base ? base.getMargin() : new Spacing();
            int childOuterWidth = Math.max(0, child.getWidth()) + margin.getLeft() + margin.getRight();

            boolean lineHasItems = !currentLine.isEmpty();
            int requiredWidth = lineHasItems ? currentLineWidth + getMainAxisGap() + childOuterWidth : childOuterWidth;

            if (lineHasItems && requiredWidth > innerWidth) {
                lines.add(currentLine);
                currentLine = new ArrayList<>();
                currentLineWidth = 0;
                lineHasItems = false;
            }

            if (lineHasItems) {
                currentLineWidth += getMainAxisGap();
            }
            currentLine.add(child);
            currentLineWidth += childOuterWidth;
        }

        if (!currentLine.isEmpty()) {
            lines.add(currentLine);
        }

        return lines;
    }

    /**
     * Builds and returns a derived value from the supplied parameters.
     * @param childrenToWrap the collection of values consumed by this operation
     * @param innerHeight the numeric inner height value used during computation
     * @return the computed result produced by this operation
     */
    private List<List<UIElement>> buildWrappedColumns(List<UIElement> childrenToWrap, int innerHeight) {
        List<List<UIElement>> columns = new ArrayList<>();
        if (innerHeight <= 0) {
            columns.add(new ArrayList<>(childrenToWrap));
            return columns;
        }

        List<UIElement> currentColumn = new ArrayList<>();
        int currentColumnHeight = 0;

        for (UIElement child : childrenToWrap) {
            Spacing margin = child instanceof BaseUIElement base ? base.getMargin() : new Spacing();
            int childOuterHeight = Math.max(0, child.getHeight()) + margin.getTop() + margin.getBottom();

            boolean columnHasItems = !currentColumn.isEmpty();
            int requiredHeight = columnHasItems ? currentColumnHeight + getMainAxisGap() + childOuterHeight : childOuterHeight;

            if (columnHasItems && requiredHeight > innerHeight) {
                columns.add(currentColumn);
                currentColumn = new ArrayList<>();
                currentColumnHeight = 0;
                columnHasItems = false;
            }

            if (columnHasItems) {
                currentColumnHeight += getMainAxisGap();
            }
            currentColumn.add(child);
            currentColumnHeight += childOuterHeight;
        }

        if (!currentColumn.isEmpty()) {
            columns.add(currentColumn);
        }

        return columns;
    }

    /**
     * Returns the current line width stored on this instance.
     * @param line the collection of values consumed by this operation
     * @return the current line width value
     */
    private int getLineWidth(List<UIElement> line) {
        int width = 0;
        for (int i = 0; i < line.size(); i++) {
            UIElement child = line.get(i);
            Spacing margin = child instanceof BaseUIElement base ? base.getMargin() : new Spacing();
            width += Math.max(0, child.getWidth()) + margin.getLeft() + margin.getRight();
            if (i < line.size() - 1) {
                width += getMainAxisGap();
            }
        }
        return width;
    }

    /**
     * Returns the current line height stored on this instance.
     * @param line the collection of values consumed by this operation
     * @return the current line height value
     */
    private int getLineHeight(List<UIElement> line) {
        int lineHeight = 0;
        for (UIElement child : line) {
            Spacing margin = child instanceof BaseUIElement base ? base.getMargin() : new Spacing();
            lineHeight = Math.max(lineHeight, Math.max(0, child.getHeight()) + margin.getTop() + margin.getBottom());
        }
        return lineHeight;
    }

    /**
     * Returns the current column width stored on this instance.
     * @param column the collection of values consumed by this operation
     * @return the current column width value
     */
    private int getColumnWidth(List<UIElement> column) {
        int width = 0;
        for (UIElement child : column) {
            Spacing margin = child instanceof BaseUIElement base ? base.getMargin() : new Spacing();
            width = Math.max(width, Math.max(0, child.getWidth()) + margin.getLeft() + margin.getRight());
        }
        return width;
    }

    /**
     * Returns the current column height stored on this instance.
     * @param column the collection of values consumed by this operation
     * @return the current column height value
     */
    private int getColumnHeight(List<UIElement> column) {
        int height = 0;
        for (int i = 0; i < column.size(); i++) {
            UIElement child = column.get(i);
            Spacing margin = child instanceof BaseUIElement base ? base.getMargin() : new Spacing();
            height += Math.max(0, child.getHeight()) + margin.getTop() + margin.getBottom();
            if (i < column.size() - 1) {
                height += getMainAxisGap();
            }
        }
        return height;
    }

    /**
     * Computes and returns the collect participating children operation for this instance.
     * @param isRow true to enable row; false to disable it
     * @return the computed result produced by this operation
     */
    private List<UIElement> collectParticipatingChildren(boolean isRow) {
        List<UIElement> result = new ArrayList<>();
        for (UIElement child : flexChildren) {
            ChildFlowFlags flags = childFlowFlags.get(child);
            if (flags != null && ((isRow && flags.autoX) || (!isRow && flags.autoY))) {
                result.add(child);
            }
        }
        return result;
    }

    /**
     * Calculates a derived result using the provided values and existing state.
     * @param flexChildren the collection of values consumed by this operation
     * @param isRow true to enable row; false to disable it
     * @return the computed result produced by this operation
     */
    private int calculateTotalChildSize(List<UIElement> flexChildren, boolean isRow) {
        int total = 0;
        for (UIElement child : flexChildren) {
            int childSize = isRow ? child.getWidth() : child.getHeight();
            
            if (childSize < 0) {
                childSize = 0; 
            }

            
            if (child instanceof BaseUIElement base) {
                Spacing margin = base.getMargin();
                if (isRow) {
                    childSize += margin.getLeft() + margin.getRight();
                } else {
                    childSize += margin.getTop() + margin.getBottom();
                }
            }

            total += childSize;
        }
        
        return Math.max(0, total);
    }

    /**
     * Calculates a derived result using the provided values and existing state.
     * @param state the state input used by this operation
     * @param justify the justify input used by this operation
     */
    private void calculateJustifyGap(FlowLayoutState state, Constants.JustifyContentValue justify) {
        switch (justify) {
            case Constants.JustifyContentValue.CENTER: {
                int offset = Math.max(0, state.availableSpace / 2);
                state.cursor = state.startPos + offset;
                break;
            }
            case Constants.JustifyContentValue.SPACE_EVENLY: {
                int extraGap = state.numChildren > 0 ? Math.max(0, state.availableSpace / (state.numChildren + 1)) : 0;
                state.mainAxisGap += extraGap;
                state.cursor = state.startPos + extraGap;
                break;
            }
            case Constants.JustifyContentValue.SPACE_AROUND: {
                int slots = Math.max(1, state.numChildren * 2);
                int halfGap = Math.max(0, state.availableSpace / slots);
                state.mainAxisGap += halfGap * 2;
                state.cursor = state.startPos + halfGap;
                break;
            }
            case Constants.JustifyContentValue.SPACE_BETWEEN: {
                if (state.numChildren > 1) {
                    state.mainAxisGap += Math.max(0, state.availableSpace / (state.numChildren - 1));
                }
                state.cursor = state.startPos;
                break;
            }
            case Constants.JustifyContentValue.FLEX_END: {
                state.cursor = state.startPos + Math.max(0, state.availableSpace);
                break;
            }
            default: {
                state.cursor = state.startPos;
                break;
            }
        }
    }

    /**
     * Performs the position children operation for this instance.
     * @param participatingChildren the collection of values consumed by this operation
     * @param isRow true to enable row; false to disable it
     * @param innerX the numeric inner x value used during computation
     * @param innerY the numeric inner y value used during computation
     * @param innerWidth the numeric inner width value used during computation
     * @param innerHeight the numeric inner height value used during computation
     * @param state the state input used by this operation
     */
    private void positionChildren(List<UIElement> participatingChildren, boolean isRow, int innerX, int innerY, int innerWidth, int innerHeight, FlowLayoutState state) {
        for (int i = 0; i < participatingChildren.size(); i++) {
            UIElement child = participatingChildren.get(i);
            if (isRow) {
                positionChildRow(child, i, participatingChildren.size(), innerY, innerHeight, state);
            } else {
                positionChildColumn(child, i, participatingChildren.size(), innerX, innerWidth, state);
            }
        }
    }

    /**
     * Performs the position child row operation for this instance.
     * @param child the child input used by this operation
     * @param index the numeric index value used during computation
     * @param totalChildren the numeric total children value used during computation
     * @param innerY the numeric inner y value used during computation
     * @param innerHeight the numeric inner height value used during computation
     * @param state the state input used by this operation
     */
    private void positionChildRow(UIElement child, int index, int totalChildren, int innerY, int innerHeight, FlowLayoutState state) {
        
        Spacing childMargin = new Spacing();
        if (child instanceof BaseUIElement base) {
            childMargin = base.getMargin();
        }

        
        int cursorWithMargin = state.cursor + childMargin.getLeft();
        
        int childX = Math.max(state.startPos, cursorWithMargin);
        int childY = child.getY();

        ChildFlowFlags flags = childFlowFlags.get(child);
        if (flags.autoY) {
            int availableHeight = Math.max(0, innerHeight - childMargin.getTop() - childMargin.getBottom());
            if (child instanceof BaseUIElement baseElement) {
                Dimension heightDim = baseElement.getHeightDimension();
                if (shouldStretchCrossAxis(baseElement, true, availableHeight)) {
                    baseElement.setSize(baseElement.getWidthDimension(), Dimension.parse(availableHeight));
                    childY = innerY + childMargin.getTop();
                } else if (heightDim.isPercentage()) {
                    int childHeight = heightDim.resolve(availableHeight);
                    baseElement.setSize(baseElement.getWidthDimension(), Dimension.parse(childHeight));
                    childY = alignCrossAxisY(innerY + childMargin.getTop(), availableHeight, childHeight);
                } else {
                    childY = alignCrossAxisY(innerY + childMargin.getTop(), availableHeight, getChildHeightForLayout(child));
                }
            } else {
                childY = alignCrossAxisY(innerY + childMargin.getTop(), availableHeight, getChildHeightForLayout(child));
            }
        }

        
        if (child instanceof BaseUIElement base) {
            base.setPositionDirect(childX, childY);
        } else {
            child.setPosition(childX, childY);
        }
        
        
        state.cursor = childX + getChildWidthForLayout(child) + childMargin.getRight();
        if (index < totalChildren - 1) {
            state.cursor += state.mainAxisGap;
        }
    }

    /**
     * Performs the position child column operation for this instance.
     * @param child the child input used by this operation
     * @param index the numeric index value used during computation
     * @param totalChildren the numeric total children value used during computation
     * @param innerX the numeric inner x value used during computation
     * @param innerWidth the numeric inner width value used during computation
     * @param state the state input used by this operation
     */
    private void positionChildColumn(UIElement child, int index, int totalChildren, int innerX, int innerWidth, FlowLayoutState state) {
        
        Spacing childMargin = new Spacing();
        if (child instanceof BaseUIElement base) {
            childMargin = base.getMargin();
        }

        int childX = child.getX();
        
        int cursorWithMargin = state.cursor + childMargin.getTop();
        
        int childY = Math.max(state.startPos, cursorWithMargin);

        ChildFlowFlags flags = childFlowFlags.get(child);
        if (flags.autoX) {
            int availableWidth = Math.max(0, innerWidth - childMargin.getLeft() - childMargin.getRight());
            if (child instanceof BaseUIElement baseElement) {
                Dimension widthDim = baseElement.getWidthDimension();
                if (shouldStretchCrossAxis(baseElement, false, availableWidth)) {
                    baseElement.setSize(Dimension.parse(availableWidth), baseElement.getHeightDimension());
                    childX = innerX + childMargin.getLeft();
                } else if (widthDim.isPercentage()) {
                    int childWidth = widthDim.resolve(availableWidth);
                    baseElement.setSize(Dimension.parse(childWidth), baseElement.getHeightDimension());
                    childX = alignCrossAxisX(innerX + childMargin.getLeft(), availableWidth, childWidth);
                } else {
                    childX = alignCrossAxisX(innerX + childMargin.getLeft(), availableWidth, getChildWidthForLayout(child));
                }
            } else {
                childX = alignCrossAxisX(innerX + childMargin.getLeft(), availableWidth, getChildWidthForLayout(child));
            }
        }

        
        if (child instanceof BaseUIElement base) {
            base.setPositionDirect(childX, childY);
        } else {
            child.setPosition(childX, childY);
        }
        
        
        state.cursor = childY + getChildHeightForLayout(child) + childMargin.getBottom();
        if (index < totalChildren - 1) {
            state.cursor += state.mainAxisGap;
        }
    }

    private static class FlowLayoutState {
        int cursor;
        int mainAxisGap;
        final int startPos;
        final int availableSpace;
        final int numChildren;

        /**
         * Creates a new FlowLayoutState instance and initializes the internal state required for safe use by callers.
         * @param startPos the numeric start pos value used during computation
         * @param availableSpace the numeric available space value used during computation
         * @param numChildren the numeric num children value used during computation
         * @param gap the numeric gap value used during computation
         */
        FlowLayoutState(int startPos, int availableSpace, int numChildren, int gap) {
            this.startPos = startPos;
            this.availableSpace = availableSpace;
            this.numChildren = numChildren;
            this.cursor = startPos;
            this.mainAxisGap = gap;
        }
    }

    /**
     * Computes and returns the align cross axis y operation for this instance.
     * @param innerY the numeric inner y value used during computation
     * @param innerHeight the numeric inner height value used during computation
     * @param childHeight the numeric child height value used during computation
     * @return the computed result produced by this operation
     */
    private int alignCrossAxisY(int innerY, int innerHeight, int childHeight) {
        return switch (flexLayout.alignItems) {
            case Constants.AlignItemsValue.CENTER -> innerY + (innerHeight - childHeight) / 2;
            case Constants.AlignItemsValue.FLEX_END -> innerY + Math.max(0, innerHeight - childHeight);
            default -> innerY;
        };
    }

    /**
     * Computes and returns the align cross axis x operation for this instance.
     * @param innerX the numeric inner x value used during computation
     * @param innerWidth the numeric inner width value used during computation
     * @param childWidth the numeric child width value used during computation
     * @return the computed result produced by this operation
     */
    private int alignCrossAxisX(int innerX, int innerWidth, int childWidth) {
        return switch (flexLayout.alignItems) {
            case Constants.AlignItemsValue.CENTER -> innerX + (innerWidth - childWidth) / 2;
            case Constants.AlignItemsValue.FLEX_END -> innerX + Math.max(0, innerWidth - childWidth);
            default -> innerX;
        };
    }

    /**
     * Computes and returns the should stretch cross axis operation for this instance.
     * @param child the child input used by this operation
     * @param isRowDirection true to enable row direction; false to disable it
     * @param availableCrossSize the numeric available cross size value used during computation
     * @return true if the requested condition is met; otherwise, false
     */
    private boolean shouldStretchCrossAxis(BaseUIElement child, boolean isRowDirection, int availableCrossSize) {
        if (availableCrossSize <= 0) {
            return false;
        }
        if (flexLayout.alignItems != Constants.AlignItemsValue.STRETCH) {
            return false;
        }

        Dimension crossDim = isRowDirection ? child.getHeightDimension() : child.getWidthDimension();
        return !crossDim.isPercentage() && crossDim.getAbsoluteValue() == 0;
    }

    /**
     * Applies the requested transformation to this object and related child state.
     */
    public void applyFlexLayout() {
        if (flexLayout != null) {
            applyFlowLayout();
        }
    }

    /**
     * Applies the requested transformation to this object and related child state.
     */
    public void applyGridLayout() {
        if (gridLayout != null) {
            GridLayoutEngine engine = new GridLayoutEngine(gridLayout);
            GridLayoutEngine.GridLayoutResult result = engine.layout(flexChildren, getWidth(), getHeight());
            
            for (UIElement child : flexChildren) {
                child.setX(result.getX(child));
                child.setY(result.getY(child));
                child.setWidth(result.getWidth(child));
                child.setHeight(result.getHeight(child));
            }
        }
    }

    /**
     * Adds the provided value to this object and updates dependent state.
     * @param child the child input used by this operation
     * @return the computed result produced by this operation
     */
    @Override
    public BaseUIElement addChild(BaseUIElement child) {
        
        super.addChild(child);

        
        flexChildren.add(child);
        childFlowFlags.put(child, new ChildFlowFlags(false, false));
        LOGGER.trace("Added child to container: {} (BaseUIElement, autoX=false, autoY=false)", child.getClass().getSimpleName());

        return child;
    }

    /**
     * Adds the provided value to this object and updates dependent state.
     * @param child the child input used by this operation
     */
    public void addChild(UIElement child) {
        addChild(child, false, false);
    }

    /**
     * Adds the provided value to this object and updates dependent state.
     * @param child the child input used by this operation
     * @param autoX true to enable auto x; false to disable it
     * @param autoY true to enable auto y; false to disable it
     */
    public void addChild(UIElement child, boolean autoX, boolean autoY) {
        
        flexChildren.add(child);
        if (child instanceof BaseUIElement base)
            declaredSizes.put(child, new Dimension[] {base.getWidthDimension(), base.getHeightDimension()});
        childFlowFlags.put(child, new ChildFlowFlags(autoX, autoY));

        
        if (child instanceof BaseUIElement baseElement) {
            
            super.addChild(baseElement);
        }

        LOGGER.trace("Added child to container: {} (autoX={}, autoY={})", child.getClass().getSimpleName(), autoX, autoY);
    }

    /**
     * Removes the provided value from this object and updates dependent state.
     * @param child the child input used by this operation
     */
    public void removeChild(UIElement child) {
        
        flexChildren.remove(child);
        childFlowFlags.remove(child);

        
        if (child instanceof BaseUIElement baseElement) {
            flexChildren.remove(baseElement);
            
            markLayoutDirty("removeChild");
        }

        LOGGER.trace("Removed child from container: {}", child.getClass().getSimpleName());
        applyFlowLayout();
        updateContentHeight();
    }

    /**
     * Returns the current flex children stored on this instance.
     * @return the current flex children value
     */
    public List<UIElement> getFlexChildren() {
        return flexChildren;
    }

    /**
     * Returns the current scroll y stored on this instance.
     * @return the current scroll y value
     */
    public int getScrollY() {
        return scrollY;
    }

    /**
     * Returns the current max scroll y stored on this instance.
     * @return the current max scroll y value
     */
    public int getMaxScrollY() {
        updateContentHeight();
        return maxScrollY;
    }

    /**
     * Updates internal state based on the provided inputs and current configuration.
     */
    private void updateContentHeight() {
        contentHeight = 0;
        for (UIElement child : flexChildren) {
            contentHeight = Math.max(contentHeight, child.getY() + child.getHeight());
        }
        maxScrollY = scrollable ? Math.max(0, contentHeight + getPadding().getBottom() - getComputedHeight()) : 0;
        scrollY = Math.clamp(scrollY, 0, maxScrollY);
    }

    /**
     * Updates the parent dimensions setting used by this instance in subsequent operations.
     * @param parentWidth the numeric parent width value used during computation
     * @param parentHeight the numeric parent height value used during computation
     */
    public void setParentDimensions(int parentWidth, int parentHeight) {
        LOGGER.trace("Container.setParentDimensions: parent={}x{}", parentWidth, parentHeight);
        markLayoutDirty("setParentDimensions");
    }

    /**
     * Updates the size setting used by this instance in subsequent operations.
     * @param width the width in pixels for the target region
     * @param height the height in pixels for the target region
     */
    @Override
    public void setSize(int width, int height) {
        if (getComputedWidth() != getComputedWidth() || getComputedHeight() != height) {
            LOGGER.trace("Container size changed from {}x{} to {}x{}", getComputedWidth(), getComputedHeight(), width, height);
        }
        super.setSize(width, height);
        
        markLayoutDirty("Container.setSize(int)");
        applyFlowLayout();
        updateContentHeight();
    }

    /**
     * Updates the size setting used by this instance in subsequent operations.
     * @param width the width in pixels for the target region
     * @param height the height in pixels for the target region
     */
    @Override
    public void setSize(Dimension width, Dimension height) {
        super.setSize(width, height);
        
        markLayoutDirty("Container.setSize(Dimension)");
        applyFlowLayout();
        updateContentHeight();
    }

    /**
     * Checks whether mouse inside is currently enabled or satisfied.
     * @param mouseX the mouse X position in screen coordinates
     * @param mouseY the mouse Y position in screen coordinates
     * @return true if the requested condition is met; otherwise, false
     */
    @Override
    public boolean isMouseInside(int mouseX, int mouseY) {
        return mouseX >= getX() && mouseX <= getX() + getComputedWidth() && mouseY >= getY() && mouseY <= getY() + getComputedHeight();
    }

    /**
     * Handles a lifecycle or input callback and performs associated state updates.
     * @param event the event payload containing input metadata and state
     * @return true if the requested condition is met; otherwise, false
     */
    @Override
    public boolean onMouseEvent(MouseEvent event) {
        String containerId = getContainerId();
        int mouseX = (int) event.getClientX();
        int mouseY = (int) event.getClientY();

        if (!isMouseInside(mouseX, mouseY)) {
            LOGGER.debug("Container {} - mouse ({},{}) outside container bounds (bounds: ({},{})-({},{}))", containerId, mouseX, mouseY, getX(), getY(), getX() + getComputedWidth(), getY() + getComputedHeight());
            return false;
        }

        LOGGER.debug("Container {} - mouse ({},{}) inside, checking {} children", containerId, mouseX, mouseY, flexChildren.size());

        if (scrollable && (mouseX < getX() + getPadding().getLeft() || mouseX >= getX() + getWidth() - getPadding().getRight() || mouseY < getY() + getPadding().getTop() || mouseY >= getY() + getHeight() - getPadding().getBottom()))
            return false;
        return checkChildrenForMouseEvent(event, containerId);
    }

    /**
     * Computes and returns the check children for mouse event operation for this instance.
     * @param event the event payload containing input metadata and state
     * @param containerId the identifier for container
     * @return true if the requested condition is met; otherwise, false
     */
    private boolean checkChildrenForMouseEvent(MouseEvent event, String containerId) {
        
        for (int i = flexChildren.size() - 1; i >= 0; i--) {
            UIElement child = flexChildren.get(i);
            if (handleChildMouseEvent(child, event, containerId)) {
                return true;
            }
        }

        LOGGER.debug("Container {} - no children matched click", containerId);
        return false;
    }

    /**
     * Handles the provided input event and updates state when necessary.
     * @param child the child input used by this operation
     * @param event the event payload containing input metadata and state
     * @param containerId the identifier for container
     * @return true if the requested condition is met; otherwise, false
     */
    private boolean handleChildMouseEvent(UIElement child, MouseEvent event, String containerId) {
        int adjustedChildY = child.getY() - scrollY;
        double mouseX = event.getClientX();
        double mouseY = event.getClientY();

        
        
        int childHeight = getChildHeightForLayout(child);
        if (!isChildVisibleInViewport(adjustedChildY, childHeight)) {
            String childId = getChildId(child);
            LOGGER.debug("Container {} - child {} not visible in viewport (adjustedY={}, scrollY={})", containerId, childId, adjustedChildY, scrollY);
            return false;
        }

        
        int childScreenX = getX() + child.getX();
        int childScreenY = getY() + adjustedChildY;

        
        if (!isMouseInChild(mouseX, mouseY, childScreenX, childScreenY, child)) {
            String childId = getChildId(child);
            int childWidth = getChildWidthForLayout(child);
            LOGGER.debug("Container {} - child {} not under mouse (mouse at screen ({},{}), child screen bounds: ({},{})-({},{}))", containerId, childId, (int) mouseX, (int) mouseY, childScreenX, childScreenY, childScreenX + childWidth, childScreenY + childHeight);
            return false;
        }

        String childId = getChildId(child);
        double childX = mouseX - childScreenX + child.getX();
        double childY = mouseY - childScreenY + child.getY();
        LOGGER.debug("Container {} - child {} ({},{}) matches mouse, delegating with child-relative coords ({},{})", containerId, childId, childScreenX, childScreenY, (int) childX, (int) childY);

        
        MouseEvent childEvent = new MouseEvent(event.getType(), childX, childY, event.getButton());
        childEvent.setClickCount(event.getClickCount());
        childEvent.setEventPhase(Event.AT_TARGET);

        if (child instanceof UIEventTarget target) {
            return target.onMouseEvent(childEvent);
        }

        if (child instanceof BaseUIElement base) {
            return base.onMouseEvent(childEvent);
        }

        return false;
    }

    /**
     * Handles a lifecycle or input callback and performs associated state updates.
     * @param event the event payload containing input metadata and state
     * @return true if the requested condition is met; otherwise, false
     */
    @Override
    public boolean onScrollEvent(ScrollEvent event) {
        int mouseX = (int) event.getClientX();
        int mouseY = (int) event.getClientY();

        if (!isMouseInside(mouseX, mouseY)) {
            return false;
        }

        for (int i = flexChildren.size() - 1; i >= 0; i--) {
            UIElement child = flexChildren.get(i);
            if (child instanceof UIEventTarget target && target.onScrollEvent(new ScrollEvent(event.getClientX() - getX(), event.getClientY() - getY() + scrollY, event.getDeltaX(), event.getDeltaY())))
                return true;
        }
        updateContentHeight();
        int previous = scrollY;
        scrollY = Math.clamp(scrollY - (int) (event.getDeltaY() * SCROLL_SPEED), 0, maxScrollY);
        return scrollY != previous;
    }

    /**
     * Handles a lifecycle or input callback and performs associated state updates.
     * @param event the event payload containing input metadata and state
     * @return true if the requested condition is met; otherwise, false
     */
    @Override
    public boolean onKeyboardEvent(KeyboardEvent event) {
        
        for (UIElement child : flexChildren) {
            if (child instanceof UIEventTarget target) {
                if (target.onKeyboardEvent(event)) {
                    return true;
                }
            } else if (child instanceof BaseUIElement base && base.onKeyboardEvent(event)) {
                return true;
            }

        }

        return false;
    }

    

    /**
     * Returns the current container id stored on this instance.
     * @return the current container id value
     */
    private String getContainerId() {
        return getId() != null ? getId() : "(unnamed)";
    }

    /**
     * Performs the ensure child dimensions computed operation for this instance.
     * @param child the child input used by this operation
     */
    private void ensureChildDimensionsComputed(UIElement child) {
        if (child instanceof BaseUIElement baseChild) {
            String childId = baseChild.getId();
            baseChild.updateComputedDimensions();

            if (childId != null && childId.contains("trade")) {
                LOGGER.trace("  [TRADE ENSURE] Child [{}]: updateComputedDimensions called", childId);
            }

            
            if (child instanceof ContainerBase containerChild) {
                containerChild.applyFlowLayout();
                containerChild.updateContentHeight();
            }
        }
    }

    /**
     * Returns the current child height for layout stored on this instance.
     * @param child the child input used by this operation
     * @return the current child height for layout value
     */
    private int getChildHeightForLayout(UIElement child) {
        if (child instanceof ContainerBase) {
            return ((ContainerBase) child).getComputedHeight();
        }
        return child.getHeight();
    }

    /**
     * Returns the current child width for layout stored on this instance.
     * @param child the child input used by this operation
     * @return the current child width for layout value
     */
    private int getChildWidthForLayout(UIElement child) {
        if (child instanceof ContainerBase) {
            return ((ContainerBase) child).getComputedWidth();
        }
        return child.getWidth();
    }

    /**
     * Performs the position child in layout operation for this instance.
     * @param child the child input used by this operation
     * @param x the horizontal coordinate in pixels
     * @param y the vertical coordinate in pixels
     */
    private void positionChildInLayout(UIElement child, int x, int y) {
        if (child instanceof BaseUIElement base) {
            base.setPositionDirect(x, y);
        } else {
            child.setPosition(x, y);
        }
    }

    /**
     * Checks whether child visible in viewport is currently enabled or satisfied.
     * @param adjustedChildY the numeric adjusted child y value used during computation
     * @param childHeight the numeric child height value used during computation
     * @return true if the requested condition is met; otherwise, false
     */
    private boolean isChildVisibleInViewport(int adjustedChildY, int childHeight) {
        return adjustedChildY + childHeight > 0 && adjustedChildY < getComputedHeight();
    }

    /**
     * Checks whether mouse in child is currently enabled or satisfied.
     * @param mouseX the mouse X position in screen coordinates
     * @param mouseY the mouse Y position in screen coordinates
     * @param childScreenX the numeric child screen x value used during computation
     * @param childScreenY the numeric child screen y value used during computation
     * @param child the child input used by this operation
     * @return true if the requested condition is met; otherwise, false
     */
    private boolean isMouseInChild(double mouseX, double mouseY, int childScreenX, int childScreenY, UIElement child) {
        
        
        int childWidth = getChildWidthForLayout(child);
        int childHeight = getChildHeightForLayout(child);
        return mouseX >= childScreenX && mouseX < childScreenX + childWidth && mouseY >= childScreenY && mouseY < childScreenY + childHeight;
    }

    /**
     * Returns the current child id stored on this instance.
     * @param child the child input used by this operation
     * @return the current child id value
     */
    private String getChildId(UIElement child) {
        String childId = child instanceof BaseUIElement baseElement ? baseElement.getId() : "?";
        return childId != null ? childId : "(unnamed)";
    }

    /**
     * Renders this component using the current layout and rendering context.
     * @param child the child input used by this operation
     * @param graphics the rendering context used to issue draw commands
     * @param mouseX the mouse X position in screen coordinates
     * @param mouseY the mouse Y position in screen coordinates
     * @param partialTick the interpolation value for smooth frame rendering
     * @param containerId the identifier for container
     */
    private void renderChild(UIElement child, GuiGraphics graphics, int mouseX, int mouseY, float partialTick, String containerId) {
        String childId = getChildId(child);
        int adjustedChildY = child.getY() - scrollY;
        
        int childHeight = getChildHeightForLayout(child);

        if (isChildVisible(child, adjustedChildY)) {
            renderVisibleChild(child, graphics, mouseX, mouseY, partialTick, containerId, adjustedChildY);
        } else {
            LOGGER.trace("Container {} - child {} ({}) NOT VISIBLE: y={}, adjustedY={}, height={}, computedHeight={}", containerId, childId, child.getClass().getSimpleName(), child.getY(), adjustedChildY, childHeight, getComputedHeight());
        }
    }

    /**
     * Checks whether child visible is currently enabled or satisfied.
     * @param child the child input used by this operation
     * @param adjustedChildY the numeric adjusted child y value used during computation
     * @return true if the requested condition is met; otherwise, false
     */
    private boolean isChildVisible(UIElement child, int adjustedChildY) {
        
        
        int childHeight = (child instanceof ContainerBase) ? ((ContainerBase) child).getComputedHeight() : child.getHeight();

        
        
        
        return adjustedChildY + childHeight > 0 && adjustedChildY < getComputedHeight();
    }

    /**
     * Renders this component using the current layout and rendering context.
     * @param child the child input used by this operation
     * @param graphics the rendering context used to issue draw commands
     * @param mouseX the mouse X position in screen coordinates
     * @param mouseY the mouse Y position in screen coordinates
     * @param partialTick the interpolation value for smooth frame rendering
     * @param containerId the identifier for container
     * @param adjustedChildY the numeric adjusted child y value used during computation
     */
    private void renderVisibleChild(UIElement child, GuiGraphics graphics, int mouseX, int mouseY, float partialTick, String containerId, int adjustedChildY) {
        String childId = child instanceof BaseUIElement baseElement ? baseElement.getId() : "?";
        String childType = child.getClass().getSimpleName();
        
        int childHeight = getChildHeightForLayout(child);
        int childWidth = getChildWidthForLayout(child);
        LOGGER.trace("Container {} - rendering child {} ({}) at y={}, adjustedY={}, height={}, width={}", containerId, childId, childType, child.getY(), adjustedChildY, childHeight, childWidth);

        int originalX = child.getX();
        int originalY = child.getY();

        int childScreenX = getX() + originalX;
        int childScreenY = getY() + adjustedChildY;

        
        if (child instanceof BaseUIElement baseChild) {
            baseChild.setPositionDirect(childScreenX, childScreenY);
            try {
                child.render(graphics, mouseX, mouseY, partialTick);
            } finally {
                baseChild.setPositionDirect(originalX, originalY);
            }
        } else {
            
            child.setPosition(childScreenX, childScreenY);
            child.render(graphics, mouseX, mouseY, partialTick);
            child.setPosition(originalX, originalY);
        }
    }

    /**
     * Performs the log child out of bounds operation for this instance.
     * @param child the child input used by this operation
     * @param containerId the identifier for container
     * @param adjustedChildY the numeric adjusted child y value used during computation
     */
    private void logChildOutOfBounds(UIElement child, String containerId, int adjustedChildY) {
        String childId = child instanceof BaseUIElement baseElement ? baseElement.getId() : "?";
        if (adjustedChildY + child.getHeight() <= 0) {
            LOGGER.trace("Container {} - child {} is above bounds (adjustedY={}, height={}, skipping)", containerId, childId, adjustedChildY, child.getHeight());
        } else {
            LOGGER.trace("Container {} - child {} is below bounds (adjustedY={}, containerH={}, skipping)", containerId, childId, adjustedChildY, height);
        }
    }

    /**
     * Renders this component using the current layout and rendering context.
     * @param graphics the rendering context used to issue draw commands
     * @param mouseX the mouse X position in screen coordinates
     * @param mouseY the mouse Y position in screen coordinates
     * @param partialTick the interpolation value for smooth frame rendering
     */
    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        try {
            String containerId = getId() != null ? getId() : "(unnamed)";

            
            if (flexLayout != null) {
                
                if (layoutDirty) {
                    LOGGER.trace("=== FlexLayout Applied === for container {} (reason: {})", containerId, layoutDirtyReason);
                    if (containerId.contains("trade")) {
                        LOGGER.trace("  [TRADE LAYOUT] Container [{}] has {} flex children before layout", containerId, flexChildren.size());
                    }
                    
                    
                    for (UIElement child : flexChildren) {
                        ensureChildDimensionsComputed(child);
                    }
                    
                    updateComputedDimensions();
                    
                    applyFlowLayout();
                    if (containerId.contains("trade")) {
                        LOGGER.trace("  [TRADE LAYOUT] Container [{}] computed size: {}x{}", containerId, getComputedWidth(), getComputedHeight());
                    }
                    
                    layoutDirty = false;
                }
            }

            
            renderBackgroundAndBorder(graphics);

            updateContentHeight();
            if (scrollable)
                graphics.enableScissor(getX() + getPadding().getLeft(), getY() + getPadding().getTop(), getX() + getWidth() - getPadding().getRight(), getY() + getHeight() - getPadding().getBottom());
            try {
                for (UIElement child : flexChildren)
                    renderChild(child, graphics, mouseX, mouseY, partialTick, containerId);
            } finally {
                if (scrollable)
                    graphics.disableScissor();
            }
        } catch (Exception e) {
            LOGGER.error("Error rendering container", e);
        }
    }

    /**
     * Renders this component using the current layout and rendering context.
     * @param graphics the rendering context used to issue draw commands
     */
    protected void renderBackgroundAndBorder(GuiGraphics graphics) {
        RenderStyle style = getRenderStyle();
        if (style == null) {
            LOGGER.trace("Container [{}]: no render style, skipping background/border", getId() != null ? getId() : "unnamed");
            return;
        }

        int x = getX();
        int y = getY();
        int width = getComputedWidth();
        int height = getComputedHeight();

        
        if (style.hasBackgroundColor()) {
            int bgColor = style.getBackgroundColor();
            LOGGER.trace("Container [{}]: rendering background color 0x{} at ({},{}) size {}x{}", getId() != null ? getId() : "unnamed", Integer.toHexString(bgColor), x, y, width, height);
            graphics.fill(x, y, x + width, y + height, bgColor);
        }

        
        if (style.hasBorderColor()) {
            int borderColor = style.getBorderColor();
            int borderWidth = style.getBorderWeight();
            if (borderWidth > 0) {
                LOGGER.trace("Container [{}]: rendering border color 0x{} width {} at ({},{}) size {}x{}", getId() != null ? getId() : "unnamed", Integer.toHexString(borderColor), borderWidth, x, y, width, height);
                for (int i = 0; i < borderWidth; i++) {
                    
                    graphics.fill(x + i, y + i, x + width - i, y + i + 1, borderColor);
                    
                    graphics.fill(x + i, y + height - i - 1, x + width - i, y + height - i, borderColor);
                    
                    graphics.fill(x + i, y + i, x + i + 1, y + height - i, borderColor);
                    
                    graphics.fill(x + width - i - 1, y + i, x + width - i, y + height - i, borderColor);
                }
            }
        }
    }
}
