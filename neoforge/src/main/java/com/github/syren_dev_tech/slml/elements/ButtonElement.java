package com.github.syren_dev_tech.slml.elements;

import com.github.syren_dev_tech.slml.builder.Dimension;
import com.github.syren_dev_tech.slml.elements.base.BaseUIElement;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.w3c.dom.Element;

/**
 * A button element that can be clicked and handles callbacks.
 * Minimal implementation during refactoring.
 */
public class ButtonElement extends BaseUIElement {
    private static final Logger LOGGER = LoggerFactory.getLogger("SLML:ButtonElement");
    public final String role;  // Make role public
    private String label = "";
    private final Font font;
    private Runnable onClickCallback = () -> {};
    private boolean hovered;
    private boolean active = true;
    private boolean vanilla = false;

    public ButtonElement(String role, int x, int y, int width, int height, String label, Font font) {
        super(x, y, width, height);
        this.role = role;
        this.label = label;
        this.font = font;
    }

    public ButtonElement(String role, Dimension x, Dimension y, Dimension width, Dimension height, String label, Font font) {
        super(x, y, width, height);
        this.role = role;
        this.label = label;
        this.font = font;
    }

    public static ButtonElement fromXml(Element xmlElement, Font font) {
        return new ButtonElement("button", 0, 0, 100, 20, "Button", font);
    }

    @Override
    public void updateComputedDimensions() {
        // Simple implementation - just ensure width/height are never 0
        if (this.getWidth() <= 0) {
            this.setWidth(100);
        }
        if (this.getHeight() <= 0) {
            this.setHeight(20);
        }
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        // Minimal render - just fill with a color
        int x = this.getX();
        int y = this.getY();
        int width = this.getWidth();
        int height = this.getHeight();
        graphics.fill(x, y, x + width, y + height, 0xFF8B8B8B);
    }

    public String getLabel() {
        return label;
    }

    public void setLabel(String label) {
        this.label = label;
    }

    public void setOnClickCallback(Runnable callback) {
        this.onClickCallback = callback;
    }

    public boolean isActive() {
        return active;
    }

    public void setActive(boolean active) {
        this.active = active;
    }
}
