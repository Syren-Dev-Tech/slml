package tech.syren_dev.lib.slml.builder.layout;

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
    /**
     * Creates a new GridPlacement instance and initializes the internal state required for safe use by callers.
     */
    private GridPlacement() {
        
    }

    private static final Logger LOGGER = LoggerFactory.getLogger("SLML:GridPlacement");

    public static class PlacementInfo {
        public final int lineStart; 
        public final int span; 
        public final boolean isAuto; 

        /**
         * Creates a new PlacementInfo instance and initializes the internal state required for safe use by callers.
         * @param lineStart the numeric line start value used during computation
         * @param span the numeric span value used during computation
         * @param isAuto true to enable auto; false to disable it
         */
        PlacementInfo(int lineStart, int span, boolean isAuto) {
            this.lineStart = lineStart;
            this.span = span;
            this.isAuto = isAuto;
        }

        /**
         * Returns the current line end stored on this instance.
         * @return the current line end value
         */
        public int getLineEnd() {
            if (isAuto)
                return -1;
            return lineStart + span;
        }

        /**
         * Builds a readable representation of the current object state for logging and debugging.
         * @return a readable string describing the current object state
         */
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
     * Parses the provided input value into the internal type expected by this API.
     * @param placement the string value representing placement
     * @return the parsed value produced from the provided input
     */
    public static PlacementInfo parse(String placement) {
        if (placement == null || placement.trim().isEmpty()) {
            return new PlacementInfo(-1, 1, true); 
        }

        String trimmed = placement.trim();

        if ("auto".equalsIgnoreCase(trimmed)) {
            return new PlacementInfo(-1, 1, true);
        }

        
        

        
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
                
                span = 1;
            } else if (endPart.toLowerCase().startsWith("span")) {
                
                String spanCountStr = slashMatcher.group(3);
                span = Integer.parseInt(spanCountStr);
            } else {
                
                int end = Integer.parseInt(endPart);
                span = Math.max(1, end - start);
            }

            LOGGER.trace("Parsed grid placement '{}': start={}, span={}", placement, start, span);
            return new PlacementInfo(start, span, false);
        }

        
        Pattern spanPattern = Pattern.compile("^span\\s+(\\d+)$", Pattern.CASE_INSENSITIVE);
        Matcher spanMatcher = spanPattern.matcher(trimmed);

        if (spanMatcher.find()) {
            int span = Integer.parseInt(spanMatcher.group(1));
            LOGGER.trace("Parsed grid placement '{}': auto-start, span={}", placement, span);
            return new PlacementInfo(-1, span, true);
        }

        
        try {
            int lineStart = Integer.parseInt(trimmed);
            LOGGER.trace("Parsed grid placement '{}': start={}, span=1", placement, lineStart);
            return new PlacementInfo(lineStart, 1, false);
        } catch (NumberFormatException e) {
            LOGGER.warn("Could not parse grid placement '{}', treating as auto", placement);
            return new PlacementInfo(-1, 1, true);
        }
    }

    /**
     * Returns the current start index stored on this instance.
     * @param placement the placement input used by this operation
     * @param trackCount the numeric track count value used during computation
     * @return the current start index value
     */
    public static int getStartIndex(PlacementInfo placement, int trackCount) {
        if (placement.isAuto || placement.lineStart < 0) {
            return -1; 
        }

        
        int index = placement.lineStart - 1;

        
        return Math.clamp(index, 0, trackCount - 1);
    }

    /**
     * Computes and returns the fits in bounds operation for this instance.
     * @param placement the placement input used by this operation
     * @param trackCount the numeric track count value used during computation
     * @return true if the requested condition is met; otherwise, false
     */
    public static boolean fitsInBounds(PlacementInfo placement, int trackCount) {
        if (placement.isAuto) {
            return true; 
        }

        int endLine = placement.getLineEnd();
        return endLine <= trackCount;
    }
}
