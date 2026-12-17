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
         * Initializes an empty grid cell.
         */
        GridCell() {
            this.columnStart = -1;
            this.columnEnd = -1;
            this.rowStart = -1;
            this.rowEnd = -1;
        }

        /**
         * Checks if this cell is occupied by an item.
         *
         * @return true if occupied, false otherwise
         */
        boolean isOccupied() {
            return item != null;
        }
    }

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
     * Convenience constructor that accepts a GridLayoutConfig object.
     *
     * @param config GridLayoutConfig with all layout parameters
     */
    public GridLayoutEngine(GridLayoutConfig config) {
        this(config.columnDefinition, config.rowDefinition, config.gapColumn, config.gapRow, config.autoFlow, config.justifyItems, config.alignItems);
    }

    /**
     * Layout items in the grid.
     *
     * @param items List of items to place
     * @param containerWidth Available width for grid
     * @param containerHeight Available height for grid
     * @return GridLayoutResult containing final positions and sizes
     */
    public GridLayoutResult layout(List<UIElement> items, int containerWidth, int containerHeight) {
        LOGGER.debug("GridLayoutEngine.layout: items={}, containerSize={}x{}", items.size(), containerWidth, containerHeight);

        // Step 1: Compute track sizes
        computedColumnSizes = columnDefinition.computePixelSizes(containerWidth, gapColumn);
        computedRowSizes = rowDefinition.computePixelSizes(containerHeight, gapRow);

        LOGGER.debug("Computed columns: {} tracks, {}px total", computedColumnSizes.length, sum(computedColumnSizes));
        LOGGER.debug("Computed rows: {} tracks, {}px total", computedRowSizes.length, sum(computedRowSizes));

        // Step 2: Create grid
        createGrid(computedColumnSizes.length, computedRowSizes.length);

        // Step 3: Place explicitly positioned items
        placeExplicitItems(items);

        // Step 4: Auto-place remaining items
        placeAutoItems(items);

        // Step 5: Position items in layout
        GridLayoutResult result = new GridLayoutResult();
        positionItems(result);

        LOGGER.debug("Grid layout complete: {} items positioned", items.size());
        return result;
    }

    private void createGrid(int columns, int rows) {
        grid = new GridCell[rows][columns];
        for (int r = 0; r < rows; r++) {
            for (int c = 0; c < columns; c++) {
                grid[r][c] = new GridCell();
            }
        }
    }

    private void placeExplicitItems(List<UIElement> items) {
        for (UIElement item : items) {
            placeExplicitItem(item);
        }
    }

    private void placeExplicitItem(UIElement item) {
        if (!hasExplicitPlacement(item)) {
            return;
        }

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
        LOGGER.debug("Placed item at grid[{}:{}, {}:{}]", rowStart, rowEnd, colStart, colEnd);
    }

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

    private void advanceCursor(int[] cursor, int[] position) {
        if (autoFlow == Constants.GridAutoFlowValue.ROW) {
            cursor[0] = position[0];
            cursor[1] = position[1] + 1;
            return;
        }

        cursor[0] = position[0] + 1;
        cursor[1] = position[1];
    }

    private void placeAutoItem(UIElement item, int row, int col) {
        GridCell cell = grid[row][col];
        cell.item = item;
        cell.rowStart = row;
        cell.rowEnd = row + 1;
        cell.columnStart = col;
        cell.columnEnd = col + 1;

        LOGGER.debug("Auto-placed item at grid[{}, {}]", row, col);
    }

    private void positionItems(GridLayoutResult result) {
        Set<UIElement> positionedItems = new HashSet<>();

        for (int r = 0; r < grid.length; r++) {
            for (int c = 0; c < grid[0].length; c++) {
                GridCell cell = grid[r][c];
                if (!cell.isOccupied() || positionedItems.contains(cell.item)) {
                    continue;
                }

                UIElement item = cell.item;
                positionedItems.add(item);

                // Calculate cell bounds
                int cellX = getTrackPosition(c, true);
                int cellY = getTrackPosition(r, false);
                int cellWidth = getTrackRange(cell.columnStart, cell.columnEnd, true);
                int cellHeight = getTrackRange(cell.rowStart, cell.rowEnd, false);

                // Apply item alignment within cell
                applyItemAlignment(item, cellX, cellY, cellWidth, cellHeight);

                LOGGER.debug("Positioned item at ({}, {}) size {}x{}", cellX, cellY, cellWidth, cellHeight);

                result.addPosition(item, cellX, cellY, cellWidth, cellHeight);
            }
        }
    }

    private int getTrackPosition(int trackIndex, boolean isColumn) {
        int pos = 0;
        int[] sizes = isColumn ? computedColumnSizes : computedRowSizes;
        int gap = isColumn ? gapColumn : gapRow;

        for (int i = 0; i < trackIndex && i < sizes.length; i++) {
            pos += sizes[i] + gap;
        }

        return pos;
    }

    private int getTrackRange(int startTrack, int endTrack, boolean isColumn) {
        int[] sizes = isColumn ? computedColumnSizes : computedRowSizes;
        int gap = isColumn ? gapColumn : gapRow;
        int total = 0;

        for (int i = startTrack; i < endTrack && i < sizes.length; i++) {
            total += sizes[i];
            if (i < endTrack - 1) {
                total += gap;
            }
        }

        return Math.max(1, total);
    }

    private void applyItemAlignment(UIElement item, int cellX, int cellY, int cellWidth, int cellHeight) {
        int itemWidth = item.getWidth();
        int itemHeight = item.getHeight();
        int x = cellX;
        int y = cellY;

        // Justify-items (horizontal alignment)
        Constants.JustifyItemsValue itemJustify = item.getJustifySelf() != null ? Constants.JustifyItemsValue.fromString(item.getJustifySelf().toString()) : justifyItems; // NOSONAR- Incorrect String type assumption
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

        // Align-items (vertical alignment)
        Constants.AlignItemsValue itemAlign = item.getAlignSelf() != null ? Constants.AlignItemsValue.fromString(item.getAlignSelf().toString()) : alignItems; // NOSONAR - Incorrect String type assumption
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

    private boolean isAreaAvailable(int rowStart, int rowEnd, int colStart, int colEnd) {
        for (int r = rowStart; r < rowEnd; r++) {
            for (int c = colStart; c < colEnd; c++) {
                if (grid[r][c].isOccupied()) {
                    return false;
                }
            }
        }
        return true;
    }

    private boolean hasExplicitPlacement(UIElement item) {
        String gridCol = item.getGridColumn();
        String gridRow = item.getGridRow();
        return gridCol != null && gridRow != null && !GridPlacement.parse(gridCol).isAuto && !GridPlacement.parse(gridRow).isAuto;
    }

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

            ItemPosition(UIElement item, int x, int y, int width, int height) {
                this.item = item;
                this.x = x;
                this.y = y;
                this.width = width;
                this.height = height;
            }
        }

        private final List<ItemPosition> positions = new ArrayList<>();

        void addPosition(UIElement item, int x, int y, int width, int height) {
            positions.add(new ItemPosition(item, x, y, width, height));
        }

        public List<UIElement> getItems() {
            return positions.stream().map(p -> p.item).toList();
        }

        public int getX(UIElement item) {
            return positions.stream().filter(p -> p.item == item).findFirst().map(p -> p.x).orElse(0);
        }

        public int getY(UIElement item) {
            return positions.stream().filter(p -> p.item == item).findFirst().map(p -> p.y).orElse(0);
        }

        public int getWidth(UIElement item) {
            return positions.stream().filter(p -> p.item == item).findFirst().map(p -> p.width).orElse(0);
        }

        public int getHeight(UIElement item) {
            return positions.stream().filter(p -> p.item == item).findFirst().map(p -> p.height).orElse(0);
        }
    }
}
