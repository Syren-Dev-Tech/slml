package com.github.syren_dev_tech.slml.builder;

import com.github.syren_dev_tech.slml.builder.layout.GridLayoutConfig;
import com.github.syren_dev_tech.slml.builder.layout.GridLayoutEngine;
import com.github.syren_dev_tech.slml.builder.xml.XMLLayoutParser;
import com.github.syren_dev_tech.slml.builder.events.*;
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
public class ContainerElement extends BaseUIElement {
    private static final Logger LOGGER = LoggerFactory.getLogger("SLML:ContainerElement");
    private final List<UIElement> children = new ArrayList<>();
    private RenderStyle renderStyle;
    private int scrollY;
    private int maxScrollY;
    private int contentHeight;
    private static final int SCROLL_SPEED = 10;

    // Flex layout configuration from XML <flexLayout> element
    private FlexLayoutConfig flexLayout;
    private final Map<UIElement, ChildFlowFlags> childFlowFlags = new IdentityHashMap<>();

    // Grid layout configuration from XML <gridLayout> element
    private GridLayoutConfig gridLayout;

    // Track whether dimensions were resolved from percentages to prevent recalculation
    private boolean widthResolvedFromPercentage = false;
    private boolean heightResolvedFromPercentage = false;

    // Track parent dimensions for validation and clamping
    private int parentWidth = 0;
    private int parentHeight = 0;

    private static class FlexLayoutConfig {
        String direction = "column"; // row | column
        String justify = "flex-start"; // flex-start | center | space-between | space-around | space-evenly | flex-end
        String alignItems = "stretch"; // flex-start | center | flex-end | stretch (cross-axis)
        String alignContent = "stretch"; // flex-start | center | flex-end | space-between | space-around | space-evenly | stretch
        String wrap = "nowrap"; // nowrap | wrap | wrap-reverse
        int gap = 0;
        int rowGap = -1; // -1 means inherit gap
        int columnGap = -1; // -1 means inherit gap
        int paddingTop = 0;
        int paddingRight = 0;
        int paddingBottom = 0;
        int paddingLeft = 0;
    }

    private static class ChildFlowFlags {
        final boolean autoX;
        final boolean autoY;

        ChildFlowFlags(boolean autoX, boolean autoY) {
            this.autoX = autoX;
            this.autoY = autoY;
        }
    }

    public ContainerElement(int x, int y, int width, int height) {
        super(x, y, width, height);
        this.renderStyle = new RenderStyle();
        this.scrollY = 0;
        this.maxScrollY = 0;
        this.contentHeight = 0;
        this.flexLayout = null;
        this.gridLayout = null;
    }

    public ContainerElement(Dimension x, Dimension y, Dimension width, Dimension height) {
        super(x, y, width, height);
        this.renderStyle = new RenderStyle();
        this.scrollY = 0;
        this.maxScrollY = 0;
        this.contentHeight = 0;
        this.flexLayout = null;
        this.gridLayout = null;
    }

    /**
     * Create a ContainerElement from an XML element. Expected XML child elements: flexLayout, gridLayout, children
     */
    public static ContainerElement fromXml(Element xmlElement, Font font) {
        // Parse dimensions using DimensionParser to support percentages
        // Default to 0 for width/height - 0 means "auto-size based on content"
        // Explicit percentages (e.g., "100%") will override these defaults
        Dimension[] dims = DimensionParser.parseAllDimensionsFromXml(xmlElement, 0, 0, 0, 0);
        Dimension x = dims[0];
        Dimension y = dims[1];
        Dimension width = dims[2];
        Dimension height = dims[3];

        LOGGER.debug("Creating container: x={} y={} w={} h={}", x, y, width, height);

        ContainerElement container = new ContainerElement(x, y, width, height);

        // Parse ID if present
        String id = xmlElement.getAttribute("id");
        if (!id.isEmpty()) {
            container.setId(id);
            LOGGER.debug("Container ID set: {}", id);
        }

        // Parse flexGrow if present
        String flexGrowStr = xmlElement.getAttribute("flexGrow");
        if (!flexGrowStr.isEmpty()) {
            try {
                int flexGrow = Integer.parseInt(flexGrowStr);
                container.setFlexGrow(flexGrow);
                LOGGER.debug("Container flexGrow set: {}", flexGrow);
            } catch (NumberFormatException e) {
                LOGGER.warn("Failed to parse flexGrow: {}", flexGrowStr);
            }
        }

        // Also check for flex-grow (hyphenated form from XML attributes)
        String flexGrowHyphen = xmlElement.getAttribute("flex-grow");
        if (!flexGrowHyphen.isEmpty()) {
            try {
                int flexGrow = Integer.parseInt(flexGrowHyphen);
                container.setFlexGrow(flexGrow);
                LOGGER.debug("Container flex-grow set: {}", flexGrow);
            } catch (NumberFormatException e) {
                LOGGER.warn("Failed to parse flex-grow: {}", flexGrowHyphen);
            }
        }

        // Parse flexLayout from child element first (takes precedence)
        Element flexLayoutElem = getFirstChildElementByName(xmlElement, "flexLayout");
        if (flexLayoutElem != null) {
            container.flexLayout = parseFlexLayoutFromXml(flexLayoutElem);
            LOGGER.debug("Container flexLayout loaded: direction={}, gap={}", container.flexLayout.direction, container.flexLayout.gap);
        } else {
            // If no child flexLayout element, parse flex attributes from element directly
            // This supports CSS-like XML format: <part flex-direction="row" justify-content="space-between" />

            String flexDir = xmlElement.getAttribute("flex-direction");
            if (flexDir.isEmpty()) {
                flexDir = xmlElement.getAttribute("flex");
            }
            if (!flexDir.isEmpty()) {
                if (container.flexLayout == null) {
                    container.flexLayout = new FlexLayoutConfig();
                }
                container.flexLayout.direction = normalizeFlexDirection(flexDir);
                LOGGER.debug("Container flex direction set from attribute: {}", flexDir);
            }

            String justify = xmlElement.getAttribute("justify-content");
            if (justify.isEmpty()) {
                justify = xmlElement.getAttribute("justify");
            }
            if (!justify.isEmpty()) {
                if (container.flexLayout == null) {
                    container.flexLayout = new FlexLayoutConfig();
                }
                container.flexLayout.justify = normalizeJustify(justify);
                LOGGER.debug("Container justify-content set: {}", justify);
            }

            String alignItems = xmlElement.getAttribute("align-items");
            if (alignItems.isEmpty()) {
                alignItems = xmlElement.getAttribute("align");
            }
            if (!alignItems.isEmpty()) {
                if (container.flexLayout == null) {
                    container.flexLayout = new FlexLayoutConfig();
                }
                container.flexLayout.alignItems = normalizeAlignItems(alignItems);
                LOGGER.debug("Container align-items set: {}", alignItems);
            }

            String alignContent = xmlElement.getAttribute("align-content");
            if (alignContent.isEmpty()) {
                alignContent = xmlElement.getAttribute("alignContent");
            }
            if (!alignContent.isEmpty()) {
                if (container.flexLayout == null) {
                    container.flexLayout = new FlexLayoutConfig();
                }
                container.flexLayout.alignContent = normalizeAlignContent(alignContent);
                LOGGER.debug("Container align-content set: {}", alignContent);
            }

            String gapStr = xmlElement.getAttribute("gap");
            if (!gapStr.isEmpty()) {
                try {
                    if (container.flexLayout == null) {
                        container.flexLayout = new FlexLayoutConfig();
                    }
                    container.flexLayout.gap = Integer.parseInt(gapStr);
                    LOGGER.debug("Container gap set: {}", container.flexLayout.gap);
                } catch (NumberFormatException e) {
                    LOGGER.warn("Failed to parse gap: {}", gapStr);
                }
            }

            String rowGapStr = xmlElement.getAttribute("row-gap");
            if (!rowGapStr.isEmpty()) {
                try {
                    if (container.flexLayout == null) {
                        container.flexLayout = new FlexLayoutConfig();
                    }
                    container.flexLayout.rowGap = Integer.parseInt(rowGapStr);
                } catch (NumberFormatException e) {
                    LOGGER.warn("Failed to parse row-gap: {}", rowGapStr);
                }
            }

            String columnGapStr = xmlElement.getAttribute("column-gap");
            if (!columnGapStr.isEmpty()) {
                try {
                    if (container.flexLayout == null) {
                        container.flexLayout = new FlexLayoutConfig();
                    }
                    container.flexLayout.columnGap = Integer.parseInt(columnGapStr);
                } catch (NumberFormatException e) {
                    LOGGER.warn("Failed to parse column-gap: {}", columnGapStr);
                }
            }

            String wrap = xmlElement.getAttribute("flex-wrap");
            if (wrap.isEmpty()) {
                wrap = xmlElement.getAttribute("wrap");
            }
            if (!wrap.isEmpty()) {
                if (container.flexLayout == null) {
                    container.flexLayout = new FlexLayoutConfig();
                }
                container.flexLayout.wrap = normalizeWrap(wrap);
                LOGGER.debug("Container flex-wrap set: {}", wrap);
            }
        }

        // Parse gridLayout if present (from child element)
        Element gridLayoutElem = getFirstChildElementByName(xmlElement, "gridLayout");
        if (gridLayoutElem != null) {
            container.gridLayout = GridLayoutConfig.fromXml(gridLayoutElem);
            LOGGER.debug("Container gridLayout loaded: columns={}, rows={}", container.gridLayout.getTemplateColumns(), container.gridLayout.getTemplateRows());
        }

        // Parse style attribute if present (CSS-like format: "backgroundColor:#6B5345AA;borderColor:#FF0000;borderWidth:2")
        String styleAttr = xmlElement.getAttribute("style");
        if (!styleAttr.isEmpty()) {
            RenderStyle renderStyle = RenderStyle.fromXmlStyle(styleAttr);
            if (renderStyle.hasFillColor() || renderStyle.hasBorderColor()) {
                container.renderStyle = renderStyle;
                LOGGER.debug("Container renderStyle loaded from style attribute: fillColor={}, borderColor={}, borderWeight={}", renderStyle.hasFillColor() ? "0x" + Integer.toHexString(renderStyle.getFillColor()) : "none", renderStyle.hasBorderColor() ? "0x" + Integer.toHexString(renderStyle.getBorderColor()) : "none", renderStyle.getBorderWeight());
            }

            // Also parse spacing from style attribute
            Spacing padding = SpacingParser.parsePaddingFromXmlStyle(styleAttr);
            if (padding.getTop() != 0 || padding.getRight() != 0 || padding.getBottom() != 0 || padding.getLeft() != 0) {
                container.setPadding(padding);
                LOGGER.debug("Container padding loaded from style attribute: {}", padding);
            }

            Spacing margin = SpacingParser.parseMarginFromXmlStyle(styleAttr);
            if (margin.getTop() != 0 || margin.getRight() != 0 || margin.getBottom() != 0 || margin.getLeft() != 0) {
                container.setMargin(margin);
                LOGGER.debug("Container margin loaded from style attribute: {}", margin);
            }
        }

        // Load children - iterate through all child elements
        NodeList childNodes = xmlElement.getChildNodes();
        LOGGER.debug("Found {} child nodes", childNodes.getLength());
        int childCount = 0;
        for (int i = 0; i < childNodes.getLength(); i++) {
            if (childNodes.item(i) instanceof Element childElem) {
                // Skip layout configuration and special template elements
                String tagName = childElem.getTagName();
                if (tagName.equals("flexLayout") || tagName.equals("gridLayout") || 
                    tagName.equals("datasource") || tagName.equals("repeated") ||
                    tagName.equals("layout")) {
                    LOGGER.debug("Skipping special element: {}", tagName);
                    continue;
                }

                UIElement child = UIElementFactory.createElementFromXml(childElem, font);
                if (child != null) {
                    // Parse grid placement from child if present
                    if (child instanceof BaseUIElement && container.gridLayout != null) {
                        BaseUIElement baseChild = (BaseUIElement) child;
                        String gridColumn = childElem.getAttribute("grid-column");
                        if (!gridColumn.isEmpty()) {
                            baseChild.setGridColumn(gridColumn);
                        }
                        String gridRow = childElem.getAttribute("grid-row");
                        if (!gridRow.isEmpty()) {
                            baseChild.setGridRow(gridRow);
                        }
                    }

                    // DO NOT set parent dimensions here - container hasn't been sized yet!
                    // Parent dimensions will be set when this container's setParentDimensions()
                    // is called later, which cascades to all children.
                    // This ensures children use the container's actual computed size, not 0.

                    // Flex flow behavior: if x/y omitted, auto-place in flow direction
                    boolean autoX = container.flexLayout != null && childElem.getAttribute("x").isEmpty();
                    boolean autoY = container.flexLayout != null && childElem.getAttribute("y").isEmpty();
                    container.addChild(child, autoX, autoY);
                    childCount++;
                } else {
                    LOGGER.debug("Skipped non-renderable element: {} (this is normal for templates)", childElem.getTagName());
                }
            }
        }
        LOGGER.debug("Successfully loaded {} child elements", childCount);

        // DO NOT call applyFlowLayout() here - container dimensions are not computed yet!
        // It will be called in setParentDimensions() after dimensions are properly computed.
        // Calling it now with width=0, height=0 causes incorrect child positioning.
        return container;
    }

    /**
     * Load a container from XML Element with XMLLayoutParser for handling <repeated> and <layout> elements.
     * This overload should be used when the layout contains <repeated> or <layout> elements that need expansion.
     *
     * @param xmlElement The XML element to parse
     * @param font The font renderer
     * @param xmlParser The XML layout parser with datasources
     * @return The parsed container element
     */
    public static ContainerElement fromXml(Element xmlElement, Font font, XMLLayoutParser xmlParser) {
        // Load base container first
        ContainerElement container = fromXml(xmlElement, font);
        
        if (container == null) {
            LOGGER.error("Failed to load base container from XML");
            return null;
        }
        
        LOGGER.info("ContainerElement.fromXml(Element, Font, XMLLayoutParser) called");
        LOGGER.info("  xmlParser is null: {}", xmlParser == null);
        
        // Now recursively process <repeated> and <layout> elements throughout the tree
        if (xmlParser != null) {
            try {
                LOGGER.info("Processing <repeated> and <layout> elements recursively starting from root");
                processRepeatedElementsRecursive(xmlElement, font, xmlParser, container);
            } catch (Exception e) {
                LOGGER.error("Error processing special elements (<repeated>/<layout>): {}", e.getMessage());
                e.printStackTrace();
            }
        } else {
            LOGGER.warn("XMLLayoutParser is null, skipping <repeated> and <layout> element processing");
        }
        
        return container;
    }

    /**
     * Recursively process <repeated> and <layout> elements in a container and all its XML child elements.
     */
    private static void processRepeatedElementsRecursive(Element xmlElement, Font font, XMLLayoutParser xmlParser, ContainerElement container) {
        NodeList childNodes = xmlElement.getChildNodes();
        for (int i = 0; i < childNodes.getLength(); i++) {
            if (childNodes.item(i) instanceof Element childElem) {
                String tagName = childElem.getTagName();
                
                if ("repeated".equals(tagName)) {
                    LOGGER.info("Processing <repeated> element");
                    processRepeatedElement(childElem, font, xmlParser, container);
                } else if ("layout".equals(tagName)) {
                    LOGGER.info("Processing <layout> element");
                    processLayoutElement(childElem, font, xmlParser, container);
                } else if ("container".equals(tagName) || "part".equals(tagName)) {
                    // Check if this child container has any <repeated> elements inside it
                    // Find the corresponding container in our container tree
                    String childId = childElem.getAttribute("id");
                    if (!childId.isEmpty()) {
                        // Find the matching child container by ID in our children list
                        ContainerElement childContainer = findChildContainerById(container, childId);
                        if (childContainer != null) {
                            LOGGER.info("Recursing into child container '{}' to process its <repeated> elements", childId);
                            processRepeatedElementsRecursive(childElem, font, xmlParser, childContainer);
                        }
                    }
                }
            }
        }
    }

    /**
     * Find a child container by ID in the given container's children list.
     */
    private static ContainerElement findChildContainerById(ContainerElement container, String id) {
        if (container.children == null || container.children.isEmpty()) {
            return null;
        }
        for (UIElement child : container.children) {
            if (child instanceof ContainerElement childContainer) {
                if (childContainer.id != null && childContainer.id.equals(id)) {
                    return childContainer;
                }
            }
        }
        return null;
    }
    
    /**
     * Process a <repeated datasource="id"> element and add expanded children to the container.
     * Supports both <layout> elements and direct UI children.
     */
    private static void processRepeatedElement(Element repeatedElem, Font font, XMLLayoutParser xmlParser, ContainerElement container) {
        String datasourceId = repeatedElem.getAttribute("datasource");
        if (datasourceId == null || datasourceId.isEmpty()) {
            LOGGER.warn("<repeated> element has no datasource attribute");
            return;
        }
        
        LOGGER.info("Processing <repeated> element with datasource='{}'", datasourceId);
        com.google.gson.JsonArray datasource = xmlParser.getDatasource(datasourceId);
        if (datasource == null) {
            LOGGER.warn("Datasource '{}' not found in parser", datasourceId);
            LOGGER.warn("Available datasources: {}", xmlParser.getLoadedDatasources().keySet());
            return;
        }
        
        if (datasource.size() == 0) {
            LOGGER.info("Datasource '{}' is empty, no items to repeat", datasourceId);
            return;
        }
        
        LOGGER.info("Expanding <repeated> with datasource '{}' containing {} items", datasourceId, datasource.size());
        
        // For each item in datasource, process all child elements
        for (int itemIdx = 0; itemIdx < datasource.size(); itemIdx++) {
            com.google.gson.JsonElement itemElement = datasource.get(itemIdx);
            
            // Process each child element (layout or direct UI elements)
            NodeList childNodes = repeatedElem.getChildNodes();
            for (int i = 0; i < childNodes.getLength(); i++) {
                if (childNodes.item(i) instanceof Element childElem) {
                    String childTagName = childElem.getTagName().toLowerCase();
                    
                    // Skip special elements
                    if (childTagName.equals("datasource") || childTagName.equals("repeated")) {
                        continue;
                    }
                    
                    if (childTagName.equals("layout")) {
                        // Process <layout> element for repeated item
                        String layoutRef = childElem.getTextContent().trim();
                        if (!layoutRef.isEmpty()) {
                            UIElement layoutElement = loadLayoutForRepeatedItem(layoutRef, font, xmlParser, itemElement);
                            if (layoutElement != null) {
                                // Allow flex/grid layout to auto-position these children
                                boolean autoX = container.flexLayout != null && childElem.getAttribute("x").isEmpty();
                                boolean autoY = container.flexLayout != null && childElem.getAttribute("y").isEmpty();
                                container.addChild(layoutElement, autoX, autoY);
                                LOGGER.debug("Added repeated item from layout '{}' (item {})", layoutRef, itemIdx);
                            }
                        }
                    } else {
                        // Process direct UI element (text, button, item, etc.)
                        // Set item properties as placeholders before creating element
                        if (itemElement.isJsonObject()) {
                            com.google.gson.JsonObject itemObj = itemElement.getAsJsonObject();
                            for (String key : itemObj.keySet()) {
                                com.google.gson.JsonElement value = itemObj.get(key);
                                if (value != null && value.isJsonPrimitive()) {
                                    String strValue = value.getAsString();
                                    // Note: Placeholders are resolved during XML parsing via XMLLayoutParser
                                    // For now, we just log that we're processing with these values available
                                    LOGGER.debug("  Item placeholder: {} = {}", key, strValue);
                                }
                            }
                        }
                        
                        // Create UI element from the child element
                        // Note: Placeholder resolution happens in XMLLayoutParser during parseElement
                        // Here we just create the element from XML
                        try {
                            UIElement childElement = UIElementFactory.createElementFromXml(childElem, font);
                            if (childElement != null) {
                                // Allow flex/grid layout to auto-position these children
                                boolean autoX = container.flexLayout != null && childElem.getAttribute("x").isEmpty();
                                boolean autoY = container.flexLayout != null && childElem.getAttribute("y").isEmpty();
                                container.addChild(childElement, autoX, autoY);
                                LOGGER.debug("Added repeated item from {} element (item {})", childTagName, itemIdx);
                            }
                        } catch (Exception e) {
                            LOGGER.warn("Failed to create repeated child element ({}): {}", childTagName, e.getMessage());
                        }
                    }
                }
            }
        }
    }
    
    /**
     * Process a <layout>path/to/layout</layout> element and add it to the container.
     */
    private static void processLayoutElement(Element layoutElem, Font font, XMLLayoutParser xmlParser, ContainerElement container) {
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
     * Load a layout file and create UIElements from it.
     * The layout reference format is: "namespace:path" or "namespace:path/to/layout"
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
            ClassLoader loader = ContainerElement.class.getClassLoader();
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
     * Load a layout file and create UIElements from it, applying datasource item placeholders.
     * Supports both namespace:path format and legacy format.
     */
    private static UIElement loadLayoutForRepeatedItem(String layoutRef, Font font, XMLLayoutParser xmlParser, com.google.gson.JsonElement itemElement) {
        try {
            LOGGER.debug("Loading layout '{}' for repeated item", layoutRef);
            
            // Convert reference to resource location format
            String[] parts = layoutRef.split(":");
            if (parts.length != 2) {
                LOGGER.warn("Invalid layout reference format (expected 'namespace:path'): {}", layoutRef);
                return null;
            }
            
            String namespace = parts[0];
            String path = parts[1];
            
            // Load the layout XML file
            ClassLoader loader = ContainerElement.class.getClassLoader();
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
            
            // Create a new parser with item properties as placeholders
            XMLLayoutParser itemParser = new XMLLayoutParser();
            
            // Copy existing placeholders
            itemParser.setPlaceholders(xmlParser.getPlaceholders());
            
            // Add item properties as placeholders
            if (itemElement.isJsonObject()) {
                com.google.gson.JsonObject itemObj = itemElement.getAsJsonObject();
                for (String key : itemObj.keySet()) {
                    com.google.gson.JsonElement value = itemObj.get(key);
                    if (value != null && value.isJsonPrimitive()) {
                        String strValue = value.getAsString();
                        itemParser.setPlaceholder(key, strValue);
                        LOGGER.debug("Placeholder for item: {} = {}", key, strValue);
                    }
                }
            }
            
            // IMPORTANT: Substitute placeholders in XML attributes before creating elements
            // This ensures that item="{{trade_output}}" becomes item="minecraft:wheat" etc
            java.util.Map<String, String> stringPlaceholders = new java.util.HashMap<>();
            java.util.Map<String, Object> allPlaceholders = itemParser.getPlaceholders();
            for (java.util.Map.Entry<String, Object> entry : allPlaceholders.entrySet()) {
                if (entry.getValue() != null) {
                    stringPlaceholders.put(entry.getKey(), entry.getValue().toString());
                }
            }
            
            LOGGER.info("Before placeholder substitution in XML");
            LOGGER.info("  Placeholders available: {}", stringPlaceholders);
            LOGGER.info("  Item data: {}", itemElement);
            
            substituteXmlAttributePlaceholders(layoutElem, stringPlaceholders);
            
            LOGGER.info("After placeholder substitution in XML");
            
            // Create the UI element from the parsed layout (now with substituted placeholders)
            LOGGER.info("Creating UI element from parsed layout");
            UIElement element = UIElementFactory.createElementFromXml(layoutElem, font);
            LOGGER.info("  Result: {}", element != null ? element.getClass().getSimpleName() : "null");
            
            // Apply remaining placeholders to text elements in the created element
            if (element != null) {
                applyPlaceholdersToElement(element, stringPlaceholders);
            }
            
            LOGGER.debug("Loaded repeated layout element from: {}", resourcePath);
            return element;
        } catch (Exception e) {
            LOGGER.error("Error loading repeated layout '{}': {}", layoutRef, e.getMessage());
            return null;
        }
    }
    
    /**
     * Recursively substitute placeholders in XML element attributes.
     * Replaces {{key}} patterns in attribute values with actual values.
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
     * Recursively apply placeholders to a UIElement tree.
     * This replaces {{key}} patterns in text elements with values from the placeholders map.
     */
    private static void applyPlaceholdersToElement(UIElement element, java.util.Map<String, String> placeholders) {
        if (element instanceof TextElement textElem) {
            String text = textElem.getText();
            if (text != null) {
                // Apply placeholders to text
                textElem.setTextWithPlaceholders(text, placeholders);
                LOGGER.debug("Applied placeholders to text element");
            }
        } else if (element instanceof ContainerElement containerElem) {
            // Recursively apply to all children
            if (containerElem.children != null) {
                for (UIElement child : containerElem.children) {
                    applyPlaceholdersToElement(child, placeholders);
                }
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

    private static String normalizeFlexDirection(String value) {
        if (value == null || value.isEmpty()) {
            return "column";
        }
        String v = value.trim().toLowerCase();
        return "row".equals(v) ? "row" : "column";
    }

    private static String normalizeJustify(String value) {
        if (value == null || value.isEmpty()) {
            return "flex-start";
        }
        return switch (value.trim().toLowerCase()) {
            case "between", "space-between" -> "space-between";
            case "around", "space-around" -> "space-around";
            case "even", "space-evenly" -> "space-evenly";
            case "end", "flex-end" -> "flex-end";
            case "center" -> "center";
            default -> "flex-start";
        };
    }

    private static String normalizeAlignItems(String value) {
        if (value == null || value.isEmpty()) {
            return "stretch";
        }
        return switch (value.trim().toLowerCase()) {
            case "center" -> "center";
            case "end", "flex-end" -> "flex-end";
            case "stretch" -> "stretch";
            default -> "flex-start";
        };
    }

    private static String normalizeAlignContent(String value) {
        if (value == null || value.isEmpty()) {
            return "stretch";
        }
        return switch (value.trim().toLowerCase()) {
            case "center" -> "center";
            case "end", "flex-end" -> "flex-end";
            case "space-between", "between" -> "space-between";
            case "space-around", "around" -> "space-around";
            case "space-evenly", "even" -> "space-evenly";
            case "stretch" -> "stretch";
            default -> "flex-start";
        };
    }

    private static String normalizeWrap(String value) {
        if (value == null || value.isEmpty()) {
            return "nowrap";
        }
        return switch (value.trim().toLowerCase()) {
            case "wrap", "nowrap", "wrap-reverse" -> value.trim().toLowerCase();
            default -> "nowrap";
        };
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
        if (!direction.isEmpty()) {
            config.direction = normalizeFlexDirection(direction);
        }

        String justify = flexElem.getAttribute("justify");
        if (justify.isEmpty()) {
            justify = flexElem.getAttribute("justify-content");
        }
        if (!justify.isEmpty()) {
            config.justify = normalizeJustify(justify);
        }

        String alignItems = flexElem.getAttribute("alignItems");
        if (alignItems.isEmpty()) {
            alignItems = flexElem.getAttribute("align-items");
        }
        if (!alignItems.isEmpty()) {
            config.alignItems = normalizeAlignItems(alignItems);
        }

        String alignContent = flexElem.getAttribute("alignContent");
        if (alignContent.isEmpty()) {
            alignContent = flexElem.getAttribute("align-content");
        }
        if (!alignContent.isEmpty()) {
            config.alignContent = normalizeAlignContent(alignContent);
        }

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
        if (!wrap.isEmpty()) {
            config.wrap = normalizeWrap(wrap);
        }

        // Parse padding if present (from child element)
        Element paddingElem = getFirstChildElementByName(flexElem, "padding");
        if (paddingElem != null) {
            String topStr = paddingElem.getAttribute("top");
            if (!topStr.isEmpty()) {
                try {
                    config.paddingTop = Integer.parseInt(topStr);
                } catch (NumberFormatException e) {
                    // Use default
                }
            }
            String rightStr = paddingElem.getAttribute("right");
            if (!rightStr.isEmpty()) {
                try {
                    config.paddingRight = Integer.parseInt(rightStr);
                } catch (NumberFormatException e) {
                    // Use default
                }
            }
            String bottomStr = paddingElem.getAttribute("bottom");
            if (!bottomStr.isEmpty()) {
                try {
                    config.paddingBottom = Integer.parseInt(bottomStr);
                } catch (NumberFormatException e) {
                    // Use default
                }
            }
            String leftStr = paddingElem.getAttribute("left");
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
     * Auto-size container based on its children's dimensions. Used when container has width=0 or height=0 (auto-sizing mode). For column direction: width = max child width, height = sum of child heights + gaps For row direction: width = sum of child widths + gaps, height = max child height
     */
    private void autoSizeContainer() {
        String containerId = getId() != null ? getId() : "(root)";
        LOGGER.trace("autoSizeContainer [{}]: width={} height={} flexLayout={} children={}", containerId, width, height, flexLayout != null, children.size());

        if (flexLayout == null || children.isEmpty()) {
            LOGGER.trace("autoSizeContainer [{}]: skipping (flexLayout={} children={})", containerId, flexLayout != null, children.size());
            return;
        }

        // CRITICAL FIX: Ensure all children have computed dimensions before we sum them
        // This is essential for auto-width containers to properly size themselves around children
        // Children with width="auto" need to have their content measured first
        LOGGER.trace("autoSizeContainer [{}]: computing dimensions for all children before auto-sizing", containerId);
        for (int i = 0; i < children.size(); i++) {
            UIElement child = children.get(i);
            if (child instanceof BaseUIElement base) {
                // IMPORTANT: Pass the CONTAINER's parent dimensions to children, not the container's current dimensions
                // If the container itself has width=0 (auto), passing 0 to children breaks their calculations
                // Instead, give children the full parent context so they can calculate their actual sizes
                // The container will then clamp its size based on these child sizes vs actual parent bounds
                int childParentWidth = this.parentWidth;  // Use container's parent width, not container's width
                int childParentHeight = this.parentHeight; // Use container's parent height, not container's height
                base.setParentDimensions(childParentWidth, childParentHeight);
                LOGGER.trace("  Updated child [{}] parent dimensions: {}x{} (from container parent context)", base.getId(), childParentWidth, childParentHeight);
            }
        }

        // FIX: Don't auto-size dimensions that were resolved from percentages
        // This prevents the 750px width issue where child widths get summed
        if (widthResolvedFromPercentage && heightResolvedFromPercentage) {
            LOGGER.trace("autoSizeContainer [{}]: skipping (dimensions resolved from percentages)", containerId);
            return;
        }

        logChildDimensions();

        boolean isRow = "row".equalsIgnoreCase(flexLayout.direction);

        // CSS-like behavior: only auto-size dimensions that are truly "auto" (explicitly 0 / unspecified)
        // Explicit absolute sizes (e.g., width="200") must be preserved.
        Dimension widthDim = getWidthDimension();
        Dimension heightDim = getHeightDimension();
        boolean shouldAutoSizeWidth = !widthDim.isPercentage() && widthDim.getAbsoluteValue() == 0;
        boolean shouldAutoSizeHeight = !heightDim.isPercentage() && heightDim.getAbsoluteValue() == 0;

        int computedWidth = shouldAutoSizeWidth ? computeWidth(isRow) : width;
        int computedHeight = shouldAutoSizeHeight ? computeHeight(isRow) : height;

        // Important: Clamp to parent bounds to prevent overflow
        // This prevents child widths from causing container to exceed screen width
        if (parentWidth > 0 && computedWidth > parentWidth) {
            LOGGER.warn("autoSizeContainer [{}]: computed width {}px exceeds parent {}px, clamping", containerId, computedWidth, parentWidth);
            computedWidth = parentWidth;
        }
        if (parentHeight > 0 && computedHeight > parentHeight) {
            LOGGER.warn("autoSizeContainer [{}]: computed height {}px exceeds parent {}px, clamping", containerId, computedHeight, parentHeight);
            computedHeight = parentHeight;
        }

        updateDimensionsIfChanged(containerId, computedWidth, computedHeight);
    }

    private void logChildDimensions() {
        for (int c = 0; c < children.size(); c++) {
            UIElement child = children.get(c);
            LOGGER.trace("  child[{}] {}x{}", c, child.getWidth(), child.getHeight());
        }
    }

    private int computeWidth(boolean isRow) {
        LOGGER.trace("autoSizeContainer [{}]: calculating width from children", getId() != null ? getId() : "(root)");
        int computedWidth = flexLayout.paddingLeft + flexLayout.paddingRight;
        if (isRow) {
            computedWidth += computeWidthForRow();
        } else if (isColumnWrapEnabled() && height > 0) {
            computedWidth += computeWrappedColumnContentWidth();
        } else {
            computedWidth = computeWidthForColumn(computedWidth);
        }
        return computedWidth;
    }

    private int computeWidthForRow() {
        int width = 0;
        boolean hasFlexGrow = false;
        int gapCount = 0;

        for (int i = 0; i < children.size(); i++) {
            UIElement child = children.get(i);

            // Skip flex-grow children - they expand to fill space
            if (child instanceof BaseUIElement baseElement && baseElement.getFlexGrow() > 0) {
                LOGGER.trace("Skipping flex-grow child [{}] in width calculation", baseElement.getId());
                hasFlexGrow = true;
                // Don't add this child's width; it will expand to fill remaining space
                continue;
            }

            // CRITICAL FIX: Use getTotalWidth() to include child's margins in calculation
            // This ensures that containers with auto width properly account for all child sizes
            if (child instanceof BaseUIElement base) {
                width += base.getTotalWidth();
                LOGGER.trace("  Row width contribution from [{}]: {}", base.getId(), base.getTotalWidth());
            } else {
                width += child.getWidth();
                LOGGER.trace("  Row width contribution from child: {}", child.getWidth());
            }
            gapCount++;
        }

        // Add gaps between non-flex-grow children
        if (gapCount > 1) {
            width += getMainAxisGap() * (gapCount - 1);
            LOGGER.trace("  Row gap width: {} gaps × {} = {}", gapCount - 1, getMainAxisGap(), getMainAxisGap() * (gapCount - 1));
        }

        return width;
    }

    private int computeWidthForColumn(int baseWidth) {
        int maxWidth = baseWidth;
        for (UIElement child : children) {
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
        if (isRowWrapEnabled() && width > 0) {
            return baseHeight + computeWrappedRowContentHeight();
        }

        int maxHeight = baseHeight;
        for (UIElement child : children) {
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
        int innerWidth = Math.max(0, width - flexLayout.paddingLeft - flexLayout.paddingRight);
        if (innerWidth <= 0) {
            return 0;
        }

        int totalContentHeight = 0;
        int lineWidth = 0;
        int lineHeight = 0;
        int lineCount = 0;

        for (UIElement child : children) {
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

    private boolean isRowWrapEnabled() {
        return flexLayout != null && "row".equalsIgnoreCase(flexLayout.direction) && ("wrap".equalsIgnoreCase(flexLayout.wrap) || "wrap-reverse".equalsIgnoreCase(flexLayout.wrap));
    }

    private boolean isColumnWrapEnabled() {
        return flexLayout != null && "column".equalsIgnoreCase(flexLayout.direction) && ("wrap".equalsIgnoreCase(flexLayout.wrap) || "wrap-reverse".equalsIgnoreCase(flexLayout.wrap));
    }

    private int getMainAxisGap() {
        if (flexLayout == null) {
            return 0;
        }
        if ("row".equalsIgnoreCase(flexLayout.direction)) {
            return flexLayout.columnGap >= 0 ? flexLayout.columnGap : flexLayout.gap;
        }
        return flexLayout.rowGap >= 0 ? flexLayout.rowGap : flexLayout.gap;
    }

    private int getCrossAxisGap() {
        if (flexLayout == null) {
            return 0;
        }
        if ("row".equalsIgnoreCase(flexLayout.direction)) {
            return flexLayout.rowGap >= 0 ? flexLayout.rowGap : flexLayout.gap;
        }
        return flexLayout.columnGap >= 0 ? flexLayout.columnGap : flexLayout.gap;
    }

    private int computeHeightForColumn() {
        int height = 0;
        for (int i = 0; i < children.size(); i++) {
            UIElement child = children.get(i);

            // Skip flex-grow children - they expand to fill space
            if (child instanceof BaseUIElement baseElement && baseElement.getFlexGrow() > 0) {
                LOGGER.trace("Skipping flex-grow child [{}] in height calculation", baseElement.getId());
                continue;
            }

            // CRITICAL FIX: Use getTotalHeight() to include child's margins in calculation
            if (child instanceof BaseUIElement base) {
                height += base.getTotalHeight();
                LOGGER.trace("  Column height contribution from [{}]: {}", base.getId(), base.getTotalHeight());
            } else {
                height += child.getHeight();
            }
            if (i < children.size() - 1) {
                height += getMainAxisGap();
            }
        }
        return height;
    }

    private int computeWrappedColumnContentWidth() {
        int innerHeight = Math.max(0, height - flexLayout.paddingTop - flexLayout.paddingBottom);
        if (innerHeight <= 0) {
            return 0;
        }

        List<List<UIElement>> columns = buildWrappedColumns(children, innerHeight);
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
        if (computedWidth != width || computedHeight != height) {
            LOGGER.trace("autoSizeContainer [{}]: updating {}x{} -> {}x{}", containerId, width, height, computedWidth, computedHeight);
            width = computedWidth;
            height = computedHeight;
            // CRITICAL: Also update the Dimension objects so they persist through updateComputedDimensions() calls
            this.widthDimension = Dimension.parse(computedWidth);
            this.heightDimension = Dimension.parse(computedHeight);
            LOGGER.trace("autoSizeContainer [{}]: updated Dimension objects to persist changes", containerId);
        } else {
            LOGGER.trace("autoSizeContainer [{}]: no changes needed", containerId);
        }
    }

    /**
     * Apply flex-grow sizing to children. Children with flex-grow > 0 expand proportionally to fill remaining space.
     */
    private void applyFlexGrowToChildren() {
        if (flexLayout == null || children.isEmpty()) {
            return;
        }

        boolean isRow = "row".equalsIgnoreCase(flexLayout.direction);
        FlexGrowData flexData = collectFlexGrowChildren();

        if (flexData.flexGrowChildren.isEmpty()) {
            return; // No flex-grow children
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

        for (UIElement child : children) {
            if (child instanceof BaseUIElement baseElement && baseElement.getFlexGrow() > 0) {
                flexGrowChildren.add(baseElement);
                totalFlexGrow += baseElement.getFlexGrow();
            }
        }

        return new FlexGrowData(flexGrowChildren, totalFlexGrow);
    }

    private void applyFlexGrowRow(FlexGrowData flexData) {
        int occupiedSpace = flexLayout.paddingLeft + flexLayout.paddingRight;
        int gap = getMainAxisGap() * Math.max(0, children.size() - 1);

        for (UIElement child : children) {
            if (!isFlexGrowChild(child)) {
                occupiedSpace += child.getWidth();
            }
        }

        int availableWidth = Math.max(0, width - occupiedSpace - gap);
        distributeFlexGrowWidth(flexData, availableWidth);
    }

    private void applyFlexGrowColumn(FlexGrowData flexData) {
        int occupiedSpace = flexLayout.paddingTop + flexLayout.paddingBottom;
        int gap = getMainAxisGap() * Math.max(0, children.size() - 1);

        for (UIElement child : children) {
            if (!isFlexGrowChild(child)) {
                occupiedSpace += child.getHeight();
            }
        }

        int availableHeight = Math.max(0, height - occupiedSpace - gap);
        distributeFlexGrowHeight(flexData, availableHeight);
    }

    private boolean isFlexGrowChild(UIElement child) {
        return child instanceof BaseUIElement baseElement && baseElement.getFlexGrow() > 0;
    }

    private void distributeFlexGrowWidth(FlexGrowData flexData, int availableWidth) {
        for (BaseUIElement flexChild : flexData.flexGrowChildren) {
            int childFlexGrow = flexChild.getFlexGrow();
            int extraWidth = (int) ((long) availableWidth * childFlexGrow / flexData.totalFlexGrow);
            flexChild.setSizeDimensions(Dimension.parse(flexChild.getWidthDimension().resolve(width) + extraWidth), flexChild.getHeightDimension());
            LOGGER.trace("Applied flex-grow={} to child (row): extra width={}", childFlexGrow, extraWidth);
        }
    }

    private void distributeFlexGrowHeight(FlexGrowData flexData, int availableHeight) {
        for (BaseUIElement flexChild : flexData.flexGrowChildren) {
            int childFlexGrow = flexChild.getFlexGrow();
            int extraHeight = (int) ((long) availableHeight * childFlexGrow / flexData.totalFlexGrow);
            flexChild.setSizeDimensions(flexChild.getWidthDimension(), Dimension.parse(flexChild.getHeightDimension().resolve(height) + extraHeight));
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
        int innerWidth = Math.max(0, width - flexLayout.paddingLeft - flexLayout.paddingRight);
        int innerHeight = Math.max(0, height - flexLayout.paddingTop - flexLayout.paddingBottom);

        boolean isRow = "row".equalsIgnoreCase(flexLayout.direction);
        String justify = flexLayout.justify.toLowerCase();

        List<UIElement> participatingChildren = collectParticipatingChildren(isRow);
        if (participatingChildren.isEmpty()) {
            return;
        }

        if (isRow && isRowWrapEnabled()) {
            positionChildrenRowWrap(participatingChildren, innerX, innerY, innerWidth, innerHeight, justify);
            return;
        }
        if (!isRow && isColumnWrapEnabled()) {
            positionChildrenColumnWrap(participatingChildren, innerX, innerY, innerWidth, innerHeight, justify);
            return;
        }

        int totalChildSize = calculateTotalChildSize(participatingChildren, isRow);
        int numChildren = participatingChildren.size();
        int availableSpace = isRow ? innerWidth - totalChildSize : innerHeight - totalChildSize;
        int startPos = isRow ? innerX : innerY;

        FlowLayoutState state = new FlowLayoutState(startPos, availableSpace, numChildren, getMainAxisGap());
        calculateJustifyGap(state, justify);

        positionChildren(participatingChildren, isRow, innerX, innerY, innerWidth, innerHeight, state);
    }

    private void positionChildrenRowWrap(List<UIElement> participatingChildren, int innerX, int innerY, int innerWidth, int innerHeight, String justify) {
        List<List<UIElement>> lines = buildWrappedLines(participatingChildren, innerWidth);
        if (lines.isEmpty()) {
            return;
        }

        int lineCount = lines.size();
        int[] lineHeights = new int[lineCount];
        int totalLineHeights = 0;
        for (int i = 0; i < lineCount; i++) {
            lineHeights[i] = getLineHeight(lines.get(i));
            totalLineHeights += lineHeights[i];
        }

        int baseCrossGap = getCrossAxisGap();
        int totalCrossGap = Math.max(0, lineCount - 1) * baseCrossGap;
        int totalBlockHeight = totalLineHeights + totalCrossGap;
        int freeCrossSpace = Math.max(0, innerHeight - totalBlockHeight);

        int startOffset = 0;
        int effectiveCrossGap = baseCrossGap;
        String alignContent = flexLayout.alignContent != null ? flexLayout.alignContent : "stretch";

        if ("center".equalsIgnoreCase(alignContent)) {
            startOffset = freeCrossSpace / 2;
        } else if ("flex-end".equalsIgnoreCase(alignContent) || "end".equalsIgnoreCase(alignContent)) {
            startOffset = freeCrossSpace;
        } else if ("space-between".equalsIgnoreCase(alignContent) && lineCount > 1) {
            effectiveCrossGap = baseCrossGap + (freeCrossSpace / (lineCount - 1));
        } else if ("space-around".equalsIgnoreCase(alignContent)) {
            int slots = Math.max(1, lineCount * 2);
            int halfGap = freeCrossSpace / slots;
            startOffset = halfGap;
            effectiveCrossGap = baseCrossGap + (halfGap * 2);
        } else if ("space-evenly".equalsIgnoreCase(alignContent)) {
            int slot = freeCrossSpace / (lineCount + 1);
            startOffset = slot;
            effectiveCrossGap = baseCrossGap + slot;
        } else if ("stretch".equalsIgnoreCase(alignContent) && lineCount > 0) {
            int extraPerLine = freeCrossSpace / lineCount;
            int remainder = freeCrossSpace % lineCount;
            for (int i = 0; i < lineCount; i++) {
                lineHeights[i] += extraPerLine + (i < remainder ? 1 : 0);
            }
        }

        int[] lineTops = new int[lineCount];
        int cursorY = innerY + startOffset;
        for (int i = 0; i < lineCount; i++) {
            lineTops[i] = cursorY;
            cursorY += lineHeights[i];
            if (i < lineCount - 1) {
                cursorY += effectiveCrossGap;
            }
        }

        boolean wrapReverse = "wrap-reverse".equalsIgnoreCase(flexLayout.wrap);

        for (int lineIndex = 0; lineIndex < lineCount; lineIndex++) {
            List<UIElement> line = lines.get(lineIndex);
            int lineHeight = lineHeights[lineIndex];
            int lineWidth = getLineWidth(line);

            int lineTop = lineTops[lineIndex];
            if (wrapReverse) {
                lineTop = innerY + innerHeight - (lineTop - innerY) - lineHeight;
            }

            int availableSpace = Math.max(0, innerWidth - lineWidth);
            FlowLayoutState lineState = new FlowLayoutState(innerX, availableSpace, line.size(), getMainAxisGap());
            calculateJustifyGap(lineState, justify);

            for (int i = 0; i < line.size(); i++) {
                UIElement child = line.get(i);
                Spacing childMargin = child instanceof BaseUIElement base ? base.getMargin() : new Spacing();

                int childX = Math.max(innerX, lineState.cursor + childMargin.getLeft());
                int childY = child.getY();

                ChildFlowFlags flags = childFlowFlags.get(child);
                if (flags != null && flags.autoY) {
                    int availableLineHeight = Math.max(0, lineHeight - childMargin.getTop() - childMargin.getBottom());
                    if (child instanceof BaseUIElement baseElement) {
                        Dimension heightDim = baseElement.getHeightDimension();
                        if (shouldStretchCrossAxis(baseElement, true, availableLineHeight)) {
                            baseElement.setSizeDimensions(baseElement.getWidthDimension(), Dimension.parse(availableLineHeight));
                            childY = lineTop + childMargin.getTop();
                        } else if (heightDim.isPercentage()) {
                            int childHeight = heightDim.resolve(availableLineHeight);
                            baseElement.setSizeDimensions(baseElement.getWidthDimension(), Dimension.parse(childHeight));
                            childY = alignCrossAxisY(lineTop + childMargin.getTop(), availableLineHeight, childHeight);
                        } else {
                            childY = alignCrossAxisY(lineTop + childMargin.getTop(), availableLineHeight, child.getHeight());
                        }
                    } else {
                        childY = alignCrossAxisY(lineTop + childMargin.getTop(), availableLineHeight, child.getHeight());
                    }
                }

                child.setPosition(childX, childY);
                lineState.cursor = childX + child.getWidth() + childMargin.getRight();
                if (i < line.size() - 1) {
                    lineState.cursor += lineState.mainAxisGap;
                }
            }
        }
    }

    private void positionChildrenColumnWrap(List<UIElement> participatingChildren, int innerX, int innerY, int innerWidth, int innerHeight, String justify) {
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
        String alignContent = flexLayout.alignContent != null ? flexLayout.alignContent : "stretch";

        if ("center".equalsIgnoreCase(alignContent)) {
            startOffset = freeCrossSpace / 2;
        } else if ("flex-end".equalsIgnoreCase(alignContent) || "end".equalsIgnoreCase(alignContent)) {
            startOffset = freeCrossSpace;
        } else if ("space-between".equalsIgnoreCase(alignContent) && columnCount > 1) {
            effectiveCrossGap = baseCrossGap + (freeCrossSpace / (columnCount - 1));
        } else if ("space-around".equalsIgnoreCase(alignContent)) {
            int slots = Math.max(1, columnCount * 2);
            int halfGap = freeCrossSpace / slots;
            startOffset = halfGap;
            effectiveCrossGap = baseCrossGap + (halfGap * 2);
        } else if ("space-evenly".equalsIgnoreCase(alignContent)) {
            int slot = freeCrossSpace / (columnCount + 1);
            startOffset = slot;
            effectiveCrossGap = baseCrossGap + slot;
        } else if ("stretch".equalsIgnoreCase(alignContent) && columnCount > 0) {
            int extraPerColumn = freeCrossSpace / columnCount;
            int remainder = freeCrossSpace % columnCount;
            for (int i = 0; i < columnCount; i++) {
                columnWidths[i] += extraPerColumn + (i < remainder ? 1 : 0);
            }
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

        boolean wrapReverse = "wrap-reverse".equalsIgnoreCase(flexLayout.wrap);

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
                            baseElement.setSizeDimensions(Dimension.parse(availableColumnWidth), baseElement.getHeightDimension());
                            childX = columnLeft + childMargin.getLeft();
                        } else if (widthDim.isPercentage()) {
                            int childWidth = widthDim.resolve(availableColumnWidth);
                            baseElement.setSizeDimensions(Dimension.parse(childWidth), baseElement.getHeightDimension());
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
        for (UIElement child : children) {
            ChildFlowFlags flags = childFlowFlags.get(child);
            if (flags != null && ((isRow && flags.autoX) || (!isRow && flags.autoY))) {
                result.add(child);
            }
        }
        return result;
    }

    private int calculateTotalChildSize(List<UIElement> children, boolean isRow) {
        int total = 0;
        for (UIElement child : children) {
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

    private void calculateJustifyGap(FlowLayoutState state, String justify) {
        if ("center".equalsIgnoreCase(justify)) {
            int offset = Math.max(0, state.availableSpace / 2);
            state.cursor = state.startPos + offset;
        } else if ("space-evenly".equalsIgnoreCase(justify) || "even".equalsIgnoreCase(justify)) {
            state.mainAxisGap = state.numChildren > 0 ? Math.max(0, state.availableSpace / (state.numChildren + 1)) : 0;
            state.cursor = state.startPos + state.mainAxisGap;
        } else if ("space-around".equalsIgnoreCase(justify) || "around".equalsIgnoreCase(justify)) {
            int slots = Math.max(1, state.numChildren * 2);
            int halfGap = Math.max(0, state.availableSpace / slots);
            state.mainAxisGap = halfGap * 2;
            state.cursor = state.startPos + halfGap;
        } else if ("space-between".equalsIgnoreCase(justify) || "between".equalsIgnoreCase(justify)) {
            if (state.numChildren == 1) {
                state.cursor = state.startPos + Math.max(0, state.availableSpace / 2);
            } else {
                state.mainAxisGap = state.numChildren > 1 ? Math.max(0, state.availableSpace / (state.numChildren - 1)) : 0;
                state.cursor = state.startPos;
            }
        } else if ("flex-end".equalsIgnoreCase(justify) || "end".equalsIgnoreCase(justify)) {
            state.cursor = state.startPos + Math.max(0, state.availableSpace);
        } else {
            state.cursor = state.startPos; // flex-start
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
                    baseElement.setSizeDimensions(baseElement.getWidthDimension(), Dimension.parse(availableHeight));
                    childY = innerY + childMargin.getTop();
                } else if (heightDim.isPercentage()) {
                    int childHeight = heightDim.resolve(availableHeight);
                    baseElement.setSizeDimensions(baseElement.getWidthDimension(), Dimension.parse(childHeight));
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
                    baseElement.setSizeDimensions(Dimension.parse(availableWidth), baseElement.getHeightDimension());
                    childX = innerX + childMargin.getLeft();
                } else if (widthDim.isPercentage()) {
                    int childWidth = widthDim.resolve(availableWidth);
                    baseElement.setSizeDimensions(Dimension.parse(childWidth), baseElement.getHeightDimension());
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
            case "center" -> innerY + (innerHeight - childHeight) / 2;
            case "flex-end" -> innerY + Math.max(0, innerHeight - childHeight);
            default -> innerY; // flex-start
        };
    }

    private int alignCrossAxisX(int innerX, int innerWidth, int childWidth) {
        return switch (flexLayout.alignItems) {
            case "center" -> innerX + (innerWidth - childWidth) / 2;
            case "flex-end" -> innerX + Math.max(0, innerWidth - childWidth);
            default -> innerX; // flex-start/stretch
        };
    }

    private boolean shouldStretchCrossAxis(BaseUIElement child, boolean isRowDirection, int availableCrossSize) {
        if (availableCrossSize <= 0) {
            return false;
        }
        if (!"stretch".equalsIgnoreCase(flexLayout.alignItems)) {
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
            GridLayoutEngine.GridLayoutResult result = engine.layout(children, getWidth(), getHeight());
            // Apply computed positions from engine results to children
            for (UIElement child : children) {
                child.setX(result.getX(child));
                child.setY(result.getY(child));
                child.setWidth(result.getWidth(child));
                child.setHeight(result.getHeight(child));
            }
        }
    }

    /**
     * Set parent dimensions and propagate to children.
     */
    @Override
    public void setParentDimensions(int parentWidth, int parentHeight) {
        String containerId = getId() != null ? getId() : "(root)";
        LOGGER.trace("Container.setParentDimensions [{}]: parent={}x{}", containerId, parentWidth, parentHeight);

        // Track parent dimensions for clamping and validation
        this.parentWidth = parentWidth;
        this.parentHeight = parentHeight;

        // Track original dimensions BEFORE resolution
        Dimension originalWidth = this.getWidthDimension();
        Dimension originalHeight = this.getHeightDimension();
        boolean widthIsPercentage = originalWidth.isPercentage();
        boolean heightIsPercentage = originalHeight.isPercentage();

        // CRITICAL: Call parent's setParentDimensions FIRST to compute this container's own dimensions
        // This ensures percentage-based dimensions (e.g., width="100%") are resolved correctly
        // before they are used as parent dimensions for child elements.
        super.setParentDimensions(parentWidth, parentHeight);
        LOGGER.trace("Container [{}] computed dims: {}x{} (from percentage resolution)", containerId, this.width, this.height);

        // Mark that dimensions were resolved from percentages (to prevent auto-sizing recalculation)
        this.widthResolvedFromPercentage = widthIsPercentage;
        this.heightResolvedFromPercentage = heightIsPercentage;

        if (widthIsPercentage) {
            LOGGER.trace("Container [{}] width resolved from percentage: {} → {}px", containerId, originalWidth.getPercentageValue(), this.width);
        }
        if (heightIsPercentage) {
            LOGGER.trace("Container [{}] height resolved from percentage: {} → {}px", containerId, originalHeight.getPercentageValue(), this.height);
        }

        // FIX #1: If this container has flex-grow but no explicit height/width,
        // it should expand to fill available parent space
        int resolvedWidth = this.width;
        int resolvedHeight = this.height;

        if (this.getFlexGrow() > 0) {
            // Container has flex-grow: it should expand to fill parent space
            Dimension heightDim = this.getHeightDimension();
            if (!heightDim.isPercentage() && heightDim.getAbsoluteValue() == 0) {
                // No explicit height: expand vertically
                resolvedHeight = parentHeight;
                this.height = resolvedHeight;
                this.heightResolvedFromPercentage = false; // Not from percentage, from flex-grow
                LOGGER.trace("Container [{}] flex-grow applied: height expanded to {}", containerId, resolvedHeight);
            }
            Dimension widthDim = this.getWidthDimension();
            if (!widthDim.isPercentage() && widthDim.getAbsoluteValue() == 0) {
                // No explicit width: expand horizontally
                resolvedWidth = parentWidth;
                this.width = resolvedWidth;
                this.widthResolvedFromPercentage = false; // Not from percentage, from flex-grow
                LOGGER.trace("Container [{}] flex-grow applied: width expanded to {}", containerId, resolvedWidth);
            }
        }

        // CRITICAL FIX: Apply flex-grow BEFORE cascading to children
        // This ensures that flex-grown dimensions are available when children call setParentDimensions()
        LOGGER.trace("Container [{}] applying flex-grow to children BEFORE cascading dimensions", containerId);
        applyFlexGrowToChildren();

        // Update all children's parent dimensions based on THIS container's computed size
        // This ensures nested percentage dimensions work correctly:
        // - If parent has width="100%" and resolves to 1920px
        // - Child with width="50%" will be 50% of 1920px = 960px (NOT 50% of original parentWidth)
        // NOW children see the parent's flex-grown dimensions!
        LOGGER.trace("Cascading dimensions to {} children", children.size());
        for (UIElement child : children) {
            if (child instanceof BaseUIElement baseElement) {
                String childId = baseElement.getId() != null ? baseElement.getId() : "(unnamed)";
                LOGGER.trace("  Cascading to child [{}]: parent dims={}x{}", childId, this.width, this.height);
                baseElement.setParentDimensions(this.width, this.height);
            }
        }

        LOGGER.trace("Container [{}] applying flow layout with {}x{} space", containerId, this.width, this.height);
        applyFlowLayout();
        updateContentHeight();
    }

    public void addChild(UIElement child) {
        addChild(child, false, false);
    }

    public void addChild(UIElement child, boolean autoX, boolean autoY) {
        children.add(child);
        childFlowFlags.put(child, new ChildFlowFlags(autoX, autoY));
        LOGGER.debug("Added child to container: {} (autoX={}, autoY={})", child.getClass().getSimpleName(), autoX, autoY);
        // DO NOT set parent dimensions or apply layout here!
        // Container dimensions are not computed yet (still 0x0 from initialization).
        // Children will get proper parent dimensions when this container's setParentDimensions()
        // is called later, which will cascade to children and then call applyFlowLayout().
    }

    public void removeChild(UIElement child) {
        boolean removed = children.remove(child);
        childFlowFlags.remove(child);
        LOGGER.debug("Removed child from container: {} (success: {})", child.getClass().getSimpleName(), removed);
        applyFlowLayout();
        updateContentHeight();
    }

    public List<UIElement> getChildren() {
        return new ArrayList<>(children);
    }

    public RenderStyle getRenderStyle() {
        return renderStyle;
    }

    public void setRenderStyle(RenderStyle renderStyle) {
        this.renderStyle = renderStyle;
    }

    private void updateContentHeight() {
        contentHeight = 0;
        for (UIElement child : children) {
            contentHeight = Math.max(contentHeight, child.getY() + child.getHeight());
        }
        maxScrollY = Math.max(0, contentHeight - height);
    }

    /**
     * Override setSize to update child parent dimensions.
     */
    @Override
    public void setSize(int width, int height) {
        if (this.width != width || this.height != height) {
            LOGGER.debug("Container size changed from {}x{} to {}x{}", this.width, this.height, width, height);
        }
        super.setSize(width, height);
        // Update all children's parent dimensions
        for (UIElement child : children) {
            if (child instanceof BaseUIElement baseElement) {
                baseElement.setParentDimensions(this.width, this.height);
            }
        }
        applyFlowLayout();
        updateContentHeight();
    }

    /**
     * Override setSizeDimensions to update child parent dimensions.
     */
    @Override
    public void setSizeDimensions(Dimension width, Dimension height) {
        super.setSizeDimensions(width, height);
        // Update all children's parent dimensions
        for (UIElement child : children) {
            if (child instanceof BaseUIElement baseElement) {
                baseElement.setParentDimensions(this.width, this.height);
            }
        }
        applyFlowLayout();
        updateContentHeight();
    }

    @Override
    public boolean isMouseInside(int mouseX, int mouseY) {
        return mouseX >= x && mouseX <= x + width && mouseY >= y && mouseY <= y + height;
    }

    @Override
    public boolean onMouseEvent(MouseEvent event) {
        String containerId = getContainerId();
        int mouseX = (int) event.getClientX();
        int mouseY = (int) event.getClientY();

        if (!isMouseInside(mouseX, mouseY)) {
            LOGGER.info("Container {} - mouse ({},{}) outside container bounds (bounds: ({},{})-({},{}))", containerId, mouseX, mouseY, x, y, x+width, y+height);
            return false;
        }

        LOGGER.info("Container {} - mouse ({},{}) inside, checking {} children", containerId, mouseX, mouseY, children.size());

        return checkChildrenForMouseEvent(event, containerId);
    }

    private boolean checkChildrenForMouseEvent(MouseEvent event, String containerId) {
        // Check children in reverse order (top to bottom rendering)
        for (int i = children.size() - 1; i >= 0; i--) {
            UIElement child = children.get(i);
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
        int childScreenX = x + child.getX();
        int childScreenY = y + adjustedChildY;

        // Check if mouse is within child's bounds
        if (!isMouseInChild(mouseX, mouseY, childScreenX, childScreenY, child)) {
            String childId = getChildId(child);
            LOGGER.info("Container {} - child {} not under mouse (mouse at screen ({},{}), child screen bounds: ({},{})-({},{}))", 
                containerId, childId, (int)mouseX, (int)mouseY, childScreenX, childScreenY, childScreenX + child.getWidth(), childScreenY + child.getHeight());
            return false;
        }

        String childId = getChildId(child);
        double childX = mouseX - childScreenX + child.getX();
        double childY = mouseY - childScreenY + child.getY();
        LOGGER.info("Container {} - child {} ({},{}) matches mouse, delegating with child-relative coords ({},{})", containerId, childId, childScreenX, childScreenY, (int)childX, (int)childY);

        // Create new event with child-relative coordinates
        MouseEvent childEvent = new MouseEvent(event.getType(), childX, childY, event.getButton());
        childEvent.setClickCount(event.getClickCount());
        childEvent.setEventPhase(Event.AT_TARGET);

        if (child instanceof UIEventTarget target) {
            return target.onMouseEvent(childEvent);
        } else if (child instanceof BaseUIElement base) {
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
        for (UIElement child : children) {
            if (child instanceof UIEventTarget target) {
                if (target.onScrollEvent(event)) {
                    return true;
                }
            } else if (child instanceof BaseUIElement base) {
                if (base.onScrollEvent(event)) {
                    return true;
                }
            }
        }

        return true; // Consumed by container
    }

    @Override
    public boolean onKeyboardEvent(KeyboardEvent event) {
        // Delegate to children
        for (UIElement child : children) {
            if (child instanceof UIEventTarget target) {
                if (target.onKeyboardEvent(event)) {
                    return true;
                }
            } else if (child instanceof BaseUIElement base) {
                if (base.onKeyboardEvent(event)) {
                    return true;
                }
            }
        }
        return false;
    }

    // ============ Helper methods ============

    private String getContainerId() {
        return getId() != null ? getId() : "(unnamed)";
    }

    private boolean isChildVisibleInViewport(int adjustedChildY, int childHeight) {
        return adjustedChildY + childHeight > 0 && adjustedChildY < height;
    }

    private boolean isMouseInChild(double mouseX, double mouseY, int childScreenX, int childScreenY, UIElement child) {
        return mouseX >= childScreenX && mouseX < childScreenX + child.getWidth() && mouseY >= childScreenY && mouseY < childScreenY + child.getHeight();
    }

    private String getChildId(UIElement child) {
        String childId = child instanceof BaseUIElement baseElement ? baseElement.getId() : "?";
        return childId != null ? childId : "(unnamed)";
    }

    private void renderBackground(GuiGraphics graphics) {
        if (renderStyle.hasFillColor()) {
            int fillColor = renderStyle.getFillColor();
            graphics.fill(x, y, x + width, y + height, fillColor);
        }
    }

    private void renderBorder(GuiGraphics graphics) {
        if (renderStyle.hasBorderColor()) {
            int borderWeight = renderStyle.getBorderWeight();
            int borderColor = renderStyle.getBorderColor();

            for (int i = 0; i < borderWeight; i++) {
                graphics.fill(x + i, y + i, x + width - i, y + i + 1, borderColor);
                graphics.fill(x + i, y + height - i - 1, x + width - i, y + height - i, borderColor);
                graphics.fill(x + i, y + i, x + i + 1, y + height - i, borderColor);
                graphics.fill(x + width - i - 1, y + i, x + width - i, y + height - i, borderColor);
            }
        }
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
        return adjustedChildY + child.getHeight() > 0 && adjustedChildY < height;
    }

    private void renderVisibleChild(UIElement child, GuiGraphics graphics, int mouseX, int mouseY, float partialTick, String containerId, int adjustedChildY) {
        String childId = child instanceof BaseUIElement baseElement ? baseElement.getId() : "?";
        String childType = child.getClass().getSimpleName();
        LOGGER.trace("Container {} - rendering child {} ({}) at adjustedY={}, height={}", containerId, childId, childType, adjustedChildY, child.getHeight());

        int originalX = child.getX();
        int originalY = child.getY();

        int childScreenX = x + originalX;
        int childScreenY = y + adjustedChildY;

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

            renderBackground(graphics);
            renderBorder(graphics);

            for (UIElement child : children) {
                renderChild(child, graphics, mouseX, mouseY, partialTick, containerId);
            }
        } catch (Exception e) {
            LOGGER.error("Error rendering container", e);
        }
    }
}
