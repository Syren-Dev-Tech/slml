package com.github.syren_dev_tech.slml.helpers;

public class Constants {

    // XML Element Types
    public enum ElementTag {
        CONTAINER("container"), PART("part"), TEXT("text"), BUTTON("button"), TEXTURE("texture"), ITEM("item"), ITEM_NAME("item-name"), INPUT_TEXT("input-text"), INPUT_NUMERIC("input-numeric"), INPUT_CHECKBOX("input-checkbox"), LAYOUT("layout"), DATASOURCE("datasource"), REPEATED("repeated");

        public final String value;

        ElementTag(String value) {
            this.value = value;
        }

        public static ElementTag fromString(String value) {
            for (ElementTag v : ElementTag.values()) {
                if (v.value.equalsIgnoreCase(value)) {
                    return v;
                }
            }

            return CONTAINER; // default
        }

        public static boolean isContainer(ElementTag tag) {
            return tag == CONTAINER || tag == PART;
        }

        public static boolean isStructural(ElementTag tag) {
            return tag == LAYOUT || tag == DATASOURCE || tag == REPEATED;
        }
    }

    // Basic Layout Properties
    public static final String PROP_X = "x";
    public static final String PROP_Y = "y";
    public static final String PROP_WIDTH = "width";
    public static final String PROP_HEIGHT = "height";
    public static final String PROP_ID = "id";
    public static final String PROP_TYPE = "type";
    public static final String PROP_STYLE = "style";
    public static final String PROP_NAME = "name";
    public static final String PROP_VANILLA = "vanilla";
    public static final String PROP_DISPLAY = "display";

    // Flexbox Properties
    public static final String PROP_FLEX = "flex";
    public static final String PROP_FLEX_GROW = "flex-grow";
    public static final String PROP_FLEX_SHRINK = "flex-shrink";
    public static final String PROP_FLEX_BASIS = "flex-basis";
    public static final String PROP_FLEX_DIRECTION = "flex-direction";
    public static final String PROP_FLEX_WRAP = "flex-wrap";
    public static final String PROP_JUSTIFY_CONTENT = "justify-content";
    public static final String PROP_JUSTIFY_SELF = "justify-self";
    public static final String PROP_JUSTIFY_ITEMS = "justify-items";
    public static final String PROP_ALIGN = "align";
    public static final String PROP_ALIGN_ITEMS = "align-items";
    public static final String PROP_ALIGN_CONTENT = "align-content";
    public static final String PROP_ALIGN_SELF = "align-self";
    public static final String PROP_GAP = "gap";
    public static final String PROP_ROW_GAP = "row-gap";
    public static final String PROP_COLUMN_GAP = "column-gap";
    public static final String PROP_ORDER = "order";

    // Grid Properties
    public static final String PROP_GRID_TEMPLATE_COLUMNS = "grid-template-columns";
    public static final String PROP_GRID_TEMPLATE_ROWS = "grid-template-rows";
    public static final String PROP_GRID_AUTO_FLOW = "grid-auto-flow";
    public static final String PROP_GRID_AUTO_COLUMNS = "grid-auto-columns";
    public static final String PROP_GRID_AUTO_ROWS = "grid-auto-rows";
    public static final String PROP_GRID_GAP = "grid-gap";
    public static final String PROP_GRID_COLUMN_GAP = "grid-column-gap";
    public static final String PROP_GRID_ROW_GAP = "grid-row-gap";
    public static final String PROP_GRID_COLUMN = "grid-column";
    public static final String PROP_GRID_ROW = "grid-row";
    public static final String PROP_GRID_COLUMN_SPAN = "grid-column-span";
    public static final String PROP_GRID_ROW_SPAN = "grid-row-span";

    // Margin Properties
    public static final String PROP_MARGIN = "margin";
    public static final String PROP_MARGIN_TOP = "margin-top";
    public static final String PROP_MARGIN_RIGHT = "margin-right";
    public static final String PROP_MARGIN_BOTTOM = "margin-bottom";
    public static final String PROP_MARGIN_LEFT = "margin-left";

    // Padding Properties
    public static final String PROP_PADDING = "padding";
    public static final String PROP_PADDING_TOP = "padding-top";
    public static final String PROP_PADDING_RIGHT = "padding-right";
    public static final String PROP_PADDING_BOTTOM = "padding-bottom";
    public static final String PROP_PADDING_LEFT = "padding-left";

    // Spacing Shorthand Properties
    public static final String PROP_TOP = "top";
    public static final String PROP_RIGHT = "right";
    public static final String PROP_BOTTOM = "bottom";
    public static final String PROP_LEFT = "left";

    // Style Properties
    public static final String PROP_BACKGROUND_COLOR = "backgroundcolor";
    public static final String PROP_BORDER_COLOR = "bordercolor";
    public static final String PROP_BORDER_WIDTH = "borderwidth";

    // Text Element Properties
    public static final String PROP_TEXT = "text";
    public static final String PROP_PLACEHOLDER = "placeholder";

    // Texture Element Properties
    public static final String PROP_TEXTURE = "texture";
    public static final String PROP_SCALE = "scale";
    public static final String PROP_U = "u";
    public static final String PROP_V = "v";
    public static final String PROP_TEX_WIDTH = "texWidth";
    public static final String PROP_TEX_HEIGHT = "texHeight";
    public static final String PROP_IS_ITEM = "isItem";
    public static final String PROP_OFFSET_Y = "offsetY";

    // Item Element Properties
    public static final String PROP_ITEM = "item";
    public static final String PROP_COUNT = "count";

    // Input Element Properties
    public static final String PROP_CHECKED = "checked";
    public static final String PROP_DISABLED = "disabled";
    public static final String PROP_ACTIVE = "active";
    public static final String PROP_LABEL = "label";

    // Data Binding Properties
    public static final String PROP_DATASOURCE = "datasource";
    public static final String PROP_FORMAT = "format";
    public static final String PROP_CACHE = "cache";
    public static final String PROP_PATH = "path";
    public static final String PROP_PROPERTY = "property";
    public static final String PROP_DICT = "dict";

    // Accessibility/Semantic Properties
    public static final String PROP_ROLE = "role";

    // Input-specific numeric properties (not used as XML attributes)
    // These are for internal configuration, not direct XML mapping
    // But we can add properties for MaxLength which is used in XML
    public static final String PROP_MAX_LENGTH = "maxLength";
    public static final String PROP_MIN_VALUE = "minValue";
    public static final String PROP_MAX_VALUE = "maxValue";
    public static final String PROP_ALLOW_NEGATIVE = "allowNegative";
    public static final String PROP_SHOW_COUNT = "showCount";
    public static final String PROP_STACK_SIZE = "stackSize";

    // Generic values shared by multiple properties
    public static final String PROP_VALUE_AUTO = "auto";

    // ================================================================
    // PROPERTY VALUE ENUMERATIONS
    // ================================================================

    /**
     * Display type values for the 'display' property. Determines layout mode: flex (default), grid, or block
     */
    public enum DisplayValue {
        FLEX("flex"), GRID("grid"), BLOCK("block");

        public final String value;

        DisplayValue(String value) {
            this.value = value;
        }

        public static DisplayValue fromString(String value) {
            for (DisplayValue v : DisplayValue.values()) {
                if (v.value.equalsIgnoreCase(value)) {
                    return v;
                }
            }

            return FLEX; // default
        }
    }

    /**
     * Flex direction values for the 'flex-direction' or 'flex' property. Determines the main axis direction: row or column
     */
    public enum FlexDirectionValue {
        ROW("row"), COLUMN("column");

        public final String value;

        FlexDirectionValue(String value) {
            this.value = value;
        }

        public static FlexDirectionValue fromString(String value) {
            for (FlexDirectionValue v : FlexDirectionValue.values()) {
                if (v.value.equalsIgnoreCase(value)) {
                    return v;
                }
            }

            return ROW; // default
        }
    }

    /**
     * Flex wrap values for the 'flex-wrap' property. Determines how flex items wrap when they overflow
     */
    public enum FlexWrapValue {
        NOWRAP("nowrap"), WRAP("wrap"), WRAP_REVERSE("wrap-reverse");

        public final String value;

        FlexWrapValue(String value) {
            this.value = value;
        }

        public static FlexWrapValue fromString(String value) {
            for (FlexWrapValue v : FlexWrapValue.values()) {
                if (v.value.equalsIgnoreCase(value)) {
                    return v;
                }
            }

            return NOWRAP; // default
        }
    }

    /**
     * Justify content values for the 'justify-content' property. Determines alignment along the main axis in flex containers
     */
    public enum JustifyContentValue {
        FLEX_START("flex-start"), FLEX_END("flex-end"), CENTER("center"), SPACE_BETWEEN("space-between"), SPACE_AROUND("space-around"), SPACE_EVENLY("space-evenly");

        public final String value;

        JustifyContentValue(String value) {
            this.value = value;
        }

        public static JustifyContentValue fromString(String value) {
            for (JustifyContentValue v : JustifyContentValue.values()) {
                if (v.value.equalsIgnoreCase(value)) {
                    return v;
                }
            }

            return FLEX_START; // default
        }
    }

    /**
     * Justify items values for the 'justify-items' property in grid layouts. Determines how grid items are aligned along the inline (horizontal) axis. Uses the same values as justify-content per the XSD specification.
     */
    public enum JustifyItemsValue {
        FLEX_START("flex-start"), FLEX_END("flex-end"), CENTER("center"), SPACE_BETWEEN("space-between"), SPACE_AROUND("space-around"), SPACE_EVENLY("space-evenly");

        public final String value;

        JustifyItemsValue(String value) {
            this.value = value;
        }

        public static JustifyItemsValue fromString(String value) {
            for (JustifyItemsValue v : JustifyItemsValue.values()) {
                if (v.value.equalsIgnoreCase(value)) {
                    return v;
                }
            }

            return FLEX_START; // default
        }
    }

    /**
     * Align items values for the 'align-items' or 'align' property. Determines alignment along the cross axis in flex containers
     */
    public enum AlignItemsValue {
        FLEX_START("flex-start"), CENTER("center"), FLEX_END("flex-end"), STRETCH("stretch"), AUTO("auto");

        public final String value;

        AlignItemsValue(String value) {
            this.value = value;
        }

        public static AlignItemsValue fromString(String value) {
            for (AlignItemsValue v : AlignItemsValue.values()) {
                if (v.value.equalsIgnoreCase(value)) {
                    return v;
                }
            }

            return AUTO; // default
        }
    }

    /**
     * Align content values for the 'align-content' property. Determines alignment of multiple lines in flex containers
     */
    public enum AlignContentValue {
        FLEX_START("flex-start"), FLEX_END("flex-end"), CENTER("center"), SPACE_BETWEEN("space-between"), SPACE_AROUND("space-around"), SPACE_EVENLY("space-evenly"), STRETCH("stretch");

        public final String value;

        AlignContentValue(String value) {
            this.value = value;
        }

        public static AlignContentValue fromString(String value) {
            for (AlignContentValue v : AlignContentValue.values()) {
                if (v.value.equalsIgnoreCase(value)) {
                    return v;
                }
            }

            return STRETCH; // default
        }
    }

    /**
     * Align self values for the 'align-self' property. Determines alignment of a specific flex/grid item along the cross axis
     */
    public enum AlignSelfValue {
        FLEX_START("flex-start"), CENTER("center"), FLEX_END("flex-end"), STRETCH("stretch"), AUTO("auto");

        public final String value;

        AlignSelfValue(String value) {
            this.value = value;
        }

        public static AlignSelfValue fromString(String value) {
            for (AlignSelfValue v : AlignSelfValue.values()) {
                if (v.value.equalsIgnoreCase(value)) {
                    return v;
                }
            }

            return AUTO; // default
        }
    }

    /**
     * Justify self values for the 'justify-self' property. Determines alignment of a specific flex/grid item along the main axis
     */
    public enum JustifySelfValue {
        FLEX_START("flex-start"), FLEX_END("flex-end"), CENTER("center"), SPACE_BETWEEN("space-between"), SPACE_AROUND("space-around"), SPACE_EVENLY("space-evenly");

        public final String value;

        JustifySelfValue(String value) {
            this.value = value;
        }

        public static JustifySelfValue fromString(String value) {
            for (JustifySelfValue v : JustifySelfValue.values()) {
                if (v.value.equalsIgnoreCase(value)) {
                    return v;
                }
            }

            return FLEX_START; // default
        }
    }

    /**
     * Grid auto flow values for the 'grid-auto-flow' property. Determines how auto-placed grid items flow
     */
    public enum GridAutoFlowValue {
        ROW("row"), COLUMN("column"), ROW_DENSE("row dense"), COLUMN_DENSE("column dense");

        public final String value;

        GridAutoFlowValue(String value) {
            this.value = value;
        }

        public static GridAutoFlowValue fromString(String value) {
            for (GridAutoFlowValue v : GridAutoFlowValue.values()) {
                if (v.value.equalsIgnoreCase(value)) {
                    return v;
                }
            }

            return ROW; // default
        }
    }

    /**
     * Data format values for the 'format' property in datasources. Determines how data is loaded and interpreted
     */
    public enum DataFormatValue {
        JSON_ARRAY("json-array"), JSON_OBJECT("json-object");

        public final String value;

        DataFormatValue(String value) {
            this.value = value;
        }

        public static DataFormatValue fromString(String value) {
            for (DataFormatValue v : DataFormatValue.values()) {
                if (v.value.equalsIgnoreCase(value)) {
                    return v;
                }
            }

            return JSON_ARRAY; // default
        }
    }

    public enum StyleValue {
        BACKGROUND_COLOR("backgroundColor"), BORDER_COLOR("borderColor"), BORDER_WEIGHT("borderWeight");

        public final String value;

        StyleValue(String value) {
            this.value = value;
        }

        public static StyleValue fromString(String value) {
            for (StyleValue v : StyleValue.values()) {
                if (v.value.equalsIgnoreCase(value)) {
                    return v;
                }
            }

            return BACKGROUND_COLOR; // default
        }
    }
}
