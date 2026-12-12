package com.github.syren_dev_tech.slml;

import com.github.syren_dev_tech.slml.builder.*;
import com.github.syren_dev_tech.slml.builder.events.*;
import com.github.syren_dev_tech.slml.builder.xml.XMLAwareLayoutLoader;
import com.github.syren_dev_tech.slml.elements.ButtonElement;
import com.github.syren_dev_tech.slml.elements.TextElement;
import com.github.syren_dev_tech.slml.elements.base.ContainerBase;
import com.github.syren_dev_tech.slml.elements.base.UIElement;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.world.entity.player.Player;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;

public class CustomScreen extends Screen {
    private static final Logger LOGGER = LoggerFactory.getLogger("SLML:CustomScreen");

    private final Player player;

    private final ResourceLocation layoutLocation;
    private UIBuilder uiBuilder;
    private Map<String, String> placeholders;
    private final Boolean pauseScreen;

    private Function<Minecraft, Boolean> doOnClosure;
    private Function<UIBuilder, Boolean> doOnInit;

    public CustomScreen(Player player, String namespace, String layout, Boolean isPauseScreen) {
        super(Component.literal("Villager Trades"));

        this.player = player;
        this.placeholders = new HashMap<>();

        this.layoutLocation = ResourceLocation.fromNamespaceAndPath(namespace, "ui/" + layout);
        this.placeholders = new HashMap<>();

        this.pauseScreen = isPauseScreen;
    }

    public CustomScreen(Player player, String namespace, String layout) {
        this(player, namespace, layout, false);
    }

    public void setOnCloseCallback(Function<Minecraft, Boolean> callback) {
        this.doOnClosure = callback;
    }

    public void setOnInitCallback(Function<UIBuilder, Boolean> callback) {
        this.doOnInit = callback;
    }

    public void definePlaceholder(String key, String value) {
        this.placeholders.put(key, value);
    }

    public Player getPlayer() {
        return this.player;
    }

    public UIBuilder getUIBuilder() {
        return this.uiBuilder;
    }

    @Override
    public boolean isPauseScreen() {
        return this.pauseScreen;
    }

    @Override
    protected void init() {
        super.init();

        try {
            LOGGER.debug("=== INITIALIZING VILLAGER TRADE SCREEN ===");
            LOGGER.trace("Screen dimensions: {}x{}", this.width, this.height);

            // Load layout from XML file with placeholders
            LOGGER.debug("Loading layout from: {}", layoutLocation);
            XMLAwareLayoutLoader xmlLoader = new XMLAwareLayoutLoader();

            // Set placeholders BEFORE loading so they're substituted during parsing
            LOGGER.trace("Setting {} placeholders for XML parser", placeholders.size());
            Map<String, Object> placeholdersAsObjects = new HashMap<>(placeholders);
            xmlLoader.setPlaceholders(placeholdersAsObjects);

            // Load XML layout as an Element
            org.w3c.dom.Element layoutElement = xmlLoader.loadLayoutAsElement(layoutLocation);

            if (layoutElement == null) {
                LOGGER.error("Failed to load layout XML from resources!");
                LOGGER.error("Expected location: data/{}/{}.xml", layoutLocation.getNamespace(), layoutLocation.getPath());
                return;
            }

            LOGGER.debug("Layout XML loaded successfully");

            // Create UI builder and pass the XMLLayoutParser for datasource management
            this.uiBuilder = new UIBuilder(this.font, xmlLoader.getXmlParser());
            LOGGER.debug("UIBuilder created with XMLLayoutParser for dynamic datasource support");

            // Enable debugging if needed
            if (LOGGER.isDebugEnabled()) {
                uiBuilder.getDebugger().enable();
                uiBuilder.getDebugger().enableBoundsRendering();
            }

            // IMPORTANT: Call doOnInit() BEFORE loading layout so datasources are available for <repeated> elements
            // This allows <repeated datasource="..."> to find and use the injected datasources
            if (this.doOnInit != null) {
                LOGGER.debug("Calling doOnInit callback to inject datasources before layout parsing");
                this.doOnInit.apply(uiBuilder);
            }

            // Load the layout into UIBuilder using XML-first API
            // Now datasources are available, so <repeated> elements will render correctly
            LOGGER.debug("Loading layout into UIBuilder...");
            boolean loaded = uiBuilder.loadFromXml(layoutElement, this.width, this.height, this.minecraft.getWindow().getGuiScale());

            if (!loaded) {
                LOGGER.error("Failed to load layout into UIBuilder");
                return;
            }

            LOGGER.debug("Layout loaded successfully into UIBuilder");

            // Apply placeholders to update text with actual values
            LOGGER.debug("Applying placeholders to layout");
            applyPlaceholders();

            // Mark layout dirty after applying placeholders
            // This forces recalculation of dimensions when text content changes
            if (uiBuilder.getRootContainer() != null) {
                uiBuilder.getRootContainer().markLayoutDirty();
                LOGGER.debug("Marked layout dirty after applying placeholders");
            }

            // Verify the loaded layout
            if (LOGGER.isDebugEnabled()) {
                LOGGER.debug("Running layout verification...");
                uiBuilder.getDebugger().verifyLayoutConsistency();
                uiBuilder.getDebugger().logHierarchy();
            }

            // Setup event handlers (button clicks, etc)
            setupEventHandlers();

            LOGGER.debug("=== SCREEN INITIALIZATION COMPLETE ===");
        } catch (Exception e) {
            LOGGER.error("Fatal error during screen initialization", e);
            // Don't close the screen - let it display with partial content or error message
        }
    }

    @Override
    public void render(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
        // If the UIBuilder instance is undefined, there's nothing to render. Just stop.
        if (this.uiBuilder == null) {
            LOGGER.warn("UIBuilder is null - cannot render UI");

            return;
        }

        // Fill the screen with a transparent black background to make the rendered layout easier to see.
        guiGraphics.fill(0, 0, this.width, this.height, 0xAA000000);

        // Then render the built content.
        this.uiBuilder.render(guiGraphics, mouseX, mouseY, partialTick);
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double horizontalScroll, double verticalScroll) {
        if (this.uiBuilder != null) {
            ScrollEvent event = new ScrollEvent(mouseX, mouseY, horizontalScroll, verticalScroll);
            if (this.uiBuilder.onScrollEvent(event)) {
                return true;
            }
        }

        return super.mouseScrolled(mouseX, mouseY, horizontalScroll, verticalScroll);
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (uiBuilder != null) {
            MouseEvent event = new MouseEvent("click", mouseX, mouseY, button);
            if (this.uiBuilder.onMouseEvent(event)) {
                return true;
            }
        }

        return super.mouseClicked(mouseX, mouseY, button);
    }

    /**
     * Apply placeholder values from the placeholders map to the UI layout. This updates text elements with actual game data.
     */
    private void applyPlaceholders() {
        try {
            ContainerBase root = uiBuilder.getRootContainer();
            if (root == null) {
                LOGGER.warn("Root container is null, cannot apply placeholders");

                return;
            }

            LOGGER.debug("=== APPLYING PLACEHOLDERS ===");
            LOGGER.debug("Placeholder map has {} entries", placeholders.size());

            applyPlaceholdersRecursive(root);

            LOGGER.debug("Placeholders applied successfully");
        } catch (Exception e) {
            LOGGER.error("Error applying placeholders", e);
        }
    }

    private void applyPlaceholdersRecursive(UIElement element) {
        if (element instanceof TextElement text) {
            String originalText = text.getText();
            String newText = originalText;

            // Replace each placeholder (format: {{key}})
            for (Map.Entry<String, String> placeholder : placeholders.entrySet()) {
                String search = "{{" + placeholder.getKey() + "}}";
                newText = newText.replace(search, placeholder.getValue() != null ? placeholder.getValue() : "");
            }

            if (!newText.equals(originalText)) {
                text.setText(newText);
            }
        } else if (element instanceof ContainerBase container) {
            for (UIElement child : container.getChildren()) {
                applyPlaceholdersRecursive(child);
            }
        }
    }

    private void setupEventHandlers() {
        List<ButtonElement> buttons = uiBuilder.getElementsByType(ButtonElement.class);

        for (ButtonElement buttonElement : buttons) {
            switch (buttonElement.role) {
                case "close": {
                    //
                    buttonElement.setOnClickCallback(this::onClose);
                    break;
                }
                case "submit": {
                    //
                    break;
                }
                default: {
                    //
                    break;
                }
            }
        }
    }

    @Override
    public void onClose() {
        LOGGER.debug("Closing screen");

        if (this.minecraft != null && this.minecraft.getConnection() != null && this.doOnClosure != null) {
            this.doOnClosure.apply(this.minecraft);
        }

        // Call parent onClose to actually close the screen
        super.onClose();
    }
}

