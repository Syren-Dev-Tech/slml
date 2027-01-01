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
 * High-level entry point for building, rendering, and interacting with an SLML UI tree.
 *
 * <p>The typical lifecycle is:
 * <ol>
 *   <li>Create the builder with a {@link Font} (and optionally an {@link XMLLayoutParser}).</li>
 *   <li>Load a layout via {@link #loadFromXml(Element, int, int, double)} or a resource-based load method.</li>
 *   <li>Provide runtime values with {@link #setPlaceholder(String, String)} / {@link #setPlaceholders(Map)}.</li>
 *   <li>Call {@link #applyPlaceholders()} before the first render (or after placeholder changes).</li>
 *   <li>Forward render and input events from your screen each frame.</li>
 * </ol>
 *
 * <p>Example:
 * <pre>{@code
 * XMLAwareLayoutLoader loader = new XMLAwareLayoutLoader();
 * loader.setPlaceholder("player_name", player.getName().getString());
 *
 * UIBuilder builder = new UIBuilder(font, loader.getXmlParser());
 * Element root = loader.loadLayoutAsElement(ResourceLocation.fromNamespaceAndPath("modid", "ui/example"));
 *
 * if (root != null && builder.loadFromXml(root, width, height, minecraft.getWindow().getGuiScale())) {
 *     builder.applyPlaceholders();
 * }
 *
 * builder.render(graphics, mouseX, mouseY, partialTick);
 *
 * builder.onMouseEvent(new MouseEvent("click", mouseX, mouseY, button));
 * builder.onScrollEvent(new ScrollEvent(mouseX, mouseY, horizontalScroll, verticalScroll));
 * }</pre>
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
     * Creates a builder that can load and render layouts, without a shared XML parser.
     *
     * <p>Use this constructor when you only need direct XML loading and do not need datasource
     * mutation through {@link #setDataSource(String, Object)}.
     *
     * @param font Minecraft font renderer used for text measurement and draw operations
     */
    public UIBuilder(Font font) {
        this.font = font;
        this.elementRegistry = new HashMap<>();
        this.debugger = new UIDebugger(this);
        this.xmlParser = null;
    }

    /**
     * Creates a builder backed by a shared {@link XMLLayoutParser} instance.
     *
     * <p>This enables runtime datasource updates through {@link #setDataSource(String, Object)}
     * and allows parser-level placeholder/datasource behavior to be reused across screens.
     *
     * @param font Minecraft font renderer used for text measurement and draw operations
     * @param xmlParser parser instance used for datasource and layout-related runtime state
     */
    public UIBuilder(Font font, XMLLayoutParser xmlParser) {
        this.font = font;
        this.elementRegistry = new HashMap<>();
        this.debugger = new UIDebugger(this);
        this.xmlParser = xmlParser;
    }

    /**
     * Replaces the parser used for datasource operations.
     *
     * <p>This is primarily needed when the builder is created without a parser and you later
     * want to call datasource APIs such as {@link #setDataSource(String, Object)}.
     *
     * @param xmlParser parser to use for datasource reads/writes
     */
    public void setXMLLayoutParser(XMLLayoutParser xmlParser) {
        this.xmlParser = xmlParser;
    }

    /**
     * Loads a layout from packaged resources/data packs and initializes the UI tree.
     *
     * <p>The method resolves {@code data/<namespace>/<path>.xml}, parses it, creates the root
     * container, applies layout sizing rules, registers element IDs, and validates bounds.
     *
     * @param resourceLocation namespaced path to the layout (without {@code .xml} extension)
     * @param screenWidth current screen width in pixels
     * @param screenHeight current screen height in pixels
     * @param guiScale active GUI scale at load time
     * @return {@code true} when layout parsing and tree initialization succeed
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

    /**
     * Attempts to resolve and parse a layout XML file from the classpath.
     *
     * <p>If found, the parsed element is passed to {@link #loadFromXml(Element, int, int, double)}.
     *
     * @param loader class loader used to read packaged resources
     * @param resourceLocation namespaced path to the layout resource
     * @param screenWidth current screen width in pixels
     * @param screenHeight current screen height in pixels
     * @param guiScale active GUI scale at load time
     * @return {@code true} when a classpath layout is found and initialized successfully
     */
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
            
        }
        return false;
    }

    /**
     * Loads a layout using resource-manager semantics.
     *
     * <p>Current implementation delegates to {@link #loadFromDatapack(ResourceLocation, int, int, double)}.
     *
     * @param resourceManager currently unused resource manager hook for future integration
     * @param resourceLocation namespaced path to the layout
     * @param screenWidth current screen width in pixels
     * @param screenHeight current screen height in pixels
     * @param guiScale active GUI scale at load time
     * @return {@code true} when the layout loads successfully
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
     * Builds the runtime UI tree from a parsed XML root element.
     *
     * <p>Work performed in order:
     * <ol>
     *   <li>Reset element lookup state and create a fresh {@link UIContext}.</li>
     *   <li>Create the root container from XML (using parser-aware mode when available).</li>
     *   <li>Normalize root dimensions to screen bounds and run flex layout resolution.</li>
     *   <li>Register all reachable elements by ID for fast lookup.</li>
     *   <li>Run debug bound validation.</li>
     * </ol>
     *
     * @param rootElement parsed root XML element (already style-expanded if needed)
     * @param screenWidth current screen width in pixels
     * @param screenHeight current screen height in pixels
     * @param guiScale active GUI scale used to populate context metadata
     * @return {@code true} if the UI tree is fully initialized and ready to render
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
     * Walks the UI tree and records elements by ID for fast lookup.
     *
     * @param element current tree node being visited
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
     * Sets or replaces a single placeholder value in the active UI context.
     *
     * @param key placeholder key used in template tokens (without braces)
     * @param value replacement text for the placeholder token
     */
    public void setPlaceholder(String key, String value) {
        setPlaceholderValue(key, value);
    }

    /**
     * Sets or replaces a single placeholder value in the active UI context.
     *
     * @param key placeholder key used in template tokens (without braces)
     * @param value replacement value (string, number, boolean, JSON-like structure, or list)
     */
    public void setPlaceholderValue(String key, Object value) {
        if (context != null) {
            context.setPlaceholder(key, value);
        }
    }

    /**
     * Replaces the full placeholder map in the active UI context.
     *
     * @param placeholders key/value map used for {@code {{key}}} token replacement
     */
    public void setPlaceholders(Map<String, String> placeholders) {
        if (context != null) {
            context.setPlaceholders(placeholders);
        }
    }

    /**
     * Replaces the full placeholder map in the active UI context.
     *
     * @param placeholders key/value map used for {@code {{key}}} token replacement
     */
    public void setPlaceholderValues(Map<String, ?> placeholders) {
        if (context != null) {
            context.setPlaceholders(placeholders);
        }
    }

    /**
     * Applies current placeholder values to all text nodes in the loaded UI tree.
     *
     * <p>Template tokens use the {@code {{key}}} format and are replaced using values in
     * {@link UIContext#getPlaceholders()}.
     */
    public void applyPlaceholders() {
        if (rootContainer != null && context != null) {
            applyPlaceholdersToElement(rootContainer);
        }
    }

    /**
     * Recursively applies placeholder replacement to the given subtree.
     *
     * @param element subtree root to process
     */
    private void applyPlaceholdersToElement(UIElement element) {
        if (element instanceof TextElement text) {
            String renderedText = PlaceholderEngine.render(text.getText(), context.getPlaceholders());
            text.setText(renderedText);
        } else if (element instanceof ContainerBase container) {
            for (UIElement child : container.getChildren()) {
                applyPlaceholdersToElement(child);
            }
        }
    }

    /**
     * Finds a previously registered UI element by its ID.
     *
     * @param id element ID from XML
     * @return matching element, or {@code null} if ID is blank or not present
     */
    public UIElement getElementById(String id) {
        if (id == null || id.isEmpty()) {
            return null;
        }
        return elementRegistry.get(id);
    }

    /**
     * Returns all registered elements assignable to the requested type.
     *
     * @param c target element class
     * @param <T> concrete UI element type requested
     * @return list of matching elements (possibly empty)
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
     * Renders the loaded UI tree.
     *
     * @param graphics draw context supplied by Minecraft for the current frame
     * @param mouseX mouse X position in screen coordinates
     * @param mouseY mouse Y position in screen coordinates
     * @param partialTick frame interpolation value
     */
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        if (rootContainer != null) {
            rootContainer.render(graphics, mouseX, mouseY, partialTick);
        }
    }

    /**
     * Dispatches a mouse event into the root UI event target.
     *
     * @param event normalized mouse event containing pointer coordinates and button state
     * @return {@code true} when the event is consumed by any element in the tree
     */
    public boolean onMouseEvent(MouseEvent event) {
        if (rootContainer != null && rootContainer instanceof UIEventTarget target) {
            return target.onMouseEvent(event);
        }
        return false;
    }

    /**
     * Dispatches a scroll event into the root UI event target.
     *
     * @param event normalized wheel/scroll event containing deltas and cursor position
     * @return {@code true} when the event is consumed by any element in the tree
     */
    public boolean onScrollEvent(ScrollEvent event) {
        if (rootContainer != null && rootContainer instanceof UIEventTarget target) {
            LOGGER.trace("UIBuilder.onScrollEvent: delegating to root container: {}", event);
            return target.onScrollEvent(event);
        }
        return false;
    }

    /**
     * Dispatches a keyboard event into the root UI event target.
     *
     * @param event normalized key event including key code, scan code, and modifiers
     * @return {@code true} when the event is consumed by any element in the tree
     */
    public boolean onKeyboardEvent(KeyboardEvent event) {
        if (rootContainer != null && rootContainer instanceof UIEventTarget target) {
            LOGGER.trace("UIBuilder.onKeyboardEvent: delegating to root container: {}", event);
            return target.onKeyboardEvent(event);
        }
        return false;
    }

    /**
     * Forwards typed character input to text-input elements.
     *
     * <p>This is separate from key events and is intended for printable character entry.
     *
     * @param ch typed character
     */
    public void charTyped(char ch) {
        if (rootContainer != null) {
            charTypedInElement(rootContainer, ch);
        }
    }

    /**
     * Recursively forwards a typed character into eligible text inputs.
     *
     * @param element current node being visited
     * @param ch typed character
     */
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
     * Updates context and root sizing after a resize event.
     *
     * @param screenWidth updated screen width in pixels
     * @param screenHeight updated screen height in pixels
     * @param guiScale updated GUI scale factor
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
     * Returns the root container of the currently loaded UI tree.
     *
     * @return root container, or {@code null} when no layout is loaded
     */
    public ContainerBase getRootContainer() {
        return rootContainer;
    }

    /**
     * Returns the active rendering/context metadata for this builder.
     *
     * @return current UI context, or {@code null} before loading a layout
     */
    public UIContext getContext() {
        return context;
    }

    /**
     * Returns the debugger utility associated with this builder instance.
     *
     * @return debugger helper used for validation and diagnostics
     */
    public UIDebugger getDebugger() {
        return debugger;
    }

    /**
     * Convenience alias for {@link #setDataSource(String, Object)}.
     *
     * @param datasourceId datasource ID declared in XML
     * @param data datasource payload
     */
    public void updateDataSource(String datasourceId, Object data) {
        setDataSource(datasourceId, data);
    }

    /**
     * Convenience alias for {@link #setDataSource(String, Object)}.
     *
     * @param datasourceId datasource ID declared in XML
     * @param data datasource payload
     */
    public void setData(String datasourceId, Object data) {
        setDataSource(datasourceId, data);
    }

    /**
     * Replaces a datasource payload on the bound XML parser.
     *
     * <p>The payload must be a {@code JsonArray}; invalid input is rejected with a log error.
     *
     * @param datasourceId datasource ID declared in layout XML
     * @param data datasource payload; expected type is {@code com.google.gson.JsonArray}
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
     * Returns the currently cached datasource for the given ID.
     *
     * @param datasourceId datasource ID declared in layout XML
     * @return datasource array for the ID, or {@code null} if parser/ID is unavailable
     */
    public com.google.gson.JsonArray getDatasource(String datasourceId) {
        if (xmlParser == null) {
            return null;
        }
        return xmlParser.getDatasource(datasourceId);
    }
}
