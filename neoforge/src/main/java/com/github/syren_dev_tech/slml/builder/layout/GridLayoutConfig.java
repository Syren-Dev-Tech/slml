package com.github.syren_dev_tech.slml.builder.layout;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.w3c.dom.Element;

/**
 * Configuration object for grid layouts.
 * Used to store grid-related attributes before layout computation.
 */
public class GridLayoutConfig {
    private static final Logger LOGGER = LoggerFactory.getLogger("SLML:GridLayout");
    
    public final GridTrackDefinition columnDefinition;
    public final GridTrackDefinition rowDefinition;
    public final int gapColumn;
    public final int gapRow;
    public final String autoFlow;
    public final String justifyItems;
    public final String alignItems;
    
    public GridLayoutConfig(GridTrackDefinition columns, GridTrackDefinition rows,
                           int gapColumn, int gapRow, String autoFlow,
                           String justifyItems, String alignItems) {
        this.columnDefinition = columns != null ? columns : new GridTrackDefinition("auto");
        this.rowDefinition = rows != null ? rows : new GridTrackDefinition("auto");
        this.gapColumn = Math.max(0, gapColumn);
        this.gapRow = Math.max(0, gapRow);
        this.autoFlow = autoFlow != null ? autoFlow : "row";
        this.justifyItems = justifyItems != null ? justifyItems : "stretch";
        this.alignItems = alignItems != null ? alignItems : "stretch";
    }
    
    /**
     * Parse grid layout configuration from XML element.
     * 
     * @param gridElement XML element with grid properties
     * @return GridLayoutConfig instance
     */
    public static GridLayoutConfig fromXml(Element gridElement) {
        if (gridElement == null) {
            return new GridLayoutConfig(null, null, 0, 0, "row", "stretch", "stretch");
        }
        
        String templateColumns = gridElement.getAttribute("templateColumns");
        if (templateColumns.isEmpty()) {
            templateColumns = "auto";
        }
        GridTrackDefinition columns = new GridTrackDefinition(templateColumns);
        
        String templateRows = gridElement.getAttribute("templateRows");
        if (templateRows.isEmpty()) {
            templateRows = "auto";
        }
        GridTrackDefinition rows = new GridTrackDefinition(templateRows);
        
        int gapColumn = 0;
        String columnGapStr = gridElement.getAttribute("columnGap");
        if (!columnGapStr.isEmpty()) {
            try {
                gapColumn = Integer.parseInt(columnGapStr);
            } catch (NumberFormatException e) {
                // Use default
            }
        }
        
        int gapRow = 0;
        String rowGapStr = gridElement.getAttribute("rowGap");
        if (!rowGapStr.isEmpty()) {
            try {
                gapRow = Integer.parseInt(rowGapStr);
            } catch (NumberFormatException e) {
                // Use default
            }
        }
        
        String autoFlow = gridElement.getAttribute("autoFlow");
        if (autoFlow.isEmpty()) {
            autoFlow = "row";
        }
        
        String justifyItems = gridElement.getAttribute("justifyItems");
        if (justifyItems.isEmpty()) {
            justifyItems = "stretch";
        }
        
        String alignItems = gridElement.getAttribute("alignItems");
        if (alignItems.isEmpty()) {
            alignItems = "stretch";
        }
        
        LOGGER.debug("Parsed grid config from XML: columns={}, rows={}, gap=({},{}), autoFlow={}", 
            columns, rows, gapColumn, gapRow, autoFlow);
        
        return new GridLayoutConfig(columns, rows, gapColumn, gapRow, autoFlow, justifyItems, alignItems);
    }
    
    @Override
    public String toString() {
        return "GridLayoutConfig{" +
                "columns=" + columnDefinition +
                ", rows=" + rowDefinition +
                ", gap=(" + gapColumn + "," + gapRow + ")" +
                ", autoFlow='" + autoFlow + '\'' +
                ", justifyItems='" + justifyItems + '\'' +
                ", alignItems='" + alignItems + '\'' +
                '}';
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
