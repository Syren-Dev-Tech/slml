package com.github.syren_dev_tech.slml.builder.xml;

import com.google.gson.JsonObject;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.Gson;
import com.github.syren_dev_tech.slml.helpers.Constants;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.NodeList;
import org.xml.sax.SAXException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.StringReader;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;
import org.xml.sax.InputSource;

/**
 * Parses XML layout definitions for SLML UI system. Supports custom tags: <part> (container), <text>, <button>, <item>, <layout>, <datasource>, <repeated>
 *
 * Features: • Flex layout system for responsive UI • Placeholder substitution from Java and data sources • Datasource declaration for data pack loading • Modular component inclusion via <layout> elements • Dynamic content generation via <repeated> elements
 */
public class XMLLayoutParser {
    private static final Logger LOGGER = LoggerFactory.getLogger("SLML:XMLLayoutParser");

    private static final Gson GSON = new Gson();
    private static final ClassLoader RESOURCE_LOADER = XMLLayoutParser.class.getClassLoader();

    // Static caches to prevent redundant file I/O during repeated layout rendering
    private static final Map<String, JsonObject> LAYOUT_CACHE = new HashMap<>();
    private static final Map<String, JsonElement> JSON_FILE_CACHE = new HashMap<>();

    private final Map<String, Object> placeholders; // Runtime values from Java
    private final Map<String, String> datasourcePaths; // id -> file path mappings
    private final Map<String, JsonArray> loadedDatasources; // id -> loaded data cache

    public XMLLayoutParser() {
        this.placeholders = new HashMap<>();
        this.datasourcePaths = new HashMap<>();
        this.loadedDatasources = new HashMap<>();
    }

    /**
     * Set a placeholder value that will be replaced in {{key}} expressions. Use this for runtime values like villager_name, profession, etc.
     *
     * Do NOT use this for data file paths - use <datasource> elements in XML instead!
     */
    public void setPlaceholder(String key, Object value) {
        this.placeholders.put(key, value);
    }

    /**
     * Set multiple placeholders at once. Use this for runtime values from Java code.
     *
     * Do NOT include data file paths here - they belong in XML <datasource> elements!
     */
    public void setPlaceholders(Map<String, Object> placeholders) {
        this.placeholders.putAll(placeholders);
    }

    /**
     * Get all placeholders as an unmodifiable map.
     *
     * @return A copy of the placeholders map
     */
    public Map<String, Object> getPlaceholders() {
        return new java.util.HashMap<>(this.placeholders);
    }

    /**
     * Get a loaded datasource by id. Datasources are declared in XML via <datasource> elements.
     *
     * @param datasourceId The id of the datasource
     * @return The loaded JSON array, or null if not found/not loaded
     */
    public JsonArray getDatasource(String datasourceId) {
        return this.loadedDatasources.get(datasourceId);
    }

    /**
     * Set or update a datasource at runtime. Allows dynamic data injection from Java code. This enables screens to populate datasources with data generated at runtime.
     *
     * @param datasourceId The id of the datasource to set/update
     * @param data The JSON array data to associate with this datasource
     */
    public void setDatasource(String datasourceId, JsonArray data) {
        if (datasourceId == null || datasourceId.isEmpty()) {
            LOGGER.warn("Cannot set datasource with null or empty id");

            return;
        }

        if (data == null) {
            LOGGER.warn("Cannot set datasource '{}' with null data", datasourceId);

            return;
        }

        this.loadedDatasources.put(datasourceId, data);

        LOGGER.debug("Set datasource '{}' with {} items at runtime", datasourceId, data.size());
    }

    /**
     * Get access to the internal loadedDatasources map for direct manipulation if needed. Generally you should use setDatasource() or updateDatasource() instead.
     *
     * @return The map of loaded datasources
     */
    public Map<String, JsonArray> getLoadedDatasources() {
        return this.loadedDatasources;
    }

    private DocumentBuilderFactory getBuilderFactory() {
        DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();

        try {
            factory.setFeature("http://apache.org/xml/features/disallow-doctype-decl", true);
            factory.setFeature("http://xml.org/sax/features/external-general-entities", false);
            factory.setFeature("http://xml.org/sax/features/external-parameter-entities", false);
        } catch (Exception e) {
            LOGGER.error("Failed create document builder factory", e);
        }

        return factory;
    }

    /**
     * Parse XML layout from a string.
     *
     * @param xmlString The XML string to parse
     * @return JsonObject representing the layout, or null if parsing fails
     */
    public JsonObject parseXmlString(String xmlString) {
        var factory = this.getBuilderFactory();

        try {
            DocumentBuilder builder = factory.newDocumentBuilder();
            InputSource source = new InputSource(new StringReader(xmlString));
            Document doc = builder.parse(source);

            Element rootElement = doc.getDocumentElement();
            JsonObject rootJson = parseElement(rootElement);

            LOGGER.debug("Successfully parsed XML layout");
            return rootJson;
        } catch (Exception e) {
            LOGGER.error("Failed to parse XML layout", e);
            return null;
        }
    }

    /**
     * Parse XML layout from a string and return the Element directly (XML-only). This is the new XML-first method that avoids JSON conversion.
     *
     * @param xmlString The XML string to parse
     * @return Element representing the layout, or null if parsing fails
     */
    public Element parseXmlStringToElement(String xmlString) {
        var factory = this.getBuilderFactory();

        try {
            DocumentBuilder builder = factory.newDocumentBuilder();
            InputSource source = new InputSource(new StringReader(xmlString));
            Document doc = builder.parse(source);

            Element rootElement = doc.getDocumentElement();
            LOGGER.debug("Successfully parsed XML layout element: {}", rootElement.getTagName());
            return rootElement;
        } catch (Exception e) {
            LOGGER.error("Failed to parse XML layout", e);
            return null;
        }
    }

    /**
     * Parse XML layout from an InputStream.
     *
     * @param inputStream The input stream to parse
     * @return JsonObject representing the layout, or null if parsing fails
     */
    public JsonObject parseXmlStream(InputStream inputStream) {
        var factory = this.getBuilderFactory();

        try {
            DocumentBuilder builder = factory.newDocumentBuilder();
            Document doc = builder.parse(inputStream);

            Element rootElement = doc.getDocumentElement();
            JsonObject rootJson = parseElement(rootElement);

            LOGGER.debug("Successfully parsed XML layout from stream");
            return rootJson;
        } catch (Exception e) {
            LOGGER.error("Failed to parse XML layout from stream", e);
            return null;
        }
    }

    /**
     * Parse XML layout from an InputStream and return the Element directly (XML-only). This is the new XML-first method that avoids JSON conversion.
     *
     * @param inputStream The input stream to parse
     * @return Element representing the layout, or null if parsing fails
     */
    public Element parseXmlStreamToElement(InputStream inputStream) {
        var factory = this.getBuilderFactory();

        try {
            DocumentBuilder builder = factory.newDocumentBuilder();
            Document doc = builder.parse(inputStream);

            Element rootElement = doc.getDocumentElement();
            LOGGER.debug("Successfully parsed XML layout element from stream: {}", rootElement.getTagName());

            return rootElement;
        } catch (Exception e) {
            LOGGER.error("Failed to parse XML layout from stream", e);

            return null;
        }
    }

    /**
     * Parse a single XML element into JsonObject format. Handles special tags like <layout>, <datasource>, and <repeated>.
     */
    private JsonObject parseElement(Element element) throws SAXException {
        Constants.ElementTag tag = Constants.ElementTag.fromString(element.getTagName().toLowerCase());

        // Handle <layout> tag specially - it includes another layout file
        // Supports formats: "namespace:path" (e.g., "my_mod:ui/layout") or legacy "filename" (e.g., "trade_item")
        if (Constants.ElementTag.LAYOUT.equals(tag)) {
            String layoutRef = element.getTextContent().trim();

            if (!layoutRef.isEmpty()) {
                return parseLayoutFile(layoutRef);
            }

            LOGGER.warn("<layout> tag has no layout reference");

            return null;
        }

        // Handle <datasource> tag - declare data sources
        if (Constants.ElementTag.DATASOURCE.equals(tag)) {
            parseDatasourceElement(element);

            return null; // Datasources don't create UI elements
        }

        JsonObject json = new JsonObject();

        // Map PART tag to container type (they're treated the same in output)
        String typeValue = tag == Constants.ElementTag.PART ? "container" : tag.value;
        json.addProperty("type", typeValue);

        // Parse attributes
        parseAttributes(element, json);

        // Store flex-grow separately from flex attributes (it goes on the element, not parent flexLayout)
        int flexGrow = 0;
        if (json.has("flex-grow")) {
            flexGrow = json.get("flex-grow").getAsInt();
            json.remove("flex-grow");
        }
        if (flexGrow > 0) {
            json.addProperty("flexGrow", flexGrow);
            LOGGER.debug("Element flex-grow set to: {}", flexGrow);
        }

        // Convert flex and align attributes to flexLayout object for containers
        if (json.has(Constants.PROP_FLEX) || json.has(Constants.PROP_ALIGN) || json.has("flexLayout")) {
            // Get or create flexLayout
            JsonObject flexLayout = json.has("flexLayout") ? json.getAsJsonObject("flexLayout") : new JsonObject();

            // Legacy "flex" attr maps to direction
            if (json.has(Constants.PROP_FLEX) && !flexLayout.has("direction")) {
                flexLayout.addProperty("direction", json.get(Constants.PROP_FLEX).getAsString().trim());
            }

            // Legacy "align" attr maps to align-items (cross-axis), not justify-content
            if (json.has(Constants.PROP_ALIGN) && !flexLayout.has("alignItems")) {
                flexLayout.addProperty("alignItems", json.get(Constants.PROP_ALIGN).getAsString().trim());
            }

            // Remove legacy original attributes if they exist
            if (json.has(Constants.PROP_FLEX))
                json.remove(Constants.PROP_FLEX);
            if (json.has(Constants.PROP_ALIGN))
                json.remove(Constants.PROP_ALIGN);

            if (!flexLayout.has("direction")) {
                flexLayout.addProperty("direction", Constants.FlexDirectionValue.COLUMN.value);
            }
            if (!flexLayout.has("justify")) {
                flexLayout.addProperty("justify", Constants.JustifyContentValue.FLEX_START.value);
            }
            if (!flexLayout.has("gap")) {
                flexLayout.addProperty("gap", 0);
            }

            // Transfer padding from style to flexLayout if present
            if (json.has(Constants.PROP_PADDING)) {
                int paddingValue = json.get(Constants.PROP_PADDING).getAsInt();
                JsonObject paddingObj = new JsonObject();
                paddingObj.addProperty(Constants.PROP_TOP, paddingValue);
                paddingObj.addProperty(Constants.PROP_RIGHT, paddingValue);
                paddingObj.addProperty(Constants.PROP_BOTTOM, paddingValue);
                paddingObj.addProperty(Constants.PROP_LEFT, paddingValue);
                flexLayout.add(Constants.PROP_PADDING, paddingObj);
                json.remove(Constants.PROP_PADDING); // Remove from top level since it's now in flexLayout
                LOGGER.debug("Transferred padding to flexLayout: {}", paddingValue);
            }

            json.add("flexLayout", flexLayout);
            LOGGER.debug("Container flex attributes converted: direction={}, justify={}, alignItems={}", flexLayout.has("direction") ? flexLayout.get("direction") : "column", flexLayout.has("justify") ? flexLayout.get("justify") : "flex-start", flexLayout.has("alignItems") ? flexLayout.get("alignItems") : "flex-start");
        }

        // Handle grid layout: if display="grid", ensure gridLayout object is properly set
        if (json.has(Constants.PROP_DISPLAY) && Constants.DisplayValue.GRID.value.equalsIgnoreCase(json.get(Constants.PROP_DISPLAY).getAsString())) {
            // If we have gridLayout from parseAttributes, make sure it's properly set
            if (!json.has("gridLayout")) {
                json.add("gridLayout", new JsonObject());
            }

            json.remove(Constants.PROP_DISPLAY); // Remove display attribute, it's converted to gridLayout
        }

        switch (tag) {
            case Constants.ElementTag.TEXT: {
                String textContent = element.getTextContent().trim();

                if (!textContent.isEmpty()) {
                    json.addProperty(Constants.PROP_TEXT, replacePlaceholders(textContent));
                }

                break;
            }
            case Constants.ElementTag.ITEM: {
                String textContent = element.getTextContent().trim();

                // Item content should be a Minecraft item ID (e.g., minecraft:diamond)
                // Always set the property, even if empty (for error handling)
                // Apply placeholder replacement to support {{placeholders}}

                String itemId = replacePlaceholders(textContent);
                json.addProperty(Constants.PROP_ITEM, itemId);
                LOGGER.debug("Item element set to: {}", itemId);

                break;
            }
            case Constants.ElementTag.BUTTON: {
                String textContent = element.getTextContent().trim();

                if (!textContent.isEmpty()) {
                    json.addProperty(Constants.PROP_LABEL, replacePlaceholders(textContent));
                }

                break;
            }
            default: {
                // For container types, parse child elements
                JsonArray children = new JsonArray();
                NodeList childNodes = element.getChildNodes();

                for (int i = 0; i < childNodes.getLength(); i++) {
                    org.w3c.dom.Node node = childNodes.item(i);
                    if (node.getNodeType() == org.w3c.dom.Node.ELEMENT_NODE) {
                        Element childElement = (Element) node;
                        Constants.ElementTag childTag = Constants.ElementTag.fromString(childElement.getTagName().toLowerCase());

                        switch (childTag) {
                            case Constants.ElementTag.DATASOURCE: {
                                parseDatasourceElement(childElement);
                                break;
                            }
                            case Constants.ElementTag.REPEATED: {
                                handleRepeatedElement(childElement, children);
                                break;
                            }
                            case Constants.ElementTag.LAYOUT: {
                                String layoutRef = childElement.getTextContent().trim();
                                if (!layoutRef.isEmpty()) {
                                    JsonObject layoutJson = parseLayoutFile(layoutRef);
                                    if (layoutJson != null) {
                                        children.add(layoutJson);
                                    }
                                }
                                break;
                            }
                            default: {
                                JsonObject childJson = parseElement(childElement);
                                if (childJson != null) {
                                    children.add(childJson);
                                }
                                break;
                            }
                        }
                    }
                }

                if (children.size() > 0) {
                    json.add("children", children);
                }

                break;
            }
        }

        return json;
    }

    /**
     * Parse a datasource element declaration. Datasources define where data comes from - NO JAVA CODE CHANGES NEEDED!
     *
     * Supports two path formats: 1. "namespace:path" (e.g., "my_mod:lists/trades.json") - resolves to data/my_mod/lists/trades.json 2. "path" (e.g., "slml/lists/trades.json") - LEGACY, resolves to data/slml/lists/trades.json
     *
     * Optional property attribute uses dot notation to extract nested values: - property="trades" - extracts the "trades" property from root - property="professions.blacksmith.trades" - traverses nested path
     *
     * Both path and property attributes support {{placeholder}} substitution: - path="vwam:professions/{{profession}}.json" - resolves using placeholder value - property="{{data_type}}.items" - extracts property using placeholder
     *
     * Format: <datasource id="trades" path="my_mod:lists/trades.json" property="trades" format="json-array" cache="true"/>
     */
    private void parseDatasourceElement(Element datasourceElement) {
        String id = datasourceElement.getAttribute(Constants.PROP_ID);
        String pathRef = datasourceElement.getAttribute(Constants.PROP_PATH);
        String propertyPath = datasourceElement.getAttribute(Constants.PROP_PROPERTY);
        String formatAttr = datasourceElement.getAttribute(Constants.PROP_FORMAT);
        String cacheAttr = datasourceElement.getAttribute(Constants.PROP_CACHE);

        if (id == null || id.isEmpty()) {
            LOGGER.warn("<datasource> missing required 'id' attribute");
            return;
        }

        if (pathRef == null || pathRef.isEmpty()) {
            LOGGER.warn("<datasource> missing required 'path' attribute");
            return;
        }

        // Replace placeholders in path and property BEFORE using them
        pathRef = replacePlaceholders(pathRef);
        if (propertyPath != null && !propertyPath.isEmpty()) {
            propertyPath = replacePlaceholders(propertyPath);
        }

        // Validate and parse format attribute (default: json-array)
        String format = (formatAttr != null && !formatAttr.isEmpty()) ? formatAttr : Constants.DataFormatValue.JSON_ARRAY.value;
        if (!Constants.DataFormatValue.JSON_ARRAY.value.equals(format) && !Constants.DataFormatValue.JSON_OBJECT.value.equals(format)) {
            LOGGER.warn("<datasource> unsupported format '{}', using 'json-array' instead", format);
            format = Constants.DataFormatValue.JSON_ARRAY.value;
        }

        // Parse cache attribute (default: true)
        boolean cache = cacheAttr == null || cacheAttr.isEmpty() || !"false".equalsIgnoreCase(cacheAttr);

        if (propertyPath != null && !propertyPath.isEmpty()) {
            LOGGER.debug("Declared datasource '{}' at path '{}' with property '{}' (format: {}, cache: {})", id, pathRef, propertyPath, format, cache);
        } else {
            LOGGER.debug("Declared datasource '{}' at path '{}' (format: {}, cache: {})", id, pathRef, format, cache);
        }

        // Store path for later loading (along with cache setting)
        this.datasourcePaths.put(id, pathRef);

        // Load data - respect cache setting
        // If cache=false, always load. If cache=true, only load if not already cached
        boolean shouldLoad = !cache || !this.loadedDatasources.containsKey(id);

        if (shouldLoad) {
            JsonArray data = loadJsonFileWithProperty(pathRef, propertyPath);
            if (data != null) {
                this.loadedDatasources.put(id, data);
                if (cache) {
                    LOGGER.debug("Loaded and cached datasource '{}' with {} items", id, data.size());
                } else {
                    LOGGER.debug("Loaded datasource '{}' with {} items (caching disabled)", id, data.size());
                }
            } else {
                if (propertyPath != null && !propertyPath.isEmpty()) {
                    LOGGER.error("Failed to load datasource '{}' from path '{}' with property '{}'", id, pathRef, propertyPath);
                } else {
                    LOGGER.error("Failed to load datasource '{}' from path '{}'", id, pathRef);
                }
            }
        } else {
            LOGGER.debug("Using cached datasource '{}'", id);
        }
    }

    /**
     * Handle <repeated> elements which can dynamically generate children.
     *
     * NEW V2.0: Uses datasource attribute instead of dict placeholder Example: <repeated datasource="trades_data"> <layout>trade_item</layout> </repeated>
     *
     * LEGACY V1.0: Still supports dict attribute for backward compatibility Example: <repeated dict="{{available_trades}}"> <layout>trade_item</layout> </repeated>
     */
    private void handleRepeatedElement(Element repeatedElement, JsonArray childrenArray) throws SAXException {
        // Try new datasource attribute first
        String datasourceId = repeatedElement.getAttribute(Constants.PROP_DATASOURCE);

        if (datasourceId != null && !datasourceId.isEmpty()) {
            // NEW V2.0 WAY - Use datasource reference
            handleRepeatedWithDatasource(repeatedElement, childrenArray, datasourceId);
            return;
        }

        // Fall back to legacy dict attribute
        String dictAttr = repeatedElement.getAttribute(Constants.PROP_DICT);
        if (dictAttr != null && !dictAttr.isEmpty()) {
            LOGGER.debug("Using legacy 'dict' attribute - consider migrating to <datasource>");
            handleRepeatedWithDict(repeatedElement, childrenArray, dictAttr);
            return;
        }

        LOGGER.warn("<repeated> element must have either 'datasource' or 'dict' attribute");
    }

    /**
     * Handle <repeated> with datasource attribute (v2.0 way - RECOMMENDED). References a <datasource> element by id.
     */
    private void handleRepeatedWithDatasource(Element repeatedElement, JsonArray childrenArray, String datasourceId) throws SAXException {
        JsonArray datasourceData = this.loadedDatasources.get(datasourceId);

        if (datasourceData == null) {
            LOGGER.error("Datasource '{}' not found or not loaded", datasourceId);
            return;
        }

        if (datasourceData.size() == 0) {
            LOGGER.debug("Datasource '{}' is empty, no items to repeat", datasourceId);
            return;
        }

        LOGGER.debug("Processing repeated element with datasource '{}' containing {} items", datasourceId, datasourceData.size());

        // Get child elements of <repeated> (should contain <layout> tags)
        NodeList childNodes = repeatedElement.getChildNodes();

        for (JsonElement item : datasourceData) {
            // For each item in the array, process all child elements
            for (int i = 0; i < childNodes.getLength(); i++) {
                org.w3c.dom.Node node = childNodes.item(i);
                if (node.getNodeType() == org.w3c.dom.Node.ELEMENT_NODE) {
                    Element childElement = (Element) node;
                    Constants.ElementTag childTag = Constants.ElementTag.fromString(childElement.getTagName().toLowerCase());

                    // Create a new parser with datasource item placeholders
                    XMLLayoutParser itemParser = new XMLLayoutParser();
                    itemParser.placeholders.putAll(this.placeholders);
                    itemParser.datasourcePaths.putAll(this.datasourcePaths);
                    itemParser.loadedDatasources.putAll(this.loadedDatasources);

                    // Add item properties as placeholders
                    if (item.isJsonObject()) {
                        JsonObject itemObj = item.getAsJsonObject();
                        for (String key : itemObj.keySet()) {
                            JsonElement value = itemObj.get(key);
                            if (value == null) {
                                LOGGER.warn("Null value for placeholder key: {}", key);
                                itemParser.placeholders.put(key, "");
                                continue;
                            }
                            // Extract actual value from JsonElement
                            if (value.isJsonPrimitive()) {
                                String strValue = value.getAsString();
                                itemParser.placeholders.put(key, strValue);
                                LOGGER.debug("Placeholder: {} = {}", key, strValue);
                            } else if (value.isJsonObject()) {
                                String strValue = value.getAsJsonObject().toString();
                                itemParser.placeholders.put(key, strValue);
                                LOGGER.debug("Placeholder (object): {} = {}", key, strValue);
                            } else if (value.isJsonArray()) {
                                String strValue = value.getAsJsonArray().toString();
                                itemParser.placeholders.put(key, strValue);
                                LOGGER.debug("Placeholder (array): {} = {}", key, strValue);
                            } else {
                                LOGGER.warn("Unknown JsonElement type for key {}: {}", key, value.getClass());
                            }
                        }
                    }

                    // Parse child element with item placeholders
                    if (Constants.ElementTag.LAYOUT.equals(childTag)) {
                        String layoutFileName = childElement.getTextContent().trim();
                        if (!layoutFileName.isEmpty()) {
                            JsonObject layoutJson = itemParser.parseLayoutFile(layoutFileName);
                            if (layoutJson != null) {
                                childrenArray.add(layoutJson);
                            }
                        }
                    } else {
                        JsonObject childJson = itemParser.parseElement(childElement);
                        if (childJson != null) {
                            childrenArray.add(childJson);
                        }
                    }
                }
            }
        }
    }

    /**
     * Handle <repeated> with dict attribute (v1.0 legacy way - DEPRECATED). Kept for backward compatibility but should migrate to datasource.
     */
    private void handleRepeatedWithDict(Element repeatedElement, JsonArray childrenArray, String dictAttr) throws SAXException {
        // First, replace placeholders in the dict attribute
        String processedDict = replacePlaceholders(dictAttr);
        LOGGER.debug("Processing repeated with dict: {}", processedDict);

        // Try to parse as JSON first
        JsonArray dictArray = null;
        try {
            dictArray = GSON.fromJson(processedDict, JsonArray.class);
        } catch (Exception e) {
            // Not valid JSON, try as file path
            LOGGER.debug("Dict is not JSON, attempting to load from file: {}", processedDict);
            dictArray = loadJsonFile(processedDict);
        }

        if (dictArray != null && dictArray.size() > 0) {
            LOGGER.debug("Loaded {} items from dict", dictArray.size());

            // Get child elements of <repeated> (should contain <layout> tags)
            NodeList childNodes = repeatedElement.getChildNodes();

            for (JsonElement item : dictArray) {
                // For each item in the array, process all child elements
                for (int i = 0; i < childNodes.getLength(); i++) {
                    org.w3c.dom.Node node = childNodes.item(i);
                    if (node.getNodeType() == org.w3c.dom.Node.ELEMENT_NODE) {
                        Element childElement = (Element) node;
                        Constants.ElementTag childTag = Constants.ElementTag.fromString(childElement.getTagName().toLowerCase());

                        // Create a new parser with dict item placeholders
                        XMLLayoutParser itemParser = new XMLLayoutParser();
                        itemParser.placeholders.putAll(this.placeholders);

                        // Add item properties as placeholders
                        if (item.isJsonObject()) {
                            JsonObject itemObj = item.getAsJsonObject();
                            for (String key : itemObj.keySet()) {
                                JsonElement value = itemObj.get(key);
                                if (value == null) {
                                    LOGGER.warn("Null value for placeholder key: {}", key);
                                    itemParser.placeholders.put(key, "");
                                    continue;
                                }
                                // Extract actual value from JsonElement
                                if (value.isJsonPrimitive()) {
                                    String strValue = value.getAsString();
                                    itemParser.placeholders.put(key, strValue);
                                    LOGGER.debug("Placeholder: {} = {}", key, strValue);
                                } else if (value.isJsonObject()) {
                                    String strValue = value.getAsJsonObject().toString();
                                    itemParser.placeholders.put(key, strValue);
                                    LOGGER.debug("Placeholder (object): {} = {}", key, strValue);
                                } else if (value.isJsonArray()) {
                                    String strValue = value.getAsJsonArray().toString();
                                    itemParser.placeholders.put(key, strValue);
                                    LOGGER.debug("Placeholder (array): {} = {}", key, strValue);
                                } else {
                                    LOGGER.warn("Unknown JsonElement type for key {}: {}", key, value.getClass());
                                }
                            }
                        }

                        // Parse child element with item placeholders
                        if (Constants.ElementTag.LAYOUT.equals(childTag)) {
                            String layoutRef = childElement.getTextContent().trim();
                            if (!layoutRef.isEmpty()) {
                                JsonObject layoutJson = itemParser.parseLayoutFile(layoutRef);
                                if (layoutJson != null) {
                                    childrenArray.add(layoutJson);
                                }
                            }
                        } else {
                            JsonObject childJson = itemParser.parseElement(childElement);
                            if (childJson != null) {
                                childrenArray.add(childJson);
                            }
                        }
                    }
                }
            }
        } else {
            LOGGER.error("Failed to parse dict attribute or dict is empty: {}", processedDict);
        }
    }

    /**
     * Load a JSON file from resources and parse it into a JsonArray. Supports namespace-based file references.
     *
     * Supports two path formats: 1. "namespace:path" (e.g., "my_mod:lists/trades.json") - resolves to data/my_mod/lists/trades.json 2. "path" (e.g., "slml/lists/trades.json") - LEGACY, resolves to data/slml/lists/trades.json
     *
     * @param fileRef File reference in format "namespace:path" or legacy path format
     * @return JsonArray loaded from the file, or null if not found/not an array
     */
    /**
     * Load a JSON file from resources and parse it into a JsonArray. Supports namespace-based file references. This is a legacy wrapper that uses loadJsonFileAsElement and ensures the result is an array.
     *
     * @param fileRef File reference in format "namespace:path" or legacy path format
     * @return JsonArray loaded from the file, or null if not found/not an array
     */
    private JsonArray loadJsonFile(String fileRef) {
        JsonElement element = loadJsonFileAsElement(fileRef);
        if (element != null && element.isJsonArray()) {
            return element.getAsJsonArray();
        }
        return null;
    }

    /**
     * Load a JSON file from resources and parse it into a JsonElement (object or array). Supports namespace-based file references. Includes caching for performance.
     *
     * Supports two path formats: 1. "namespace:path" (e.g., "my_mod:lists/trades.json") - resolves to data/my_mod/lists/trades.json 2. "path" (e.g., "slml/lists/trades.json") - LEGACY, resolves to data/slml/lists/trades.json
     *
     * @param fileRef File reference in format "namespace:path" or legacy path format
     * @return JsonElement (object or array) loaded from the file, or null if not found
     */
    private JsonElement loadJsonFileAsElement(String fileRef) {
        if (fileRef == null || fileRef.trim().isEmpty()) {
            return null;
        }

        String ref = fileRef.trim();
        String normalizedPath;

        // Check if using new namespace:path format
        if (ref.contains(":")) {
            String[] parts = ref.split(":", 2);
            String namespace = parts[0].trim();
            String path = parts[1].trim();

            if (namespace.isEmpty() || path.isEmpty()) {
                LOGGER.error("Invalid datasource path format: {}. Expected 'namespace:path'", ref);
                return null;
            }

            // Construct resource path from namespace:path
            normalizedPath = "data/" + namespace + "/" + path;
            LOGGER.debug("Resolved datasource reference '{}' to resource path: {}", ref, normalizedPath);
        } else {
            // LEGACY: Simple path, ensure it starts with "data/"
            if (!ref.startsWith("data/")) {
                normalizedPath = "data/" + ref;
            } else {
                normalizedPath = ref;
            }
            LOGGER.debug("Using legacy datasource path '{}', resolved to: {}", ref, normalizedPath);
        }

        // Check global cache first
        if (JSON_FILE_CACHE.containsKey(normalizedPath)) {
            LOGGER.debug("Using cached JSON from: {}", normalizedPath);
            return JSON_FILE_CACHE.get(normalizedPath);
        }

        try {
            try (InputStream inputStream = RESOURCE_LOADER.getResourceAsStream(normalizedPath)) {
                if (inputStream != null) {
                    try (InputStreamReader reader = new InputStreamReader(inputStream, StandardCharsets.UTF_8)) {
                        JsonElement element = GSON.fromJson(reader, JsonElement.class);
                        if (element != null) {
                            JSON_FILE_CACHE.put(normalizedPath, element);
                            LOGGER.debug("Loaded and cached JSON from: {} (type: {})", normalizedPath, element.isJsonObject() ? "object" : element.isJsonArray() ? "array" : "primitive");
                            return element;
                        }
                    }
                }
            }
        } catch (Exception e) {
            LOGGER.error("Failed to load JSON file: {}", normalizedPath, e);
        }

        LOGGER.warn("JSON file not found or could not be parsed: {}", normalizedPath);
        return null;
    }

    /**
     * Load a JSON file and optionally extract a nested property using dot notation.
     *
     * @param fileRef File reference in format "namespace:path" or legacy path format
     * @param propertyPath Optional dot-notation path to extract from the JSON (e.g., "trades" or "a.b.c")
     * @return JsonArray from the file or the extracted property, or null if not found/not an array
     */
    private JsonArray loadJsonFileWithProperty(String fileRef, String propertyPath) {
        JsonElement element = loadJsonFileAsElement(fileRef);

        if (element == null) {
            return null;
        }

        // If property path is specified, traverse to that property
        if (propertyPath != null && !propertyPath.isEmpty()) {
            JsonElement extracted = getNestedProperty(element, propertyPath);
            if (extracted == null) {
                LOGGER.error("Property '{}' not found in JSON file: {}", propertyPath, fileRef);
                return null;
            }
            element = extracted;
        }

        // Ensure the final result is a JsonArray
        if (!element.isJsonArray()) {
            LOGGER.error("JSON element is not an array. Expected array, got: {}", element.isJsonObject() ? "object" : element.isJsonPrimitive() ? "primitive" : "unknown");
            return null;
        }

        return element.getAsJsonArray();
    }

    /**
     * Extract a nested property from a JsonElement using dot notation path. For example: "trades" or "professions.blacksmith.trades"
     *
     * @param element The root JsonElement to traverse
     * @param propertyPath Dot-notation path (e.g., "trades" or "a.b.c")
     * @return The JsonElement at the specified path, or null if not found
     */
    private JsonElement getNestedProperty(JsonElement element, String propertyPath) {
        if (element == null || propertyPath == null || propertyPath.isEmpty()) {
            return null;
        }

        String[] parts = propertyPath.split("\\.");
        JsonElement current = element;

        for (String part : parts) {
            if (current == null) {
                return null;
            }

            if (current.isJsonObject()) {
                current = current.getAsJsonObject().get(part);
            } else {
                LOGGER.warn("Cannot traverse property '{}' - current element is not an object", part);
                return null;
            }
        }

        return current;
    }

    /**
     * Load an XML layout file from resources and parse it. Maintains placeholder context from the parent parser. Uses static cache to avoid redundant file I/O.
     *
     * Supports two formats: 1. "namespace:path" (e.g., "my_mod:ui/layout") - resolves to data/my_mod/ui/layout.xml 2. "filename" (e.g., "trade_item") - LEGACY, resolves to data/slml/ui/trade_item.xml
     *
     * @param layoutRef The layout reference in format "namespace:path" or just a filename
     * @return JsonObject representing the layout, or null if not found
     */
    private JsonObject parseLayoutFile(String layoutRef) {
        if (layoutRef == null || layoutRef.trim().isEmpty()) {
            return null;
        }

        String ref = layoutRef.trim();
        String resourcePath;

        // Check if using new namespace:path format
        if (ref.contains(":")) {
            String[] parts = ref.split(":", 2);
            String namespace = parts[0].trim();
            String path = parts[1].trim();

            if (namespace.isEmpty() || path.isEmpty()) {
                LOGGER.error("Invalid layout reference format: {}. Expected 'namespace:path'", ref);
                return null;
            }

            // Construct resource path from namespace:path
            if (!path.endsWith(".xml")) {
                path += ".xml";
            }
            resourcePath = "data/" + namespace + "/" + path;
            LOGGER.debug("Resolved layout reference '{}' to resource path: {}", ref, resourcePath);
        } else {
            // LEGACY: Simple filename, resolve to default slml/ui path
            String fileName = ref;
            if (!fileName.endsWith(".xml")) {
                fileName += ".xml";
            }
            resourcePath = "data/slml/ui/" + fileName;
            LOGGER.debug("Using legacy layout filename '{}', resolved to: {}", ref, resourcePath);
        }

        // Check cache first - return cached layout with placeholder applied
        if (LAYOUT_CACHE.containsKey(resourcePath)) {
            LOGGER.debug("Using cached layout from: {}", resourcePath);
            JsonObject cachedLayout = LAYOUT_CACHE.get(resourcePath);
            // Apply this parser's placeholders to the cached layout
            return applyPlaceholdersToJson(cachedLayout);
        }

        try {
            try (InputStream inputStream = RESOURCE_LOADER.getResourceAsStream(resourcePath)) {
                if (inputStream != null) {
                    // Create a child parser that inherits placeholders and datasources from parent
                    XMLLayoutParser childParser = new XMLLayoutParser();
                    childParser.placeholders.putAll(this.placeholders);
                    childParser.datasourcePaths.putAll(this.datasourcePaths);
                    childParser.loadedDatasources.putAll(this.loadedDatasources);

                    JsonObject layoutJson = childParser.parseXmlStream(inputStream);
                    if (layoutJson != null) {
                        // Cache the parsed layout for future use
                        LAYOUT_CACHE.put(resourcePath, layoutJson);
                        LOGGER.debug("Loaded and cached layout from file: {}", resourcePath);
                        return layoutJson;
                    }
                }
            }
        } catch (Exception e) {
            LOGGER.error("Failed to load layout file: {}", resourcePath, e);
        }

        LOGGER.warn("Layout file not found: {}", resourcePath);
        return null;
    }

    /**
     * Parse XML attributes into JsonObject properties.
     */
    private void parseAttributes(Element element, JsonObject json) {
        org.w3c.dom.NamedNodeMap attributes = element.getAttributes();

        // Collect flex and grid attributes for later processing
        JsonObject flexAttrs = new JsonObject();
        JsonObject gridAttrs = new JsonObject();

        for (int i = 0; i < attributes.getLength(); i++) {
            org.w3c.dom.Attr attr = (org.w3c.dom.Attr) attributes.item(i);
            String name = attr.getName().toLowerCase();
            String value = attr.getValue();

            // Replace placeholders in attribute values
            value = replacePlaceholders(value);

            // Handle special attributes
            switch (name) {
                case Constants.PROP_X, Constants.PROP_Y, Constants.PROP_WIDTH, Constants.PROP_HEIGHT -> {
                    // Try to parse as number, otherwise keep as string
                    if (isNumericOrPercentage(value)) {
                        if (value.endsWith("%")) {
                            json.addProperty(name, value);
                        } else {
                            try {
                                json.addProperty(name, Integer.parseInt(value));
                            } catch (NumberFormatException e) {
                                json.addProperty(name, value);
                            }
                        }
                    } else {
                        json.addProperty(name, value);
                    }
                }
                case Constants.PROP_STYLE -> {
                    // Parse semicolon-separated style string into JSON object
                    JsonObject styleObj = parseStyleString(value);
                    if (styleObj != null && styleObj.size() > 0) {
                        json.add(Constants.PROP_STYLE, styleObj);
                    }
                }
                case Constants.PROP_ID, Constants.PROP_FLEX, Constants.PROP_ALIGN, Constants.PROP_NAME, Constants.PROP_VANILLA -> json.addProperty(name, value);
                case Constants.PROP_FLEX_GROW -> json.addProperty(name, parseInt(value, 1));

                // Flexbox attributes
                case Constants.PROP_FLEX_DIRECTION -> flexAttrs.addProperty("direction", value);
                case Constants.PROP_JUSTIFY_CONTENT -> flexAttrs.addProperty("justify", value);
                case Constants.PROP_ALIGN_ITEMS -> flexAttrs.addProperty("alignItems", value);
                case Constants.PROP_ALIGN_CONTENT -> flexAttrs.addProperty("alignContent", value);
                case Constants.PROP_FLEX_WRAP -> flexAttrs.addProperty("wrap", value);
                case Constants.PROP_GAP -> flexAttrs.addProperty("gap", parseInt(value, 0));
                case Constants.PROP_ROW_GAP -> flexAttrs.addProperty("rowGap", parseInt(value, 0));
                case Constants.PROP_COLUMN_GAP -> flexAttrs.addProperty("columnGap", parseInt(value, 0));
                case Constants.PROP_FLEX_SHRINK -> json.addProperty(Constants.PROP_FLEX_SHRINK, parseInt(value, 1));
                case Constants.PROP_FLEX_BASIS -> json.addProperty(Constants.PROP_FLEX_BASIS, value);
                case Constants.PROP_ORDER -> json.addProperty(Constants.PROP_ORDER, parseInt(value, 0));
                case Constants.PROP_ALIGN_SELF -> json.addProperty(Constants.PROP_ALIGN_SELF, value);
                case Constants.PROP_JUSTIFY_SELF -> json.addProperty(Constants.PROP_JUSTIFY_SELF, value);

                // Margin and padding attributes
                case Constants.PROP_MARGIN -> json.addProperty(Constants.PROP_MARGIN, value);
                case Constants.PROP_MARGIN_TOP -> json.addProperty(Constants.PROP_MARGIN_TOP, parseInt(value, 0));
                case Constants.PROP_MARGIN_RIGHT -> json.addProperty(Constants.PROP_MARGIN_RIGHT, parseInt(value, 0));
                case Constants.PROP_MARGIN_BOTTOM -> json.addProperty(Constants.PROP_MARGIN_BOTTOM, parseInt(value, 0));
                case Constants.PROP_MARGIN_LEFT -> json.addProperty(Constants.PROP_MARGIN_LEFT, parseInt(value, 0));
                case Constants.PROP_PADDING -> json.addProperty(Constants.PROP_PADDING, value);
                case Constants.PROP_PADDING_TOP -> json.addProperty(Constants.PROP_PADDING_TOP, parseInt(value, 0));
                case Constants.PROP_PADDING_RIGHT -> json.addProperty(Constants.PROP_PADDING_RIGHT, parseInt(value, 0));
                case Constants.PROP_PADDING_BOTTOM -> json.addProperty(Constants.PROP_PADDING_BOTTOM, parseInt(value, 0));
                case Constants.PROP_PADDING_LEFT -> json.addProperty(Constants.PROP_PADDING_LEFT, parseInt(value, 0));

                // Grid attributes
                case Constants.PROP_DISPLAY -> {
                    json.addProperty(Constants.PROP_DISPLAY, value);
                    if (Constants.DisplayValue.GRID.value.equalsIgnoreCase(value)) {
                        // Will be converted to gridLayout object below
                    }
                }
                case Constants.PROP_GRID_TEMPLATE_COLUMNS -> gridAttrs.addProperty("templateColumns", value);
                case Constants.PROP_GRID_TEMPLATE_ROWS -> gridAttrs.addProperty("templateRows", value);
                case Constants.PROP_GRID_AUTO_FLOW -> gridAttrs.addProperty("autoFlow", value);
                case Constants.PROP_GRID_AUTO_COLUMNS -> gridAttrs.addProperty("autoColumns", value);
                case Constants.PROP_GRID_AUTO_ROWS -> gridAttrs.addProperty("autoRows", value);
                case Constants.PROP_GRID_GAP -> gridAttrs.addProperty("gap", value);
                case Constants.PROP_GRID_COLUMN_GAP -> gridAttrs.addProperty("columnGap", parseInt(value, 0));
                case Constants.PROP_GRID_ROW_GAP -> gridAttrs.addProperty("rowGap", parseInt(value, 0));
                case Constants.PROP_GRID_COLUMN -> json.addProperty(Constants.PROP_GRID_COLUMN, value);
                case Constants.PROP_GRID_ROW -> json.addProperty(Constants.PROP_GRID_ROW, value);
                case Constants.PROP_GRID_COLUMN_SPAN -> json.addProperty(Constants.PROP_GRID_COLUMN_SPAN, parseInt(value, 1));
                case Constants.PROP_GRID_ROW_SPAN -> json.addProperty(Constants.PROP_GRID_ROW_SPAN, parseInt(value, 1));
                case Constants.PROP_JUSTIFY_ITEMS -> gridAttrs.addProperty("justifyItems", value);

                default -> json.addProperty(name, value);
            }
        }

        // Apply collected flex attributes if any were found
        if (flexAttrs.size() > 0) {
            // Merge with existing flexLayout if present
            if (!json.has("flexLayout")) {
                json.add("flexLayout", new JsonObject());
            }
            JsonObject flexLayout = json.getAsJsonObject("flexLayout");
            for (String key : flexAttrs.keySet()) {
                flexLayout.add(key, flexAttrs.get(key));
            }
        }

        // Apply collected grid attributes if any were found
        if (gridAttrs.size() > 0) {
            json.add("gridLayout", gridAttrs);
        }
    }

    /**
     * Parse an integer from a string, with a default fallback value.
     */
    private int parseInt(String value, int defaultValue) {
        try {
            return Integer.parseInt(value);
        } catch (NumberFormatException e) {
            return defaultValue;
        }
    }

    /**
     * Check if a string represents a number or percentage.
     */
    private boolean isNumericOrPercentage(String value) {
        if (value.endsWith("%")) {
            return true;
        }
        try {
            Integer.parseInt(value);
            return true;
        } catch (NumberFormatException e) {
            try {
                Double.parseDouble(value);
                return true;
            } catch (NumberFormatException e2) {
                return false;
            }
        }
    }

    /**
     * Replace all {{key}} placeholders in a string with their values.
     *
     * Placeholder Resolution Order: 1. Check runtime placeholders (from Java code) 2. Check datasource item properties (if in repeated context) 3. If not found, mark as MISSING_PLACEHOLDER
     */
    private String replacePlaceholders(String text) {
        if (text == null || !text.contains("{{")) {
            return text;
        }

        String result = text;
        int startIdx = 0;
        boolean replacementMade = false;

        while ((startIdx = result.indexOf("{{", startIdx)) != -1) {
            int endIdx = result.indexOf("}}", startIdx);
            if (endIdx == -1)
                break;

            String key = result.substring(startIdx + 2, endIdx);
            String replacement;

            if (placeholders.containsKey(key)) {
                Object placeholderValue = placeholders.get(key);
                replacement = String.valueOf(placeholderValue);
                LOGGER.debug("Replacing placeholder {{{}}} with value: {}", key, replacement);
                replacementMade = true;
            } else {
                replacement = "MISSING_PLACEHOLDER:" + key;
                LOGGER.warn("Placeholder key not found: {}. Available keys: {}", key, placeholders.keySet());
            }

            result = result.substring(0, startIdx) + replacement + result.substring(endIdx + 2);
            startIdx += replacement.length();
        }

        if (replacementMade) {
            LOGGER.debug("Placeholder replacement result: {} -> {}", text, result);
        }

        return result;
    }

    /**
     * Apply this parser's placeholders to a cached layout by replacing placeholders in the JSON structure. Creates a deep copy to avoid modifying the cached version.
     */
    private JsonObject applyPlaceholdersToJson(JsonObject original) {
        // Deep copy the JSON object
        String json = original.toString();
        JsonObject copy = GSON.fromJson(json, JsonObject.class);

        // Replace all placeholders in the copy
        replaceJsonPlaceholders(copy);

        return copy;
    }

    /**
     * Recursively replace placeholders in JSON structure.
     */
    private void replaceJsonPlaceholders(JsonElement element) {
        if (element.isJsonObject()) {
            JsonObject obj = element.getAsJsonObject();
            for (String key : new java.util.HashSet<>(obj.keySet())) {
                JsonElement val = obj.get(key);
                if (val.isJsonPrimitive() && val.getAsJsonPrimitive().isString()) {
                    String str = val.getAsString();
                    String replaced = replacePlaceholders(str);
                    if (!str.equals(replaced)) {
                        obj.addProperty(key, replaced);
                    }
                } else if (val.isJsonObject() || val.isJsonArray()) {
                    replaceJsonPlaceholders(val);
                }
            }
        } else if (element.isJsonArray()) {
            JsonArray arr = element.getAsJsonArray();
            for (int i = 0; i < arr.size(); i++) {
                replaceJsonPlaceholders(arr.get(i));
            }
        }
    }

    /**
     * Parse a semicolon-separated style string into a JsonObject. Format: "backgroundColor:#FFFFFF;color:#000000;fontSize:12;padding:4"
     *
     * Supported properties: • Colors: backgroundColor, borderColor, color (#RRGGBB) • Sizing: fontSize, padding, margin, borderWidth (integers) • Text: textAlign, fontWeight, fontStyle (strings)
     *
     * @param styleString The style string to parse
     * @return JsonObject with parsed styles, or null if empty
     */
    private JsonObject parseStyleString(String styleString) {
        if (styleString == null || styleString.trim().isEmpty()) {
            return null;
        }

        JsonObject styleObj = new JsonObject();
        String[] properties = styleString.split(";");

        for (String property : properties) {
            String trimmed = property.trim();
            if (trimmed.isEmpty()) {
                continue;
            }

            int colonIdx = trimmed.indexOf(":");
            if (colonIdx <= 0) {
                LOGGER.warn("Invalid style property (missing colon): {}", trimmed);
                continue;
            }

            String key = trimmed.substring(0, colonIdx).trim();
            String value = trimmed.substring(colonIdx + 1).trim();

            if (key.isEmpty() || value.isEmpty()) {
                LOGGER.warn("Invalid style property (empty key or value): {}", trimmed);
                continue;
            }

            // Try to parse as number, otherwise keep as string
            try {
                if (value.contains(".")) {
                    styleObj.addProperty(key, Double.parseDouble(value));
                } else {
                    styleObj.addProperty(key, Integer.parseInt(value));
                }
            } catch (NumberFormatException e) {
                // Not a number, treat as string
                styleObj.addProperty(key, value);
            }
        }

        return styleObj.size() > 0 ? styleObj : null;
    }
}
