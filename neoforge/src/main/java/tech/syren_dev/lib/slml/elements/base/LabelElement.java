package tech.syren_dev.lib.slml.elements.base;

import net.minecraft.client.gui.Font;
import tech.syren_dev.lib.slml.builder.Dimension;
import tech.syren_dev.lib.slml.builder.LabelStyle;

/** Text and buttons measure the same content box that they draw into. */
public abstract class LabelElement extends BaseUIElement {
    protected final Font font;
    protected String label;
    protected LabelStyle labelStyle = LabelStyle.parse("");
    private final boolean autoWidth;
    private final boolean autoHeight;
    private int widthLimit = Integer.MAX_VALUE;

    /**
     * Creates a new LabelElement instance and initializes the internal state required for safe use by callers.
     * @param x the horizontal coordinate in pixels
     * @param y the vertical coordinate in pixels
     * @param width the width in pixels for the target region
     * @param height the height in pixels for the target region
     * @param label the string value representing label
     * @param font the font renderer used to measure and draw text
     */
    protected LabelElement(Dimension x, Dimension y, Dimension width, Dimension height, String label, Font font) {
        super(x, y, width, height);
        this.font = font;
        this.label = label;
        autoWidth = width.isAuto();
        autoHeight = height.isAuto();
    }

    /**
     * Computes and returns the minimum height operation for this instance.
     * @param preferredWidth( the preferred width( input used by this operation
     * @return the computed result produced by this operation
     */
    protected int minimumHeight() { return 0; }

    protected int preferredWidth() {
        return Math.max(1, labelStyle.width(font, label)) + getPadding().getHorizontal();
    }

    /**
     * Computes and returns the wraps text operation for this instance.
     * @param declaredWidth the declared width input used by this operation
     * @return true if the requested condition is met; otherwise, false
     */
    final boolean wrapsText() { return labelStyle.wraps(); }

    final void measureWithin(int limit, Dimension declaredWidth) {
        widthLimit = Math.max(0, limit);
        if (!autoWidth) width = Dimension.parse(Math.min(widthLimit, declaredWidth.resolve(widthLimit)));
        updateComputedDimensions();
    }

    /**
     * Performs the measure label height operation for this instance.
     */
    final void measureLabelHeight() {
        if (!autoHeight) return;
        int contentHeight = labelStyle.height(font, label, getWidth() - getPadding().getHorizontal());
        height = Dimension.parse(Math.max(minimumHeight(), contentHeight + getPadding().getVertical()));
    }

    /**
     * Updates internal state based on the provided inputs and current configuration.
     */
    @Override
    public void updateComputedDimensions() {
        if (autoWidth) width = Dimension.parse(Math.min(widthLimit, preferredWidth()));
        measureLabelHeight();
    }
}
