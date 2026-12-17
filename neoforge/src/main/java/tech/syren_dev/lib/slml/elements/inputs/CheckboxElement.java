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

    public CheckboxElement(int x, int y, String label, Font font) {
        super(x, y, CHECKBOX_SIZE + 4 + font.width(label), CHECKBOX_SIZE, font);
        this.checked = false;
        this.label = label;
    }

    public CheckboxElement(Dimension x, Dimension y, String label, Font font) {
        // For percentage-based widths, we use a default size since we don't know font.width yet
        super(x, y, Dimension.parse(CHECKBOX_SIZE + 4 + font.width(label)), Dimension.parse(CHECKBOX_SIZE), font);
        this.checked = false;
        this.label = label;
    }

    /**
     * Create a CheckboxElement from an XML element. Expected XML attributes: label, x, y, width (optional), height (optional), checked (optional)
     */
    public static CheckboxElement fromXml(Element xmlElement, Font font) {
        String label = xmlElement.getAttribute("label");
        if (label.isEmpty()) {
            label = "";
        }

        // Parse dimensions using DimensionParser to support percentages
        Dimension[] dims = DimensionParser.parseAllDimensionsFromXml(xmlElement, 0, 0, CHECKBOX_SIZE + 4 + font.width(label), CHECKBOX_SIZE);
        Dimension x = dims[0];
        Dimension y = dims[1];
        Dimension width = dims[2];
        Dimension height = dims[3];

        // Create with dimensions instead of the default label-based sizing
        CheckboxElement checkbox = new CheckboxElement(x, y, label, font);

        // Override the dimensions with parsed values if they were explicitly provided
        if (!xmlElement.getAttribute("width").isEmpty() || !xmlElement.getAttribute("height").isEmpty()) {
            checkbox.setSize(width, height);
        }

        String checkedStr = xmlElement.getAttribute(Constants.PROP_CHECKED);
        if (!checkedStr.isEmpty()) {
            checkbox.checked = Boolean.parseBoolean(checkedStr);
        }

        return checkbox;
    }

    public void setLabel(String label) {
        this.label = label;
    }

    /**
     * Gets the label of the checkbox.
     *
     * @return the label
     */
    public String getLabel() {
        return label;
    }

    /**
     * Sets the checked state of the checkbox.
     *
     * @param checked true to check, false to uncheck
     */
    public void setChecked(boolean checked) {
        this.checked = checked;
    }

    /**
     * Gets the current checked state of the checkbox.
     *
     * @return true if checked, false otherwise
     */
    public boolean isChecked() {
        return checked;
    }

    @Override
    public String getValue() {
        return String.valueOf(checked);
    }

    /**
     * Sets the checked state from a string value.
     *
     * @param value "true" or "false"
     */
    @Override
    public void setValue(String value) {
        this.checked = Boolean.parseBoolean(value);
    }

    @Override
    public boolean onMouseEvent(MouseEvent event) {
        if (isMouseInside((int) event.getClientX(), (int) event.getClientY())) {
            checked = !checked;
            return true;
        }
        return false;
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        // Draw checkbox background
        int x = this.getX();
        int y = this.getY();
        
        int boxColor = checked ? 0xFF4CAF50 : 0xFF3C3C3C;
        if (renderStyle.hasBackgroundColor()) {
            boxColor = renderStyle.getBackgroundColor();
        }
        graphics.fill(x, y, x + CHECKBOX_SIZE, y + CHECKBOX_SIZE, boxColor);

        // Draw border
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

        // Draw checkmark if checked
        if (checked) {
            graphics.fill(x + 3, y + 7, x + 6, y + 10, 0xFFFFFFFF);
            graphics.fill(x + 6, y + 5, x + 13, y + 8, 0xFFFFFFFF);
        }

        // Draw label
        graphics.pose().pushPose();
        try {
            graphics.drawString(font, label, x + CHECKBOX_SIZE + 4, y + (CHECKBOX_SIZE - 8) / 2, textStyle.getColor(), false);
        } finally {
            graphics.pose().popPose();
        }
    }
}
