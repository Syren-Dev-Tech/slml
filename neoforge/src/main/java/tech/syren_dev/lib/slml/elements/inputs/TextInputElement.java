package tech.syren_dev.lib.slml.elements.inputs;

import tech.syren_dev.lib.slml.helpers.Constants;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.Font;
import org.lwjgl.glfw.GLFW;
import org.w3c.dom.Element;
import tech.syren_dev.lib.slml.builder.Dimension;
import tech.syren_dev.lib.slml.builder.DimensionParser;
import tech.syren_dev.lib.slml.builder.events.*;

/**
 * A text input element for user text entry.
 */
public class TextInputElement extends InputElement {
    protected StringBuilder value;
    protected String placeholder;
    protected int maxLength;
    protected int cursorPosition;

    /**
     * Creates a new TextInputElement instance and initializes the internal state required for safe use by callers.
     * @param x the horizontal coordinate in pixels
     * @param y the vertical coordinate in pixels
     * @param width the width in pixels for the target region
     * @param height the height in pixels for the target region
     * @param font the font renderer used to measure and draw text
     */
    public TextInputElement(int x, int y, int width, int height, Font font) {
        super(x, y, width, height, font);
        this.value = new StringBuilder();
        this.placeholder = "";
        this.maxLength = 256;
        this.cursorPosition = 0;
    }

    /**
     * Creates a new TextInputElement instance and initializes the internal state required for safe use by callers.
     * @param x the horizontal coordinate in pixels
     * @param y the vertical coordinate in pixels
     * @param width the width in pixels for the target region
     * @param height the height in pixels for the target region
     * @param font the font renderer used to measure and draw text
     */
    public TextInputElement(Dimension x, Dimension y, Dimension width, Dimension height, Font font) {
        super(x, y, width, height, font);
        this.value = new StringBuilder();
        this.placeholder = "";
        this.maxLength = 256;
        this.cursorPosition = 0;
    }

    /**
     * Creates and returns an instance from the provided xml source data.
     * @param xmlElement the XML element that provides source attributes and child nodes
     * @param font the font renderer used to measure and draw text
     * @return the computed result produced by this operation
     */
    public static TextInputElement fromXml(Element xmlElement, Font font) {
        
        Dimension[] dims = DimensionParser.parseAllDimensionsFromXml(xmlElement, 0, 0, 100, 20);
        Dimension x = dims[0];
        Dimension y = dims[1];
        Dimension width = dims[2];
        Dimension height = dims[3];

        TextInputElement input = new TextInputElement(x, y, width, height, font);

        String placeholder = xmlElement.getAttribute(Constants.PROP_PLACEHOLDER);
        if (!placeholder.isEmpty()) {
            input.placeholder = placeholder;
        }

        String maxLengthStr = xmlElement.getAttribute("maxLength");
        if (!maxLengthStr.isEmpty()) {
            try {
                input.maxLength = Integer.parseInt(maxLengthStr);
            } catch (NumberFormatException e) {
                
            }
        }

        return input;
    }

    /**
     * Updates the placeholder setting used by this instance in subsequent operations.
     * @param placeholder the string value representing placeholder
     */
    public void setPlaceholder(String placeholder) {
        this.placeholder = placeholder;
    }

    /**
     * Returns the current placeholder stored on this instance.
     * @return the current placeholder value
     */
    public String getPlaceholder() {
        return placeholder;
    }

    /**
     * Updates the max length setting used by this instance in subsequent operations.
     * @param maxLength the numeric max length value used during computation
     */
    public void setMaxLength(int maxLength) {
        this.maxLength = maxLength;
    }

    /**
     * Returns the current value stored on this instance.
     * @return the current value value
     */
    @Override
    public String getValue() {
        return value.toString();
    }

    /**
     * Updates the value setting used by this instance in subsequent operations.
     * @param value the value to assign, parse, or otherwise process
     */
    @Override
    public void setValue(String value) {
        this.value = new StringBuilder(value != null ? value : "");
        this.cursorPosition = Math.min(this.value.length(), this.maxLength);
    }

    /**
     * Handles a lifecycle or input callback and performs associated state updates.
     * @param event the event payload containing input metadata and state
     * @return true if the requested condition is met; otherwise, false
     */
    @Override
    public boolean onKeyboardEvent(KeyboardEvent event) {
        if (!focused) {
            return false;
        }

        int keyCode = event.getKeyCode();
        if (keyCode == GLFW.GLFW_KEY_BACKSPACE) {
            if (cursorPosition > 0) {
                value.deleteCharAt(cursorPosition - 1);
                cursorPosition--;
            }
            return true;
        } else if (keyCode == GLFW.GLFW_KEY_DELETE) {
            if (cursorPosition < value.length()) {
                value.deleteCharAt(cursorPosition);
            }
            return true;
        } else if (keyCode == GLFW.GLFW_KEY_LEFT) {
            cursorPosition = Math.max(0, cursorPosition - 1);
            return true;
        } else if (keyCode == GLFW.GLFW_KEY_RIGHT) {
            cursorPosition = Math.min(value.length(), cursorPosition + 1);
            return true;
        } else if (keyCode == GLFW.GLFW_KEY_HOME) {
            cursorPosition = 0;
            return true;
        } else if (keyCode == GLFW.GLFW_KEY_END) {
            cursorPosition = value.length();
            return true;
        }

        return false;
    }

    /**
     * Adds the provided value to this object and updates dependent state.
     * @param ch the character to append or process for input state
     */
    public void addCharacter(char ch) {
        if (focused && value.length() < maxLength && isPrintableChar(ch)) {
            value.insert(cursorPosition, ch);
            cursorPosition++;
        }
    }

    /**
     * Checks whether printable char is currently enabled or satisfied.
     * @param ch the character to append or process for input state
     * @return true if the requested condition is met; otherwise, false
     */
    private boolean isPrintableChar(char ch) {
        return ch >= 32 && ch < 127;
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
        
        int x = this.getX();
        int y = this.getY();
        int width = this.getWidth();
        int height = this.getHeight();

        int bgColor = focused ? 0xFF4C4C4C : 0xFF3C3C3C;
        if (renderStyle.hasBackgroundColor()) {
            bgColor = renderStyle.getBackgroundColor();
        }
        graphics.fill(x, y, x + width, y + height, bgColor);

        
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

        
        String displayText = value.isEmpty() ? placeholder : value.toString();
        int textColor = value.isEmpty() ? 0xFF888888 : textStyle.getColor();
        graphics.pose().pushPose();
        try {
            graphics.drawString(font, displayText, x + 4, y + (height - 8) / 2, textColor, false);
        } finally {
            graphics.pose().popPose();
        }

        
        if (focused) {
            int cursorX = x + 4 + font.width(value.substring(0, Math.min(cursorPosition, value.length())));
            graphics.fill(cursorX, y + 2, cursorX + 1, y + height - 2, 0xFFFFFFFF);
        }
    }
}
