package tech.syren_dev.lib.slml.helpers;

/**
 * Constants used throughout the SLML library. This class contains XML element tags, property names, and property value enumerations.
 */
public class Constants {

    /**
     * Enumeration of valid XML element tags used in SLML layouts.
     */
    public enum ElementTag {
        /** A container element that can hold other elements. */
        CONTAINER("container"),
        /** A part element used for grouping or sub-layouts. */
        PART("part"),
        /** A text element for displaying text. */
        TEXT("text"),
        /** A button element for user interaction. */
        BUTTON("button"),
        /** A texture element for displaying images. */
        TEXTURE("texture"),
        /** An item element for displaying items. */
        ITEM("item"),
        /** An inventory slot for storing items. */
        SLOT("slot"),
        /** A status bar to display progress of an action. */
        PROGRESS("progress"),
        /** A non rectangular shape (like arrows). */
        SHAPE("shape"),
        /** An item name element for displaying item names. */
        ITEM_NAME("item-name"),
        /** A text input element for user text entry. */
        INPUT_TEXT("input-text"),
        /** A numeric input element for user numeric entry. */
        INPUT_NUMERIC("input-numeric"),
        /** A checkbox element for user selection. */
        INPUT_CHECKBOX("input-checkbox"),
        /** A layout element for defining structural elements. */
        LAYOUT("layout"),
        /** A datasource element for binding data to elements. */
        DATASOURCE("datasource"),
        /** A repeated element for repeating content based on data. */
        REPEATED("repeated"),
        /** A conditional branch root. */
        IF("if"),
        /** A conditional fallback branch. */
        ELSE("else"),
        /** A conditional else-if branch. */
        ELSE_IF("else-if"),
        /** A conditional else-if branch (alternate tag). */
        ELSEIF("elseif");

        /** The string value associated with the tag. */
        public final String value;

        /**
         * Creates a new ElementTag instance and initializes the internal state required for safe use by callers.
         * @param value the value to assign, parse, or otherwise process
         */
        ElementTag(String value) {
            this.value = value;
        }

        /**
         * Creates and returns an instance from the provided string source data.
         * @param value the value to assign, parse, or otherwise process
         * @return the computed result produced by this operation
         */
        public static ElementTag fromString(String value) {
            for (ElementTag v : ElementTag.values()) {
                if (v.value.equalsIgnoreCase(value)) {
                    return v;
                }
            }

            return CONTAINER; 
        }

        /**
         * Checks whether container is currently enabled or satisfied.
         * @param tag the tag input used by this operation
         * @return true if the requested condition is met; otherwise, false
         */
        public static boolean isContainer(ElementTag tag) {
            return tag == CONTAINER || tag == PART;
        }

        /**
         * Checks whether structural is currently enabled or satisfied.
         * @param tag the tag input used by this operation
         * @return true if the requested condition is met; otherwise, false
         */
        public static boolean isStructural(ElementTag tag) {
            return tag == LAYOUT || tag == DATASOURCE || tag == REPEATED || tag == IF || tag == ELSE || tag == ELSE_IF || tag == ELSEIF;
        }
    }

    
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

    
    public static final String PROP_FLEX_GROW = "flex-grow";
    public static final String PROP_FLEX_GROW_INTERNAL = "flexGrow";
    public static final String PROP_FLEX_SHRINK = "flex-shrink";
    public static final String PROP_FLEX_BASIS = "flex-basis";
    public static final String PROP_FLEX = "flex";
    public static final String PROP_FLEX_DIRECTION = "flex-direction";
    public static final String PROP_FLEX_DIRECTION_INTERNAL = "direction";
    public static final String PROP_FLEX_WRAP = "flex-wrap";
    public static final String PROP_FLEX_WRAP_INTERNAL = "wrap";
    public static final String PROP_JUSTIFY_CONTENT = "justify-content";
    public static final String PROP_JUSTIFY_INTERNAL = "justify";
    public static final String PROP_JUSTIFY_SELF = "justify-self";
    public static final String PROP_JUSTIFY_ITEMS = "justify-items";
    public static final String PROP_JUSTIFY_ITEMS_INTERNAL = "justifyItems";
    public static final String PROP_ALIGN_ITEMS = "align-items";
    public static final String PROP_ALIGN_ITEMS_INTERNAL = "alignItems";
    public static final String PROP_ALIGN_CONTENT = "align-content";
    public static final String PROP_ALIGN_CONTENT_INTERNAL = "alignContent";
    public static final String PROP_ALIGN_SELF = "align-self";
    public static final String PROP_GAP = "gap";
    public static final String PROP_GAP_INTERNAL = "gap";
    public static final String PROP_ROW_GAP = "row-gap";
    public static final String PROP_ROW_GAP_INTERNAL = "rowGap";
    public static final String PROP_COLUMN_GAP = "column-gap";
    public static final String PROP_COLUMN_GAP_INTERNAL = "columnGap";
    public static final String PROP_ORDER = "order";

    
    public static final String PROP_GRID_TEMPLATE_COLUMNS = "grid-template-columns";
    public static final String PROP_GRID_TEMPLATE_COLUMNS_INTERNAL = "templateColumns";
    public static final String PROP_GRID_TEMPLATE_ROWS = "grid-template-rows";
    public static final String PROP_GRID_TEMPLATE_ROWS_INTERNAL = "templateRows";
    public static final String PROP_GRID_AUTO_FLOW = "grid-auto-flow";
    public static final String PROP_GRID_AUTO_FLOW_INTERNAL = "autoFlow";
    public static final String PROP_GRID_AUTO_COLUMNS = "grid-auto-columns";
    public static final String PROP_GRID_AUTO_COLUMNS_INTERNAL = "autoColumns";
    public static final String PROP_GRID_AUTO_ROWS = "grid-auto-rows";
    public static final String PROP_GRID_AUTO_ROWS_INTERNAL = "autoRows";
    public static final String PROP_GRID_GAP = "grid-gap";
    public static final String PROP_GRID_COLUMN_GAP = "grid-column-gap";
    public static final String PROP_GRID_ROW_GAP = "grid-row-gap";
    public static final String PROP_GRID_COLUMN = "grid-column";
    public static final String PROP_GRID_ROW = "grid-row";
    public static final String PROP_GRID_COLUMN_SPAN = "grid-column-span";
    public static final String PROP_GRID_ROW_SPAN = "grid-row-span";

    
    public static final String PROP_FLEX_LAYOUT = "flexLayout";
    public static final String PROP_GRID_LAYOUT = "gridLayout";
    public static final String PROP_CHILDREN = "children";
    public static final String PROP_PADDING_TOP_INTERNAL = "paddingTop";
    public static final String PROP_PADDING_RIGHT_INTERNAL = "paddingRight";
    public static final String PROP_PADDING_BOTTOM_INTERNAL = "paddingBottom";
    public static final String PROP_PADDING_LEFT_INTERNAL = "paddingLeft";

    
    public static final String PROP_MARGIN = "margin";
    public static final String PROP_MARGIN_TOP = "margin-top";
    public static final String PROP_MARGIN_RIGHT = "margin-right";
    public static final String PROP_MARGIN_BOTTOM = "margin-bottom";
    public static final String PROP_MARGIN_LEFT = "margin-left";

    
    public static final String PROP_PADDING = "padding";
    public static final String PROP_PADDING_TOP = "padding-top";
    public static final String PROP_PADDING_RIGHT = "padding-right";
    public static final String PROP_PADDING_BOTTOM = "padding-bottom";
    public static final String PROP_PADDING_LEFT = "padding-left";

    
    public static final String PROP_TOP = "top";
    public static final String PROP_RIGHT = "right";
    public static final String PROP_BOTTOM = "bottom";
    public static final String PROP_LEFT = "left";

    
    public static final String PROP_BACKGROUND_COLOR = "backgroundcolor";
    public static final String PROP_BORDER_COLOR = "bordercolor";
    public static final String PROP_BORDER_WIDTH = "borderwidth";

    
    public static final String PROP_TEXT = "text";
    public static final String PROP_PLACEHOLDER = "placeholder";

    
    public static final String PROP_TEXTURE = "texture";
    public static final String PROP_SCALE = "scale";
    public static final String PROP_U = "u";
    public static final String PROP_V = "v";
    public static final String PROP_TEX_WIDTH = "texWidth";
    public static final String PROP_TEX_HEIGHT = "texHeight";
    public static final String PROP_IS_ITEM = "isItem";
    public static final String PROP_OFFSET_Y = "offsetY";

    
    public static final String PROP_ITEM = "item";
    public static final String PROP_COUNT = "count";

    
    public static final String PROP_CHECKED = "checked";
    public static final String PROP_DISABLED = "disabled";
    public static final String PROP_ACTIVE = "active";
    public static final String PROP_LABEL = "label";

    
    public static final String PROP_DATASOURCE = "datasource";
    public static final String PROP_FORMAT = "format";
    public static final String PROP_CACHE = "cache";
    public static final String PROP_PATH = "path";
    public static final String PROP_PROPERTY = "property";

    
    public static final String PROP_ROLE = "role";

    
    
    
    public static final String PROP_MAX_LENGTH = "maxLength";
    public static final String PROP_MIN_VALUE = "minValue";
    public static final String PROP_MAX_VALUE = "maxValue";
    public static final String PROP_ALLOW_NEGATIVE = "allowNegative";
    public static final String PROP_SHOW_COUNT = "showCount";
    public static final String PROP_STACK_SIZE = "stackSize";

    
    public static final String PROP_VALUE_AUTO = "auto";

    
    
    

    /**
     * Display type values for the 'display' property. Determines layout mode: flex, grid, or block.
     */
    public enum DisplayValue {
        /** Flex layout mode. */
        FLEX("flex"),
        /** Grid layout mode. */
        GRID("grid"),
        /** Block layout mode. */
        BLOCK("block");

        /** The string value associated with the display type. */
        public final String value;

        /**
         * Creates a new DisplayValue instance and initializes the internal state required for safe use by callers.
         * @param value the value to assign, parse, or otherwise process
         */
        DisplayValue(String value) {
            this.value = value;
        }

        /**
         * Creates and returns an instance from the provided string source data.
         * @param value the value to assign, parse, or otherwise process
         * @return the computed result produced by this operation
         */
        public static DisplayValue fromString(String value) {
            for (DisplayValue v : DisplayValue.values()) {
                if (v.value.equalsIgnoreCase(value)) {
                    return v;
                }
            }

            return FLEX; 
        }
    }

    /**
     * Flex direction values for the 'flex-direction' property. Determines the main axis direction: row or column.
     */
    public enum FlexDirectionValue {
        /** Row direction. */
        ROW("row"),
        /** Column direction. */
        COLUMN("column");

        /** The string value associated with the flex direction. */
        public final String value;

        /**
         * Creates a new FlexDirectionValue instance and initializes the internal state required for safe use by callers.
         * @param value the value to assign, parse, or otherwise process
         */
        FlexDirectionValue(String value) {
            this.value = value;
        }

        /**
         * Creates and returns an instance from the provided string source data.
         * @param value the value to assign, parse, or otherwise process
         * @return the computed result produced by this operation
         */
        public static FlexDirectionValue fromString(String value) {
            for (FlexDirectionValue v : FlexDirectionValue.values()) {
                if (v.value.equalsIgnoreCase(value)) {
                    return v;
                }
            }

            return ROW; 
        }
    }

    /**
     * Flex wrap values for the 'flex-wrap' property. Determines how flex items wrap when they overflow.
     */
    public enum FlexWrapValue {
        /** No wrapping. */
        NOWRAP("nowrap"),
        /** Wrapping enabled. */
        WRAP("wrap"),
        /** Wrapping enabled, in reverse order. */
        WRAP_REVERSE("wrap-reverse");

        /** The string value associated with the flex wrap mode. */
        public final String value;

        /**
         * Creates a new FlexWrapValue instance and initializes the internal state required for safe use by callers.
         * @param value the value to assign, parse, or otherwise process
         */
        FlexWrapValue(String value) {
            this.value = value;
        }

        /**
         * Creates and returns an instance from the provided string source data.
         * @param value the value to assign, parse, or otherwise process
         * @return the computed result produced by this operation
         */
        public static FlexWrapValue fromString(String value) {
            for (FlexWrapValue v : FlexWrapValue.values()) {
                if (v.value.equalsIgnoreCase(value)) {
                    return v;
                }
            }

            return NOWRAP; 
        }
    }

    /**
     * Justify content values for the 'justify-content' property. Determines alignment along the main axis in flex containers.
     */
    public enum JustifyContentValue {
        /** Align items to the start of the main axis. */
        FLEX_START("flex-start"),
        /** Align items to the end of the main axis. */
        FLEX_END("flex-end"),
        /** Align items to the center of the main axis. */
        CENTER("center"),
        /** Distribute items so that the space between them is even. */
        SPACE_BETWEEN("space-between"),
        /** Distribute items so that they have equal space around them. */
        SPACE_AROUND("space-around"),
        /** Distribute items so that the space between them and the edges is even. */
        SPACE_EVENLY("space-evenly");

        /** The string value associated with the justify content mode. */
        public final String value;

        /**
         * Creates a new JustifyContentValue instance and initializes the internal state required for safe use by callers.
         * @param value the value to assign, parse, or otherwise process
         */
        JustifyContentValue(String value) {
            this.value = value;
        }

        /**
         * Creates and returns an instance from the provided string source data.
         * @param value the value to assign, parse, or otherwise process
         * @return the computed result produced by this operation
         */
        public static JustifyContentValue fromString(String value) {
            for (JustifyContentValue v : JustifyContentValue.values()) {
                if (v.value.equalsIgnoreCase(value)) {
                    return v;
                }
            }

            return FLEX_START; 
        }
    }

    /**
     * Justify items values for the 'justify-items' property in grid layouts. Determines how grid items are aligned along the inline (horizontal) axis.
     */
    public enum JustifyItemsValue {
        /** Align items to the start of the inline axis. */
        FLEX_START("flex-start"),
        /** Align items to the end of the inline axis. */
        FLEX_END("flex-end"),
        /** Align items to the center of the inline axis. */
        CENTER("center"),
        /** Distribute items so that the space between them is even. */
        SPACE_BETWEEN("space-between"),
        /** Distribute items so that they have equal space around them. */
        SPACE_AROUND("space-around"),
        /** Distribute items so that the space between them and the edges is even. */
        SPACE_EVENLY("space-evenly");

        /** The string value associated with the justify items mode. */
        public final String value;

        /**
         * Creates a new JustifyItemsValue instance and initializes the internal state required for safe use by callers.
         * @param value the value to assign, parse, or otherwise process
         */
        JustifyItemsValue(String value) {
            this.value = value;
        }

        /**
         * Creates and returns an instance from the provided string source data.
         * @param value the value to assign, parse, or otherwise process
         * @return the computed result produced by this operation
         */
        public static JustifyItemsValue fromString(String value) {
            for (JustifyItemsValue v : JustifyItemsValue.values()) {
                if (v.value.equalsIgnoreCase(value)) {
                    return v;
                }
            }

            return FLEX_START; 
        }
    }

    /**
     * Align items values for the 'align-items' property. Determines alignment along the cross axis in flex containers.
     */
    public enum AlignItemsValue {
        /** Align items to the start of the cross axis. */
        FLEX_START("flex-start"),
        /** Align items to the center of the cross axis. */
        CENTER("center"),
        /** Align items to the end of the cross axis. */
        FLEX_END("flex-end"),
        /** Stretch items to fill the container along the cross axis. */
        STRETCH("stretch"),
        /** Automatic alignment. */
        AUTO("auto");

        /** The string value associated with the align items mode. */
        public final String value;

        /**
         * Creates a new AlignItemsValue instance and initializes the internal state required for safe use by callers.
         * @param value the value to assign, parse, or otherwise process
         */
        AlignItemsValue(String value) {
            this.value = value;
        }

        /**
         * Creates and returns an instance from the provided string source data.
         * @param value the value to assign, parse, or otherwise process
         * @return the computed result produced by this operation
         */
        public static AlignItemsValue fromString(String value) {
            for (AlignItemsValue v : AlignItemsValue.values()) {
                if (v.value.equalsIgnoreCase(value)) {
                    return v;
                }
            }

            return AUTO; 
        }
    }

    /**
     * Align content values for the 'align-content' property. Determines alignment of multiple lines in flex containers.
     */
    public enum AlignContentValue {
        /** Align content to the start of the cross axis. */
        FLEX_START("flex-start"),
        /** Align content to the end of the cross axis. */
        FLEX_END("flex-end"),
        /** Align content to the center of the cross axis. */
        CENTER("center"),
        /** Distribute content so that the space between them is even. */
        SPACE_BETWEEN("space-between"),
        /** Distribute content so that they have equal space around them. */
        SPACE_AROUND("space-around"),
        /** Distribute content so that the space between them and the edges is even. */
        SPACE_EVENLY("space-evenly"),
        /** Stretch content to fill the container along the cross axis. */
        STRETCH("stretch");

        /** The string value associated with the align content mode. */
        public final String value;

        /**
         * Creates a new AlignContentValue instance and initializes the internal state required for safe use by callers.
         * @param value the value to assign, parse, or otherwise process
         */
        AlignContentValue(String value) {
            this.value = value;
        }

        /**
         * Creates and returns an instance from the provided string source data.
         * @param value the value to assign, parse, or otherwise process
         * @return the computed result produced by this operation
         */
        public static AlignContentValue fromString(String value) {
            for (AlignContentValue v : AlignContentValue.values()) {
                if (v.value.equalsIgnoreCase(value)) {
                    return v;
                }
            }

            return STRETCH; 
        }
    }

    /**
     * Align self values for the 'align-self' property. Determines alignment of a specific flex/grid item along the cross axis.
     */
    public enum AlignSelfValue {
        /** Align the item to the start of the cross axis. */
        FLEX_START("flex-start"),
        /** Align the item to the center of the cross axis. */
        CENTER("center"),
        /** Align the item to the end of the cross axis. */
        FLEX_END("flex-end"),
        /** Stretch the item to fill the container along the cross axis. */
        STRETCH("stretch"),
        /** Automatic alignment. */
        AUTO("auto");

        /** The string value associated with the align self mode. */
        public final String value;

        /**
         * Creates a new AlignSelfValue instance and initializes the internal state required for safe use by callers.
         * @param value the value to assign, parse, or otherwise process
         */
        AlignSelfValue(String value) {
            this.value = value;
        }

        /**
         * Creates and returns an instance from the provided string source data.
         * @param value the value to assign, parse, or otherwise process
         * @return the computed result produced by this operation
         */
        public static AlignSelfValue fromString(String value) {
            for (AlignSelfValue v : AlignSelfValue.values()) {
                if (v.value.equalsIgnoreCase(value)) {
                    return v;
                }
            }

            return AUTO; 
        }
    }

    /**
     * Justify self values for the 'justify-self' property. Determines alignment of a specific flex/grid item along the main axis.
     */
    public enum JustifySelfValue {
        /** Align the item to the start of the main axis. */
        FLEX_START("flex-start"),
        /** Align the item to the end of the main axis. */
        FLEX_END("flex-end"),
        /** Align the item to the center of the main axis. */
        CENTER("center"),
        /** Distribute the item so that the space around it is even. */
        SPACE_BETWEEN("space-between"),
        /** Distribute the item so that it has equal space around it. */
        SPACE_AROUND("space-around"),
        /** Distribute the item so that the space between it and the edges is even. */
        SPACE_EVENLY("space-evenly");

        /** The string value associated with the justify self mode. */
        public final String value;

        /**
         * Creates a new JustifySelfValue instance and initializes the internal state required for safe use by callers.
         * @param value the value to assign, parse, or otherwise process
         */
        JustifySelfValue(String value) {
            this.value = value;
        }

        /**
         * Creates and returns an instance from the provided string source data.
         * @param value the value to assign, parse, or otherwise process
         * @return the computed result produced by this operation
         */
        public static JustifySelfValue fromString(String value) {
            for (JustifySelfValue v : JustifySelfValue.values()) {
                if (v.value.equalsIgnoreCase(value)) {
                    return v;
                }
            }

            return FLEX_START; 
        }
    }

    /**
     * Grid auto flow values for the 'grid-auto-flow' property. Determines how auto-placed grid items flow.
     */
    public enum GridAutoFlowValue {
        /** Row flow. */
        ROW("row"),
        /** Column flow. */
        COLUMN("column"),
        /** Row flow with dense packing. */
        ROW_DENSE("row dense"),
        /** Column flow with dense packing. */
        COLUMN_DENSE("column dense");

        /** The string value associated with the grid auto flow mode. */
        public final String value;

        /**
         * Creates a new GridAutoFlowValue instance and initializes the internal state required for safe use by callers.
         * @param value the value to assign, parse, or otherwise process
         */
        GridAutoFlowValue(String value) {
            this.value = value;
        }

        /**
         * Creates and returns an instance from the provided string source data.
         * @param value the value to assign, parse, or otherwise process
         * @return the computed result produced by this operation
         */
        public static GridAutoFlowValue fromString(String value) {
            for (GridAutoFlowValue v : GridAutoFlowValue.values()) {
                if (v.value.equalsIgnoreCase(value)) {
                    return v;
                }
            }

            return ROW; 
        }
    }

    /**
     * Data format values for the 'format' property in datasources. Determines how data is loaded and interpreted.
     */
    public enum DataFormatValue {
        /** JSON array format. */
        JSON_ARRAY("json-array"),
        /** JSON object format. */
        JSON_OBJECT("json-object");

        /** The string value associated with the data format. */
        public final String value;

        /**
         * Creates a new DataFormatValue instance and initializes the internal state required for safe use by callers.
         * @param value the value to assign, parse, or otherwise process
         */
        DataFormatValue(String value) {
            this.value = value;
        }

        /**
         * Creates and returns an instance from the provided string source data.
         * @param value the value to assign, parse, or otherwise process
         * @return the computed result produced by this operation
         */
        public static DataFormatValue fromString(String value) {
            for (DataFormatValue v : DataFormatValue.values()) {
                if (v.value.equalsIgnoreCase(value)) {
                    return v;
                }
            }

            return JSON_ARRAY; 
        }
    }

    /**
     * Style values for the 'style' property. Defines which style properties are applied to an element.
     */
    public enum StyleValue {
        /** Background color style. */
        BACKGROUND_COLOR("backgroundColor"),
        /**  */
        FILL_COLOR("fillColor"),
        /** */
        SHAPE("shape"),
        /**  */
        DIRECTION("direction"),
        /** Border color style. */
        BORDER_COLOR("borderColor"),
        /** Border weight style. */
        BORDER_WEIGHT("borderWeight"),
        /** Minimum width style. */
        MIN_WIDTH("minWidth"),
        /** Minimum height style. */
        MIN_HEIGHT("minHeight"),
        /** Text color style. */
        TEXT_COLOR("textColor"),
        /** Unknown style. */
        UNKNOWN("");

        /** The string value associated with the style. */
        public final String value;

        /**
         * Creates a new StyleValue instance and initializes the internal state required for safe use by callers.
         * @param value the value to assign, parse, or otherwise process
         */
        StyleValue(String value) {
            this.value = value;
        }

        /**
         * Creates and returns an instance from the provided string source data.
         * @param value the value to assign, parse, or otherwise process
         * @return the computed result produced by this operation
         */
        public static StyleValue fromString(String value) {
            String normalized = value.replace("-", "");
            if (normalized.equalsIgnoreCase("color"))
                return TEXT_COLOR;
            if (normalized.equalsIgnoreCase("borderWidth")) {
                return BORDER_WEIGHT;
            }
            for (StyleValue v : StyleValue.values()) {
                if (v.value.equalsIgnoreCase(normalized)) {
                    return v;
                }
            }

            return UNKNOWN;
        }
    }
}
