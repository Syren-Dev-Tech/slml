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

    protected LabelElement(Dimension x, Dimension y, Dimension width, Dimension height, String label, Font font) {
        super(x, y, width, height);
        this.font = font;
        this.label = label;
        autoWidth = width.isAuto();
        autoHeight = height.isAuto();
    }

    protected int minimumHeight() { return 0; }

    protected int preferredWidth() {
        return Math.max(1, labelStyle.width(font, label)) + getPadding().getHorizontal();
    }

    final boolean wrapsText() { return labelStyle.wraps(); }

    final void measureWithin(int limit, Dimension declaredWidth) {
        widthLimit = Math.max(0, limit);
        if (!autoWidth) width = Dimension.parse(Math.min(widthLimit, declaredWidth.resolve(widthLimit)));
        updateComputedDimensions();
    }

    final void measureLabelHeight() {
        if (!autoHeight) return;
        int contentHeight = labelStyle.height(font, label, getWidth() - getPadding().getHorizontal());
        height = Dimension.parse(Math.max(minimumHeight(), contentHeight + getPadding().getVertical()));
    }

    @Override
    public void updateComputedDimensions() {
        if (autoWidth) width = Dimension.parse(Math.min(widthLimit, preferredWidth()));
        measureLabelHeight();
    }
}
