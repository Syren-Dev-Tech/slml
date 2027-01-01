package tech.syren_dev.lib.slml.elements.inputs;

import tech.syren_dev.lib.slml.helpers.Constants;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.Font;
import org.w3c.dom.Element;
import tech.syren_dev.lib.slml.builder.Dimension;
import tech.syren_dev.lib.slml.builder.DimensionParser;
import tech.syren_dev.lib.slml.builder.events.*;

/**
 * A checkbox element for boolean input.
 */
public class CheckboxElement extends InputElement {
    private boolean checked;
    private String label;
    private static final int CHECKBOX_SIZE = 16;

    /**
     * Creates a new CheckboxElement instance and initializes the internal state required for safe use by callers.
     * @param x the horizontal coordinate in pixels
     * @param y the vertical coordinate in pixels
     * @param label the string value representing label
     * @param font the font renderer used to measure and draw text
     */
    public CheckboxElement(int x, int y, String label, Font font) {
        super(x, y, CHECKBOX_SIZE + 4 + font.width(label), CHECKBOX_SIZE, font);
        this.checked = false;
        this.label = label;
    }

    /**
     * Creates a new CheckboxElement instance and initializes the internal state required for safe use by callers.
     * @param x the horizontal coordinate in pixels
     * @param y the vertical coordinate in pixels
     * @param label the string value representing label
     * @param font the font renderer used to measure and draw text
     */
    public CheckboxElement(Dimension x, Dimension y, String label, Font font) {
        
        super(x, y, Dimension.parse(CHECKBOX_SIZE + 4 + font.width(label)), Dimension.parse(CHECKBOX_SIZE), font);
        this.checked = false;
        this.label = label;
    }

    /**
     * Creates and returns an instance from the provided xml source data.
     * @param xmlElement the XML element that provides source attributes and child nodes
     * @param font the font renderer used to measure and draw text
     * @return the computed result produced by this operation
     */
    public static CheckboxElement fromXml(Element xmlElement, Font font) {
        String label = xmlElement.getAttribute("label");
        if (label.isEmpty()) {
            label = "";
        }

        
        Dimension[] dims = DimensionParser.parseAllDimensionsFromXml(xmlElement, 0, 0, CHECKBOX_SIZE + 4 + font.width(label), CHECKBOX_SIZE);
        Dimension x = dims[0];
        Dimension y = dims[1];
        Dimension width = dims[2];
        Dimension height = dims[3];

        
        CheckboxElement checkbox = new CheckboxElement(x, y, label, font);

        
        if (!xmlElement.getAttribute("width").isEmpty() || !xmlElement.getAttribute("height").isEmpty()) {
            checkbox.setSize(width, height);
        }

        String checkedStr = xmlElement.getAttribute(Constants.PROP_CHECKED);
        if (!checkedStr.isEmpty()) {
            checkbox.checked = Boolean.parseBoolean(checkedStr);
        }

        return checkbox;
    }

    /**
     * Updates the label setting used by this instance in subsequent operations.
     * @param label the string value representing label
     */
    public void setLabel(String label) {
        this.label = label;
    }

    /**
     * Returns the current label stored on this instance.
     * @return the current label value
     */
    public String getLabel() {
        return label;
    }

    /**
     * Updates the checked setting used by this instance in subsequent operations.
     * @param checked true to enable checked; false to disable it
     */
    public void setChecked(boolean checked) {
        this.checked = checked;
    }

    /**
     * Checks whether checked is currently enabled or satisfied.
     * @return true if the requested condition is met; otherwise, false
     */
    public boolean isChecked() {
        return checked;
    }

    /**
     * Returns the current value stored on this instance.
     * @return the current value value
     */
    @Override
    public String getValue() {
        return String.valueOf(checked);
    }

    /**
     * Updates the value setting used by this instance in subsequent operations.
     * @param value the value to assign, parse, or otherwise process
     */
    @Override
    public void setValue(String value) {
        this.checked = Boolean.parseBoolean(value);
    }

    /**
     * Handles a lifecycle or input callback and performs associated state updates.
     * @param event the event payload containing input metadata and state
     * @return true if the requested condition is met; otherwise, false
     */
    @Override
    public boolean onMouseEvent(MouseEvent event) {
        if (isMouseInside((int) event.getClientX(), (int) event.getClientY())) {
            checked = !checked;
            return true;
        }
        return false;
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

        int boxColor = checked ? 0xFF4CAF50 : 0xFF3C3C3C;
        if (renderStyle.hasBackgroundColor()) {
            boxColor = renderStyle.getBackgroundColor();
        }
        graphics.fill(x, y, x + CHECKBOX_SIZE, y + CHECKBOX_SIZE, boxColor);

        
        if (renderStyle.hasBorderColor()) {
            int borderWeight = renderStyle.getBorderWeight();
            int borderColor = renderStyle.getBorderColor();

            for (int i = 0; i < borderWeight; i++) {
                graphics.fill(x + i, y + i, x + CHECKBOX_SIZE - i, y + i + 1, borderColor);
                graphics.fill(x + i, y + CHECKBOX_SIZE - i - 1, x + CHECKBOX_SIZE - i, y + CHECKBOX_SIZE - i, borderColor);
                graphics.fill(x + i, y + i, x + i + 1, y + CHECKBOX_SIZE - i, borderColor);
                graphics.fill(x + CHECKBOX_SIZE - i - 1, y + i, x + CHECKBOX_SIZE - i, y + CHECKBOX_SIZE - i, borderColor);
            }
        }

        
        if (checked) {
            graphics.fill(x + 3, y + 7, x + 6, y + 10, 0xFFFFFFFF);
            graphics.fill(x + 6, y + 5, x + 13, y + 8, 0xFFFFFFFF);
        }

        
        graphics.pose().pushPose();
        try {
            graphics.drawString(font, label, x + CHECKBOX_SIZE + 4, y + (CHECKBOX_SIZE - 8) / 2, textStyle.getColor(), false);
        } finally {
            graphics.pose().popPose();
        }
    }
}
