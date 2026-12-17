package tech.syren_dev.lib.slml.elements;

import tech.syren_dev.lib.slml.builder.Dimension;
import tech.syren_dev.lib.slml.elements.base.ContainerBase;
import net.minecraft.client.gui.GuiGraphics;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.w3c.dom.Element;

/**
 * A part/section element that acts as a container.
 * Minimal implementation during refactoring.
 */
public class PartElement extends ContainerBase {
    private static final Logger LOGGER = LoggerFactory.getLogger("SLML:PartElement");
    private String partId;

    public PartElement(int x, int y, int width, int height) {
        super(x, y, width, height);
    }

    /**
     * Constructor for PartElement using Dimension objects (allowing percentages).
     */
    public PartElement(Dimension x, Dimension y, Dimension width, Dimension height) {
        super(x, y, width, height);
    }

    public static PartElement fromXml(Element xmlElement) {
        String id = xmlElement.getAttribute("id");
        PartElement part = new PartElement(0, 0, 100, 100);
        part.partId = id;
        return part;
    }

    public void updateComputedDimensionsLocal() {
        // Local helper method for dimension updates
        // Ensure dimensions are never 0
        if (this.getWidth() <= 0) {
            this.setWidth(100);
        }
        if (this.getHeight() <= 0) {
            this.setHeight(100);
        }
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        // Call parent render which handles children
        super.render(graphics, mouseX, mouseY, partialTick);
    }

    public String getPartId() {
        return partId;
    }

    /**
     * Sets the part identifier.
     *
     * @param partId The part ID to set
     */
    public void setPartId(String partId) {
        this.partId = partId;
    }
}
