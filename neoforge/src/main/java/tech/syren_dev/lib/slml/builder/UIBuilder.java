package tech.syren_dev.lib.slml.builder;

import tech.syren_dev.lib.slml.builder.events.*;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.Font;
import net.minecraft.resources.ResourceLocation;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.w3c.dom.Element;
import tech.syren_dev.lib.slml.builder.xml.XMLLayoutParser;
import tech.syren_dev.lib.slml.elements.ButtonElement;
import tech.syren_dev.lib.slml.elements.TextElement;
import tech.syren_dev.lib.slml.elements.base.ContainerBase;
import tech.syren_dev.lib.slml.elements.base.UIElement;
import tech.syren_dev.lib.slml.elements.inputs.TextInputElement;
import java.io.InputStream;
import java.util.*;

/**
 * Main UI builder that loads and manages UI layouts.
 * Supports template placeholders and responsive rendering.
 * Layout files are parsed from XML and converted to UI elements.
 */
public class UIBuilder {
    private static final Logger LOGGER = LoggerFactory.getLogger("SLML:UIBuilder");

    private ContainerBase rootContainer;
    private UIContext context;
    private final Font font;
    private final Map<String, UIElement> elementRegistry;
    private final UIDebugger debugger;
    private XMLLayoutParser xmlParser;

    /**
     * Constructs a new UIBuilder.
     *
     * @param font The Minecraft Font renderer
     */
    public UIBuilder(Font font) {
        this.font = font;
        this.elementRegistry = new HashMap<>();
        this.debugger = new UIDebugger(this);
        this.xmlParser = null;
    }

    /**
     * Constructs a new UIBuilder with an XMLLayoutParser for datasource management.
     *
     * @param font       The Minecraft Font renderer
     * @param xmlParser  The XMLLayoutParser instance for datasource operations
     */
    public UIBuilder(Font font, XMLLayoutParser xmlParser) {
        this.font = font;
        this.elementRegistry = new HashMap<>();
        this.debugger = new UIDebugger(this);
        this.xmlParser = xmlParser;
    }

    /**
     * Sets the XMLLayoutParser for datasource operations.
     *
     * @param xmlParser The XMLLayoutParser instance
     */
    public void setXMLLayoutParser(XMLLayoutParser xmlParser) {
        this.xmlParser = xmlParser;
    }

    /**
     * Load a UI definition from a data pack JSON file. Supports both packaged resources and data pack overrides.
     *
     * @param resourceLocation The resource location of the JSON file
     * @param screenWidth      The screen width
     * @param screenHeight     The screen height
     * @param guiScale         The GUI scale
     * @return true if loaded successfully
     */
    public boolean loadFromDatapack(ResourceLocation resourceLocation, int screenWidth, int screenHeight, double guiScale) {
        try {
            ClassLoader loader = UIBuilder.class.getClassLoader();

            if (loadFromClasspathResources(loader, resourceLocation, screenWidth, screenHeight, guiScale)) {
                return true;
            }

            LOGGER.warn("UI definition not found in resources: {}. Data pack must provide this file at: data/{}/{}.json", resourceLocation, resourceLocation.getNamespace(), resourceLocation.getPath());
            return false;
        } catch (Exception e) {
            LOGGER.error("Failed to load UI definition from {}", resourceLocation, e);
            return false;
        }
    }

    private boolean loadFromClasspathResources(ClassLoader loader, ResourceLocation resourceLocation, int screenWidth, int screenHeight, double guiScale) {
        try {
            String xmlResourcePath = String.format("data/%s/%s.xml", resourceLocation.getNamespace(), resourceLocation.getPath());
            InputStream xmlStream = loader.getResourceAsStream(xmlResourcePath);

            if (xmlStream != null) {
                try {
                    XMLLayoutParser parser = new XMLLayoutParser();
                    Element rootElement = parser.parseXmlStreamToElement(xmlStream);
                    if (rootElement != null) {
                        return loadFromXml(rootElement, screenWidth, screenHeight, guiScale);
                    } else {
                        LOGGER.error("Failed to parse XML element from: {}", resourceLocation);
                        return false;
                    }
                } finally {
                    xmlStream.close();
                }
            }
        } catch (Exception e) {
            // Failed to load from classpath resources
        }
        return false;
    }

    /**
     * Load a UI definition from a data pack JSON file via ResourceManager. This allows data packs to override or provide UI layouts.
     *
     * @param resourceManager  The Minecraft ResourceManager
     * @param resourceLocation The resource location of the JSON file
     * @param screenWidth      The screen width
     * @param screenHeight     The screen height
     * @param guiScale         The GUI scale
     * @return true if loaded successfully
     */
    public boolean loadFromResourceManager(Object resourceManager, ResourceLocation resourceLocation, int screenWidth, int screenHeight, double guiScale) {
        try {
            return loadFromDatapack(resourceLocation, screenWidth, screenHeight, guiScale);
        } catch (Exception e) {
            LOGGER.error("Failed to load UI from ResourceManager: {}", resourceLocation, e);
            return false;
        }
    }

    /**
     * Load UI from a parsed XML Element (XML-first design). This is the new primary method for loading UI layouts.
     *
     * @param rootElement  The root XML element
     * @param screenWidth  The screen width
     * @param screenHeight The screen height
     * @param guiScale     The GUI scale
     * @return true if loaded successfully
     */
    public boolean loadFromXml(Element rootElement, int screenWidth, int screenHeight, double guiScale) {
        try {
            elementRegistry.clear();
            this.context = new UIContext(screenWidth, screenHeight, guiScale);

            if (xmlParser != null) {
                this.rootContainer = ContainerBase.fromXml(rootElement, font, xmlParser);
            } else {
                this.rootContainer = ContainerBase.fromXml(rootElement, font);
            }

            if (rootContainer == null) {
                LOGGER.error("Failed to create root container from XML");
                return false;
            }

            rootContainer.setParentDimensions(screenWidth, screenHeight);

            int rootWidth = rootContainer.getWidth();
            int rootHeight = rootContainer.getHeight();

            if (rootWidth <= 0 || rootWidth != screenWidth || rootHeight <= 0 || rootHeight != screenHeight) {
                rootContainer.setSize(screenWidth, screenHeight);
            }

            rootContainer.applyFlexLayout();

            registerElements(rootContainer);

            if (!debugger.validateBounds(screenWidth, screenHeight)) {
                LOGGER.warn("Some elements are outside screen bounds");
            }

            return true;
        } catch (Exception e) {
            LOGGER.error("Failed to create UI layout from XML", e);
            return false;
        }
    }

    /**
     * Register all elements in the tree for lookup.
     *
     * @param element The element to register.
     */
    private void registerElements(UIElement element) {
        if (element != null && element.getId() != null) {
            elementRegistry.put(element.getId(), element);
        }
        if (element instanceof ContainerBase container) {
            for (UIElement child : container.getFlexChildren()) {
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
     *
     * @param key   The placeholder key.
     * @param value The value to substitute.
     */
    public void setPlaceholder(String key, String value) {
        if (context != null) {
            context.setPlaceholder(key, value);
        }
    }

    /**
     * Set multiple placeholders at once.
     *
     * @param placeholders A map of placeholder keys and values.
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
            String currentText = text.getText();
            for (java.util.Map.Entry<String, String> entry : context.getPlaceholders().entrySet()) {
                currentText = currentText.replace("{{" + entry.getKey() + "}}", entry.getValue());
            }
            text.setText(currentText);
        } else if (element instanceof ContainerBase container) {
            for (UIElement child : container.getChildren()) {
                applyPlaceholdersToElement(child);
            }
        }
    }

    /**
     * Find an element by ID in the UI tree.
     *
     * @param id The element ID.
     * @return The element, or null if not found.
     */
    public UIElement getElementById(String id) {
        if (id == null || id.isEmpty()) {
            return null;
        }
        return elementRegistry.get(id);
    }

    /**
     * Get all elements of a specific type.
     *
     * @param c The class of the elements to find.
     * @param <T> The type of elements.
     * @return A list of elements of type T.
     */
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
     *
     * @param graphics The Minecraft GuiGraphics instance.
     * @param mouseX   The mouse X coordinate.
     * @param mouseY   The mouse Y coordinate.
     * @param partialTick The partial tick.
     */
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        if (rootContainer != null) {
            rootContainer.render(graphics, mouseX, mouseY, partialTick);
        }
    }

    /**
     * Handle mouse events using the event-based API.
     *
     * @param event The mouse event.
     * @return true if the event was consumed.
     */
    public boolean onMouseEvent(MouseEvent event) {
        if (rootContainer != null && rootContainer instanceof UIEventTarget target) {
            return target.onMouseEvent(event);
        }
        return false;
    }

    /**
     * Handle scroll events using the event-based API.
     *
     * @param event The scroll event.
     * @return true if the event was consumed.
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
     *
     * @param event The keyboard event.
     * @return true if the event was consumed.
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
     *
     * @param ch The character typed.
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
     *
     * @param screenWidth  The new screen width.
     * @param screenHeight The new screen height.
     * @param guiScale     The new GUI scale.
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
     * @return The root container.
     */
    public ContainerBase getRootContainer() {
        return rootContainer;
    }

    /**
     * @return The UI context.
     */
    public UIContext getContext() {
        return context;
    }

    /**
     * @return The debugger for this builder.
     */
    public UIDebugger getDebugger() {
        return debugger;
    }

    /**
     * Set data for a datasource. Alias for setDataSource.
     *
     * @param datasourceId The id of the datasource.
     * @param data         The JSON array data.
     */
    public void updateDataSource(String datasourceId, Object data) {
        setDataSource(datasourceId, data);
    }

    /**
     * Set data for a datasource. Alias for setDataSource for compatibility.
     *
     * @param datasourceId The id of the datasource.
     * @param data         The JSON array data.
     */
    public void setData(String datasourceId, Object data) {
        setDataSource(datasourceId, data);
    }

    /**
     * Set data for a datasource.
     *
     * @param datasourceId The id of the datasource.
     * @param data         The JSON array data.
     */
    public void setDataSource(String datasourceId, Object data) {
        if (xmlParser == null) {
            LOGGER.error("XMLLayoutParser not set! Cannot update datasource '{}'. Ensure UIBuilder was created with XMLLayoutParser or call setXMLLayoutParser().", datasourceId);
            return;
        }

        if (!(data instanceof com.google.gson.JsonArray)) {
            LOGGER.error("Datasource data must be a JsonArray, got: {}", data.getClass().getSimpleName());
            return;
        }

        com.google.gson.JsonArray jsonArray = (com.google.gson.JsonArray) data;
        xmlParser.setDatasource(datasourceId, jsonArray);
    }

    /**
     * Get a datasource by id. Returns the JSON array associated with the datasource.
     *
     * @param datasourceId The id of the datasource.
     * @return The JsonArray, or null if not found.
     */
    public com.google.gson.JsonArray getDatasource(String datasourceId) {
        if (xmlParser == null) {
            return null;
        }
        return xmlParser.getDatasource(datasourceId);
    }
}
