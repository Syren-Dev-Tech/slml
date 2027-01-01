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
 * Screen implementation that hosts an SLML layout and forwards Minecraft input/render lifecycle events.
 *
 * <p>Callers typically provide placeholders and optional init/close callbacks before opening the
 * screen. During {@link #init()}, the layout is resolved, converted into a {@link UIBuilder},
 * placeholder replacement is applied, and event handlers are wired.
 */
public class CustomScreen extends Screen {
    private static final Logger LOGGER = LoggerFactory.getLogger("SLML:CustomScreen");

    private final Player player;

    private final ResourceLocation layoutLocation;
    private UIBuilder uiBuilder;
    private final Map<String, Object> placeholders;
    private final Boolean pauseScreen;

    private Function<Minecraft, Boolean> doOnClosure;
    private Function<UIBuilder, Boolean> doOnInit;
    private boolean doDebugging = false;

    /**
     * Creates a screen bound to a specific SLML layout resource.
     *
     * @param player player that owns this UI session
     * @param namespace resource namespace containing the layout
     * @param layout layout file path relative to {@code ui/} (without extension)
     * @param isPauseScreen whether opening this screen should pause world simulation
     */
    public CustomScreen(Player player, String namespace, String layout, Boolean isPauseScreen) {
        super(Component.empty());

        this.player = player;
        this.layoutLocation = ResourceLocation.fromNamespaceAndPath(namespace, "ui/" + layout);
        this.placeholders = new HashMap<>();
        this.pauseScreen = isPauseScreen;
    }

    /**
     * Creates a non-pausing screen bound to a specific SLML layout resource.
     *
     * @param player player that owns this UI session
     * @param namespace resource namespace containing the layout
     * @param layout layout file path relative to {@code ui/} (without extension)
     */
    public CustomScreen(Player player, String namespace, String layout) {
        this(player, namespace, layout, false);
    }

    /**
     * Enables verbose UI debugging overlays and hierarchy diagnostics for this screen.
     */
    public void enableDebugging() {
        this.doDebugging = true;
    }

    /**
     * Sets a callback invoked from {@link #onClose()} before the screen is dismissed.
     *
     * @param callback function receiving the current {@link Minecraft} instance
     */
    public void setOnCloseCallback(Function<Minecraft, Boolean> callback) {
        this.doOnClosure = callback;
    }

    /**
     * Sets a callback invoked during initialization after the builder is created.
     *
     * <p>This hook is useful for supplying datasource content or element wiring before first render.
     *
     * @param callback function receiving the active {@link UIBuilder}
     */
    public void setOnInitCallback(Function<UIBuilder, Boolean> callback) {
        this.doOnInit = callback;
    }

    /**
     * Registers a placeholder token value used during layout text/style replacement.
     *
     * @param key placeholder key used in layout templates (without braces)
     * @param value replacement value injected for the key
     */
    public void definePlaceholder(String key, String value) {
        this.placeholders.put(key, value);
    }

    /**
     * Registers a placeholder token value used during layout text/style replacement.
     *
     * @param key placeholder key used in layout templates (without braces)
     * @param value replacement value injected for the key
     */
    public void definePlaceholderValue(String key, Object value) {
        this.placeholders.put(key, value);
    }

    /**
     * Returns the player associated with this screen session.
     *
     * @return owning player
     */
    public Player getPlayer() {
        return this.player;
    }

    /**
     * Returns the UI builder currently driving this screen.
     *
     * @return initialized builder, or {@code null} before {@link #init()} completes
     */
    public UIBuilder getUIBuilder() {
        return this.uiBuilder;
    }

    /**
     * Checks whether pause screen is currently enabled or satisfied.
     * @return true if the requested condition is met; otherwise, false
     */
    @Override
    public boolean isPauseScreen() {
        return this.pauseScreen;
    }

    /**
     * Initializes the SLML layout, builder, placeholders, and debug/event wiring.
     *
     * <p>If layout loading fails, the screen stays open but does not render custom UI content.
     */
    @Override
    protected void init() {
        super.init();

        try {
            XMLAwareLayoutLoader xmlLoader = new XMLAwareLayoutLoader();

            xmlLoader.setPlaceholders(new HashMap<>(placeholders));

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

    /**
     * Renders this component using the current layout and rendering context.
     * @param guiGraphics the GUI rendering context used to issue draw commands
     * @param mouseX the mouse X position in screen coordinates
     * @param mouseY the mouse Y position in screen coordinates
     * @param partialTick the interpolation value for smooth frame rendering
     */
    @Override
    public void render(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
        if (this.uiBuilder == null) {
            LOGGER.warn("UIBuilder is null - cannot render UI");
            return;
        }

        guiGraphics.fill(0, 0, this.width, this.height, 0xAA000000);
        this.uiBuilder.render(guiGraphics, mouseX, mouseY, partialTick);
    }

    /**
     * Forwards wheel input to the SLML event system, then falls back to default handling.
     *
     * @param mouseX mouse X position in screen coordinates
     * @param mouseY mouse Y position in screen coordinates
     * @param horizontalScroll horizontal wheel delta
     * @param verticalScroll vertical wheel delta
     * @return {@code true} when consumed by SLML or vanilla screen handling
     */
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

    /**
     * Forwards mouse click input to the SLML event system, then falls back to default handling.
     *
     * @param mouseX mouse X position in screen coordinates
     * @param mouseY mouse Y position in screen coordinates
     * @param button GLFW mouse button index
     * @return {@code true} when consumed by SLML or vanilla screen handling
     */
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
     * Applies all registered placeholders to text and style values in the loaded tree.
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

    /**
     * Re-parses a container style string after placeholder substitution.
     *
     * @param container container whose render style should be replaced
     * @param style current render style containing the original style string
     */
    private void applyPlaceholdersToRenderStyle(ContainerBase container, RenderStyle style) {
        String originalStyle = style.getOriginalStyleString();
        if (originalStyle == null || originalStyle.isEmpty()) {
            return;
        }

        String replacedStyle = PlaceholderEngine.render(originalStyle, placeholders);

        if (!replacedStyle.equals(originalStyle)) {
            RenderStyle newStyle = RenderStyle.fromString(replacedStyle);
            container.setRenderStyle(newStyle);
        }
    }

    /**
     * Recursively applies placeholder replacement to each element in the UI tree.
     *
     * @param element current tree node being visited
     */
    private void applyPlaceholdersRecursive(UIElement element) {
        if (element instanceof TextElement text) {
            String originalText = text.getText();
            String newText = originalText;

            newText = PlaceholderEngine.render(newText, placeholders);

            if (!newText.equals(originalText)) {
                text.setText(newText);
            }
        } else if (element instanceof ButtonElement button) {
            String originalLabel = button.getLabel();
            String newLabel = originalLabel;

            newLabel = PlaceholderEngine.render(newLabel, placeholders);

            if (!newLabel.equals(originalLabel)) {
                button.setLabel(newLabel);
            }
        } else if (element instanceof ItemNameElement itemName) {
            String originalItemId = itemName.getItemId();
            String newItemId = originalItemId;
            String originalItemNbt = itemName.getItemNbt();
            String newItemNbt = originalItemNbt;

            newItemId = PlaceholderEngine.render(newItemId, placeholders);
            newItemNbt = PlaceholderEngine.render(newItemNbt, placeholders);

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

    /**
     * Updates the up event handlers setting used by this instance in subsequent operations.
     */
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

    /**
     * Handles a lifecycle or input callback and performs associated state updates.
     */
    @Override
    public void onClose() {
        LOGGER.trace("Closing screen");

        if (this.minecraft != null && this.minecraft.getConnection() != null && this.doOnClosure != null) {
            this.doOnClosure.apply(this.minecraft);
        }

        super.onClose();
    }
}
