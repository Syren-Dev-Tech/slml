package com.github.syren_dev_tech.slml.builder.layout;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Parses CSS Grid item placement syntax for grid-column and grid-row attributes.
 *
 * Supports: - "1" - Start at line 1 - "2 / 4" - From line 2 to line 4 (3 tracks wide/tall) - "span 2" - Span 2 tracks - "1 / span 3" - Start at line 1, span 3 tracks - "auto" - Auto-placement
 */
public class GridPlacement {
    private GridPlacement() {
        /* This utility class should not be instantiated */
    }

    private static final Logger LOGGER = LoggerFactory.getLogger("SLML:GridPlacement");

    public static class PlacementInfo {
        public final int lineStart; // 1-based line number, or -1 for auto
        public final int span; // Number of tracks to span
        public final boolean isAuto; // true if placement is auto

        PlacementInfo(int lineStart, int span, boolean isAuto) {
            this.lineStart = lineStart;
            this.span = span;
            this.isAuto = isAuto;
        }

        /**
         * Get the ending line number (exclusive). Returns -1 if placement is auto.
         */
        public int getLineEnd() {
            if (isAuto)
                return -1;
            return lineStart + span;
        }

        @Override
        public String toString() {
            if (isAuto)
                return "auto";
            if (span == 1)
                return String.valueOf(lineStart);
            return lineStart + " / " + getLineEnd();
        }
    }

    /**
     * Parse a grid placement string.
     *
     * @param placement The placement string (e.g., "1 / 3", "span 2", "auto")
     * @return PlacementInfo object
     */
    public static PlacementInfo parse(String placement) {
        if (placement == null || placement.trim().isEmpty()) {
            return new PlacementInfo(-1, 1, true); // auto
        }

        String trimmed = placement.trim();

        if ("auto".equalsIgnoreCase(trimmed)) {
            return new PlacementInfo(-1, 1, true);
        }

        // Pattern: "start / end" or "start / span count" or just "start" or "span count"
        // Examples: "1", "1 / 3", "1 / span 2", "span 2"

        // Check for "X / Y" or "X / span Y" format
        Pattern slashPattern = Pattern.compile("^(\\d+|auto)\\s*/\\s*(\\d+|span\\s+(\\d+)|auto)$", Pattern.CASE_INSENSITIVE);
        Matcher slashMatcher = slashPattern.matcher(trimmed);

        if (slashMatcher.find()) {
            String startStr = slashMatcher.group(1);
            String endPart = slashMatcher.group(2);

            if ("auto".equalsIgnoreCase(startStr)) {
                return new PlacementInfo(-1, 1, true);
            }

            int start = Integer.parseInt(startStr);
            int span = 1;

            if ("auto".equalsIgnoreCase(endPart)) {
                // "1 / auto" - start at 1, span 1
                span = 1;
            } else if (endPart.toLowerCase().startsWith("span")) {
                // "1 / span 3" - start at 1, span 3
                String spanCountStr = slashMatcher.group(3);
                span = Integer.parseInt(spanCountStr);
            } else {
                // "1 / 4" - start at 1, end at 4, so span is 3
                int end = Integer.parseInt(endPart);
                span = Math.max(1, end - start);
            }

            LOGGER.debug("Parsed grid placement '{}': start={}, span={}", placement, start, span);
            return new PlacementInfo(start, span, false);
        }

        // Check for "span X" format
        Pattern spanPattern = Pattern.compile("^span\\s+(\\d+)$", Pattern.CASE_INSENSITIVE);
        Matcher spanMatcher = spanPattern.matcher(trimmed);

        if (spanMatcher.find()) {
            int span = Integer.parseInt(spanMatcher.group(1));
            LOGGER.debug("Parsed grid placement '{}': auto-start, span={}", placement, span);
            return new PlacementInfo(-1, span, true);
        }

        // Check for plain number
        try {
            int lineStart = Integer.parseInt(trimmed);
            LOGGER.debug("Parsed grid placement '{}': start={}, span=1", placement, lineStart);
            return new PlacementInfo(lineStart, 1, false);
        } catch (NumberFormatException e) {
            LOGGER.warn("Could not parse grid placement '{}', treating as auto", placement);
            return new PlacementInfo(-1, 1, true);
        }
    }

    /**
     * Calculate the actual column/row index given track count and auto-placement context.
     *
     * @param placement The parsed placement info
     * @param trackCount Number of available tracks
     * @return 0-based index where item should start, or -1 if auto-placement needed
     */
    public static int getStartIndex(PlacementInfo placement, int trackCount) {
        if (placement.isAuto || placement.lineStart < 0) {
            return -1; // Signal that auto-placement algorithm should handle this
        }

        // Convert 1-based grid lines to 0-based indices
        int index = placement.lineStart - 1;

        // Clamp to valid range
        return Math.clamp(index, 0, trackCount - 1);
    }

    /**
     * Check if a placement would exceed track bounds.
     *
     * @param placement The parsed placement info
     * @param trackCount Number of available tracks
     * @return true if placement fits within bounds
     */
    public static boolean fitsInBounds(PlacementInfo placement, int trackCount) {
        if (placement.isAuto) {
            return true; // Auto-placement will handle bounds
        }

        int endLine = placement.getLineEnd();
        return endLine <= trackCount;
    }
}
