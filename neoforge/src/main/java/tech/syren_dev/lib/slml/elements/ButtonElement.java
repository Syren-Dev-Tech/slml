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

    public ButtonElement(String role, int x, int y, int width, int height, String label, Font font) {
        this(role, Dimension.parse(x), Dimension.parse(y), Dimension.parse(width), Dimension.parse(height), label, font);
    }

    public ButtonElement(String role, Dimension x, Dimension y, Dimension width, Dimension height, String label, Font font) {
        super(x, y, width, height, label, font);
        this.role = role;
    }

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

    @Override
    protected int preferredWidth() {
        return Math.max(100, labelStyle.width(font, label) + Math.max(16, getPadding().getHorizontal()));
    }

    @Override
    protected int minimumHeight() {
        return vanilla ? 20 : 0;
    }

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

    public String getLabel() {
        return label;
    }

    public void setLabel(String label) {
        this.label = label;
        updateComputedDimensions();
        markLayoutDirty();
    }

    public void setOnClickCallback(Runnable callback) {
        this.onClickCallback = callback;
    }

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

    public boolean isActive() {
        return active;
    }

    public void setActive(boolean active) {
        this.active = active;
    }
}
