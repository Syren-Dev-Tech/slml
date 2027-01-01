package tech.syren_dev.lib.slml.builder.layout;

import tech.syren_dev.lib.slml.elements.base.UIElement;
import tech.syren_dev.lib.slml.helpers.Constants;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.*;

/**
 * Implements CSS Grid layout algorithm for explicit and auto-placement of items.
 *
 * Features: - Explicit item placement via grid-column and grid-row - Auto-placement algorithm for items without explicit placement - Support for spanning items - Gap/gutter support between tracks - Alignment of items within grid cells
 */
public class GridLayoutEngine {

    private static final Logger LOGGER = LoggerFactory.getLogger("SLML:GridLayoutEngine");

    private final GridTrackDefinition columnDefinition;
    private final GridTrackDefinition rowDefinition;

    private final int gapColumn;
    private final int gapRow;

    private final Constants.GridAutoFlowValue autoFlow;
    private final Constants.JustifyItemsValue justifyItems;
    private final Constants.AlignItemsValue alignItems;

    private int[] computedColumnSizes;
    private int[] computedRowSizes;

    private GridCell[][] grid;

    private static class GridCell {
        /** The UI element occupying this cell. */
        UIElement item;

        int columnStart;
        int columnEnd;
        int rowStart;
        int rowEnd;

        /**
         * Creates a new GridCell instance and initializes the internal state required for safe use by callers.
         */
        GridCell() {
            this.columnStart = -1;
            this.columnEnd = -1;
            this.rowStart = -1;
            this.rowEnd = -1;
        }

        /**
         * Checks whether occupied is currently enabled or satisfied.
         * @return true if the requested condition is met; otherwise, false
         */
        boolean isOccupied() {
            return item != null;
        }
    }

    /**
     * Creates a new GridLayoutEngine instance and initializes the internal state required for safe use by callers.
     * @param columns the columns input used by this operation
     * @param rows the rows input used by this operation
     * @param gapColumn the numeric gap column value used during computation
     * @param gapRow the numeric gap row value used during computation
     * @param autoFlow the auto flow input used by this operation
     * @param justifyItems the justify items input used by this operation
     * @param alignItems the align items input used by this operation
     */
    public GridLayoutEngine(GridTrackDefinition columns, GridTrackDefinition rows, int gapColumn, int gapRow, Constants.GridAutoFlowValue autoFlow, Constants.JustifyItemsValue justifyItems, Constants.AlignItemsValue alignItems) {
        this.columnDefinition = columns;
        this.rowDefinition = rows;

        this.gapColumn = Math.max(0, gapColumn);
        this.gapRow = Math.max(0, gapRow);

        this.autoFlow = autoFlow != null ? autoFlow : Constants.GridAutoFlowValue.ROW;
        this.justifyItems = justifyItems != null ? justifyItems : Constants.JustifyItemsValue.FLEX_START;
        this.alignItems = alignItems != null ? alignItems : Constants.AlignItemsValue.STRETCH;
    }

    /**
     * Creates a new GridLayoutEngine instance and initializes the internal state required for safe use by callers.
     * @param config the config input used by this operation
     */
    public GridLayoutEngine(GridLayoutConfig config) {
        this(config.columnDefinition, config.rowDefinition, config.gapColumn, config.gapRow, config.autoFlow, config.justifyItems, config.alignItems);
    }

    /**
     * Computes and returns the layout operation for this instance.
     * @param items the collection of values consumed by this operation
     * @param containerWidth the numeric container width value used during computation
     * @param containerHeight the numeric container height value used during computation
     * @return the computed result produced by this operation
     */
    public GridLayoutResult layout(List<UIElement> items, int containerWidth, int containerHeight) {
        LOGGER.trace("GridLayoutEngine.layout: items={}, containerSize={}x{}", items.size(), containerWidth, containerHeight);

        
        computedColumnSizes = columnDefinition.computePixelSizes(containerWidth, gapColumn);
        computedRowSizes = rowDefinition.computePixelSizes(containerHeight, gapRow);

        LOGGER.trace("Computed columns: {} tracks, {}px total", computedColumnSizes.length, sum(computedColumnSizes));
        LOGGER.trace("Computed rows: {} tracks, {}px total", computedRowSizes.length, sum(computedRowSizes));

        
        createGrid(computedColumnSizes.length, computedRowSizes.length);

        
        placeExplicitItems(items);

        
        placeAutoItems(items);

        
        GridLayoutResult result = new GridLayoutResult();
        positionItems(result);

        LOGGER.trace("Grid layout complete: {} items positioned", items.size());

        return result;
    }

    /**
     * Creates and returns a configured object using the provided inputs.
     * @param columns the numeric columns value used during computation
     * @param rows the numeric rows value used during computation
     */
    private void createGrid(int columns, int rows) {
        grid = new GridCell[rows][columns];
        for (int r = 0; r < rows; r++) {
            for (int c = 0; c < columns; c++) {
                grid[r][c] = new GridCell();
            }
        }
    }

    /**
     * Performs the place explicit items operation for this instance.
     * @param items the collection of values consumed by this operation
     */
    private void placeExplicitItems(List<UIElement> items) {
        for (UIElement item : items) {
            placeExplicitItem(item);
        }
    }

    /**
     * Performs the place explicit item operation for this instance.
     * @param item the item input used by this operation
     */
    private void placeExplicitItem(UIElement item) {
        if (!hasExplicitPlacement(item))
            return;

        GridPlacement.PlacementInfo colPlacement = GridPlacement.parse(item.getGridColumn());
        GridPlacement.PlacementInfo rowPlacement = GridPlacement.parse(item.getGridRow());

        int colStart = GridPlacement.getStartIndex(colPlacement, grid[0].length);
        int rowStart = GridPlacement.getStartIndex(rowPlacement, grid.length);
        int colEnd = Math.min(colStart + colPlacement.span, grid[0].length);
        int rowEnd = Math.min(rowStart + rowPlacement.span, grid.length);

        if (!isAreaAvailable(rowStart, rowEnd, colStart, colEnd)) {
            LOGGER.warn("Cannot place item at grid[{}:{}, {}:{}]: area occupied", rowStart, rowEnd, colStart, colEnd);

            return;
        }

        fillExplicitArea(item, rowStart, rowEnd, colStart, colEnd);

        LOGGER.trace("Placed item at grid[{}:{}, {}:{}]", rowStart, rowEnd, colStart, colEnd);
    }

    /**
     * Performs the fill explicit area operation for this instance.
     * @param item the item input used by this operation
     * @param rowStart the numeric row start value used during computation
     * @param rowEnd the numeric row end value used during computation
     * @param colStart the numeric col start value used during computation
     * @param colEnd the numeric col end value used during computation
     */
    private void fillExplicitArea(UIElement item, int rowStart, int rowEnd, int colStart, int colEnd) {
        for (int r = rowStart; r < rowEnd; r++) {
            for (int c = colStart; c < colEnd; c++) {
                grid[r][c].item = item;
                grid[r][c].columnStart = colStart;
                grid[r][c].columnEnd = colEnd;
                grid[r][c].rowStart = rowStart;
                grid[r][c].rowEnd = rowEnd;
            }
        }
    }

    /**
     * Performs the place auto items operation for this instance.
     * @param items the collection of values consumed by this operation
     */
    private void placeAutoItems(List<UIElement> items) {
        int[] cursor = {0, 0};

        for (UIElement item : items) {
            if (!hasExplicitPlacement(item)) {
                int[] position = autoFlow == Constants.GridAutoFlowValue.ROW ? findNextRowPosition(cursor) : findNextColumnPosition(cursor);

                if (position == null) {
                    LOGGER.warn("Could not auto-place item in grid (grid is full)");
                } else {
                    placeAutoItem(item, position[0], position[1]);
                    advanceCursor(cursor, position);
                }
            }
        }
    }

    /**
     * Finds and returns the first matching value for the requested criteria.
     * @param cursor the cursor input used by this operation
     * @return the matching next row position value, or null when no match is available
     */
    private int[] findNextRowPosition(int[] cursor) {
        for (int r = cursor[0]; r < grid.length; r++) {
            int firstColumn = r == cursor[0] ? cursor[1] : 0;
            for (int c = firstColumn; c < grid[0].length; c++) {
                if (!grid[r][c].isOccupied()) {
                    return new int[] {r, c};
                }
            }
        }

        return new int[0];
    }

    /**
     * Finds and returns the first matching value for the requested criteria.
     * @param cursor the cursor input used by this operation
     * @return the matching next column position value, or null when no match is available
     */
    private int[] findNextColumnPosition(int[] cursor) {
        for (int c = cursor[1]; c < grid[0].length; c++) {
            int firstRow = c == cursor[1] ? cursor[0] : 0;
            for (int r = firstRow; r < grid.length; r++) {
                if (!grid[r][c].isOccupied()) {
                    return new int[] {r, c};
                }
            }
        }

        return new int[0];
    }

    /**
     * Performs the advance cursor operation for this instance.
     * @param cursor the cursor input used by this operation
     * @param position the position input used by this operation
     */
    private void advanceCursor(int[] cursor, int[] position) {
        if (autoFlow == Constants.GridAutoFlowValue.ROW) {
            cursor[0] = position[0];
            cursor[1] = position[1] + 1;

            return;
        }

        cursor[0] = position[0] + 1;
        cursor[1] = position[1];
    }

    /**
     * Performs the place auto item operation for this instance.
     * @param item the item input used by this operation
     * @param row the numeric row value used during computation
     * @param col the numeric col value used during computation
     */
    private void placeAutoItem(UIElement item, int row, int col) {
        GridCell cell = grid[row][col];
        cell.item = item;
        cell.rowStart = row;
        cell.rowEnd = row + 1;
        cell.columnStart = col;
        cell.columnEnd = col + 1;

        LOGGER.trace("Auto-placed item at grid[{}, {}]", row, col);
    }

    /**
     * Performs the position items operation for this instance.
     * @param result the result input used by this operation
     */
    private void positionItems(GridLayoutResult result) {
        Set<UIElement> positionedItems = new HashSet<>();

        for (int r = 0; r < grid.length; r++) {
            for (int c = 0; c < grid[0].length; c++) {
                GridCell cell = grid[r][c];

                if (!cell.isOccupied() || positionedItems.contains(cell.item))
                    continue;

                UIElement item = cell.item;
                positionedItems.add(item);

                
                int cellX = getTrackPosition(c, true);
                int cellY = getTrackPosition(r, false);
                int cellWidth = getTrackRange(cell.columnStart, cell.columnEnd, true);
                int cellHeight = getTrackRange(cell.rowStart, cell.rowEnd, false);

                
                applyItemAlignment(item, cellX, cellY, cellWidth, cellHeight);

                LOGGER.trace("Positioned item at ({}, {}) size {}x{}", cellX, cellY, cellWidth, cellHeight);

                result.addPosition(item, cellX, cellY, cellWidth, cellHeight);
            }
        }
    }

    /**
     * Returns the current track position stored on this instance.
     * @param trackIndex the numeric track index value used during computation
     * @param isColumn true to enable column; false to disable it
     * @return the current track position value
     */
    private int getTrackPosition(int trackIndex, boolean isColumn) {
        int pos = 0;
        int[] sizes = isColumn ? computedColumnSizes : computedRowSizes;
        int gap = isColumn ? gapColumn : gapRow;

        for (int i = 0; i < trackIndex && i < sizes.length; i++) {
            pos += sizes[i] + gap;
        }

        return pos;
    }

    /**
     * Returns the current track range stored on this instance.
     * @param startTrack the numeric start track value used during computation
     * @param endTrack the numeric end track value used during computation
     * @param isColumn true to enable column; false to disable it
     * @return the current track range value
     */
    private int getTrackRange(int startTrack, int endTrack, boolean isColumn) {
        int[] sizes = isColumn ? computedColumnSizes : computedRowSizes;
        int gap = isColumn ? gapColumn : gapRow;
        int total = 0;

        for (int i = startTrack; i < endTrack && i < sizes.length; i++) {
            total += sizes[i];

            if (i < endTrack - 1)
                total += gap;
        }

        return Math.max(1, total);
    }

    /**
     * Applies the requested transformation to this object and related child state.
     * @param item the item input used by this operation
     * @param cellX the numeric cell x value used during computation
     * @param cellY the numeric cell y value used during computation
     * @param cellWidth the numeric cell width value used during computation
     * @param cellHeight the numeric cell height value used during computation
     */
    private void applyItemAlignment(UIElement item, int cellX, int cellY, int cellWidth, int cellHeight) {
        int itemWidth = item.getWidth();
        int itemHeight = item.getHeight();
        int x = cellX;
        int y = cellY;

        
        Constants.JustifyItemsValue itemJustify = item.getJustifySelf() != null ? Constants.JustifyItemsValue.fromString(item.getJustifySelf().toString()) : justifyItems; 
        x += switch (itemJustify) {
            case Constants.JustifyItemsValue.FLEX_START -> 0;
            case Constants.JustifyItemsValue.CENTER -> (cellWidth - itemWidth) / 2;
            case Constants.JustifyItemsValue.FLEX_END -> cellWidth - itemWidth;
            case Constants.JustifyItemsValue.SPACE_BETWEEN, Constants.JustifyItemsValue.SPACE_EVENLY, Constants.JustifyItemsValue.SPACE_AROUND -> {
                item.setWidth(cellWidth);

                yield 0;
            }
            default -> 0;
        };

        
        Constants.AlignItemsValue itemAlign = item.getAlignSelf() != null ? Constants.AlignItemsValue.fromString(item.getAlignSelf().toString()) : alignItems; 
        y += switch (itemAlign) {
            case Constants.AlignItemsValue.FLEX_START -> 0;
            case Constants.AlignItemsValue.CENTER -> (cellHeight - itemHeight) / 2;
            case Constants.AlignItemsValue.FLEX_END -> cellHeight - itemHeight;
            case Constants.AlignItemsValue.STRETCH -> {
                item.setHeight(cellHeight);

                yield 0;
            }
            default -> 0;
        };

        item.setX(x);
        item.setY(y);
    }

    /**
     * Checks whether area available is currently enabled or satisfied.
     * @param rowStart the numeric row start value used during computation
     * @param rowEnd the numeric row end value used during computation
     * @param colStart the numeric col start value used during computation
     * @param colEnd the numeric col end value used during computation
     * @return true if the requested condition is met; otherwise, false
     */
    private boolean isAreaAvailable(int rowStart, int rowEnd, int colStart, int colEnd) {
        for (int r = rowStart; r < rowEnd; r++) {
            for (int c = colStart; c < colEnd; c++) {
                if (grid[r][c].isOccupied())
                    return false;
            }
        }

        return true;
    }

    /**
     * Checks whether this instance currently has explicit placement available.
     * @param item the item input used by this operation
     * @return true if the requested condition is met; otherwise, false
     */
    private boolean hasExplicitPlacement(UIElement item) {
        String gridCol = item.getGridColumn();
        String gridRow = item.getGridRow();
        return gridCol != null && gridRow != null && !GridPlacement.parse(gridCol).isAuto && !GridPlacement.parse(gridRow).isAuto;
    }

    /**
     * Computes and returns the sum operation for this instance.
     * @param values the values input used by this operation
     * @return the computed result produced by this operation
     */
    private int sum(int[] values) {
        int total = 0;
        for (int v : values) {
            total += v;
        }

        return total;
    }

    /**
     * Result of grid layout containing final positions and sizes for all items.
     */
    public static class GridLayoutResult {
        private static class ItemPosition {
            UIElement item;

            int x;
            int y;
            int width;
            int height;

            /**
             * Creates a new ItemPosition instance and initializes the internal state required for safe use by callers.
             * @param item the item input used by this operation
             * @param x the horizontal coordinate in pixels
             * @param y the vertical coordinate in pixels
             * @param width the width in pixels for the target region
             * @param height the height in pixels for the target region
             */
            ItemPosition(UIElement item, int x, int y, int width, int height) {
                this.item = item;
                this.x = x;
                this.y = y;
                this.width = width;
                this.height = height;
            }
        }

        private final List<ItemPosition> positions = new ArrayList<>();

        /**
         * Adds the provided value to this object and updates dependent state.
         * @param item the item input used by this operation
         * @param x the horizontal coordinate in pixels
         * @param y the vertical coordinate in pixels
         * @param width the width in pixels for the target region
         * @param height the height in pixels for the target region
         */
        void addPosition(UIElement item, int x, int y, int width, int height) {
            positions.add(new ItemPosition(item, x, y, width, height));
        }

        /**
         * Returns the current items stored on this instance.
         * @return the current items value
         */
        public List<UIElement> getItems() {
            return positions.stream().map(p -> p.item).toList();
        }

        /**
         * Returns the current x stored on this instance.
         * @param item the item input used by this operation
         * @return the current x value
         */
        public int getX(UIElement item) {
            return positions.stream().filter(p -> p.item == item).findFirst().map(p -> p.x).orElse(0);
        }

        /**
         * Returns the current y stored on this instance.
         * @param item the item input used by this operation
         * @return the current y value
         */
        public int getY(UIElement item) {
            return positions.stream().filter(p -> p.item == item).findFirst().map(p -> p.y).orElse(0);
        }

        /**
         * Returns the current width stored on this instance.
         * @param item the item input used by this operation
         * @return the current width value
         */
        public int getWidth(UIElement item) {
            return positions.stream().filter(p -> p.item == item).findFirst().map(p -> p.width).orElse(0);
        }

        /**
         * Returns the current height stored on this instance.
         * @param item the item input used by this operation
         * @return the current height value
         */
        public int getHeight(UIElement item) {
            return positions.stream().filter(p -> p.item == item).findFirst().map(p -> p.height).orElse(0);
        }
    }
}
