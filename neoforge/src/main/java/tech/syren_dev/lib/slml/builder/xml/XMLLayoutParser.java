package tech.syren_dev.lib.slml.builder.xml;

import com.google.gson.JsonObject;
import net.minecraft.resources.ResourceLocation;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.Gson;
import tech.syren_dev.lib.slml.builder.PlaceholderEngine;
import tech.syren_dev.lib.slml.helpers.Constants;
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
 * Core XML parser for SLML layouts.
 *
 * <p>This parser converts XML into either:
 * <ul>
 *   <li>a normalized JSON representation used by legacy conversion paths, or</li>
 *   <li>a DOM {@link Element} tree consumed directly by the XML-first element builders.</li>
 * </ul>
 *
 * <p>It also manages runtime placeholder values, datasource declarations, and nested
 * layout inclusion (for reusable layout fragments).
 */
public class XMLLayoutParser {
    private static final Logger LOGGER = LoggerFactory.getLogger("SLML:XMLLayoutParser");

    private static final Gson GSON = new Gson();
    private static final ClassLoader RESOURCE_LOADER = XMLLayoutParser.class.getClassLoader();

    
    private static final Map<String, JsonObject> LAYOUT_CACHE = new HashMap<>();
    private static final Map<String, JsonElement> JSON_FILE_CACHE = new HashMap<>();

    private final Map<String, Object> placeholders; 
    private final Map<String, String> datasourcePaths; 
    private final Map<String, JsonArray> loadedDatasources; 

    /**
     * Creates a parser with empty placeholder and datasource caches.
     */
    public XMLLayoutParser() {
        this.placeholders = new HashMap<>();
        this.datasourcePaths = new HashMap<>();
        this.loadedDatasources = new HashMap<>();
    }

    /**
     * Sets or replaces a single placeholder value.
     *
     * @param key placeholder key referenced by layout templates
     * @param value runtime value injected during placeholder resolution
     */
    public void setPlaceholder(String key, Object value) {
        this.placeholders.put(key, value);
    }

    /**
     * Merges multiple placeholder values into the parser context.
     *
     * @param placeholders map of placeholder keys to runtime values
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
     * Returns datasource content currently cached under the given ID.
     *
     * @param datasourceId datasource ID declared in XML
     * @return cached datasource array, or {@code null} if not found
     */
    public JsonArray getDatasource(String datasourceId) {
        return this.loadedDatasources.get(datasourceId);
    }

    /**
     * Sets datasource content for a declared datasource ID.
     *
     * @param datasourceId datasource ID declared in XML
     * @param data runtime rows for repeated/layout-bound rendering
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
    }

    /**
     * Exposes the mutable datasource cache map.
     *
     * <p>Prefer {@link #setDatasource(String, JsonArray)} for normal usage.
     *
     * @return internal datasource cache map keyed by datasource ID
     */
    public Map<String, JsonArray> getLoadedDatasources() {
        return this.loadedDatasources;
    }

    /**
     * Creates a hardened {@link DocumentBuilderFactory} with external entity processing disabled.
     *
     * @return configured document builder factory
     */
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
     * Parses an XML layout string into normalized JSON layout data.
     *
     * @param xmlString raw XML document text
     * @return parsed JSON layout root, or {@code null} if parsing fails
     */
    public JsonObject parseXmlString(String xmlString) {
        var factory = this.getBuilderFactory();

        try {
            DocumentBuilder builder = factory.newDocumentBuilder();
            InputSource source = new InputSource(new StringReader(xmlString));
            Document doc = builder.parse(source);
            Element rootElement = StyleSheet.apply(doc.getDocumentElement());
            return parseElement(rootElement);
        } catch (Exception e) {
            LOGGER.error("Failed to parse XML layout", e);
            return null;
        }
    }

    /**
     * Parses an XML layout string into a styled DOM root element.
     *
     * @param xmlString raw XML document text
     * @return parsed root element, or {@code null} if parsing fails
     */
    public Element parseXmlStringToElement(String xmlString) {
        var factory = this.getBuilderFactory();

        try {
            DocumentBuilder builder = factory.newDocumentBuilder();
            InputSource source = new InputSource(new StringReader(xmlString));
            Document doc = builder.parse(source);
            return StyleSheet.apply(doc.getDocumentElement());
        } catch (Exception e) {
            LOGGER.error("Failed to parse XML layout", e);
            return null;
        }
    }

    /**
     * Parses an XML stream into normalized JSON layout data.
     *
     * @param inputStream XML input stream
     * @return parsed JSON layout root, or {@code null} if parsing fails
     */
    public JsonObject parseXmlStream(InputStream inputStream) {
        var factory = this.getBuilderFactory();

        try {
            DocumentBuilder builder = factory.newDocumentBuilder();
            Document doc = builder.parse(inputStream);
            Element rootElement = StyleSheet.apply(doc.getDocumentElement());
            return parseElement(rootElement);
        } catch (Exception e) {
            LOGGER.error("Failed to parse XML layout from stream", e);
            return null;
        }
    }

    /**
     * Parses an XML stream into a styled DOM root element.
     *
     * @param inputStream XML input stream
     * @return parsed root element, or {@code null} if parsing fails
     */
    public Element parseXmlStreamToElement(InputStream inputStream) {
        var factory = this.getBuilderFactory();

        try {
            DocumentBuilder builder = factory.newDocumentBuilder();
            Document doc = builder.parse(inputStream);
            return StyleSheet.apply(doc.getDocumentElement());
        } catch (Exception e) {
            LOGGER.error("Failed to parse XML layout from stream", e);
            return null;
        }
    }

    /**
     * Loads another layout by reference (for nested layout composition).
     *
     * @param layoutRef namespaced layout reference in {@code namespace:path} format
     * @return parsed referenced layout root, or {@code null} when not found/invalid
     */
    public Element loadLayoutElement(String layoutRef) {
        if (layoutRef == null || layoutRef.trim().isEmpty()) {
            return null;
        }

        String ref = layoutRef.trim();
        String resourcePath;

        ResourceLocation runtimeLayoutId;

        if (ref.contains(":")) {
            String[] parts = ref.split(":", 2);
            String namespace = parts[0].trim();
            String path = parts[1].trim();

            if (namespace.isEmpty() || path.isEmpty()) {
                LOGGER.error("Invalid layout reference format: {}. Expected 'namespace:path'", ref);
                return null;
            }

            if (!path.endsWith(".xml")) {
                path += ".xml";
            }

            resourcePath = "data/" + namespace + "/" + path;
            runtimeLayoutId = ResourceLocation.fromNamespaceAndPath(namespace, path.substring(0, path.length() - 4));
        } else {
            return null;
        }

        String runtimeXml = RuntimeLayoutRegistry.get(runtimeLayoutId).orElse(null);
        if (runtimeXml != null && !runtimeXml.isBlank()) {
            LOGGER.trace("Loaded layout '{}' from RuntimeLayoutRegistry", runtimeLayoutId);
            return parseXmlStringToElement(runtimeXml);
        }

        try (InputStream inputStream = RESOURCE_LOADER.getResourceAsStream(resourcePath)) {
            if (inputStream != null) {
                return parseXmlStreamToElement(inputStream);
            }
        } catch (Exception e) {
            LOGGER.error("Failed to load layout element: {}", resourcePath, e);
        }

        LOGGER.warn("Layout file not found: {}", resourcePath);
        return null;
    }

    /**
     * Parses the provided input value into the internal type expected by this API.
     * @param element the element input used by this operation
     * @return the parsed value produced from the provided input
     */
    private JsonObject parseElement(Element element) throws SAXException {
        Constants.ElementTag tag = Constants.ElementTag.fromString(element.getTagName().toLowerCase());

        JsonObject specialElement = parseSpecialElement(element, tag);
        if (specialElement != null) {
            return specialElement;
        }
        if (Constants.ElementTag.DATASOURCE.equals(tag)) {
            return null;
        }

        JsonObject json = new JsonObject();
        String typeValue = tag == Constants.ElementTag.PART ? "container" : tag.value;
        json.addProperty(Constants.PROP_TYPE, typeValue);

        parseAttributes(element, json);
        parseFlexGrow(json);
        normalizeFlexLayout(json);
        normalizeGridLayout(json);
        parseElementContent(element, tag, json);

        return json;
    }

    /**
     * Parses the provided input value into the internal type expected by this API.
     * @param element the element input used by this operation
     * @param tag the tag input used by this operation
     * @return the parsed value produced from the provided input
     */
    private JsonObject parseSpecialElement(Element element, Constants.ElementTag tag) {
        if (Constants.ElementTag.LAYOUT.equals(tag)) {
            String layoutRef = element.getTextContent().trim();
            if (!layoutRef.isEmpty()) {
                return parseLayoutFile(layoutRef);
            }
            LOGGER.warn("<layout> tag has no layout reference");
            return null;
        }

        if (Constants.ElementTag.DATASOURCE.equals(tag)) {
            parseDatasourceElement(element);
            return new JsonObject();
        }

        return null;
    }

    /**
     * Parses the provided input value into the internal type expected by this API.
     * @param json the JSON object containing source values to parse
     */
    private void parseFlexGrow(JsonObject json) {
        if (!json.has(Constants.PROP_FLEX_GROW)) {
            return;
        }

        int flexGrow = json.get(Constants.PROP_FLEX_GROW).getAsInt();
        json.remove(Constants.PROP_FLEX_GROW);
        if (flexGrow > 0) {
            json.addProperty(Constants.PROP_FLEX_GROW_INTERNAL, flexGrow);
        }
    }

    /**
     * Performs the normalize flex layout operation for this instance.
     * @param json the JSON object containing source values to parse
     */
    private void normalizeFlexLayout(JsonObject json) {
        if (!json.has("flexLayout")) {
            return;
        }

        JsonObject flexLayout = json.getAsJsonObject("flexLayout");
        addFlexLayoutDefaults(flexLayout);
        transferPaddingToFlexLayout(json, flexLayout);
        json.add("flexLayout", flexLayout);
    }

    /**
     * Adds the provided value to this object and updates dependent state.
     * @param flexLayout the flex layout input used by this operation
     */
    private void addFlexLayoutDefaults(JsonObject flexLayout) {
        if (!flexLayout.has("direction")) {
            flexLayout.addProperty("direction", Constants.FlexDirectionValue.COLUMN.value);
        }
        if (!flexLayout.has("justify")) {
            flexLayout.addProperty("justify", Constants.JustifyContentValue.FLEX_START.value);
        }
        if (!flexLayout.has("gap")) {
            flexLayout.addProperty("gap", 0);
        }
    }

    /**
     * Performs the transfer padding to flex layout operation for this instance.
     * @param json the JSON object containing source values to parse
     * @param flexLayout the flex layout input used by this operation
     */
    private void transferPaddingToFlexLayout(JsonObject json, JsonObject flexLayout) {
        if (!json.has(Constants.PROP_PADDING)) {
            return;
        }

        var padding = tech.syren_dev.lib.slml.builder.Spacing.parse(json.get(Constants.PROP_PADDING).getAsString());
        JsonObject paddingObj = new JsonObject();
        paddingObj.addProperty(Constants.PROP_TOP, padding.getTop());
        paddingObj.addProperty(Constants.PROP_RIGHT, padding.getRight());
        paddingObj.addProperty(Constants.PROP_BOTTOM, padding.getBottom());
        paddingObj.addProperty(Constants.PROP_LEFT, padding.getLeft());
        flexLayout.add(Constants.PROP_PADDING, paddingObj);
        json.remove(Constants.PROP_PADDING);
    }

    /**
     * Performs the normalize grid layout operation for this instance.
     * @param json the JSON object containing source values to parse
     */
    private void normalizeGridLayout(JsonObject json) {
        if (!json.has(Constants.PROP_DISPLAY)) {
            return;
        }

        String display = json.get(Constants.PROP_DISPLAY).getAsString();
        if (Constants.DisplayValue.GRID.value.equalsIgnoreCase(display)) {
            if (!json.has("gridLayout")) {
                json.add("gridLayout", new JsonObject());
            }
            json.remove(Constants.PROP_DISPLAY);
        }
    }

    /**
     * Parses the provided input value into the internal type expected by this API.
     * @param element the element input used by this operation
     * @param tag the tag input used by this operation
     * @param json the JSON object containing source values to parse
     */
    private void parseElementContent(Element element, Constants.ElementTag tag, JsonObject json) throws SAXException {
        switch (tag) {
            case Constants.ElementTag.TEXT:
                addTextContent(element, json, Constants.PROP_TEXT);
                break;
            case Constants.ElementTag.SLOT:
            case Constants.ElementTag.ITEM:
                if (!json.has(Constants.PROP_ITEM))
                    addTextContent(element, json, Constants.PROP_ITEM);
                break;
            case Constants.ElementTag.BUTTON:
                addTextContent(element, json, Constants.PROP_LABEL);
                break;
            default:
                parseChildren(element, json);
                break;
        }
    }

    /**
     * Adds the provided value to this object and updates dependent state.
     * @param element the element input used by this operation
     * @param json the JSON object containing source values to parse
     * @param property the string value representing property
     */
    private void addTextContent(Element element, JsonObject json, String property) {
        String textContent = element.getTextContent().trim();
        if (!textContent.isEmpty()) {
            json.addProperty(property, replacePlaceholders(textContent));
        }
    }

    /**
     * Resolves direct child elements while evaluating XML conditional blocks.
     *
     * @param parent parent element whose direct children are inspected
     * @param context placeholder context used for condition evaluation
     * @return flattened list of effective child elements after conditional resolution
     */
    private static java.util.List<Element> resolveConditionalChildElements(Element parent, Map<String, ?> context) {
        java.util.List<Element> resolved = new java.util.ArrayList<>();
        NodeList childNodes = parent.getChildNodes();

        for (int i = 0; i < childNodes.getLength(); i++) {
            org.w3c.dom.Node node = childNodes.item(i);
            if (!(node instanceof Element childElement)) {
                continue;
            }

            if (isIfElement(childElement)) {
                java.util.List<Element> chain = new java.util.ArrayList<>();
                chain.add(childElement);

                int chainEnd = i;
                int scan = chainEnd + 1;
                while (scan < childNodes.getLength()) {
                    org.w3c.dom.Node sibling = childNodes.item(scan);
                    if (!(sibling instanceof Element siblingElement)) {
                        scan++;
                        continue;
                    }
                    if (!isElseBranchElement(siblingElement)) {
                        break;
                    }
                    chain.add(siblingElement);
                    chainEnd = scan;
                    scan++;
                }

                Element selected = selectConditionalBranch(chain, context);
                if (selected != null) {
                    NodeList selectedChildren = selected.getChildNodes();
                    for (int c = 0; c < selectedChildren.getLength(); c++) {
                        org.w3c.dom.Node selectedNode = selectedChildren.item(c);
                        if (selectedNode instanceof Element selectedChildElement) {
                            resolved.add(selectedChildElement);
                        }
                    }
                }

                i = chainEnd;
                continue;
            }

            if (!isElseBranchElement(childElement)) {
                resolved.add(childElement);
            }
        }

        return resolved;
    }

    /**
     * Returns whether a node is an {@code <if>} branch root.
     *
     * @param element candidate element
     * @return {@code true} if the element tag name is {@code if}
     */
    private static boolean isIfElement(Element element) {
        return "if".equalsIgnoreCase(element.getTagName());
    }

    /**
     * Returns whether a node is an {@code else}/{@code else-if} branch element.
     *
     * @param element candidate element
     * @return {@code true} if the element is a valid fallback branch tag
     */
    private static boolean isElseBranchElement(Element element) {
        String tagName = element.getTagName();
        if ("else-if".equalsIgnoreCase(tagName) || "elseif".equalsIgnoreCase(tagName)) {
            return true;
        }
        return "else".equalsIgnoreCase(tagName);
    }

    /**
     * Selects the winning branch from a conditional chain.
     *
     * @param chain ordered branch list ({@code if}, {@code else if}, optional {@code else})
     * @param context placeholder context used for condition evaluation
     * @return selected branch element, or {@code null} if nothing should render
     */
    private static Element selectConditionalBranch(java.util.List<Element> chain, Map<String, ?> context) {
        for (Element branch : chain) {
            String tagName = branch.getTagName().toLowerCase(java.util.Locale.ROOT);

            if ("if".equals(tagName)) {
                if (evaluateBranchCondition(branch, context, "condition")) {
                    return branch;
                }
                continue;
            }

            if ("else-if".equals(tagName) || "elseif".equals(tagName) || ("else".equals(tagName) && branch.hasAttribute("if"))) {
                if (evaluateBranchCondition(branch, context, "if")) {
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
     * @param context placeholder context
     * @param defaultAttribute preferred condition attribute name
     * @return {@code true} when the branch condition evaluates to truthy
     */
    private static boolean evaluateBranchCondition(Element branch, Map<String, ?> context, String defaultAttribute) {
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
            return PlaceholderEngine.evaluateConditionExpression(expression, context);
        }

        String rendered = PlaceholderEngine.render(condition, context);
        return PlaceholderEngine.evaluateConditionExpression(rendered, context);
    }

    /**
     * Parses the provided input value into the internal type expected by this API.
     * @param element the element input used by this operation
     * @param json the JSON object containing source values to parse
     */
    private void parseChildren(Element element, JsonObject json) throws SAXException {
        JsonArray children = new JsonArray();

        for (Element childElement : resolveConditionalChildElements(element, this.placeholders)) {
            addParsedChild(childElement, children);
        }

        if (!children.isEmpty()) {
            json.add("children", children);
        }
    }

    /**
     * Adds the provided value to this object and updates dependent state.
     * @param childElement the child element input used by this operation
     * @param children the children input used by this operation
     */
    private void addParsedChild(Element childElement, JsonArray children) throws SAXException {
        Constants.ElementTag childTag = Constants.ElementTag.fromString(childElement.getTagName().toLowerCase());

        switch (childTag) {
            case Constants.ElementTag.DATASOURCE:
                parseDatasourceElement(childElement);
                break;
            case Constants.ElementTag.REPEATED:
                handleRepeatedElement(childElement, children);
                break;
            case Constants.ElementTag.LAYOUT:
                addLayoutChild(childElement, children);
                break;
            default:
                JsonObject childJson = parseElement(childElement);
                if (childJson != null) {
                    children.add(childJson);
                }
                break;
        }
    }

    /**
     * Adds the provided value to this object and updates dependent state.
     * @param childElement the child element input used by this operation
     * @param children the children input used by this operation
     */
    private void addLayoutChild(Element childElement, JsonArray children) {
        String layoutRef = childElement.getTextContent().trim();
        if (layoutRef.isEmpty()) {
            return;
        }

        JsonObject layoutJson = parseLayoutFile(layoutRef);
        if (layoutJson != null) {
            children.add(layoutJson);
        }
    }

    /**
     * Parses the provided input value into the internal type expected by this API.
     * @param datasourceElement the datasource element input used by this operation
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

        
        pathRef = replacePlaceholders(pathRef);
        if (propertyPath != null && !propertyPath.isEmpty()) {
            propertyPath = replacePlaceholders(propertyPath);
        }

        
        String format = (formatAttr != null && !formatAttr.isEmpty()) ? formatAttr : Constants.DataFormatValue.JSON_ARRAY.value;
        if (!Constants.DataFormatValue.JSON_ARRAY.value.equals(format) && !Constants.DataFormatValue.JSON_OBJECT.value.equals(format)) {
            LOGGER.warn("<datasource> unsupported format '{}', using 'json-array' instead", format);
            format = Constants.DataFormatValue.JSON_ARRAY.value;
        }

        
        boolean cache = cacheAttr == null || cacheAttr.isEmpty() || !"false".equalsIgnoreCase(cacheAttr);

        if (propertyPath != null && !propertyPath.isEmpty()) {
            
        }

        
        this.datasourcePaths.put(id, pathRef);

        
        
        boolean shouldLoad = !cache || !this.loadedDatasources.containsKey(id);

        if (shouldLoad) {
            JsonArray data = loadJsonFileWithProperty(pathRef, propertyPath);
            if (data != null) {
                this.loadedDatasources.put(id, data);
            } else {
                if (propertyPath != null && !propertyPath.isEmpty()) {
                    LOGGER.error("Failed to load datasource '{}' from path '{}' with property '{}'", id, pathRef, propertyPath);
                } else {
                    LOGGER.error("Failed to load datasource '{}' from path '{}'", id, pathRef);
                }
            }
        }
    }

    /**
     * Handles the provided input event and updates state when necessary.
     * @param repeatedElement the repeated element input used by this operation
     * @param childrenArray the children array input used by this operation
     */
    private void handleRepeatedElement(Element repeatedElement, JsonArray childrenArray) throws SAXException {
        
        String datasourceId = repeatedElement.getAttribute(Constants.PROP_DATASOURCE);

        if (datasourceId != null && !datasourceId.isEmpty()) {
            
            handleRepeatedWithDatasource(repeatedElement, childrenArray, datasourceId);
            return;
        }

        LOGGER.warn("<repeated> element requires a datasource attribute");
    }

    /**
     * Handles the provided input event and updates state when necessary.
     * @param repeatedElement the repeated element input used by this operation
     * @param childrenArray the children array input used by this operation
     * @param datasourceId the identifier for datasource
     */
    private void handleRepeatedWithDatasource(Element repeatedElement, JsonArray childrenArray, String datasourceId) throws SAXException {
        JsonArray datasourceData = this.loadedDatasources.get(datasourceId);

        if (datasourceData == null) {
            LOGGER.error("Datasource '{}' not found or not loaded", datasourceId);
            return;
        }

        if (datasourceData.size() == 0) {
            return;
        }

        for (JsonElement item : datasourceData) {
            XMLLayoutParser itemParser = new XMLLayoutParser();
            itemParser.placeholders.putAll(this.placeholders);
            itemParser.datasourcePaths.putAll(this.datasourcePaths);
            itemParser.loadedDatasources.putAll(this.loadedDatasources);

            if (item.isJsonObject()) {
                JsonObject itemObj = item.getAsJsonObject();
                for (String key : itemObj.keySet()) {
                    JsonElement value = itemObj.get(key);
                    if (value == null || value.isJsonNull()) {
                        itemParser.placeholders.put(key, "");
                        continue;
                    }
                    itemParser.placeholders.put(key, value);
                }
            }

            for (Element childElement : resolveConditionalChildElements(repeatedElement, itemParser.placeholders)) {
                Constants.ElementTag childTag = Constants.ElementTag.fromString(childElement.getTagName().toLowerCase());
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

    /**
     * Loads and prepares runtime data from the provided source context.
     * @param fileRef the string value representing file ref
     * @return the computed result produced by this operation
     */
    private JsonElement loadJsonFileAsElement(String fileRef) {
        if (fileRef == null || fileRef.trim().isEmpty()) {
            return null;
        }

        String ref = fileRef.trim();
        String normalizedPath;

        
        if (ref.contains(":")) {
            String[] parts = ref.split(":", 2);
            String namespace = parts[0].trim();
            String path = parts[1].trim();

            if (namespace.isEmpty() || path.isEmpty()) {
                LOGGER.error("Invalid datasource path format: {}. Expected 'namespace:path'", ref);
                return null;
            }

            
            normalizedPath = "data/" + namespace + "/" + path;
        } else {
            return null;
        }

        
        if (JSON_FILE_CACHE.containsKey(normalizedPath)) {
            return JSON_FILE_CACHE.get(normalizedPath);
        }

        try {
            try (InputStream inputStream = RESOURCE_LOADER.getResourceAsStream(normalizedPath)) {
                if (inputStream != null) {
                    try (InputStreamReader reader = new InputStreamReader(inputStream, StandardCharsets.UTF_8)) {
                        JsonElement element = GSON.fromJson(reader, JsonElement.class);
                        if (element != null) {
                            JSON_FILE_CACHE.put(normalizedPath, element);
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
     * Loads and prepares runtime data from the provided source context.
     * @param fileRef the string value representing file ref
     * @param propertyPath the string value representing property path
     * @return the computed result produced by this operation
     */
    private JsonArray loadJsonFileWithProperty(String fileRef, String propertyPath) {
        JsonElement element = loadJsonFileAsElement(fileRef);

        if (element == null) {
            return null;
        }

        
        if (propertyPath != null && !propertyPath.isEmpty()) {
            JsonElement extracted = getNestedProperty(element, propertyPath);
            if (extracted == null) {
                LOGGER.error("Property '{}' not found in JSON file: {}", propertyPath, fileRef);
                return null;
            }
            element = extracted;
        }

        
        if (!element.isJsonArray()) {
            LOGGER.error("JSON element is not an array. Expected array, got: {}", element.isJsonObject() ? "object" : element.isJsonPrimitive() ? "primitive" : "unknown");
            return null;
        }

        return element.getAsJsonArray();
    }

    /**
     * Returns the current nested property stored on this instance.
     * @param element the element input used by this operation
     * @param propertyPath the string value representing property path
     * @return the current nested property value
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
     * Parses the provided input value into the internal type expected by this API.
     * @param layoutRef the string value representing layout ref
     * @return the parsed value produced from the provided input
     */
    private JsonObject parseLayoutFile(String layoutRef) {
        String cacheKey = layoutRef + "|rev=" + RuntimeLayoutRegistry.revision() + "|" + new java.util.TreeMap<>(this.placeholders).toString();

        if (LAYOUT_CACHE.containsKey(cacheKey)) {
            JsonObject cachedLayout = LAYOUT_CACHE.get(cacheKey);
            return cachedLayout.deepCopy();
        }

        try {
            XMLLayoutParser childParser = new XMLLayoutParser();
            childParser.placeholders.putAll(this.placeholders);
            childParser.datasourcePaths.putAll(this.datasourcePaths);
            childParser.loadedDatasources.putAll(this.loadedDatasources);

            Element root = childParser.loadLayoutElement(layoutRef);
            if (root == null)
                return null;
            JsonObject result = childParser.parseElement(root);
            if (result != null)
                LAYOUT_CACHE.put(cacheKey, result.deepCopy());
            return result;
        } catch (Exception e) {
            LOGGER.error("Failed to load layout file: {}", layoutRef, e);
            return null;
        }
    }

    /**
     * Computes and returns the flex direction operation for this instance.
     * @param element the element input used by this operation
     * @return the computed result produced by this operation
     */
    public static String flexDirection(Element element) {
        String direction = element.getAttribute(Constants.PROP_FLEX_DIRECTION).trim();
        return direction.isEmpty() ? element.getAttribute(Constants.PROP_FLEX).trim() : direction;
    }

    /**
     * Parses the provided input value into the internal type expected by this API.
     * @param element the element input used by this operation
     * @param json the JSON object containing source values to parse
     */
    private void parseAttributes(Element element, JsonObject json) {
        org.w3c.dom.NamedNodeMap attributes = element.getAttributes();

        
        JsonObject flexAttrs = new JsonObject();
        String direction = flexDirection(element);
        if (!direction.isEmpty())
            flexAttrs.addProperty("direction", replacePlaceholders(direction));
        JsonObject gridAttrs = new JsonObject();

        for (int i = 0; i < attributes.getLength(); i++) {
            org.w3c.dom.Attr attr = (org.w3c.dom.Attr) attributes.item(i);
            String name = attr.getName().toLowerCase();
            if (name.equals(Constants.PROP_FLEX) || name.equals(Constants.PROP_FLEX_DIRECTION))
                continue;
            String value = attr.getValue();

            
            value = replacePlaceholders(value);

            
            switch (name) {
                case Constants.PROP_X, Constants.PROP_Y, Constants.PROP_WIDTH, Constants.PROP_HEIGHT -> {
                    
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
                    
                    JsonObject styleObj = parseStyleString(value);
                    if (styleObj != null && styleObj.size() > 0) {
                        json.add(Constants.PROP_STYLE, styleObj);
                    }
                }
                case Constants.PROP_ID, Constants.PROP_NAME, Constants.PROP_VANILLA -> json.addProperty(name, value);
                case Constants.PROP_FLEX_GROW -> json.addProperty(name, parseInt(value, 1));

                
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

                
                case Constants.PROP_DISPLAY -> {
                    json.addProperty(Constants.PROP_DISPLAY, value);
                    if (Constants.DisplayValue.GRID.value.equalsIgnoreCase(value)) {
                        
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

        
        if (flexAttrs.size() > 0) {
            
            if (!json.has("flexLayout")) {
                json.add("flexLayout", new JsonObject());
            }
            JsonObject flexLayout = json.getAsJsonObject("flexLayout");
            for (String key : flexAttrs.keySet()) {
                flexLayout.add(key, flexAttrs.get(key));
            }
        }

        
        if (gridAttrs.size() > 0) {
            json.add("gridLayout", gridAttrs);
        }
    }

    /**
     * Parses the provided input value into the internal type expected by this API.
     * @param value the value to assign, parse, or otherwise process
     * @param defaultValue the numeric default value value used during computation
     * @return the parsed value produced from the provided input
     */
    private int parseInt(String value, int defaultValue) {
        try {
            return Integer.parseInt(value);
        } catch (NumberFormatException e) {
            return defaultValue;
        }
    }

    /**
     * Checks whether numeric or percentage is currently enabled or satisfied.
     * @param value the value to assign, parse, or otherwise process
     * @return true if the requested condition is met; otherwise, false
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
     * Computes and returns the replace placeholders operation for this instance.
     * @param text the string value representing text
     * @return the computed result produced by this operation
     */
    private String replacePlaceholders(String text) {
        return PlaceholderEngine.render(text, placeholders);
    }

    /**
     * Parses the provided input value into the internal type expected by this API.
     * @param styleString the string value representing style string
     * @return the parsed value produced from the provided input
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

            
            try {
                if (value.contains(".")) {
                    styleObj.addProperty(key, Double.parseDouble(value));
                } else {
                    styleObj.addProperty(key, Integer.parseInt(value));
                }
            } catch (NumberFormatException e) {
                
                styleObj.addProperty(key, value);
            }
        }

        return styleObj.size() > 0 ? styleObj : null;
    }
}
