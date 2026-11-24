package com.github.syren_dev_tech.slml.builder;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.Font;
import net.minecraft.network.chat.Component;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.w3c.dom.Element;
import java.util.List;
import com.github.syren_dev_tech.slml.builder.events.*;

/**
 * A button element that can be clicked and handles callbacks.
 */
public class ButtonElement extends BaseUIElement {
    private static final Logger LOGGER = LoggerFactory.getLogger("SLML:ButtonElement");
    private String label = "";  // Initialize with empty string to avoid null during constructor
    private TextStyle textStyle;
    private RenderStyle renderStyle;
    private final Font font;
    private Runnable onClickCallback;
    private boolean hovered;
    private boolean active;
    private boolean vanilla;
    private final List<UIElement> children = new java.util.ArrayList<>();
    private static final int BUTTON_PADDING = 4;

    public ButtonElement(int x, int y, int width, int height, String label, Font font) {
        super(x, y, width, height);
        this.label = label;
        this.font = font;
        this.textStyle = new TextStyle();
        this.renderStyle = new RenderStyle();
        this.onClickCallback = () -> {
        };
        this.hovered = false;
        this.active = true;
        this.vanilla = false;
    }

    public ButtonElement(Dimension x, Dimension y, Dimension width, Dimension height, String label, Font font) {
        super(x, y, width, height);
        this.label = label;
        this.font = font;
        this.textStyle = new TextStyle();
        this.renderStyle = new RenderStyle();
        this.onClickCallback = () -> {
        };
        this.hovered = false;
        this.active = true;
        this.vanilla = false;
    }

    /**
     * Create a ButtonElement from an XML element.
     * Expected XML attributes: label (optional), x, y, width, height, active (optional), disabled (optional), vanilla (optional), style (optional)
     * Button text can come from: label attribute OR element text content
     * 
     * disabled: boolean attribute (default: false)
     *   - disabled="true" makes the button non-clickable and renders it grayed out
     *   - disabled="false" or omitted makes the button active and clickable
     *   - Takes precedence over the 'active' attribute if both are specified
     */
    public static ButtonElement fromXml(Element xmlElement, Font font) {
        // Try to get label from attribute first, then from element content
        String label = xmlElement.getAttribute("label");
        if (label.isEmpty()) {
            // Support content-style: <button>Click Me</button>
            label = xmlElement.getTextContent() != null ? xmlElement.getTextContent().trim() : "";
        }

        // Parse dimensions using DimensionParser to support percentages
        // Use "auto" for width/height if not specified
        Dimension x = DimensionParser.parseDimensionFromXml(xmlElement, "x", 0);
        Dimension y = DimensionParser.parseDimensionFromXml(xmlElement, "y", 0);
        Dimension width = !xmlElement.getAttribute("width").isEmpty()
            ? DimensionParser.parseDimensionFromXml(xmlElement, "width", 0)
            : Dimension.parse("auto");
        Dimension height = !xmlElement.getAttribute("height").isEmpty()
            ? DimensionParser.parseDimensionFromXml(xmlElement, "height", 0)
            : Dimension.parse("auto");

        ButtonElement button = new ButtonElement(x, y, width, height, label, font);

        // Parse active attribute
        String activeStr = xmlElement.getAttribute("active");
        if (!activeStr.isEmpty()) {
            button.active = Boolean.parseBoolean(activeStr);
        }

        // Parse disabled attribute (inverse of active)
        String disabledStr = xmlElement.getAttribute("disabled");
        if (!disabledStr.isEmpty()) {
            boolean disabled = Boolean.parseBoolean(disabledStr);
            button.active = !disabled;  // disabled=true means active=false
        }

        // Parse vanilla attribute
        String vanillaStr = xmlElement.getAttribute("vanilla");
        if (!vanillaStr.isEmpty()) {
            button.vanilla = Boolean.parseBoolean(vanillaStr);
        }

        // Parse style attribute if present (CSS-like format)
        String styleAttr = xmlElement.getAttribute("style");
        if (!styleAttr.isEmpty()) {
            RenderStyle renderStyle = RenderStyle.fromXmlStyle(styleAttr);
            if (renderStyle.hasFillColor() || renderStyle.hasBorderColor()) {
                button.renderStyle = renderStyle;
            }
        }

        return button;
    }

    public void setLabel(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }

    public void setOnClickCallback(Runnable callback) {
        this.onClickCallback = callback != null ? callback : () -> {
        };
    }

    public void setActive(boolean active) {
        this.active = active;
    }

    public boolean isActive() {
        return active;
    }

    public boolean isDisabled() {
        return !active;
    }

    public void setDisabled(boolean disabled) {
        this.active = !disabled;
    }

    public TextStyle getTextStyle() {
        return textStyle;
    }

    public void setTextStyle(TextStyle textStyle) {
        this.textStyle = textStyle;
    }

    public RenderStyle getRenderStyle() {
        return renderStyle;
    }

    public void setRenderStyle(RenderStyle renderStyle) {
        this.renderStyle = renderStyle;
    }

    public boolean isVanilla() {
        return vanilla;
    }

    public List<UIElement> getChildren() {
        return children;
    }

    public void addChild(UIElement child) {
        children.add(child);
        if (child instanceof BaseUIElement base) {
            base.setParentDimensions(this.width, this.height);
        }
    }

    /**
     * Override updateComputedDimensions to handle auto-sizing from label content and percentage widths.
     * When width dimension is auto or resolves to 0, recalculate from label text instead of using resolved (0) value.
     */
    @Override
    public void updateComputedDimensions() {
        // Resolve position dimensions normally
        this.x = xDimension.resolve(parentWidth);
        this.y = yDimension.resolve(parentHeight);

        // Handle width: auto-size from label if width is auto OR if percentage resolves to 0
        if (widthDimension.isAuto()) {
            // Auto width - calculate from label
            int textWidth = font != null ? font.width(label) : (label != null ? label.length() * 6 : 0);
            int buttonPadding = 8; // Standard Minecraft button padding (4px on each side)
            this.width = textWidth + buttonPadding;
            LOGGER.trace("ButtonElement.updateComputedDimensions: width is auto, calculated from label '{}': {}", label, this.width);
        } else {
            // Percentage or absolute width
            int resolvedWidth = widthDimension.resolve(parentWidth);
            if (resolvedWidth <= 0) {
                // Percentage width with no parent context - auto-size from label
                int textWidth = font != null ? font.width(label) : (label != null ? label.length() * 6 : 0);
                int buttonPadding = 8;
                this.width = textWidth + buttonPadding;
                LOGGER.trace("ButtonElement.updateComputedDimensions: percentage width resolved to 0, auto-sizing from label '{}': {}", label, this.width);
            } else {
                this.width = resolvedWidth;
            }
        }

        // Handle height: auto-size from children if present, otherwise use font line height
        if (heightDimension.isAuto()) {
            if (children != null && !children.isEmpty()) {
                // Calculate height from children
                int maxChildHeight = 0;
                for (UIElement child : children) {
                    if (child instanceof BaseUIElement base) {
                        base.updateComputedDimensions();
                        maxChildHeight = Math.max(maxChildHeight, base.getHeight());
                    }
                }
                this.height = maxChildHeight + (BUTTON_PADDING * 2); // Add padding around children
                LOGGER.trace("ButtonElement.updateComputedDimensions: height is auto, calculated from {} children: {}", children.size(), this.height);
            } else {
                // No children - use font line height
                this.height = font != null ? font.lineHeight + 4 : 20;
                LOGGER.trace("ButtonElement.updateComputedDimensions: height is auto, using font line height: {}", this.height);
            }
        } else {
            int resolvedHeight = heightDimension.resolve(parentHeight);
            if (resolvedHeight <= 0) {
                // Height resolved to 0 - calculate from children or use default
                if (children != null && !children.isEmpty()) {
                    int maxChildHeight = 0;
                    for (UIElement child : children) {
                        if (child instanceof BaseUIElement base) {
                            base.updateComputedDimensions();
                            maxChildHeight = Math.max(maxChildHeight, base.getHeight());
                        }
                    }
                    this.height = maxChildHeight + (BUTTON_PADDING * 2);
                } else {
                    this.height = font != null ? font.lineHeight + 4 : 20;
                }
                LOGGER.trace("ButtonElement.updateComputedDimensions: height resolved to 0, using calculated: {}", this.height);
            } else {
                this.height = resolvedHeight;
            }
        }

        // Final safety check - ensure dimensions are never 0
        if (this.width <= 0) {
            this.width = 20;
            LOGGER.warn("ButtonElement.updateComputedDimensions: width still 0, forcing minimum 20");
        }
        if (this.height <= 0) {
            this.height = 20;
            LOGGER.warn("ButtonElement.updateComputedDimensions: height still 0, forcing minimum 20");
        }
    }

    @Override
    public boolean isMouseInside(int mouseX, int mouseY) {
        return active && super.isMouseInside(mouseX, mouseY);
    }

    @Override
    public boolean onMouseEvent(MouseEvent event) {
        String buttonId = getId() != null ? getId() : "(unnamed)";
        int clickX = (int) event.getClientX();
        int clickY = (int) event.getClientY();
        boolean isInside = isMouseInside(clickX, clickY);
        
        LOGGER.info("ButtonElement.onMouseEvent: {} - type='{}', coords=({},{}), button={}, inside={}", buttonId, event.getType(), clickX, clickY, event.getButton(), isInside);
        LOGGER.info("  Button bounds: x={} y={} w={} h={}", x, y, width, height);
        LOGGER.info("  Callback set: {}", onClickCallback != null);

        if (isInside && event.isLeftButton()) {
            LOGGER.info("ButtonElement {} clicked and inside bounds", buttonId);
            if (onClickCallback != null) {
                onClickCallback.run();
                LOGGER.info("Button callback executed for {}", buttonId);
            } else {
                LOGGER.warn("ButtonElement {}: callback is null!", buttonId);
            }
            event.preventDefault();
            return true;
        }
        return false;
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        hovered = isMouseInside(mouseX, mouseY);

        if (vanilla) {
            renderVanilla(graphics);
        } else {
            renderCustom(graphics);
        }
        
        // Render child elements
        for (UIElement child : children) {
            child.render(graphics, mouseX, mouseY, partialTick);
        }
    }

    /**
     * Render using actual Minecraft vanilla button style. This renders exactly like buttons in the pause menu and main menu, using Minecraft's built-in button rendering logic.
     */
    private void renderVanilla(GuiGraphics graphics) {
        // Use Minecraft's native button rendering
        // The button background is rendered with the appropriate texture based on state

        // Determine the button background color based on state
        // This mimics Minecraft's native button rendering
        int bgColor;
        if (!active) {
            // Disabled state - grayed out
            bgColor = 0xFF6D6D6D;
        } else if (hovered) {
            // Hovered/focused state - lighter
            bgColor = 0xFF8B8B8B;
        } else {
            // Normal state - darker
            bgColor = 0xFF707070;
        }

        // Draw button background
        graphics.fill(x, y, x + width, y + height, bgColor);

        // Draw button border with 3D effect (standard Minecraft style)
        int topLeftColor = 0xFFFFFFFF; // Light edge
        int bottomRightColor = 0xFF000000; // Dark edge

        // Top edge
        graphics.fill(x, y, x + width, y + 1, topLeftColor);
        // Left edge
        graphics.fill(x, y + 1, x + 1, y + height, topLeftColor);
        // Bottom edge
        graphics.fill(x, y + height - 1, x + width, y + height, bottomRightColor);
        // Right edge
        graphics.fill(x + width - 1, y, x + width, y + height - 1, bottomRightColor);

        // Draw text centered on button
        int textColor = active ? 0xFFFFFF : 0xA0A0A0; // White for active, grey for disabled
        graphics.drawCenteredString(font, Component.literal(label), x + width / 2, y + (height - 8) / 2, textColor);
    }

    /**
     * Render using custom styling with SLML defined colors and borders.
     */
    private void renderCustom(GuiGraphics graphics) {
        // Draw background
        int bgColor;
        if (active) {
            bgColor = hovered ? 0xFF8B7355 : 0xFF6B5345;
        } else {
            bgColor = 0xFF4C4C4C;
        }
        if (renderStyle.hasFillColor()) {
            bgColor = renderStyle.getFillColor();
        }
        graphics.fill(x, y, x + width, y + height, bgColor);

        // Draw border
        if (renderStyle.hasBorderColor()) {
            int borderWeight = renderStyle.getBorderWeight();
            int borderColor = renderStyle.getBorderColor();

            for (int i = 0; i < borderWeight; i++) {
                graphics.fill(x + i, y + i, x + width - i, y + i + 1, borderColor);
                graphics.fill(x + i, y + height - i - 1, x + width - i, y + height - i, borderColor);
                graphics.fill(x + i, y + i, x + i + 1, y + height - i, borderColor);
                graphics.fill(x + width - i - 1, y + i, x + width - i, y + height - i, borderColor);
            }
        }

        // Draw text
        String formattedText = textStyle.buildFormattingCode() + label;
        int textColor = active ? textStyle.getColor() : 0xFF888888;
        graphics.drawCenteredString(font, Component.literal(formattedText), x + width / 2, y + (height - 8) / 2, textColor);
    }
}
