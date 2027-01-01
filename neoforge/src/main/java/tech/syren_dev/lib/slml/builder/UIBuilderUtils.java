package tech.syren_dev.lib.slml.builder;

import java.util.HashMap;
import java.util.Map;
import java.util.function.Consumer;
import tech.syren_dev.lib.slml.elements.ButtonElement;
import tech.syren_dev.lib.slml.elements.base.ContainerBase;
import tech.syren_dev.lib.slml.elements.base.UIElement;
import tech.syren_dev.lib.slml.elements.inputs.InputElement;

/**
 * Utility class for common UI Builder tasks and patterns.
 */
public class UIBuilderUtils {
    /**
     * Utility holder; not meant to be instantiated.
     */
    private UIBuilderUtils() {
        
    }

    /**
     * Recursively finds the first child element assignable to the requested type.
     *
     * @param container container subtree to search
     * @param type target runtime class
     * @param <T> requested element type
     * @return first matching element, or {@code null} when no match exists
     */
    public static <T extends UIElement> T findElementByType(ContainerBase container, Class<T> type) {
        for (UIElement child : container.getChildren()) {
            if (type.isInstance(child)) {
                return type.cast(child);
            }

            if (child instanceof ContainerBase subContainer) {
                T found = findElementByType(subContainer, type);
                if (found != null) {
                    return found;
                }
            }
        }
        return null;
    }

    /**
     * Recursively collects all elements assignable to the requested type.
     *
     * @param container container subtree to search
     * @param type target runtime class
     * @param results destination list that receives matching elements
     * @param <T> requested element type
     */
    public static <T extends UIElement> void findAllElementsByType(ContainerBase container, Class<T> type, java.util.List<T> results) {
        for (UIElement child : container.getChildren()) {
            if (type.isInstance(child)) {
                results.add(type.cast(child));
            }

            if (child instanceof ContainerBase subContainer) {
                findAllElementsByType(subContainer, type, results);
            }
        }
    }

    /**
     * Recursively visits every element in a container subtree.
     *
     * @param container subtree root to traverse
     * @param action callback invoked for each visited element
     */
    public static void forEachElement(ContainerBase container, Consumer<UIElement> action) {
        for (UIElement child : container.getChildren()) {
            action.accept(child);

            if (child instanceof ContainerBase subContainer) {
                forEachElement(subContainer, action);
            }
        }
    }

    /**
     * Marks every button in the subtree as inactive.
     *
     * @param container subtree containing buttons to disable
     */
    public static void disableAllButtons(ContainerBase container) {
        java.util.List<ButtonElement> buttons = new java.util.ArrayList<>();
        findAllElementsByType(container, ButtonElement.class, buttons);

        for (ButtonElement button : buttons) {
            button.setActive(false);
        }
    }

    /**
     * Marks every button in the subtree as active.
     *
     * @param container subtree containing buttons to enable
     */
    public static void enableAllButtons(ContainerBase container) {
        java.util.List<ButtonElement> buttons = new java.util.ArrayList<>();
        findAllElementsByType(container, ButtonElement.class, buttons);

        for (ButtonElement button : buttons) {
            button.setActive(true);
        }
    }

    /**
     * Assigns the same value to every {@link InputElement} in the subtree.
     *
     * @param container subtree containing input elements
     * @param value value to assign to each input
     */
    public static void setAllInputValues(ContainerBase container, String value) {
        java.util.List<InputElement> inputs = new java.util.ArrayList<>();
        findAllElementsByType(container, InputElement.class, inputs);

        for (InputElement input : inputs) {
            input.setValue(value);
        }
    }

    /**
     * Get all input values from a container.
     */
    public static Map<String, String> getAllInputValues(ContainerBase container) {
        Map<String, String> values = new HashMap<>();
        java.util.List<InputElement> inputs = new java.util.ArrayList<>();
        findAllElementsByType(container, InputElement.class, inputs);

        for (int i = 0; i < inputs.size(); i++) {
            values.put("input_" + i, inputs.get(i).getValue());
        }

        return values;
    }

    /**
     * Computes the bottom-most occupied Y coordinate among direct children.
     *
     * @param container container whose child bounds should be evaluated
     * @return content height required to fit the lowest child
     */
    public static int calculateContentHeight(ContainerBase container) {
        int maxHeight = 0;

        for (UIElement child : container.getChildren()) {
            int bottomEdge = child.getY() + child.getHeight();
            maxHeight = Math.max(maxHeight, bottomEdge);
        }

        return maxHeight;
    }

    /**
     * Centers an element horizontally within a container width.
     *
     * @param element element to reposition
     * @param containerWidth available container width in pixels
     */
    public static void centerHorizontal(UIElement element, int containerWidth) {
        int centeredX = (containerWidth - element.getWidth()) / 2;
        element.setPosition(centeredX, element.getY());
    }

    /**
     * Centers an element vertically within a container height.
     *
     * @param element element to reposition
     * @param containerHeight available container height in pixels
     */
    public static void centerVertical(UIElement element, int containerHeight) {
        int centeredY = (containerHeight - element.getHeight()) / 2;
        element.setPosition(element.getX(), centeredY);
    }

    /**
     * Centers an element both horizontally and vertically.
     *
     * @param element element to reposition
     * @param containerWidth available container width in pixels
     * @param containerHeight available container height in pixels
     */
    public static void center(UIElement element, int containerWidth, int containerHeight) {
        centerHorizontal(element, containerWidth);
        centerVertical(element, containerHeight);
    }

    /**
     * Places direct children in a vertical stack with fixed spacing.
     *
     * @param container container whose direct children are laid out
     * @param spacing spacing in pixels between each child
     */
    public static void distributeVertically(ContainerBase container, int spacing) {
        int currentY = 0;

        for (UIElement child : container.getChildren()) {
            child.setPosition(child.getX(), currentY);
            currentY += child.getHeight() + spacing;
        }
    }

    /**
     * Places direct children in a horizontal row with fixed spacing.
     *
     * @param container container whose direct children are laid out
     * @param spacing spacing in pixels between each child
     */
    public static void distributeHorizontally(ContainerBase container, int spacing) {
        int currentX = 0;

        for (UIElement child : container.getChildren()) {
            child.setPosition(currentX, child.getY());
            currentX += child.getWidth() + spacing;
        }
    }

    /**
     * Creates a {@link TextStyle} with only the color overridden.
     *
     * @param color text color value (ARGB or RGB depending on caller conventions)
     * @return configured text style instance
     */
    public static TextStyle createColoredStyle(int color) {
        TextStyle style = new TextStyle();
        style.setColor(color);
        return style;
    }

    /**
     * Creates a {@link RenderStyle} configured with fill and border values.
     *
     * @param fillColor background/fill color
     * @param borderColor border stroke color
     * @param borderWeight border stroke width in pixels
     * @return configured render style instance
     */
    public static RenderStyle createStyledBorder(int fillColor, int borderColor, int borderWeight) {
        RenderStyle style = new RenderStyle();
        style.setBackgroundColor(fillColor);
        style.setBorderColor(borderColor);
        style.setBorderWeight(borderWeight);
        return style;
    }

    /**
     * Verifies that all required placeholders exist in the builder context.
     *
     * @param builder builder providing the placeholder context
     * @param requiredPlaceholders placeholder keys that must be present
     * @return {@code true} when every required placeholder resolves to a non-null value
     */
    public static boolean validatePlaceholders(UIBuilder builder, String[] requiredPlaceholders) {
        for (String placeholder : requiredPlaceholders) {
            Object value = builder.getContext().getPlaceholder(placeholder, null);
            if (value == null) {
                return false;
            }
        }
        return true;
    }

    /**
     * Small fluent builder for generating placeholder maps used by confirmation dialogs.
     *
     * <p>Workflow:
     * <ol>
     *   <li>Create with required dialog title.</li>
     *   <li>Optionally set message/confirm/cancel labels.</li>
     *   <li>Call {@link #buildPlaceholders()} and feed the result into {@link UIBuilder#setPlaceholders(Map)}.</li>
     * </ol>
     */
    public static class DialogBuilder {
        private final String title;
        private String message;
        private String confirmLabel;
        private String cancelLabel;

        /**
         * Creates a dialog placeholder builder with required title text.
         *
         * @param title text mapped to the {@code title} placeholder
         */
        public DialogBuilder(String title) {
            this.title = title;
            this.message = "";
            this.confirmLabel = "Confirm";
            this.cancelLabel = "Cancel";
        }

        /**
         * Sets the dialog body text.
         *
         * @param message text mapped to the {@code message} placeholder
         * @return this builder for fluent chaining
         */
        public DialogBuilder message(String message) {
            this.message = message;
            return this;
        }

        /**
         * Sets the label text for the confirm/accept action.
         *
         * @param label text mapped to the {@code confirm_label} placeholder
         * @return this builder for fluent chaining
         */
        public DialogBuilder confirmLabel(String label) {
            this.confirmLabel = label;
            return this;
        }

        /**
         * Sets the label text for the cancel/decline action.
         *
         * @param label text mapped to the {@code cancel_label} placeholder
         * @return this builder for fluent chaining
         */
        public DialogBuilder cancelLabel(String label) {
            this.cancelLabel = label;
            return this;
        }

        /**
         * Builds the placeholder map expected by dialog-oriented layouts.
         *
         * @return map containing {@code title}, {@code message}, {@code confirm_label}, and {@code cancel_label}
         */
        public Map<String, String> buildPlaceholders() {
            Map<String, String> placeholders = new HashMap<>();
            placeholders.put("title", title);
            placeholders.put("message", message);
            placeholders.put("confirm_label", confirmLabel);
            placeholders.put("cancel_label", cancelLabel);
            return placeholders;
        }
    }
}
