package com.github.syren_dev_tech.slml.builder;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.Font;
import net.minecraft.network.chat.Component;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.w3c.dom.Element;

/**
 * A text element that can display text with customizable styling.
 */
public class TextElement extends BaseUIElement {
    private static final Logger LOGGER = LoggerFactory.getLogger("SLML:TextElement");

    private String text;
    private TextStyle style;
    private final Font font;
    private boolean autoSizeFromText = false;

    public TextElement(int x, int y, String text, Font font) {
        super(x, y, 0, 0);
        this.text = text != null ? text : "";
        this.font = font;
        this.style = new TextStyle();
        this.autoSizeFromText = true;
        updateSize();
    }

    public TextElement(Dimension x, Dimension y, String text, Font font) {
        super(x, y, Dimension.parse("auto"), Dimension.parse("auto"));
        this.text = text != null ? text : "";
        this.font = font;
        this.style = new TextStyle();
        this.autoSizeFromText = true;
        updateSize();
    }

    /**
     * Constructor with explicit pixel dimensions. Used for dynamic element creation where size is pre-calculated.
     */
    public TextElement(int x, int y, int width, int height, String text, Font font) {
        super(x, y, width, height);
        this.text = text != null ? text : "";
        this.font = font;
        this.style = new TextStyle();
        this.autoSizeFromText = false; // Don't auto-size when explicit dimensions given
    }


    /**
     * Create a TextElement from an XML element. Expected XML attributes: text, x, y, width, height, style (optional)
     */
    public static TextElement fromXml(Element xmlElement, Font font) {
        String text = xmlElement.getAttribute("text");
        if (text.isEmpty()) {
            // Support content-style text: <text>Hello</text>
            text = xmlElement.getTextContent() != null ? xmlElement.getTextContent().trim() : "";
        }

        // Parse position dimensions
        Dimension x = DimensionParser.parseDimensionFromXml(xmlElement, "x", 0);
        Dimension y = DimensionParser.parseDimensionFromXml(xmlElement, "y", 0);

        // Parse size dimensions - use "auto" if not specified so they can be auto-sized from content
        Dimension width = !xmlElement.getAttribute("width").isEmpty() 
            ? DimensionParser.parseDimensionFromXml(xmlElement, "width", 0)
            : Dimension.parse("auto");
        Dimension height = !xmlElement.getAttribute("height").isEmpty()
            ? DimensionParser.parseDimensionFromXml(xmlElement, "height", 0)
            : Dimension.parse("auto");

        LOGGER.debug("TextElement.fromXml: text='{}'", text);
        LOGGER.debug("  Position: x={}, y={}", x, y);
        LOGGER.debug("  Size: width={}, height={}", width, height);

        TextElement element = new TextElement(x, y, text, font);
        
        // Override auto dimensions with explicit ones if provided
        if (!xmlElement.getAttribute("width").isEmpty() || !xmlElement.getAttribute("height").isEmpty()) {
            element.setSizeDimensions(width, height);
            LOGGER.debug("TextElement: set explicit dimensions width={}, height={}", width, height);
        } else {
            // Both auto - dimensions were already set in constructor with auto values
            // Call updateComputedDimensions to calculate actual sizes
            element.updateComputedDimensions();
            LOGGER.debug("TextElement: auto-sized both dimensions to {}x{}", element.width, element.height);
        }

        // Parse flexGrow if present
        String flexGrowStr = xmlElement.getAttribute("flexGrow");
        if (flexGrowStr.isEmpty()) {
            flexGrowStr = xmlElement.getAttribute("flex-grow");
        }
        if (!flexGrowStr.isEmpty()) {
            try {
                int flexGrow = Integer.parseInt(flexGrowStr);
                element.setFlexGrow(flexGrow);
            } catch (NumberFormatException e) {
                LOGGER.warn("Failed to parse flexGrow: {}", flexGrowStr);
            }
        }

        LOGGER.debug("TextElement created: id={} text='{}' final size={}x{}", element.getId() != null ? element.getId() : "(no id)", text, element.width, element.height);

        return element;
    }

    public void setText(String text) {
        String oldText = this.text;
        this.text = text != null ? text : "";
        // Always try to update size - updateSize() is smart about what to recalculate
        updateSize();
        LOGGER.debug("TextElement.setText for {}: '{}' -> '{}' (size: {}x{}, autoSize: {})", getId() != null ? getId() : "(unnamed)", oldText, this.text, this.width, this.height, autoSizeFromText);
    }

    /**
     * Set text by replacing {{key}} placeholders with provided values.
     *
     * @param template The template string containing {{key}} placeholders
     * @param placeholders A map of placeholder keys to their replacement values
     */
    public void setTextWithPlaceholders(String template, java.util.Map<String, String> placeholders) {
        if (template == null || placeholders == null) {
            setText(template != null ? template : "");
            return;
        }

        String result = template;
        for (java.util.Map.Entry<String, String> entry : placeholders.entrySet()) {
            if (entry.getValue() != null) {
                result = result.replace("{{" + entry.getKey() + "}}", entry.getValue());
            }
        }
        setText(result);
    }

    public String getText() {
        return text;
    }

    public TextStyle getStyle() {
        return style;
    }

    public void setStyle(TextStyle style) {
        this.style = style;
    }

    private void updateSize() {
        // Auto-size any dimension that is 0
        if (this.width == 0) {
            // Width not set - calculate from text (fallback when font is unavailable)
            int calculatedWidth = font != null ? font.width(text) : (text != null ? text.length() * 6 : 0);
            this.width = Math.max(calculatedWidth, 1); // Ensure at least 1 pixel width
            // Update the dimension object so it persists through updateComputedDimensions() calls
            this.widthDimension = Dimension.parse(this.width);
        }
        if (this.height == 0) {
            // Height not set - use font's rendering definition for line height
            this.height = font != null ? font.lineHeight : 9; // Use font's line height or fallback to 9
            // Update the dimension object so it persists through updateComputedDimensions() calls
            this.heightDimension = Dimension.parse(this.height);
            LOGGER.trace("TextElement: auto-sized height to {} pixels", this.height);
        }
    }

    @Override
    public void updateComputedDimensions() {
        // Resolve position dimensions normally
        this.x = xDimension.resolve(parentWidth);
        this.y = yDimension.resolve(parentHeight);

        // Handle width: check if auto before using resolved value
        if (widthDimension.isAuto()) {
            int calculatedWidth = font != null ? font.width(text) : (text != null ? text.length() * 6 : 0);
            this.width = Math.max(calculatedWidth, 1);
            LOGGER.trace("TextElement.updateComputedDimensions: width is auto, calculated from text: {}", this.width);
        } else {
            this.width = widthDimension.resolve(parentWidth);
        }

        // Handle height: check if auto before using resolved value
        if (heightDimension.isAuto()) {
            this.height = font != null ? font.lineHeight : 9; // Use font's rendering definition or fallback to 9
            LOGGER.trace("TextElement.updateComputedDimensions: height is auto, using font line height: {}", this.height);
        } else {
            this.height = heightDimension.resolve(parentHeight);
        }

        // Ensure height is never 0
        if (this.height <= 0) {
            this.height = font != null ? font.lineHeight : 9;
            LOGGER.warn("TextElement.updateComputedDimensions: height resolved to {}, using font line height: {}", heightDimension.resolve(parentHeight), this.height);
        }
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        if (!isValidForRendering()) {
            return;
        }
        try {
            performRender(graphics);
        } catch (Exception e) {
            LOGGER.error("Error rendering text element", e);
        }
    }

    private boolean isValidForRendering() {
        if (text == null || text.isEmpty()) {
            LOGGER.trace("TextElement.render: {} - text is {}, skipping", getId() != null ? getId() : "(unnamed)", text == null ? "null" : "empty");
            return false;
        }

        if (this.width <= 0 || this.height <= 0) {
            LOGGER.warn("TextElement.render: {} has 0 size ({}x{}), text='{}', skipping", getId() != null ? getId() : "(unnamed)", width, height, text);
            return false;
        }

        if (font == null) {
            String elementId = getId() != null ? getId() : "(unnamed)";
            LOGGER.error("TextElement.render: {} - font is null, cannot render", elementId);
            return false;
        }

        return true;
    }

    private void performRender(GuiGraphics graphics) {
        String formattedText = style.buildFormattingCode() + text;
        int renderColor = style.getColor();
        String elementId = getId() != null ? getId() : "(unnamed)";

        logRenderDiagnostics(elementId, formattedText, renderColor);

        // Draw the text using Component (modern Minecraft requires this)
        graphics.drawString(font, Component.literal(formattedText), x, y, renderColor);
        LOGGER.trace("TextElement.render: {} - text rendered successfully", elementId);
    }

    private void logRenderDiagnostics(String elementId, String formattedText, int renderColor) {
        if (!LOGGER.isTraceEnabled()) {
            return;
        }
        boolean isValidColor = renderColor != 0 && renderColor != 0xFF000000;
        boolean isValidPosition = x >= -1000 && x <= 10000 && y >= -1000 && y <= 10000;

        LOGGER.trace("TextElement.render: {} at ({},{}) size {}x{} color=0x{} text='{}'", elementId, x, y, width, height, Integer.toHexString(renderColor), formattedText);
        LOGGER.trace("  Diagnostic: validColor={}, validPosition={}, fontNull={}, formattedText='{}'", isValidColor, isValidPosition, font == null, formattedText);
    }
}
