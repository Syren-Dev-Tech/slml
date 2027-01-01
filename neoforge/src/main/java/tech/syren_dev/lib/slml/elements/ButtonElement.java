package tech.syren_dev.lib.slml.elements;

import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.w3c.dom.Element;
import tech.syren_dev.lib.slml.builder.Dimension;
import tech.syren_dev.lib.slml.builder.DimensionParser;
import tech.syren_dev.lib.slml.builder.LabelStyle;
import tech.syren_dev.lib.slml.builder.events.MouseEvent;
import tech.syren_dev.lib.slml.elements.base.LabelElement;

/**
 * Clickable button element with label styling and optional vanilla sprite rendering.
 */
public class ButtonElement extends LabelElement {
    private static final Logger LOGGER = LoggerFactory.getLogger("SLML:ButtonElement");

    public final String role;
    private Runnable onClickCallback = () -> {};
    private boolean hovered;
    private boolean active = true;
    private boolean vanilla = false;

    /**
     * Creates a new ButtonElement instance and initializes the internal state required for safe use by callers.
     * @param role the string value representing role
     * @param x the horizontal coordinate in pixels
     * @param y the vertical coordinate in pixels
     * @param width the width in pixels for the target region
     * @param height the height in pixels for the target region
     * @param label the string value representing label
     * @param font the font renderer used to measure and draw text
     */
    public ButtonElement(String role, int x, int y, int width, int height, String label, Font font) {
        this(role, Dimension.parse(x), Dimension.parse(y), Dimension.parse(width), Dimension.parse(height), label, font);
    }

    /**
     * Creates a new ButtonElement instance and initializes the internal state required for safe use by callers.
     * @param role the string value representing role
     * @param x the horizontal coordinate in pixels
     * @param y the vertical coordinate in pixels
     * @param width the width in pixels for the target region
     * @param height the height in pixels for the target region
     * @param label the string value representing label
     * @param font the font renderer used to measure and draw text
     */
    public ButtonElement(String role, Dimension x, Dimension y, Dimension width, Dimension height, String label, Font font) {
        super(x, y, width, height, label, font);
        this.role = role;
    }

    /**
     * Creates and returns an instance from the provided xml source data.
     * @param xmlElement the XML element that provides source attributes and child nodes
     * @param font the font renderer used to measure and draw text
     * @return the computed result produced by this operation
     */
    public static ButtonElement fromXml(Element xmlElement, Font font) {
        Dimension x = DimensionParser.parseDimensionFromXml(xmlElement, "x", 0);
        Dimension y = DimensionParser.parseDimensionFromXml(xmlElement, "y", 0);
        Dimension width = DimensionParser.parseDimensionFromXmlAutoDefault(xmlElement, "width");
        Dimension height = DimensionParser.parseDimensionFromXmlAutoDefault(xmlElement, "height");

        String label = xmlElement.getTextContent() != null ? xmlElement.getTextContent().trim() : "Button";
        String role = xmlElement.getAttribute("role");
        if (role.isEmpty()) {
            role = "button";
        }
        if (xmlElement.hasAttribute("label")) {
            label = xmlElement.getAttribute("label");
        }

        ButtonElement button = new ButtonElement(role, x, y, width, height, label, font);
        button.vanilla = Boolean.parseBoolean(xmlElement.getAttribute("vanilla"));
        button.active = !xmlElement.hasAttribute("active") || Boolean.parseBoolean(xmlElement.getAttribute("active"));
        if (xmlElement.hasAttribute("disabled")) {
            button.active = !Boolean.parseBoolean(xmlElement.getAttribute("disabled"));
        }
        button.labelStyle = LabelStyle.parse(xmlElement.getAttribute("style"));
        return button;
    }

    /**
     * Computes and returns the preferred width operation for this instance.
     * @return the computed result produced by this operation
     */
    @Override
    protected int preferredWidth() {
        return Math.max(100, labelStyle.width(font, label) + Math.max(16, getPadding().getHorizontal()));
    }

    /**
     * Computes and returns the minimum height operation for this instance.
     * @return the computed result produced by this operation
     */
    @Override
    protected int minimumHeight() {
        return vanilla ? 20 : 0;
    }

    /**
     * Renders this component using the current layout and rendering context.
     * @param graphics the rendering context used to issue draw commands
     * @param mouseX the mouse X position in screen coordinates
     * @param mouseY the mouse Y position in screen coordinates
     * @param partialTick the interpolation value for smooth frame rendering
     */
    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        hovered = mouseX >= getX() && mouseX < getX() + getWidth() && mouseY >= getY() && mouseY < getY() + getHeight();

        if (vanilla) {
            String sprite = !active ? "widget/button_disabled" : hovered ? "widget/button_highlighted" : "widget/button";
            graphics.blitSprite(net.minecraft.resources.ResourceLocation.withDefaultNamespace(sprite), getX(), getY(), getWidth(), getHeight());
        }

        renderBackgroundAndBorder(graphics);
        int color = !active ? 0xFFA0A0A0 : getRenderStyle().hasTextColor() ? getRenderStyle().getTextColor() : 0xFFFFFFFF;
        labelStyle.draw(
                graphics,
                font,
                label,
                getX() + getPadding().getLeft(),
                getY() + getPadding().getTop(),
                getWidth() - getPadding().getLeft() - getPadding().getRight(),
                getHeight() - getPadding().getTop() - getPadding().getBottom(),
                color,
                true
        );
    }

    /**
     * Returns the current label stored on this instance.
     * @return the current label value
     */
    public String getLabel() {
        return label;
    }

    /**
     * Updates the label setting used by this instance in subsequent operations.
     * @param label the string value representing label
     */
    public void setLabel(String label) {
        this.label = label;
        updateComputedDimensions();
        markLayoutDirty();
    }

    /**
     * Updates the on click callback setting used by this instance in subsequent operations.
     * @param callback the callback to invoke when the associated lifecycle event occurs
     */
    public void setOnClickCallback(Runnable callback) {
        this.onClickCallback = callback;
    }

    /**
     * Handles a lifecycle or input callback and performs associated state updates.
     * @param event the event payload containing input metadata and state
     * @return true if the requested condition is met; otherwise, false
     */
    @Override
    public boolean onMouseEvent(MouseEvent event) {
        String buttonId = getId() != null ? getId() : "(unnamed)";

        if (!"click".equals(event.getType())) {
            LOGGER.trace("Button [{}] ignoring mouse event type: {}", buttonId, event.getType());
            return false;
        }

        double mouseX = event.getClientX();
        double mouseY = event.getClientY();
        int buttonX = getX();
        int buttonY = getY();
        int buttonWidth = getWidth();
        int buttonHeight = getHeight();

        boolean isInBounds = mouseX >= buttonX && mouseX <= buttonX + buttonWidth && mouseY >= buttonY && mouseY <= buttonY + buttonHeight;
        if (!isInBounds) {
            LOGGER.trace(
                    "Button [{}] click outside bounds: mouse ({},{}), button bounds: ({},{})-({},{})",
                    buttonId,
                    (int) mouseX,
                    (int) mouseY,
                    buttonX,
                    buttonY,
                    buttonX + buttonWidth,
                    buttonY + buttonHeight
            );
            return false;
        }

        if (!active) {
            LOGGER.trace("Button [{}] clicked but inactive", buttonId);
            return false;
        }

        LOGGER.trace("Button [{}] clicked! Executing callback", buttonId);
        onClickCallback.run();
        return true;
    }

    /**
     * Checks whether active is currently enabled or satisfied.
     * @return true if the requested condition is met; otherwise, false
     */
    public boolean isActive() {
        return active;
    }

    /**
     * Updates the active setting used by this instance in subsequent operations.
     * @param active true to enable active; false to disable it
     */
    public void setActive(boolean active) {
        this.active = active;
    }
}
