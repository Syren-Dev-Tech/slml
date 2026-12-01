package com.github.syren_dev_tech.slml.elements.base;

import com.github.syren_dev_tech.slml.builder.layout.GridLayoutConfig;
import com.github.syren_dev_tech.slml.builder.layout.GridLayoutEngine;
import com.github.syren_dev_tech.slml.builder.xml.XMLLayoutParser;
import com.github.syren_dev_tech.slml.elements.TextElement;
import com.github.syren_dev_tech.slml.builder.Dimension;
import com.github.syren_dev_tech.slml.builder.DimensionParser;
import com.github.syren_dev_tech.slml.builder.Spacing;
import com.github.syren_dev_tech.slml.builder.UIElementFactory;
import com.github.syren_dev_tech.slml.builder.events.*;
import com.github.syren_dev_tech.slml.helpers.Constants;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.Font;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.w3c.dom.Element;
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

    // Children list for flex layout (can contain UIElement objects)
    // This is separate from BaseUIElement's children list which is for the new layout system
    private final List<UIElement> flexChildren = new ArrayList<>();

    private int scrollY;
    private int maxScrollY;
    private int contentHeight;
    private static final int SCROLL_SPEED = 10;
    
    // Computed dimensions for flex layout (resolved from Dimension objects)
    // These are the actual int pixel values used by the flex layout system
    private int computedWidth = 0;
    private int computedHeight = 0;
    private int computedX = 0;
    private int computedY = 0;

    /**
     * Resolve and cache computed dimensions from Dimension objects.
     * Call this whenever dimensions might have changed.
     */
    private void updateComputedDimensions() {
        computedX = getX();
        computedY = getY();
        computedWidth = getWidth();
        computedHeight = getHeight();
    }

    /**
     * Get the computed getComputedWidth() for flex layout use.
     */
    private int getComputedWidth() {
        return computedWidth != 0 ? computedWidth : getWidth();
    }

    /**
     * Get the computed getComputedHeight() for flex layout use.
     */
    private int getComputedHeight() {
        return computedHeight != 0 ? computedHeight : getHeight();
    }

    /**
     * Get the computed X for flex layout use.
     */
    private int getComputedX() {
        return computedX != 0 ? computedX : getX();
    }

    /**
     * Get the computed Y for flex layout use.
     */
    private int getComputedY() {
        return computedY != 0 ? computedY : getY();
    }

    /**
     * Set the computed getComputedWidth() (from auto-sizing).
     */
    private void setComputedWidth(int width) {
        this.computedWidth = width;
        setWidth(width);
    }

    /**
     * Set the computed getComputedHeight() (from auto-sizing).
     */
    private void setComputedHeight(int height) {
        this.computedHeight = height;
        setHeight(height);
    }

    // Flex layout configuration from XML <flexLayout> element
    public FlexLayoutConfig flexLayout;
    public final Map<UIElement, ChildFlowFlags> childFlowFlags = new IdentityHashMap<>();

    // Grid layout configuration from XML <gridLayout> element
    public GridLayoutConfig gridLayout;

    // Flex layout configuration from XML <flexLayout> element
    protected static class FlexLayoutConfig {
        Constants.FlexDirectionValue direction = Constants.FlexDirectionValue.COLUMN;
        Constants.JustifyContentValue justify = Constants.JustifyContentValue.FLEX_START;
        Constants.AlignItemsValue alignItems = Constants.AlignItemsValue.STRETCH;
        Constants.AlignContentValue alignContent = Constants.AlignContentValue.STRETCH;
        Constants.FlexWrapValue wrap = Constants.FlexWrapValue.NOWRAP;

        int gap = 0;
        int rowGap = -1; // -1 means inherit gap
        int columnGap = -1; // -1 means inherit gap
        int paddingTop = 0;
        int paddingRight = 0;
        int paddingBottom = 0;
        int paddingLeft = 0;
    }

    protected static class ChildFlowFlags {
        final boolean autoX;
        final boolean autoY;

        ChildFlowFlags(boolean autoX, boolean autoY) {
            this.autoX = autoX;
            this.autoY = autoY;
        }
    }

    public ContainerBase(int x, int y, int width, int height) {
        super(x, y, width, height);

        this.scrollY = 0;
        this.maxScrollY = 0;
        this.contentHeight = 0;
        this.flexLayout = null;
        this.gridLayout = null;
    }

    public ContainerBase(Dimension x, Dimension y, Dimension width, Dimension height) {
        super(x, y, width, height);

        this.scrollY = 0;
        this.maxScrollY = 0;
        this.contentHeight = 0;
        this.flexLayout = null;
        this.gridLayout = null;
    }

    /**
     * Create a ContainerElement from an XML element. Expected XML child elements: flexLayout, gridLayout, flexChildren
     */
    public static ContainerBase fromXml(Element xmlElement, Font font) {
        ContainerBase container = createContainerWithDimensions(xmlElement);
        LOGGER.debug("Creating container: x={} y={} w={} h={}", container.x, container.y, container.width, container.height);

        parseContainerId(xmlElement, container);
        parseFlexGrow(xmlElement, container);
        parseFlexLayout(xmlElement, container);
        parseGridLayout(xmlElement, container);
        loadContainerChildren(xmlElement, font, container);

        // DO NOT call applyFlowLayout() here - container dimensions may not be computed yet!
        // It will be called in render() when layout is calculated.
        // Calling it now with potentially incorrect dimensions causes incorrect child positioning.
        return container;
    }

    private static ContainerBase createContainerWithDimensions(Element xmlElement) {
        Dimension[] dims = DimensionParser.parseAllDimensionsFromXmlWithAutoDefaults(xmlElement, 0, 0);
        return new ContainerBase(dims[0], dims[1], dims[2], dims[3]);
    }

    private static void parseContainerId(Element xmlElement, ContainerBase container) {
        String id = xmlElement.getAttribute(Constants.PROP_ID);
        if (!id.isEmpty()) {
            container.setId(id);
            LOGGER.debug("Container ID set: {}", id);
        }
    }

    private static void parseFlexGrow(Element xmlElement, ContainerBase container) {
        parseFlexGrowAttribute(xmlElement, container, "flexGrow", "Container flexGrow set: {}");
        parseFlexGrowAttribute(xmlElement, container, Constants.PROP_FLEX_GROW, "Container flex-grow set: {}");
    }

    private static void parseFlexGrowAttribute(Element xmlElement, ContainerBase container, String attrName, String logMsg) {
        String flexGrowStr = xmlElement.getAttribute(attrName);
        if (!flexGrowStr.isEmpty()) {
            try {
                int flexGrow = Integer.parseInt(flexGrowStr);
                container.setFlexGrow(flexGrow);
                LOGGER.debug(logMsg, flexGrow);
            } catch (NumberFormatException e) {
                LOGGER.warn("Failed to parse {}: {}", attrName, flexGrowStr);
            }
        }
    }

    private static void parseFlexLayout(Element xmlElement, ContainerBase container) {
        Element flexLayoutElem = getFirstChildElementByName(xmlElement, "flexLayout");
        if (flexLayoutElem != null) {
            container.flexLayout = parseFlexLayoutFromXml(flexLayoutElem);
            LOGGER.debug("Container flexLayout loaded: direction={}, gap={}", container.flexLayout.direction, container.flexLayout.gap);
        } else {
            parseFlexLayoutAttributes(xmlElement, container);
        }
    }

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
    }

    private static void parseFlexDirection(Element xmlElement, ContainerBase container) {
        String flexDir = xmlElement.getAttribute(Constants.PROP_FLEX_DIRECTION);
        if (flexDir.isEmpty()) {
            flexDir = xmlElement.getAttribute(Constants.PROP_FLEX);
        }
        container.flexLayout.direction = Constants.FlexDirectionValue.fromString(flexDir);
    }

    private static void parseJustifyContent(Element xmlElement, ContainerBase container) {
        String justify = xmlElement.getAttribute(Constants.PROP_JUSTIFY_CONTENT);
        if (justify.isEmpty()) {
            justify = xmlElement.getAttribute("justify");
        }
        container.flexLayout.justify = Constants.JustifyContentValue.fromString(justify);
    }

    private static void parseAlignItems(Element xmlElement, ContainerBase container) {
        String alignItems = xmlElement.getAttribute(Constants.PROP_ALIGN_ITEMS);
        if (alignItems.isEmpty()) {
            alignItems = xmlElement.getAttribute(Constants.PROP_ALIGN);
        }
        container.flexLayout.alignItems = Constants.AlignItemsValue.fromString(alignItems);
    }

    private static void parseAlignContent(Element xmlElement, ContainerBase container) {
        String alignContent = xmlElement.getAttribute(Constants.PROP_ALIGN_CONTENT);
        if (alignContent.isEmpty()) {
            alignContent = xmlElement.getAttribute("alignContent");
        }
        container.flexLayout.alignContent = Constants.AlignContentValue.fromString(alignContent);
    }

    private static void parseGapAttributes(Element xmlElement, ContainerBase container) {
        parseGapAttribute(xmlElement, container, Constants.PROP_GAP, "gap", "Container gap set: {}");
        parseGapAttribute(xmlElement, container, Constants.PROP_ROW_GAP, "rowGap", null);
        parseGapAttribute(xmlElement, container, Constants.PROP_COLUMN_GAP, "columnGap", null);
    }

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
                    LOGGER.debug(logMsg, gapValue);
                }
            } catch (NumberFormatException e) {
                LOGGER.warn("Failed to parse {}: {}", attrName, gapStr);
            }
        }
    }

    private static void setGapField(FlexLayoutConfig flexLayout, String fieldName, int value) {
        switch (fieldName) {
            case "gap" -> flexLayout.gap = value;
            case "rowGap" -> flexLayout.rowGap = value;
            case "columnGap" -> flexLayout.columnGap = value;
        }
    }

    private static void parseFlexWrap(Element xmlElement, ContainerBase container) {
        String wrap = xmlElement.getAttribute(Constants.PROP_FLEX_WRAP);
        if (wrap.isEmpty()) {
            wrap = xmlElement.getAttribute("wrap");
        }
        container.flexLayout.wrap = Constants.FlexWrapValue.fromString(wrap);
    }

    private static void parseGridLayout(Element xmlElement, ContainerBase container) {
        Element gridLayoutElem = getFirstChildElementByName(xmlElement, "gridLayout");
        if (gridLayoutElem != null) {
            container.gridLayout = GridLayoutConfig.fromXml(gridLayoutElem);
            LOGGER.debug("Container gridLayout loaded: columns={}, rows={}", container.gridLayout.getTemplateColumns(), container.gridLayout.getTemplateRows());
        }
    }

    private static void loadContainerChildren(Element xmlElement, Font font, ContainerBase container) {
        NodeList childNodes = xmlElement.getChildNodes();
        LOGGER.debug("Found {} child nodes", childNodes.getLength());

        int childCount = 0;
        for (int i = 0; i < childNodes.getLength(); i++) {
            if (childNodes.item(i) instanceof Element childElem) {
                if (processContainerChild(childElem, font, container)) {
                    childCount++;
                }
            }
        }

        LOGGER.debug("Successfully loaded {} child elements", childCount);
    }

    private static boolean processContainerChild(Element childElem, Font font, ContainerBase container) {
        String tagName = childElem.getTagName();
        Constants.ElementTag tag = Constants.ElementTag.fromString(tagName);

        if (Constants.ElementTag.isStructural(tag)) {
            LOGGER.debug("Skipping special element: {}", tagName);
            return false;
        }

        UIElement child = UIElementFactory.createElementFromXml(childElem, font);
        if (child == null) {
            LOGGER.debug("Skipped non-renderable element: {} (this is normal for templates)", childElem.getTagName());
            return false;
        }

        applyGridPlacementIfNeeded(childElem, container, child);
        addChildToContainer(childElem, container, child);
        return true;
    }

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

    private static void addChildToContainer(Element childElem, ContainerBase container, UIElement child) {
        boolean autoX = container.flexLayout != null && childElem.getAttribute(Constants.PROP_X).isEmpty();
        boolean autoY = container.flexLayout != null && childElem.getAttribute(Constants.PROP_Y).isEmpty();
        container.addChild(child, autoX, autoY);
    }

    /**
     * Load a container from XML Element with XMLLayoutParser for handling <repeated> and <layout> elements. This overload should be used when the layout contains <repeated> or <layout> elements that need expansion.
     *
     * @param xmlElement The XML element to parse
     * @param font The font renderer
     * @param xmlParser The XML layout parser with datasources
     * @return The parsed container element
     */
    public static ContainerBase fromXml(Element xmlElement, Font font, XMLLayoutParser xmlParser) {
        // Load base container first
        ContainerBase container = fromXml(xmlElement, font);

        if (container == null) {
            LOGGER.error("Failed to load base container from XML");
            return null;
        }

        // Now recursively process <repeated> and <layout> elements throughout the tree
        if (xmlParser != null) {
            try {
                processRepeatedElementsRecursive(xmlElement, font, xmlParser, container);
            } catch (Exception e) {
                LOGGER.error("Error processing special elements (<repeated>/<layout>): {}", e.getMessage());
            }
        }

        return container;
    }

    /**
     * Recursively process <repeated> and <layout> elements in a container and all its XML child elements.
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
     * Process a single XML child element, handling repeated, layout, and container elements.
     */
    private static void processXmlChild(Element childElem, Font font, XMLLayoutParser xmlParser, ContainerBase container) {
        String tagName = childElem.getTagName();
        Constants.ElementTag tag = Constants.ElementTag.fromString(tagName);

        switch (tag) {
            case Constants.ElementTag.REPEATED: {
                LOGGER.info("Processing <repeated> element");
                processRepeatedElement(childElem, font, xmlParser, container);
                break;
            }
            case Constants.ElementTag.LAYOUT: {
                LOGGER.info("Processing <layout> element");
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
     * Process a child container element, recursing if necessary.
     */
    private static void processChildContainer(Element childElem, Font font, XMLLayoutParser xmlParser, ContainerBase container) {
        String childId = childElem.getAttribute("id");
        if (childId.isEmpty()) {
            return;
        }

        ContainerBase childContainer = findChildContainerById(container, childId);
        if (childContainer != null) {
            LOGGER.info("Recursing into child container '{}' to process its <repeated> elements", childId);
            processRepeatedElementsRecursive(childElem, font, xmlParser, childContainer);
        }
    }

    /**
     * Find a child container by ID in the given container's children list.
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
     * Process a <repeated datasource="id"> element and add expanded children to the container. Supports both <layout> elements and direct UI flexChildren.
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

        LOGGER.info("Expanding <repeated> with datasource '{}' containing {} items", datasourceId, datasource.size());
        expandRepeatedItems(repeatedElem, font, xmlParser, container, datasource);
    }

    /**
     * Validate datasource ID is present and non-empty.
     */
    private static boolean validateDatasourceId(String datasourceId) {
        if (datasourceId == null || datasourceId.isEmpty()) {
            LOGGER.warn("<repeated> element has no datasource attribute");
            return false;
        }
        LOGGER.info("Processing <repeated> element with datasource='{}'", datasourceId);
        return true;
    }

    /**
     * Validate datasource exists and is non-empty.
     */
    private static boolean validateDatasource(com.google.gson.JsonArray datasource, String datasourceId, XMLLayoutParser xmlParser) {
        if (datasource == null) {
            LOGGER.warn("Datasource '{}' not found in parser", datasourceId);
            LOGGER.warn("Available datasources: {}", xmlParser.getLoadedDatasources().keySet());
            return false;
        }

        if (datasource.size() == 0) {
            LOGGER.info("Datasource '{}' is empty, no items to repeat", datasourceId);
            return false;
        }

        return true;
    }

    /**
     * Expand all datasource items and process their child elements.
     */
    private static void expandRepeatedItems(Element repeatedElem, Font font, XMLLayoutParser xmlParser, ContainerBase container, com.google.gson.JsonArray datasource) {
        for (int itemIdx = 0; itemIdx < datasource.size(); itemIdx++) {
            com.google.gson.JsonElement itemElement = datasource.get(itemIdx);
            processRepeatedItemChildren(repeatedElem, font, xmlParser, container, itemElement, itemIdx);
        }
    }

    /**
     * Process all child elements for a single repeated item.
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
     * Process a single child element in a repeated context.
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
            processRepeatedDirectElement(childElem, font, container, itemElement);
        }
    }

    /**
     * Check if child element should be skipped in repeated context.
     */
    private static boolean shouldSkipRepeatedChild(Constants.ElementTag childTag) {
        return childTag.equals(Constants.ElementTag.DATASOURCE) || childTag.equals(Constants.ElementTag.REPEATED);
    }

    /**
     * Process a layout element in repeated context.
     */
    private static void processRepeatedLayout(Element childElem, Font font, XMLLayoutParser xmlParser, ContainerBase container, com.google.gson.JsonElement itemElement, int itemIdx) {
        String layoutRef = childElem.getTextContent().trim();
        if (layoutRef.isEmpty()) {
            return;
        }

        UIElement layoutElement = loadLayoutForRepeatedItem(layoutRef, font, xmlParser, itemElement);
        if (layoutElement != null) {
            addRepeatedChildToContainer(container, layoutElement, childElem);
            LOGGER.debug("Added repeated item from layout '{}' (item {})", layoutRef, itemIdx);
        }
    }

    /**
     * Process a direct UI element in repeated context.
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
     * Log placeholders from item element.
     */
    private static void logItemPlaceholders(com.google.gson.JsonElement itemElement) {
        if (itemElement.isJsonObject()) {
            com.google.gson.JsonObject itemObj = itemElement.getAsJsonObject();
            for (String key : itemObj.keySet()) {
                com.google.gson.JsonElement value = itemObj.get(key);
                if (value != null && value.isJsonPrimitive()) {
                    String strValue = value.getAsString();
                    LOGGER.debug("  Item placeholder: {} = {}", key, strValue);
                }
            }
        }
    }

    /**
     * Add a repeated child element to container with auto-positioning if needed.
     */
    private static void addRepeatedChildToContainer(ContainerBase container, UIElement childElement, Element childElem) {
        boolean autoX = container.flexLayout != null && childElem.getAttribute("x").isEmpty();
        boolean autoY = container.flexLayout != null && childElem.getAttribute("y").isEmpty();
        container.addChild(childElement, autoX, autoY);
    }

    /**
     * Process a <layout>path/to/layout</layout> element and add it to the container.
     */
    private static void processLayoutElement(Element layoutElem, Font font, XMLLayoutParser xmlParser, ContainerBase container) {
        String layoutRef = layoutElem.getTextContent().trim();
        if (layoutRef.isEmpty()) {
            LOGGER.warn("<layout> element has no content");
            return;
        }

        LOGGER.debug("Processing single <layout> element: {}", layoutRef);
        UIElement layoutElement = loadLayoutElement(layoutRef, font, xmlParser);
        if (layoutElement != null) {
            // Allow flex/grid layout to auto-position this child if no x/y specified
            boolean autoX = container.flexLayout != null && layoutElem.getAttribute("x").isEmpty();
            boolean autoY = container.flexLayout != null && layoutElem.getAttribute("y").isEmpty();
            container.addChild(layoutElement, autoX, autoY);
            LOGGER.debug("Added layout element from '{}'", layoutRef);
        }
    }

    /**
     * Load a layout file and create UIElements from it. The layout reference format is: "namespace:path" or "namespace:path/to/layout"
     */
    private static UIElement loadLayoutElement(String layoutRef, Font font, XMLLayoutParser xmlParser) {
        try {
            LOGGER.debug("Loading layout element: {}", layoutRef);

            // Convert reference to resource location format
            // "vwam:ui/trade_item" -> split and process
            String[] parts = layoutRef.split(":");
            if (parts.length != 2) {
                LOGGER.warn("Invalid layout reference format (expected 'namespace:path'): {}", layoutRef);
                return null;
            }

            String namespace = parts[0];
            String path = parts[1];

            // Try to load the layout XML file
            ClassLoader loader = ContainerBase.class.getClassLoader();
            String resourcePath = String.format("data/%s/%s.xml", namespace, path);

            java.io.InputStream inputStream = loader.getResourceAsStream(resourcePath);
            if (inputStream == null) {
                LOGGER.warn("Layout file not found at: {}", resourcePath);
                return null;
            }

            // Parse the XML file to Element
            org.w3c.dom.Element layoutElem = xmlParser.parseXmlStreamToElement(inputStream);
            inputStream.close();

            if (layoutElem == null) {
                LOGGER.warn("Failed to parse layout XML from: {}", resourcePath);
                return null;
            }

            // Create the UI element from the parsed layout
            UIElement element = UIElementFactory.createElementFromXml(layoutElem, font);
            LOGGER.debug("Loaded layout element from: {}", resourcePath);
            return element;
        } catch (Exception e) {
            LOGGER.error("Error loading layout element '{}': {}", layoutRef, e.getMessage());
            return null;
        }
    }

    /**
     * Load a layout file and create UIElements from it, applying datasource item placeholders. Supports both namespace:path format and legacy format.
     */
    private static UIElement loadLayoutForRepeatedItem(String layoutRef, Font font, XMLLayoutParser xmlParser, com.google.gson.JsonElement itemElement) {
        try {
            LOGGER.debug("Loading layout '{}' for repeated item", layoutRef);

            String resourcePath = parseLayoutReference(layoutRef);
            if (resourcePath == null) {
                return null;
            }

            org.w3c.dom.Element layoutElem = loadLayoutXml(resourcePath, xmlParser);
            if (layoutElem == null) {
                return null;
            }

            XMLLayoutParser itemParser = createItemParser(xmlParser, itemElement);
            java.util.Map<String, String> stringPlaceholders = convertPlaceholdersToStrings(itemParser);

            substituteXmlAttributePlaceholders(layoutElem, stringPlaceholders);

            return createAndProcessElement(layoutElem, font, stringPlaceholders, resourcePath);
        } catch (Exception e) {
            LOGGER.error("Error loading repeated layout '{}': {}", layoutRef, e.getMessage());
            return null;
        }
    }

    private static String parseLayoutReference(String layoutRef) {
        String[] parts = layoutRef.split(":");
        if (parts.length != 2) {
            LOGGER.warn("Invalid layout reference format (expected 'namespace:path'): {}", layoutRef);
            return null;
        }
        return String.format("data/%s/%s.xml", parts[0], parts[1]);
    }

    private static org.w3c.dom.Element loadLayoutXml(String resourcePath, XMLLayoutParser xmlParser) throws java.io.IOException {
        ClassLoader loader = ContainerBase.class.getClassLoader();
        java.io.InputStream inputStream = loader.getResourceAsStream(resourcePath);

        if (inputStream == null) {
            LOGGER.warn("Layout file not found at: {}", resourcePath);
            return null;
        }

        org.w3c.dom.Element layoutElem = xmlParser.parseXmlStreamToElement(inputStream);
        inputStream.close();

        if (layoutElem == null) {
            LOGGER.warn("Failed to parse layout XML from: {}", resourcePath);
            return null;
        }

        return layoutElem;
    }

    private static XMLLayoutParser createItemParser(XMLLayoutParser xmlParser, com.google.gson.JsonElement itemElement) {
        XMLLayoutParser itemParser = new XMLLayoutParser();
        itemParser.setPlaceholders(xmlParser.getPlaceholders());

        if (itemElement.isJsonObject()) {
            addItemPropertiesToParser(itemElement.getAsJsonObject(), itemParser);
        }

        return itemParser;
    }

    private static void addItemPropertiesToParser(com.google.gson.JsonObject itemObj, XMLLayoutParser itemParser) {
        for (String key : itemObj.keySet()) {
            com.google.gson.JsonElement value = itemObj.get(key);
            if (value != null && value.isJsonPrimitive()) {
                String strValue = value.getAsString();
                itemParser.setPlaceholder(key, strValue);
                LOGGER.debug("Placeholder for item: {} = {}", key, strValue);
            }
        }
    }

    private static java.util.Map<String, String> convertPlaceholdersToStrings(XMLLayoutParser itemParser) {
        java.util.Map<String, String> stringPlaceholders = new java.util.HashMap<>();
        java.util.Map<String, Object> allPlaceholders = itemParser.getPlaceholders();

        for (java.util.Map.Entry<String, Object> entry : allPlaceholders.entrySet()) {
            if (entry.getValue() != null) {
                stringPlaceholders.put(entry.getKey(), entry.getValue().toString());
            }
        }

        LOGGER.info("Before placeholder substitution in XML");
        LOGGER.info("  Placeholders available: {}", stringPlaceholders.keySet());

        return stringPlaceholders;
    }

    private static UIElement createAndProcessElement(org.w3c.dom.Element layoutElem, Font font, java.util.Map<String, String> stringPlaceholders, String resourcePath) {
        LOGGER.info("After placeholder substitution in XML");
        LOGGER.info("Creating UI element from parsed layout");

        UIElement element = UIElementFactory.createElementFromXml(layoutElem, font);
        LOGGER.info("  Result: {}", element != null ? element.getClass().getSimpleName() : "null");

        if (element != null) {
            applyPlaceholdersToElement(element, stringPlaceholders);
        }

        LOGGER.debug("Loaded repeated layout element from: {}", resourcePath);
        return element;
    }

    /**
     * Recursively substitute placeholders in XML element attributes. Replaces {{key}} patterns in attribute values with actual values.
     */
    private static void substituteXmlAttributePlaceholders(Element elem, java.util.Map<String, String> placeholders) {
        LOGGER.info("substituteXmlAttributePlaceholders: processing element {}", elem.getTagName());
        LOGGER.info("  Available placeholders: {}", placeholders.keySet());

        // Replace placeholders in all attributes of this element
        org.w3c.dom.NamedNodeMap attrs = elem.getAttributes();
        for (int i = 0; i < attrs.getLength(); i++) {
            org.w3c.dom.Attr attr = (org.w3c.dom.Attr) attrs.item(i);
            String value = attr.getValue();
            String substituted = value;

            LOGGER.info("  Attribute {}: original value='{}'", attr.getName(), value);

            // Replace all {{key}} patterns with their values
            for (java.util.Map.Entry<String, String> entry : placeholders.entrySet()) {
                String pattern = "{{" + entry.getKey() + "}}";
                if (value.contains(pattern)) {
                    substituted = substituted.replace(pattern, entry.getValue());
                    LOGGER.info("    Found pattern {} -> replacing with {}", pattern, entry.getValue());
                }
            }

            // If value changed, update the attribute
            if (!substituted.equals(value)) {
                attr.setValue(substituted);
                LOGGER.info("    UPDATED: {} -> {}", value, substituted);
            } else {
                LOGGER.info("    No substitution needed");
            }
        }

        // Recursively process child elements
        NodeList children = elem.getChildNodes();
        for (int i = 0; i < children.getLength(); i++) {
            if (children.item(i) instanceof Element childElem) {
                substituteXmlAttributePlaceholders(childElem, placeholders);
            }
        }
    }

    /**
     * Recursively apply placeholders to a UIElement tree. This replaces {{key}} patterns in text elements with values from the placeholders map.
     */
    private static void applyPlaceholdersToElement(UIElement element, java.util.Map<String, String> placeholders) {
        if (element instanceof TextElement textElem) {
            String text = textElem.getText();
            if (text != null) {
                // TODO: Apply placeholders to text element
                // For now, just set the text as-is
                textElem.setText(text);
                LOGGER.debug("Text element: {}", text);
            }
        } else if (element instanceof ContainerBase containerElem && containerElem.flexChildren != null) {
            for (UIElement child : containerElem.flexChildren) {
                applyPlaceholdersToElement(child, placeholders);
            }
        }

        // Other element types don't typically have placeholder text
    }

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
     * Parse FlexLayout configuration from XML element.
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
                // Use default
            }
        }

        String rowGapStr = flexElem.getAttribute("row-gap");
        if (!rowGapStr.isEmpty()) {
            try {
                config.rowGap = Integer.parseInt(rowGapStr);
            } catch (NumberFormatException e) {
                // Use default
            }
        }

        String columnGapStr = flexElem.getAttribute("column-gap");
        if (!columnGapStr.isEmpty()) {
            try {
                config.columnGap = Integer.parseInt(columnGapStr);
            } catch (NumberFormatException e) {
                // Use default
            }
        }

        String wrap = flexElem.getAttribute("wrap");
        if (wrap.isEmpty()) {
            wrap = flexElem.getAttribute("flex-wrap");
        }
        config.wrap = Constants.FlexWrapValue.fromString(wrap);

        // Parse padding if present (from child element)
        Element paddingElem = getFirstChildElementByName(flexElem, Constants.PROP_PADDING);
        if (paddingElem != null) {
            String topStr = paddingElem.getAttribute(Constants.PROP_TOP);
            if (!topStr.isEmpty()) {
                try {
                    config.paddingTop = Integer.parseInt(topStr);
                } catch (NumberFormatException e) {
                    // Use default
                }
            }
            String rightStr = paddingElem.getAttribute(Constants.PROP_RIGHT);
            if (!rightStr.isEmpty()) {
                try {
                    config.paddingRight = Integer.parseInt(rightStr);
                } catch (NumberFormatException e) {
                    // Use default
                }
            }
            String bottomStr = paddingElem.getAttribute(Constants.PROP_BOTTOM);
            if (!bottomStr.isEmpty()) {
                try {
                    config.paddingBottom = Integer.parseInt(bottomStr);
                } catch (NumberFormatException e) {
                    // Use default
                }
            }
            String leftStr = paddingElem.getAttribute(Constants.PROP_LEFT);
            if (!leftStr.isEmpty()) {
                try {
                    config.paddingLeft = Integer.parseInt(leftStr);
                } catch (NumberFormatException e) {
                    // Use default
                }
            }
        }

        return config;
    }

    /**
     * Auto-size container based on its children's dimensions. Used when container has width=0 or height=0 (auto-sizing mode). For column direction: getComputedWidth() = max child width, getComputedHeight() = sum of child heights + gaps For row direction: getComputedWidth() = sum of child widths + gaps, getComputedHeight() = max child height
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

        // CSS-like behavior: only auto-size dimensions that are truly "auto" (explicitly 0 / unspecified)
        // Explicit absolute sizes (e.g., width="200") must be preserved.
        Dimension widthDim = getWidthDimension();
        Dimension heightDim = getHeightDimension();
        boolean shouldAutoSizeWidth = widthDim.isAuto() || (widthDim.getAbsoluteValue() == 0 && !widthDim.isPercentage());
        boolean shouldAutoSizeHeight = heightDim.isAuto() || (heightDim.getAbsoluteValue() == 0 && !heightDim.isPercentage());

        int computedWidth = shouldAutoSizeWidth ? computeWidth(isRow) : currentWidth;
        int computedHeight = shouldAutoSizeHeight ? computeHeight(isRow) : currentHeight;

        updateDimensionsIfChanged(containerId, computedWidth, computedHeight);
    }

    private void logChildDimensions() {
        for (int c = 0; c < flexChildren.size(); c++) {
            UIElement child = flexChildren.get(c);
            LOGGER.trace("  child[{}] {}x{}", c, child.getWidth(), child.getHeight());
        }
    }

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

    private int computeWidthForRow() {
        int width = 0;
        int gapCount = 0;

        for (int i = 0; i < flexChildren.size(); i++) {
            UIElement child = flexChildren.get(i);

            // Skip flex-grow children - they expand to fill space
            if (child instanceof BaseUIElement baseElement && baseElement.getFlexGrow() > 0) {
                LOGGER.trace("Skipping flex-grow child [{}] in width calculation", baseElement.getId());
                // Don't add this child's width; it will expand to fill remaining space
                continue;
            }

            // CRITICAL FIX: Use getTotalWidth() to include child's margins in calculation
            // This ensures that containers with auto getComputedWidth() properly account for all child sizes
            if (child instanceof BaseUIElement base) {
                width += base.getTotalWidth();
                LOGGER.trace("  Row width contribution from [{}]: {}", base.getId(), base.getTotalWidth());
            } else {
                width += child.getWidth();
                LOGGER.trace("  Row width contribution from child: {}", child.getWidth());
            }
            gapCount++;
        }

        // Add gaps between non-flex-grow flexChildren
        if (gapCount > 1) {
            width += getMainAxisGap() * (gapCount - 1);
            LOGGER.trace("  Row gap width: {} gaps × {} = {}", gapCount - 1, getMainAxisGap(), getMainAxisGap() * (gapCount - 1));
        }

        return width;
    }

    private int computeWidthForColumn(int baseWidth) {
        int maxWidth = baseWidth;
        for (UIElement child : flexChildren) {
            // CRITICAL FIX: Use getTotalWidth() to include child's margins in calculation
            if (child instanceof BaseUIElement base) {
                maxWidth = Math.max(maxWidth, flexLayout.paddingLeft + base.getTotalWidth() + flexLayout.paddingRight);
                LOGGER.trace("  Column max width updated to: {} (child {})", maxWidth, base.getId());
            } else {
                maxWidth = Math.max(maxWidth, flexLayout.paddingLeft + child.getWidth() + flexLayout.paddingRight);
            }
        }
        return maxWidth;
    }

    private int computeHeight(boolean isRow) {
        LOGGER.trace("autoSizeContainer [{}]: calculating height from children (direction={})", getId() != null ? getId() : "(root)", flexLayout.direction);
        int computedHeight = flexLayout.paddingTop + flexLayout.paddingBottom;
        if (isRow) {
            computedHeight = computeHeightForRow(computedHeight);
        } else {
            computedHeight += computeHeightForColumn();
        }
        return computedHeight;
    }

    private int computeHeightForRow(int baseHeight) {
        if (isRowWrapEnabled() && getComputedWidth() > 0) {
            return baseHeight + computeWrappedRowContentHeight();
        }

        int maxHeight = baseHeight;
        for (UIElement child : flexChildren) {
            // Skip flex-grow children - they expand to fill space
            if (child instanceof BaseUIElement baseElement && baseElement.getFlexGrow() > 0) {
                LOGGER.trace("Skipping flex-grow child in row height calculation");
                continue;
            }
            // CRITICAL FIX: Use getTotalHeight() to include child's margins in calculation
            if (child instanceof BaseUIElement base) {
                maxHeight = Math.max(maxHeight, flexLayout.paddingTop + base.getTotalHeight() + flexLayout.paddingBottom);
                LOGGER.trace("  Row max height updated to: {} (child {})", maxHeight, base.getId());
            } else {
                maxHeight = Math.max(maxHeight, flexLayout.paddingTop + child.getHeight() + flexLayout.paddingBottom);
            }
        }
        return maxHeight;
    }

    private int computeWrappedRowContentHeight() {
        int innerWidth = Math.max(0, getComputedWidth() - flexLayout.paddingLeft - flexLayout.paddingRight);
        if (innerWidth <= 0) {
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
            int childOuterWidth = Math.max(0, child.getWidth()) + margin.getLeft() + margin.getRight();
            int childOuterHeight = Math.max(0, child.getHeight()) + margin.getTop() + margin.getBottom();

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

        return totalContentHeight;
    }

    private boolean isWrapped() {
        return flexLayout != null && flexLayout.wrap != null && flexLayout.wrap != Constants.FlexWrapValue.NOWRAP;
    }

    private boolean isRowWrapEnabled() {
        return flexLayout != null && flexLayout.direction == Constants.FlexDirectionValue.ROW && isWrapped();
    }

    private boolean isColumnWrapEnabled() {
        return flexLayout != null && flexLayout.direction == Constants.FlexDirectionValue.COLUMN && isWrapped();
    }

    private int getMainAxisGap() {
        if (flexLayout == null) {
            return 0;
        }

        if (flexLayout.direction == Constants.FlexDirectionValue.ROW) {
            return flexLayout.columnGap >= 0 ? flexLayout.columnGap : flexLayout.gap;
        }

        return flexLayout.rowGap >= 0 ? flexLayout.rowGap : flexLayout.gap;
    }

    private int getCrossAxisGap() {
        if (flexLayout == null) {
            return 0;
        }

        if (flexLayout.direction == Constants.FlexDirectionValue.ROW) {
            return flexLayout.rowGap >= 0 ? flexLayout.rowGap : flexLayout.gap;
        }

        return flexLayout.columnGap >= 0 ? flexLayout.columnGap : flexLayout.gap;
    }

    private int computeHeightForColumn() {
        int height = 0;
        for (int i = 0; i < flexChildren.size(); i++) {
            UIElement child = flexChildren.get(i);

            // Skip flex-grow children - they expand to fill space
            if (child instanceof BaseUIElement baseElement && baseElement.getFlexGrow() > 0) {
                LOGGER.trace("Skipping flex-grow child [{}] in getComputedHeight() calculation", baseElement.getId());
                continue;
            }

            // CRITICAL FIX: Use getTotalHeight() to include child's margins in calculation
            if (child instanceof BaseUIElement base) {
                height += base.getTotalHeight();
                LOGGER.trace("  Column height contribution from [{}]: {}", base.getId(), base.getTotalHeight());
            } else {
                height += child.getHeight();
            }

            if (i < flexChildren.size() - 1) {
                height += getMainAxisGap();
            }
        }
        return height;
    }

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

    private void updateDimensionsIfChanged(String containerId, int computedWidth, int computedHeight) {
        int currentWidth = getWidth();
        int currentHeight = getHeight();
        
        if (computedWidth != currentWidth || computedHeight != currentHeight) {
            LOGGER.trace("autoSizeContainer [{}]: updating {}x{} -> {}x{}", containerId, currentWidth, currentHeight, computedWidth, computedHeight);
            
            // Update the Dimension objects via setters
            Dimension widthDim = getWidthDimension();
            Dimension heightDim = getHeightDimension();
            
            if (widthDim.isAuto() || (widthDim.getAbsoluteValue() == 0 && !widthDim.isPercentage())) {
                setWidth(computedWidth);
                LOGGER.trace("autoSizeContainer [{}]: updated getComputedWidth() to {}", containerId, computedWidth);
            }
            if (heightDim.isAuto() || (heightDim.getAbsoluteValue() == 0 && !heightDim.isPercentage())) {
                setHeight(computedHeight);
                LOGGER.trace("autoSizeContainer [{}]: updated getComputedHeight() to {}", containerId, computedHeight);
            }
        } else {
            LOGGER.trace("autoSizeContainer [{}]: no changes needed", containerId);
        }
    }

    /**
     * Apply flex-grow sizing to flexChildren. Children with flex-grow > 0 expand proportionally to fill remaining space.
     */
    private void applyFlexGrowToChildren() {
        if (flexLayout == null || flexChildren.isEmpty()) {
            return;
        }

        boolean isRow = flexLayout.direction == Constants.FlexDirectionValue.ROW;
        FlexGrowData flexData = collectFlexGrowChildren();

        if (flexData.flexGrowChildren.isEmpty()) {
            return; // No flex-grow flexChildren
        }

        if (isRow) {
            applyFlexGrowRow(flexData);
        } else {
            applyFlexGrowColumn(flexData);
        }
    }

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

    private void applyFlexGrowColumn(FlexGrowData flexData) {
        int occupiedSpace = flexLayout.paddingTop + flexLayout.paddingBottom;
        int gap = getMainAxisGap() * Math.max(0, flexChildren.size() - 1);

        for (UIElement child : flexChildren) {
            if (!isFlexGrowChild(child)) {
                occupiedSpace += child.getHeight();
            }
        }

        int availableHeight = Math.max(0, getComputedHeight() - occupiedSpace - gap);
        distributeFlexGrowHeight(flexData, availableHeight);
    }

    private boolean isFlexGrowChild(UIElement child) {
        return child instanceof BaseUIElement baseElement && baseElement.getFlexGrow() > 0;
    }

    private void distributeFlexGrowWidth(FlexGrowData flexData, int availableWidth) {
        for (BaseUIElement flexChild : flexData.flexGrowChildren) {
            int childFlexGrow = flexChild.getFlexGrow();
            int extraWidth = (int) ((long) availableWidth * childFlexGrow / flexData.totalFlexGrow);
            flexChild.setSize(Dimension.parse(flexChild.getWidthDimension().resolve(getComputedWidth()) + extraWidth), flexChild.getHeightDimension());
            LOGGER.trace("Applied flex-grow={} to child (row): extra width={}", childFlexGrow, extraWidth);
        }
    }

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

        FlexGrowData(List<BaseUIElement> flexGrowChildren, int totalFlexGrow) {
            this.flexGrowChildren = flexGrowChildren;
            this.totalFlexGrow = totalFlexGrow;
        }
    }

    /**
     * Apply flex layout to children based on direction and justify alignment. Supports "flex-start", "center", "even", and "between" alignment modes.
     */
    private void applyFlowLayout() {
        if (flexLayout == null) {
            return;
        }

        // Auto-size container based on children if dimensions are 0
        autoSizeContainer();

        int innerX = flexLayout.paddingLeft;
        int innerY = flexLayout.paddingTop;
        int innerWidth = Math.max(0, getComputedWidth() - flexLayout.paddingLeft - flexLayout.paddingRight);
        int innerHeight = Math.max(0, getComputedHeight() - flexLayout.paddingTop - flexLayout.paddingBottom);

        boolean isRow = flexLayout.direction == Constants.FlexDirectionValue.ROW;

        List<UIElement> participatingChildren = collectParticipatingChildren(isRow);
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

        int totalChildSize = calculateTotalChildSize(participatingChildren, isRow);
        int numChildren = participatingChildren.size();
        int availableSpace = isRow ? innerWidth - totalChildSize : innerHeight - totalChildSize;
        int startPos = isRow ? innerX : innerY;

        FlowLayoutState state = new FlowLayoutState(startPos, availableSpace, numChildren, getMainAxisGap());
        calculateJustifyGap(state, flexLayout.justify);

        positionChildren(participatingChildren, isRow, innerX, innerY, innerWidth, innerHeight, state);
    }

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

    private void calculateLineHeights(List<List<UIElement>> lines, int[] lineHeights) {
        for (int i = 0; i < lines.size(); i++) {
            lineHeights[i] = getLineHeight(lines.get(i));
        }
    }

    private int calculateTotalBlockHeight(int[] lineHeights, int lineCount, int baseCrossGap) {
        int totalLineHeights = 0;
        for (int height : lineHeights) {
            totalLineHeights += height;
        }
        int totalCrossGap = Math.max(0, lineCount - 1) * baseCrossGap;
        return totalLineHeights + totalCrossGap;
    }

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

    private void stretchLineHeights(int[] lineHeights, int freeCrossSpace) {
        if (lineHeights.length > 0) {
            int extraPerLine = freeCrossSpace / lineHeights.length;
            int remainder = freeCrossSpace % lineHeights.length;
            for (int i = 0; i < lineHeights.length; i++) {
                lineHeights[i] += extraPerLine + (i < remainder ? 1 : 0);
            }
        }
    }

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

    private void positionRowWrappedChild(UIElement child, int lineTop, int lineHeight, FlowLayoutState lineState, int childIndex, int lineSize) {
        Spacing childMargin = child instanceof BaseUIElement base ? base.getMargin() : new Spacing();

        // Recalculate with proper offset
        int childX = lineState.cursor + childMargin.getLeft();
        int childY = calculateRowWrappedChildY(child, lineTop, lineHeight, childMargin);

        child.setPosition(childX, childY);
        lineState.cursor = childX + child.getWidth() - childMargin.getLeft() + childMargin.getRight();
        if (childIndex < lineSize - 1) {
            lineState.cursor += lineState.mainAxisGap;
        }
    }

    private int calculateRowWrappedChildY(UIElement child, int lineTop, int lineHeight, Spacing childMargin) {
        int childY = child.getY();
        ChildFlowFlags flags = childFlowFlags.get(child);
        if (flags != null && flags.autoY) {
            int availableLineHeight = Math.max(0, lineHeight - childMargin.getTop() - childMargin.getBottom());
            childY = calculateChildYPosition(child, lineTop, availableLineHeight, childMargin);
        }
        return childY;
    }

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

        CrossAxisState(int startOffset, int effectiveGap) {
            this.startOffset = startOffset;
            this.effectiveGap = effectiveGap;
        }
    }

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

                child.setPosition(childX, childY);
                columnState.cursor = childY + child.getHeight() + childMargin.getBottom();
                if (i < column.size() - 1) {
                    columnState.cursor += columnState.mainAxisGap;
                }
            }
        }
    }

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

    private int getLineHeight(List<UIElement> line) {
        int lineHeight = 0;
        for (UIElement child : line) {
            Spacing margin = child instanceof BaseUIElement base ? base.getMargin() : new Spacing();
            lineHeight = Math.max(lineHeight, Math.max(0, child.getHeight()) + margin.getTop() + margin.getBottom());
        }
        return lineHeight;
    }

    private int getColumnWidth(List<UIElement> column) {
        int width = 0;
        for (UIElement child : column) {
            Spacing margin = child instanceof BaseUIElement base ? base.getMargin() : new Spacing();
            width = Math.max(width, Math.max(0, child.getWidth()) + margin.getLeft() + margin.getRight());
        }
        return width;
    }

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

    private int calculateTotalChildSize(List<UIElement> flexChildren, boolean isRow) {
        int total = 0;
        for (UIElement child : flexChildren) {
            int childSize = isRow ? child.getWidth() : child.getHeight();
            // Handle zero-size children (unresolved or explicitly zero)
            if (childSize < 0) {
                childSize = 0; // Clamp negative values
            }

            // Add child's margin to the total size calculation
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
        // Ensure total doesn't exceed available space
        return Math.max(0, total);
    }

    private void calculateJustifyGap(FlowLayoutState state, Constants.JustifyContentValue justify) {
        switch (justify) {
            case Constants.JustifyContentValue.CENTER: {
                int offset = Math.max(0, state.availableSpace / 2);
                state.cursor = state.startPos + offset;
                break;
            }
            case Constants.JustifyContentValue.SPACE_EVENLY: {
                state.mainAxisGap = state.numChildren > 0 ? Math.max(0, state.availableSpace / (state.numChildren + 1)) : 0;
                state.cursor = state.startPos + state.mainAxisGap;
                break;
            }
            case Constants.JustifyContentValue.SPACE_AROUND: {
                int slots = Math.max(1, state.numChildren * 2);
                int halfGap = Math.max(0, state.availableSpace / slots);
                state.mainAxisGap = halfGap * 2;
                state.cursor = state.startPos + halfGap;
                break;
            }
            case Constants.JustifyContentValue.SPACE_BETWEEN: {
                if (state.numChildren == 1) {
                    state.cursor = state.startPos + Math.max(0, state.availableSpace / 2);
                } else {
                    state.mainAxisGap = state.numChildren > 1 ? Math.max(0, state.availableSpace / (state.numChildren - 1)) : 0;
                    state.cursor = state.startPos;
                }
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

    private void positionChildRow(UIElement child, int index, int totalChildren, int innerY, int innerHeight, FlowLayoutState state) {
        // Get child's margin
        Spacing childMargin = new Spacing();
        if (child instanceof BaseUIElement base) {
            childMargin = base.getMargin();
        }

        // Apply left margin to cursor position
        int cursorWithMargin = state.cursor + childMargin.getLeft();
        // Ensure cursor doesn't go negative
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
                    childY = alignCrossAxisY(innerY + childMargin.getTop(), availableHeight, child.getHeight());
                }
            } else {
                childY = alignCrossAxisY(innerY + childMargin.getTop(), availableHeight, child.getHeight());
            }
        }

        child.setPosition(childX, childY);
        // Move cursor past this child plus its margins and gaps
        state.cursor = childX + child.getWidth() + childMargin.getRight();
        if (index < totalChildren - 1) {
            state.cursor += state.mainAxisGap;
        }
    }

    private void positionChildColumn(UIElement child, int index, int totalChildren, int innerX, int innerWidth, FlowLayoutState state) {
        // Get child's margin
        Spacing childMargin = new Spacing();
        if (child instanceof BaseUIElement base) {
            childMargin = base.getMargin();
        }

        int childX = child.getX();
        // Apply top margin to cursor position
        int cursorWithMargin = state.cursor + childMargin.getTop();
        // Ensure cursor doesn't go negative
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
                    childX = alignCrossAxisX(innerX + childMargin.getLeft(), availableWidth, child.getWidth());
                }
            } else {
                childX = alignCrossAxisX(innerX + childMargin.getLeft(), availableWidth, child.getWidth());
            }
        }

        child.setPosition(childX, childY);
        // Move cursor past this child plus its margins and gaps
        state.cursor = childY + child.getHeight() + childMargin.getBottom();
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

        FlowLayoutState(int startPos, int availableSpace, int numChildren, int gap) {
            this.startPos = startPos;
            this.availableSpace = availableSpace;
            this.numChildren = numChildren;
            this.cursor = startPos;
            this.mainAxisGap = gap;
        }
    }

    private int alignCrossAxisY(int innerY, int innerHeight, int childHeight) {
        return switch (flexLayout.alignItems) {
            case Constants.AlignItemsValue.CENTER -> innerY + (innerHeight - childHeight) / 2;
            case Constants.AlignItemsValue.FLEX_END -> innerY + Math.max(0, innerHeight - childHeight);
            default -> innerY;
        };
    }

    private int alignCrossAxisX(int innerX, int innerWidth, int childWidth) {
        return switch (flexLayout.alignItems) {
            case Constants.AlignItemsValue.CENTER -> innerX + (innerWidth - childWidth) / 2;
            case Constants.AlignItemsValue.FLEX_END -> innerX + Math.max(0, innerWidth - childWidth);
            default -> innerX;
        };
    }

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
     * Public method for tests to apply flex layout computation. Positions child elements based on flexLayout configuration. Called by tests after parsing XML to verify positioning.
     */
    public void applyFlexLayout() {
        if (flexLayout != null) {
            applyFlowLayout();
        }
    }

    /**
     * Public method for tests to apply grid layout computation. Positions child elements based on gridLayout configuration using GridLayoutEngine. Called by tests after parsing XML to verify positioning.
     */
    public void applyGridLayout() {
        if (gridLayout != null) {
            GridLayoutEngine engine = new GridLayoutEngine(gridLayout);
            GridLayoutEngine.GridLayoutResult result = engine.layout(flexChildren, getWidth(), getHeight());
            // Apply computed positions from engine results to flexChildren
            for (UIElement child : flexChildren) {
                child.setX(result.getX(child));
                child.setY(result.getY(child));
                child.setWidth(result.getWidth(child));
                child.setHeight(result.getHeight(child));
            }
        }
    }

    /**
     * Set parent dimensions and propagate to flexChildren.
     */
    @Override
    public BaseUIElement addChild(BaseUIElement child) {
        // Call parent implementation to handle layout dirty flag and tree updates
        super.addChild(child);
        
        // Also add to flex layout tracking
        flexChildren.add(child);
        childFlowFlags.put(child, new ChildFlowFlags(false, false));
        LOGGER.debug("Added child to container: {} (BaseUIElement, autoX=false, autoY=false)", child.getClass().getSimpleName());
        
        return child;
    }

    public void addChild(UIElement child) {
        addChild(child, false, false);
    }

    public void addChild(UIElement child, boolean autoX, boolean autoY) {
        // Add to flex children list
        flexChildren.add(child);
        childFlowFlags.put(child, new ChildFlowFlags(autoX, autoY));
        
        // If it's a BaseUIElement, also add to the layout system's children list
        if (child instanceof BaseUIElement baseElement) {
            if (!flexChildren.contains(baseElement)) {
                // Call parent's implementation without recursion
                super.addChild(baseElement);
            }
        }
        
        LOGGER.debug("Added child to container: {} (autoX={}, autoY={})", child.getClass().getSimpleName(), autoX, autoY);
    }

    public void removeChild(UIElement child) {
        // Remove from flex flexChildren
        flexChildren.remove(child);
        childFlowFlags.remove(child);
        
        // If it's a BaseUIElement, also remove from layout system's flexChildren
        if (child instanceof BaseUIElement baseElement) {
            flexChildren.remove(baseElement);
            // Mark layout dirty (parent implementation handles tree updates)
            markLayoutDirty();
        }
        
        LOGGER.debug("Removed child from container: {}", child.getClass().getSimpleName());
        applyFlowLayout();
        updateContentHeight();
    }


    private void updateContentHeight() {
        contentHeight = 0;
        for (UIElement child : flexChildren) {
            contentHeight = Math.max(contentHeight, child.getY() + child.getHeight());
        }
        maxScrollY = Math.max(0, contentHeight - getComputedHeight());
    }

    /**
     * Dimension resolution - called when parent dimensions change.
     * TODO: This needs to be reimplemented to work with the new layout system.
     * For now, we just mark layout as dirty to trigger recalculation.
     */
    public void setParentDimensions(int parentWidth, int parentHeight) {
        LOGGER.trace("Container.setParentDimensions: parent={}x{}", parentWidth, parentHeight);
        markLayoutDirty();
    }

    /**
     * Override setSize to trigger layout recalculation.
     */
    @Override
    public void setSize(int width, int height) {
        if (getComputedWidth() != getComputedWidth() || getComputedHeight() != height) {
            LOGGER.debug("Container size changed from {}x{} to {}x{}", getComputedWidth(), getComputedHeight(), width, height);
        }
        super.setSize(width, height);
        // Mark layout dirty to recalculate children positioning
        markLayoutDirty();
        applyFlowLayout();
        updateContentHeight();
    }

    /**
     * Override setSize to trigger layout recalculation.
     */
    @Override
    public void setSize(Dimension width, Dimension height) {
        super.setSize(width, height);
        // Mark layout dirty to recalculate children positioning
        markLayoutDirty();
        applyFlowLayout();
        updateContentHeight();
    }

    @Override
    public boolean isMouseInside(int mouseX, int mouseY) {
        return mouseX >= getX() && mouseX <= getX() + getComputedWidth() && mouseY >= getY() && mouseY <= getY() + getComputedHeight();
    }

    @Override
    public boolean onMouseEvent(MouseEvent event) {
        String containerId = getContainerId();
        int mouseX = (int) event.getClientX();
        int mouseY = (int) event.getClientY();

        if (!isMouseInside(mouseX, mouseY)) {
            LOGGER.info("Container {} - mouse ({},{}) outside container bounds (bounds: ({},{})-({},{}))", containerId, mouseX, mouseY, getX(), getY(), getX() + getComputedWidth(), getY() + getComputedHeight());
            return false;
        }

        LOGGER.info("Container {} - mouse ({},{}) inside, checking {} children", containerId, mouseX, mouseY, flexChildren.size());

        return checkChildrenForMouseEvent(event, containerId);
    }

    private boolean checkChildrenForMouseEvent(MouseEvent event, String containerId) {
        // Check children in reverse order (top to bottom rendering)
        for (int i = flexChildren.size() - 1; i >= 0; i--) {
            UIElement child = flexChildren.get(i);
            if (handleChildMouseEvent(child, event, containerId)) {
                return true;
            }
        }

        LOGGER.info("Container {} - no children matched click", containerId);
        return false;
    }

    private boolean handleChildMouseEvent(UIElement child, MouseEvent event, String containerId) {
        int adjustedChildY = child.getY() - scrollY;
        double mouseX = event.getClientX();
        double mouseY = event.getClientY();

        // Check if child is visible in container viewport
        if (!isChildVisibleInViewport(adjustedChildY, child.getHeight())) {
            String childId = getChildId(child);
            LOGGER.info("Container {} - child {} not visible in viewport (adjustedY={}, scrollY={})", containerId, childId, adjustedChildY, scrollY);
            return false;
        }

        // Calculate child's screen position
        int childScreenX = getX() + child.getX();
        int childScreenY = getY() + adjustedChildY;

        // Check if mouse is within child's bounds
        if (!isMouseInChild(mouseX, mouseY, childScreenX, childScreenY, child)) {
            String childId = getChildId(child);
            LOGGER.info("Container {} - child {} not under mouse (mouse at screen ({},{}), child screen bounds: ({},{})-({},{}))", containerId, childId, (int) mouseX, (int) mouseY, childScreenX, childScreenY, childScreenX + child.getWidth(), childScreenY + child.getHeight());
            return false;
        }

        String childId = getChildId(child);
        double childX = mouseX - childScreenX + child.getX();
        double childY = mouseY - childScreenY + child.getY();
        LOGGER.info("Container {} - child {} ({},{}) matches mouse, delegating with child-relative coords ({},{})", containerId, childId, childScreenX, childScreenY, (int) childX, (int) childY);

        // Create new event with child-relative coordinates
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

    @Override
    public boolean onScrollEvent(ScrollEvent event) {
        int mouseX = (int) event.getClientX();
        int mouseY = (int) event.getClientY();

        if (!isMouseInside(mouseX, mouseY)) {
            return false;
        }

        this.scrollY -= (int) (event.getDeltaY() * SCROLL_SPEED);
        this.scrollY = Math.clamp(this.scrollY, 0, maxScrollY);

        // Check if any child handles the scroll
        for (UIElement child : flexChildren) {
            if (child instanceof UIEventTarget target) {
                if (target.onScrollEvent(event)) {
                    return true;
                }
            } else if (child instanceof BaseUIElement base && base.onScrollEvent(event)) {
                return true;
            }
        }

        return true; // Consumed by container
    }

    @Override
    public boolean onKeyboardEvent(KeyboardEvent event) {
        // Delegate to flexChildren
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

    // ============ Helper methods ============

    private String getContainerId() {
        return getId() != null ? getId() : "(unnamed)";
    }

    private boolean isChildVisibleInViewport(int adjustedChildY, int childHeight) {
        return adjustedChildY + childHeight > 0 && adjustedChildY < getComputedHeight();
    }

    private boolean isMouseInChild(double mouseX, double mouseY, int childScreenX, int childScreenY, UIElement child) {
        return mouseX >= childScreenX && mouseX < childScreenX + child.getWidth() && mouseY >= childScreenY && mouseY < childScreenY + child.getHeight();
    }

    private String getChildId(UIElement child) {
        String childId = child instanceof BaseUIElement baseElement ? baseElement.getId() : "?";
        return childId != null ? childId : "(unnamed)";
    }

    private void renderChild(UIElement child, GuiGraphics graphics, int mouseX, int mouseY, float partialTick, String containerId) {
        int adjustedChildY = child.getY() - scrollY;

        if (isChildVisible(child, adjustedChildY)) {
            renderVisibleChild(child, graphics, mouseX, mouseY, partialTick, containerId, adjustedChildY);
        } else {
            logChildOutOfBounds(child, containerId, adjustedChildY);
        }
    }

    private boolean isChildVisible(UIElement child, int adjustedChildY) {
        return adjustedChildY + child.getHeight() > 0 && adjustedChildY < getComputedHeight();
    }

    private void renderVisibleChild(UIElement child, GuiGraphics graphics, int mouseX, int mouseY, float partialTick, String containerId, int adjustedChildY) {
        String childId = child instanceof BaseUIElement baseElement ? baseElement.getId() : "?";
        String childType = child.getClass().getSimpleName();
        LOGGER.trace("Container {} - rendering child {} ({}) at adjustedY={}, height={}", containerId, childId, childType, adjustedChildY, child.getHeight());

        int originalX = child.getX();
        int originalY = child.getY();

        int childScreenX = getX() + originalX;
        int childScreenY = getY() + adjustedChildY;

        child.setPosition(childScreenX, childScreenY);
        child.render(graphics, mouseX, mouseY, partialTick);
        child.setPosition(originalX, originalY);
    }

    private void logChildOutOfBounds(UIElement child, String containerId, int adjustedChildY) {
        String childId = child instanceof BaseUIElement baseElement ? baseElement.getId() : "?";
        if (adjustedChildY + child.getHeight() <= 0) {
            LOGGER.trace("Container {} - child {} is above bounds (adjustedY={}, height={}, skipping)", containerId, childId, adjustedChildY, child.getHeight());
        } else {
            LOGGER.trace("Container {} - child {} is below bounds (adjustedY={}, containerH={}, skipping)", containerId, childId, adjustedChildY, height);
        }
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        try {
            String containerId = getId() != null ? getId() : "(unnamed)";

            // Calculate layout only when dirty (using lazy evaluation)
            if (layoutDirty && flexLayout != null) {
                // Update computed dimensions from stored Dimension objects
                updateComputedDimensions();
                // Apply flex layout before rendering
                applyFlowLayout();
            }

            for (UIElement child : flexChildren) {
                renderChild(child, graphics, mouseX, mouseY, partialTick, containerId);
            }
        } catch (Exception e) {
            LOGGER.error("Error rendering container", e);
        }
    }
}
