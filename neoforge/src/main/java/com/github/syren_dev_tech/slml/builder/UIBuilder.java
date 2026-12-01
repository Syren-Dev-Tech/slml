package com.github.syren_dev_tech.slml.builder;

import com.github.syren_dev_tech.slml.builder.events.*;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.Font;
import net.minecraft.resources.ResourceLocation;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.w3c.dom.Element;
import com.github.syren_dev_tech.slml.builder.xml.XMLLayoutParser;
import com.github.syren_dev_tech.slml.elements.ButtonElement;
import com.github.syren_dev_tech.slml.elements.TextElement;
import com.github.syren_dev_tech.slml.elements.base.ContainerBase;
import com.github.syren_dev_tech.slml.elements.base.UIElement;
import com.github.syren_dev_tech.slml.elements.inputs.TextInputElement;
import java.io.InputStream;
import java.util.*;

/**
 * Main UI builder that loads and manages UI layouts. Supports template placeholders and responsive rendering. Layout files are parsed from XML and converted to UI elements.
 */
public class UIBuilder {
    private static final Logger LOGGER = LoggerFactory.getLogger("SLML:UIBuilder");

    private ContainerBase rootContainer;
    private UIContext context;
    private final Font font;
    private final Map<String, UIElement> elementRegistry;
    private final UIDebugger debugger;
    private XMLLayoutParser xmlParser; // Reference for updating datasources at runtime

    public UIBuilder(Font font) {
        this.font = font;
        this.elementRegistry = new HashMap<>();
        this.debugger = new UIDebugger(this);
        this.xmlParser = null;
    }

    /**
     * Constructor that accepts an XMLLayoutParser for datasource management. This allows the UIBuilder to update datasources at runtime.
     *
     * @param font The Minecraft Font renderer
     * @param xmlParser The XMLLayoutParser instance for datasource operations
     */
    public UIBuilder(Font font, XMLLayoutParser xmlParser) {
        this.font = font;
        this.elementRegistry = new HashMap<>();
        this.debugger = new UIDebugger(this);
        this.xmlParser = xmlParser;
    }

    /**
     * Set the XMLLayoutParser for datasource operations. Call this if you created the UIBuilder without the parser constructor.
     *
     * @param xmlParser The XMLLayoutParser instance
     */
    public void setXMLLayoutParser(XMLLayoutParser xmlParser) {
        this.xmlParser = xmlParser;
        LOGGER.debug("Set XMLLayoutParser for datasource operations");
    }

    /**
     * Load a UI definition from a data pack JSON file. Supports both packaged resources and data pack overrides.
     *
     * @param resourceLocation The resource location of the JSON file
     * @param screenWidth The screen width
     * @param screenHeight The screen height
     * @param guiScale The GUI scale
     * @return true if loaded successfully
     */
    public boolean loadFromDatapack(ResourceLocation resourceLocation, int screenWidth, int screenHeight, double guiScale) {
        try {
            // Try to load from classpath resources first (packaged defaults)
            ClassLoader loader = UIBuilder.class.getClassLoader();

            if (loadFromClasspathResources(loader, resourceLocation, screenWidth, screenHeight, guiScale)) {
                return true;
            }

            // If not found in resources, this is expected - data packs should provide the file
            LOGGER.warn("UI definition not found in resources: {}. Data pack must provide this file at: data/{}/{}.json", resourceLocation, resourceLocation.getNamespace(), resourceLocation.getPath());
            return false;
        } catch (Exception e) {
            LOGGER.error("Failed to load UI definition from {}", resourceLocation, e);
            return false;
        }
    }

    private boolean loadFromClasspathResources(ClassLoader loader, ResourceLocation resourceLocation, int screenWidth, int screenHeight, double guiScale) {
        try {
            // Try XML first (new XML-first design)
            String xmlResourcePath = String.format("data/%s/%s.xml", resourceLocation.getNamespace(), resourceLocation.getPath());
            InputStream xmlStream = loader.getResourceAsStream(xmlResourcePath);

            if (xmlStream != null) {
                LOGGER.debug("Loading XML UI definition from resources: {}", resourceLocation);
                try {
                    XMLLayoutParser parser = new XMLLayoutParser();
                    Element rootElement = parser.parseXmlStreamToElement(xmlStream);
                    if (rootElement != null) {
                        LOGGER.debug("Parsed XML element from resources: {}", resourceLocation);
                        return loadFromXml(rootElement, screenWidth, screenHeight, guiScale);
                    } else {
                        LOGGER.error("Failed to parse XML element from: {}", resourceLocation);
                        return false;
                    }
                } finally {
                    xmlStream.close();
                }
            }

            // XML not found - file must be in a data pack
            LOGGER.debug("XML layout not found in resources for: {}", resourceLocation);
        } catch (Exception e) {
            LOGGER.debug("Failed to load UI from classpath resources: {}", resourceLocation, e);
        }
        return false;
    }

    /**
     * Load a UI definition from a data pack JSON file via ResourceManager. This allows data packs to override or provide UI layouts.
     *
     * @param resourceManager The Minecraft ResourceManager
     * @param resourceLocation The resource location of the JSON file
     * @param screenWidth The screen width
     * @param screenHeight The screen height
     * @param guiScale The GUI scale
     * @return true if loaded successfully
     */
    public boolean loadFromResourceManager(Object resourceManager, ResourceLocation resourceLocation, int screenWidth, int screenHeight, double guiScale) {
        try {
            // This method accepts Object type to avoid hard dependency on ResourceManager
            // It will be called from VillagerTradeScreen with Minecraft's ResourceManager
            // For now, we delegate to loadFromDatapack which uses classpath resources
            LOGGER.debug("Loading UI definition via ResourceManager: {}", resourceLocation);
            return loadFromDatapack(resourceLocation, screenWidth, screenHeight, guiScale);
        } catch (Exception e) {
            LOGGER.error("Failed to load UI from ResourceManager: {}", resourceLocation, e);
            return false;
        }
    }

    /**
     * Load UI from a parsed XML Element (XML-first design). This is the new primary method for loading UI layouts.
     */
    public boolean loadFromXml(Element rootElement, int screenWidth, int screenHeight, double guiScale) {
        try {
            LOGGER.debug("=== LOADING UI LAYOUT (XML-FIRST) ===");
            LOGGER.debug("Screen size: {}x{}", screenWidth, screenHeight);
            LOGGER.debug("GUI scale: {}", guiScale);

            elementRegistry.clear();
            this.context = new UIContext(screenWidth, screenHeight, guiScale);
            LOGGER.debug("Created UI context");

            // Load root container directly from XML Element
            LOGGER.debug("Creating root container from XML Element");

            // Use xmlParser (if available) for datasource loading and element processing
            if (xmlParser != null) {
                LOGGER.debug("Using XMLLayoutParser for datasource and element processing");
                this.rootContainer = ContainerBase.fromXml(rootElement, font, xmlParser);
            } else {
                this.rootContainer = ContainerBase.fromXml(rootElement, font);
            }

            if (rootContainer == null) {
                LOGGER.error("Failed to create root container from XML");
                return false;
            }

            // CRITICAL: Set parent dimensions on root BEFORE resolving percentages
            // This allows "100%" width/height to resolve correctly
            LOGGER.debug("Setting root container parent dimensions to screen size: {}x{}", screenWidth, screenHeight);
            rootContainer.setParentDimensions(screenWidth, screenHeight);

            LOGGER.debug("Root container created: {}x{}", rootContainer.getWidth(), rootContainer.getHeight());

            // Set root container to screen size (unless explicitly specified in XML)
            // This ensures the UI fills the screen and is responsive
            int rootWidth = rootContainer.getWidth();
            int rootHeight = rootContainer.getHeight();

            if (rootWidth <= 0 || rootWidth != screenWidth || rootHeight <= 0 || rootHeight != screenHeight) {
                LOGGER.debug("Root container size mismatch, resizing to screen size");
                rootContainer.setSize(screenWidth, screenHeight);
            } else {
                LOGGER.debug("Root container size matches screen perfectly");
            }

            // Register all elements
            LOGGER.debug("Registering elements in hierarchy");
            registerElements(rootContainer);
            LOGGER.debug("Registered {} elements", elementRegistry.size());

            // Validate bounds
            if (!debugger.validateBounds(screenWidth, screenHeight)) {
                LOGGER.warn("Some elements are outside screen bounds");
            }

            LOGGER.debug("UI definition loaded successfully");
            LOGGER.debug("=== END LAYOUT LOADING ===");
            return true;
        } catch (Exception e) {
            LOGGER.error("Failed to create UI layout from XML", e);
            return false;
        }
    }

    /**
     * Register all elements in the tree for lookup.
     */
    private void registerElements(UIElement element) {
        if (element != null && element.getId() != null) {
            elementRegistry.put(element.getId(), element);
            LOGGER.debug("Registered element: id='{}', type={}", element.getId(), element.getClass().getSimpleName());
        }
        if (element instanceof ContainerBase container) {
            for (UIElement child : container.getChildren()) {
                registerElements(child);
            }
        } else if (element instanceof ButtonElement button) {
            for (UIElement child : button.getChildren()) {
                registerElements(child);
            }
        }
    }

    /**
     * Set a placeholder value that will be used in template strings.
     */
    public void setPlaceholder(String key, String value) {
        if (context != null) {
            context.setPlaceholder(key, value);
        }
    }

    /**
     * Set multiple placeholders at once.
     */
    public void setPlaceholders(Map<String, String> placeholders) {
        if (context != null) {
            context.setPlaceholders(placeholders);
        }
    }

    /**
     * Apply placeholders to text elements with template syntax.
     */
    public void applyPlaceholders() {
        if (rootContainer != null && context != null) {
            applyPlaceholdersToElement(rootContainer);
        }
    }

    private void applyPlaceholdersToElement(UIElement element) {
        if (element instanceof TextElement text) {
            text.setTextWithPlaceholders(text.getText(), context.getPlaceholders());
        } else if (element instanceof ContainerBase container) {
            for (UIElement child : container.getChildren()) {
                applyPlaceholdersToElement(child);
            }
        }
    }

    /**
     * Find an element by ID in the UI tree.
     */
    public UIElement getElementById(String id) {
        if (id == null || id.isEmpty()) {
            return null;
        }
        return elementRegistry.get(id);
    }

    @SuppressWarnings("unchecked")
    public <T extends UIElement> List<T> getElementsByType(Class<T> c) {
        List<T> list = new ArrayList<>();

        for (UIElement element : this.elementRegistry.values()) {
            if (c.isInstance(element)) {
                list.add((T) element);
            }
        }

        return list;
    }

    /**
     * Render the entire UI.
     */
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        if (rootContainer != null) {
            rootContainer.render(graphics, mouseX, mouseY, partialTick);
        }
    }

    /**
     * Handle mouse events using the event-based API.
     */
    public boolean onMouseEvent(MouseEvent event) {
        if (rootContainer != null && rootContainer instanceof UIEventTarget target) {
            LOGGER.info("UIBuilder.onMouseEvent: delegating to root container at coords ({},{})", (int) event.getClientX(), (int) event.getClientY());
            boolean result = target.onMouseEvent(event);
            if (result) {
                LOGGER.info("UIBuilder: root container consumed event");
            } else {
                LOGGER.info("UIBuilder: root container did not consume event");
            }
            return result;
        }
        LOGGER.warn("UIBuilder.onMouseEvent: rootContainer is null or not a UIEventTarget");
        return false;
    }

    /**
     * Handle scroll events using the event-based API.
     */
    public boolean onScrollEvent(ScrollEvent event) {
        if (rootContainer != null && rootContainer instanceof UIEventTarget target) {
            LOGGER.trace("UIBuilder.onScrollEvent: delegating to root container: {}", event);
            return target.onScrollEvent(event);
        }
        return false;
    }

    /**
     * Handle keyboard events using the event-based API.
     */
    public boolean onKeyboardEvent(KeyboardEvent event) {
        if (rootContainer != null && rootContainer instanceof UIEventTarget target) {
            LOGGER.trace("UIBuilder.onKeyboardEvent: delegating to root container: {}", event);
            return target.onKeyboardEvent(event);
        }
        return false;
    }

    /**
     * Handle character input for text fields.
     */
    public void charTyped(char ch) {
        if (rootContainer != null) {
            charTypedInElement(rootContainer, ch);
        }
    }

    private void charTypedInElement(UIElement element, char ch) {
        if (element instanceof TextInputElement input) {
            input.addCharacter(ch);
        } else if (element instanceof ContainerBase container) {
            for (UIElement child : container.getChildren()) {
                charTypedInElement(child, ch);
            }
        }
    }

    /**
     * Update screen dimensions on window resize.
     */
    public void updateScreenDimensions(int screenWidth, int screenHeight, double guiScale) {
        if (context != null) {
            context.setScreenWidth(screenWidth);
            context.setScreenHeight(screenHeight);
            context.setGuiScale(guiScale);
        }

        if (rootContainer != null) {
            rootContainer.setSize(screenWidth, screenHeight);
        }
    }

    /**
     * Get the root container.
     */
    public ContainerBase getRootContainer() {
        return rootContainer;
    }

    /**
     * Get the UI context.
     */
    public UIContext getContext() {
        return context;
    }

    /**
     * Get the debugger for this builder
     */
    public UIDebugger getDebugger() {
        return debugger;
    }

    /**
     * Set or update a datasource for dynamic content. This allows Java code to inject data into UI layouts that use <repeated datasource="..."> elements.
     *
     * @param datasourceId The id of the datasource (must match datasource id in XML)
     * @param data The JSON array data to associate with this datasource
     */
    public void setDataSource(String datasourceId, Object data) {
        if (xmlParser == null) {
            LOGGER.error("XMLLayoutParser not set! Cannot update datasource '{}'. " + "Ensure UIBuilder was created with XMLLayoutParser or call setXMLLayoutParser().", datasourceId);
            return;
        }

        if (!(data instanceof com.google.gson.JsonArray)) {
            LOGGER.error("Datasource data must be a JsonArray, got: {}", data.getClass().getSimpleName());
            return;
        }

        com.google.gson.JsonArray jsonArray = (com.google.gson.JsonArray) data;
        LOGGER.info("UIBuilder.setDataSource: Setting '{}' with {} items", datasourceId, jsonArray.size());
        xmlParser.setDatasource(datasourceId, jsonArray);
        LOGGER.debug("Datasource '{}' updated in parser", datasourceId);
    }

    /**
     * Update a datasource for dynamic content. Alias for setDataSource.
     *
     * @param datasourceId The id of the datasource
     * @param data The JSON array data
     */
    public void updateDataSource(String datasourceId, Object data) {
        setDataSource(datasourceId, data);
    }

    /**
     * Set data for a datasource. Alias for setDataSource for compatibility.
     *
     * @param datasourceId The id of the datasource
     * @param data The JSON array data
     */
    public void setData(String datasourceId, Object data) {
        setDataSource(datasourceId, data);
    }

    /**
     * Get a datasource by id. Returns the JSON array associated with the datasource.
     *
     * @param datasourceId The id of the datasource
     * @return The JsonArray, or null if not found
     */
    public com.google.gson.JsonArray getDatasource(String datasourceId) {
        if (xmlParser == null) {
            LOGGER.debug("XMLLayoutParser not set, cannot retrieve datasource '{}'", datasourceId);
            return null;
        }
        return xmlParser.getDatasource(datasourceId);
    }
}
