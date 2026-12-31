package tech.syren_dev.lib.slml;

import tech.syren_dev.lib.slml.builder.*;
import tech.syren_dev.lib.slml.builder.events.*;
import tech.syren_dev.lib.slml.builder.xml.XMLAwareLayoutLoader;
import tech.syren_dev.lib.slml.elements.ButtonElement;
import tech.syren_dev.lib.slml.elements.TextElement;
import tech.syren_dev.lib.slml.elements.items.ItemNameElement;
import tech.syren_dev.lib.slml.elements.base.ContainerBase;
import tech.syren_dev.lib.slml.elements.base.UIElement;
import tech.syren_dev.lib.slml.elements.base.BaseUIElement;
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

/**
 * A custom Minecraft screen that uses SLML for layout and rendering. It supports XML layouts, placeholder substitution, and custom event callbacks.
 */
public class CustomScreen extends Screen {
    private static final Logger LOGGER = LoggerFactory.getLogger("SLML:CustomScreen");

    private final Player player;

    private final ResourceLocation layoutLocation;
    private UIBuilder uiBuilder;
    private final Map<String, String> placeholders;
    private final Boolean pauseScreen;

    private Function<Minecraft, Boolean> doOnClosure;
    private Function<UIBuilder, Boolean> doOnInit;
    private boolean doDebugging = false;

    /**
     * Creates a new CustomScreen.
     *
     * @param player The player who owns this screen.
     * @param namespace The namespace for the layout resource.
     * @param layout The path to the layout XML file (relative to namespace:ui/).
     * @param isPauseScreen Whether the screen should pause the game.
     */
    public CustomScreen(Player player, String namespace, String layout, Boolean isPauseScreen) {
        super(Component.empty());

        this.player = player;
        this.layoutLocation = ResourceLocation.fromNamespaceAndPath(namespace, "ui/" + layout);
        this.placeholders = new HashMap<>();
        this.pauseScreen = isPauseScreen;
    }

    /**
     * Creates a new CustomScreen without pausing the game.
     *
     * @param player The player who owns this screen.
     * @param namespace The namespace for the layout resource.
     * @param layout The path to the layout XML file (relative to namespace:ui/).
     */
    public CustomScreen(Player player, String namespace, String layout) {
        this(player, namespace, layout, false);
    }

    public void enableDebugging() {
        this.doDebugging = true;
    }

    /**
     * Sets a callback to be executed when the screen is closed.
     *
     * @param callback A function that takes the Minecraft instance and returns true if the closure was handled.
     */
    public void setOnCloseCallback(Function<Minecraft, Boolean> callback) {
        this.doOnClosure = callback;
    }

    /**
     * Sets a callback to be executed during screen initialization. This is called before the layout is loaded, allowing for dynamic datasource injection.
     *
     * @param callback A function that takes the UIBuilder and returns true if initialization was successful.
     */
    public void setOnInitCallback(Function<UIBuilder, Boolean> callback) {
        this.doOnInit = callback;
    }

    /**
     * Defines a placeholder value to be substituted in the layout.
     *
     * @param key The placeholder key (e.g., "userName").
     * @param value The value to substitute (e.g., "John Doe").
     */
    public void definePlaceholder(String key, String value) {
        this.placeholders.put(key, value);
    }

    /**
     * @return The player associated with this screen.
     */
    public Player getPlayer() {
        return this.player;
    }

    /**
     * @return The UIBuilder used to render this screen.
     */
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
            XMLAwareLayoutLoader xmlLoader = new XMLAwareLayoutLoader();

            Map<String, Object> placeholdersAsObjects = new HashMap<>(placeholders);
            xmlLoader.setPlaceholders(placeholdersAsObjects);

            org.w3c.dom.Element layoutElement = xmlLoader.loadLayoutAsElement(layoutLocation);

            if (layoutElement == null) {
                LOGGER.error("Failed to load layout XML from resources! Expected location: data/{}/{}.xml", layoutLocation.getNamespace(), layoutLocation.getPath());
                return;
            }

            this.uiBuilder = new UIBuilder(this.font, xmlLoader.getXmlParser());

            if (LOGGER.isDebugEnabled() && this.doDebugging) {
                uiBuilder.getDebugger().enable();
                uiBuilder.getDebugger().enableBoundsRendering();
            }

            if (this.doOnInit != null) {
                this.doOnInit.apply(uiBuilder);
            }

            boolean loaded = uiBuilder.loadFromXml(layoutElement, this.width, this.height, this.minecraft.getWindow().getGuiScale());

            if (!loaded) {
                LOGGER.error("Failed to load layout into UIBuilder");
                return;
            }

            applyPlaceholders();

            if (uiBuilder.getRootContainer() != null) {
                uiBuilder.getRootContainer().markLayoutDirty();
            }

            if (LOGGER.isDebugEnabled() && this.doDebugging) {
                uiBuilder.getDebugger().verifyLayoutConsistency();
                uiBuilder.getDebugger().logHierarchy();
            }

            setupEventHandlers();
        } catch (Exception e) {
            LOGGER.error("Fatal error during screen initialization", e);
        }
    }

    @Override
    public void render(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
        if (this.uiBuilder == null) {
            LOGGER.warn("UIBuilder is null - cannot render UI");
            return;
        }

        guiGraphics.fill(0, 0, this.width, this.height, 0xAA000000);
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

            applyPlaceholdersRecursive(root);
        } catch (Exception e) {
            LOGGER.error("Error applying placeholders", e);
        }
    }

    private void applyPlaceholdersToRenderStyle(ContainerBase container, RenderStyle style) {
        String originalStyle = style.getOriginalStyleString();
        if (originalStyle == null || originalStyle.isEmpty()) {
            return;
        }

        String replacedStyle = originalStyle;
        for (Map.Entry<String, String> placeholder : placeholders.entrySet()) {
            String search = "{{" + placeholder.getKey() + "}}";
            replacedStyle = replacedStyle.replace(search, placeholder.getValue() != null ? placeholder.getValue() : "");
        }

        if (!replacedStyle.equals(originalStyle)) {
            RenderStyle newStyle = RenderStyle.fromString(replacedStyle);
            container.setRenderStyle(newStyle);
        }
    }

    private void applyPlaceholdersRecursive(UIElement element) {
        if (element instanceof TextElement text) {
            String originalText = text.getText();
            String newText = originalText;

            for (Map.Entry<String, String> placeholder : placeholders.entrySet()) {
                String search = "{{" + placeholder.getKey() + "}}";
                newText = newText.replace(search, placeholder.getValue() != null ? placeholder.getValue() : "");
            }

            if (!newText.equals(originalText)) {
                text.setText(newText);
            }
        } else if (element instanceof ButtonElement button) {
            String originalLabel = button.getLabel();
            String newLabel = originalLabel;

            for (Map.Entry<String, String> placeholder : placeholders.entrySet()) {
                String search = "{{" + placeholder.getKey() + "}}";
                newLabel = newLabel.replace(search, placeholder.getValue() != null ? placeholder.getValue() : "");
            }

            if (!newLabel.equals(originalLabel)) {
                button.setLabel(newLabel);
            }
        } else if (element instanceof ItemNameElement itemName) {
            String originalItemId = itemName.getItemId();
            String newItemId = originalItemId;
            String originalItemNbt = itemName.getItemNbt();
            String newItemNbt = originalItemNbt;

            for (Map.Entry<String, String> placeholder : placeholders.entrySet()) {
                String search = "{{" + placeholder.getKey() + "}}";
                String replacement = placeholder.getValue() != null ? placeholder.getValue() : "";
                newItemId = newItemId.replace(search, replacement);
                newItemNbt = newItemNbt.replace(search, replacement);
            }

            if (!newItemId.equals(originalItemId)) {
                itemName.setItemId(newItemId);
            }
            if (!newItemNbt.equals(originalItemNbt)) {
                itemName.setItemNbt(newItemNbt);
            }
        } else if (element instanceof ContainerBase container) {
            RenderStyle style = container.getRenderStyle();
            if (style != null) {
                applyPlaceholdersToRenderStyle(container, style);
            }
        }

        if (element instanceof ContainerBase container) {
            List<UIElement> childrenToProcess = container.getFlexChildren();
            for (UIElement child : childrenToProcess) {
                applyPlaceholdersRecursive(child);
            }
        } else if (element instanceof BaseUIElement baseElement) {
            for (UIElement child : baseElement.getChildren()) {
                applyPlaceholdersRecursive(child);
            }
        }
    }

    private void setupEventHandlers() {
        List<ButtonElement> buttons = uiBuilder.getElementsByType(ButtonElement.class);

        for (ButtonElement buttonElement : buttons) {
            switch (buttonElement.role) {
                case "close":
                    buttonElement.setOnClickCallback(this::onClose);
                    break;
                case "submit":
                    break;
                default:
                    break;
            }
        }
    }

    @Override
    public void onClose() {
        LOGGER.trace("Closing screen");

        if (this.minecraft != null && this.minecraft.getConnection() != null && this.doOnClosure != null) {
            this.doOnClosure.apply(this.minecraft);
        }

        super.onClose();
    }
}
