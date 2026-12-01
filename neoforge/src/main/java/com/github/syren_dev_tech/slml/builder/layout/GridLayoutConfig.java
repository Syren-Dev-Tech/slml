package com.github.syren_dev_tech.slml.builder.layout;

import org.w3c.dom.Element;
import com.github.syren_dev_tech.slml.helpers.Constants;

/**
 * Configuration object for grid layouts. Used to store grid-related attributes before layout computation.
 */
public class GridLayoutConfig {

    public final GridTrackDefinition columnDefinition;
    public final GridTrackDefinition rowDefinition;

    public final int gapColumn;
    public final int gapRow;

    public final Constants.GridAutoFlowValue autoFlow;
    public final Constants.JustifyItemsValue justifyItems;
    public final Constants.AlignItemsValue alignItems;

    public GridLayoutConfig(GridTrackDefinition columns, GridTrackDefinition rows, int gapColumn, int gapRow, Constants.GridAutoFlowValue autoFlow, Constants.JustifyItemsValue justifyItems, Constants.AlignItemsValue alignItems) {
        this.columnDefinition = columns != null ? columns : new GridTrackDefinition(Constants.PROP_VALUE_AUTO);
        this.rowDefinition = rows != null ? rows : new GridTrackDefinition(Constants.PROP_VALUE_AUTO);

        this.gapColumn = Math.max(0, gapColumn);
        this.gapRow = Math.max(0, gapRow);

        this.autoFlow = autoFlow != null ? autoFlow : Constants.GridAutoFlowValue.ROW;
        this.justifyItems = justifyItems != null ? justifyItems : Constants.JustifyItemsValue.FLEX_START;
        this.alignItems = alignItems != null ? alignItems : Constants.AlignItemsValue.STRETCH;
    }

    /**
     * Parse grid layout configuration from XML element.
     *
     * @param gridElement XML element with grid properties
     * @return GridLayoutConfig instance
     */
    public static GridLayoutConfig fromXml(Element gridElement) {
        if (gridElement == null) {
            return new GridLayoutConfig(null, null, 0, 0, Constants.GridAutoFlowValue.ROW, Constants.JustifyItemsValue.FLEX_START, Constants.AlignItemsValue.STRETCH);
        }

        String templateColumns = gridElement.getAttribute(Constants.PROP_GRID_TEMPLATE_COLUMNS);
        if (templateColumns.isEmpty()) {
            templateColumns = Constants.PROP_VALUE_AUTO;
        }
        GridTrackDefinition columns = new GridTrackDefinition(templateColumns);

        String templateRows = gridElement.getAttribute(Constants.PROP_GRID_TEMPLATE_ROWS);
        if (templateRows.isEmpty()) {
            templateRows = Constants.PROP_VALUE_AUTO;
        }
        GridTrackDefinition rows = new GridTrackDefinition(templateRows);

        int gapColumn = 0;
        String columnGapStr = gridElement.getAttribute(Constants.PROP_COLUMN_GAP);
        if (!columnGapStr.isEmpty()) {
            try {
                gapColumn = Integer.parseInt(columnGapStr);
            } catch (NumberFormatException e) {
                // Use default
            }
        }

        int gapRow = 0;
        String rowGapStr = gridElement.getAttribute(Constants.PROP_ROW_GAP);
        if (!rowGapStr.isEmpty()) {
            try {
                gapRow = Integer.parseInt(rowGapStr);
            } catch (NumberFormatException e) {
                // Use default
            }
        }

        String autoFlowStr = gridElement.getAttribute(Constants.PROP_GRID_AUTO_FLOW);
        Constants.GridAutoFlowValue autoFlow;
        if (autoFlowStr.isEmpty()) {
            autoFlow = Constants.GridAutoFlowValue.ROW;
        } else {
            autoFlow = Constants.GridAutoFlowValue.fromString(autoFlowStr);
        }

        String justifyItemsStr = gridElement.getAttribute(Constants.PROP_JUSTIFY_ITEMS);
        Constants.JustifyItemsValue justifyItems;
        if (justifyItemsStr.isEmpty()) {
            justifyItems = Constants.JustifyItemsValue.FLEX_START;
        } else {
            justifyItems = Constants.JustifyItemsValue.fromString(justifyItemsStr);
        }

        String alignItemsStr = gridElement.getAttribute(Constants.PROP_ALIGN_ITEMS);
        Constants.AlignItemsValue alignItems;
        if (alignItemsStr.isEmpty()) {
            alignItems = Constants.AlignItemsValue.STRETCH;
        } else {
            alignItems = Constants.AlignItemsValue.fromString(alignItemsStr);
        }

        return new GridLayoutConfig(columns, rows, gapColumn, gapRow, autoFlow, justifyItems, alignItems);
    }

    @Override
    public String toString() {
        return "GridLayoutConfig{" + "columns=" + columnDefinition + ", rows=" + rowDefinition + ", gap=(" + gapColumn + "," + gapRow + ")" + ", autoFlow='" + autoFlow + '\'' + ", justifyItems='" + justifyItems + '\'' + ", alignItems='" + alignItems + '\'' + '}';
    }

    /**
     * Get the template columns definition as a string.
     */
    public String getTemplateColumns() {
        return columnDefinition.toString();
    }

    /**
     * Get the template rows definition as a string.
     */
    public String getTemplateRows() {
        return rowDefinition.toString();
    }
}
