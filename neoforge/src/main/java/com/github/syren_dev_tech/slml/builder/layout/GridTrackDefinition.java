package com.github.syren_dev_tech.slml.builder.layout;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Parses and stores CSS Grid track definitions. Supports: pixels (100px), percentages (50%), fractional units (1fr), and auto.
 *
 * Examples: - "100px 2fr 1fr" - "repeat(3, 1fr)" - "auto 100px auto" - "1fr 2fr 1fr 2fr"
 */
public class GridTrackDefinition {
    private static final Logger LOGGER = LoggerFactory.getLogger("SLML:GridTrackDefinition");

    private final List<GridTrack> tracks;
    private final String originalDefinition;

    public static class GridTrack {
        public enum TrackType {
            PIXELS, // 100px
            PERCENTAGE, // 50%
            FRACTION, // 2fr
            AUTO // auto
        }

        public final TrackType type;
        public final int value; // For PIXELS: pixels, For FRACTION: fraction count
        public final double percent; // For PERCENTAGE: percentage value

        GridTrack(TrackType type, int value, double percent) {
            this.type = type;
            this.value = value;
            this.percent = percent;
        }

        @Override
        public String toString() {
            return switch (type) {
                case PIXELS -> value + "px";
                case PERCENTAGE -> percent + "%";
                case FRACTION -> value + "fr";
                case AUTO -> "auto";
            };
        }
    }

    public GridTrackDefinition(String definition) {
        this.originalDefinition = definition != null ? definition : "auto";
        this.tracks = new ArrayList<>();
        parseDefinition(this.originalDefinition);
    }

    private void parseDefinition(String definition) {
        if (definition == null || definition.trim().isEmpty()) {
            tracks.add(new GridTrack(GridTrack.TrackType.AUTO, 0, 0));
            return;
        }

        String trimmed = definition.trim();

        // Handle repeat() syntax: repeat(3, 1fr) or repeat(auto-fill, minmax(100px, 1fr))
        // Check if entire definition is a single repeat() or if there are multiple items
        if (trimmed.contains("repeat(")) {
            parseWithRepeat(trimmed);
        } else {
            // Parse space-separated tracks
            String[] parts = trimmed.split("\\s+");
            for (String part : parts) {
                if (!part.isEmpty()) {
                    parseTrack(part);
                }
            }
        }

        LOGGER.debug("Parsed grid definition '{}' into {} tracks: {}", definition, tracks.size(), tracks);
    }

    private void parseWithRepeat(String definition) {
        // Handle definitions that contain repeat() syntax
        // Could be: "repeat(3, 1fr)"
        //        or "repeat(3, 1fr) 2fr"
        //        or "100px repeat(2, 1fr) 100px"
        
        int pos = 0;
        int depth = 0;
        int repeatStart = -1;
        
        for (int i = 0; i < definition.length(); i++) {
            char c = definition.charAt(i);
            
            if (c == '(') {
                if (depth == 0 && definition.substring(Math.max(0, i - 6), i).endsWith("repeat")) {
                    repeatStart = i - 6; // Start of "repeat"
                }
                depth++;
            } else if (c == ')') {
                depth--;
                if (depth == 0 && repeatStart >= 0) {
                    // Complete repeat() found
                    // Process any tokens before it
                    if (repeatStart > pos) {
                        String before = definition.substring(pos, repeatStart).trim();
                        if (!before.isEmpty()) {
                            String[] parts = before.split("\\s+");
                            for (String part : parts) {
                                if (!part.isEmpty()) {
                                    parseTrack(part);
                                }
                            }
                        }
                    }
                    
                    // Parse the repeat() block
                    String repeatBlock = definition.substring(repeatStart, i + 1);
                    parseRepeatSyntax(repeatBlock);
                    
                    pos = i + 1;
                    repeatStart = -1;
                }
            } else if (c == ' ' && depth == 0 && repeatStart < 0) {
                // Space outside of parentheses - could be separator
                // Will be handled by split above
            }
        }
        
        // Process any remaining tokens after the last repeat()
        if (pos < definition.length()) {
            String after = definition.substring(pos).trim();
            if (!after.isEmpty()) {
                String[] parts = after.split("\\s+");
                for (String part : parts) {
                    if (!part.isEmpty()) {
                        parseTrack(part);
                    }
                }
            }
        }
    }

    private void parseRepeatSyntax(String repeatSyntax) {
        // Parse: repeat(count, track-list)
        // count: integer or "auto-fill" or "auto-fit"
        // track-list: space-separated tracks like "1fr" or "100px 2fr 100px"
        
        // Find the matching parentheses
        int openParen = repeatSyntax.indexOf('(');
        int closeParen = findMatchingParen(repeatSyntax, openParen);
        
        if (openParen < 0 || closeParen < 0) {
            LOGGER.warn("Invalid repeat syntax (no parentheses): {}", repeatSyntax);
            tracks.add(new GridTrack(GridTrack.TrackType.AUTO, 0, 0));
            return;
        }
        
        // Extract content between parentheses
        String content = repeatSyntax.substring(openParen + 1, closeParen).trim();
        
        // Find the comma that separates count from track-list
        int commaPos = findUnnestedComma(content);
        if (commaPos < 0) {
            LOGGER.warn("Invalid repeat syntax (no comma): {}", repeatSyntax);
            tracks.add(new GridTrack(GridTrack.TrackType.AUTO, 0, 0));
            return;
        }
        
        String countStr = content.substring(0, commaPos).trim();
        String trackStr = content.substring(commaPos + 1).trim();
        
        int count;
        if ("auto-fill".equalsIgnoreCase(countStr) || "auto-fit".equalsIgnoreCase(countStr)) {
            // For now, treat auto-fill/auto-fit as flexible count
            count = 1; // Will be expanded during layout
            LOGGER.debug("auto-fill/auto-fit repeat: treating as flexible");
        } else {
            try {
                count = Integer.parseInt(countStr);
            } catch (NumberFormatException e) {
                LOGGER.warn("Invalid repeat count: {}", countStr);
                tracks.add(new GridTrack(GridTrack.TrackType.AUTO, 0, 0));
                return;
            }
        }
        
        // Parse the track list
        // Could be multiple space-separated tracks
        String[] subTracks = trackStr.split("\\s+");
        for (int i = 0; i < count; i++) {
            for (String subTrack : subTracks) {
                if (!subTrack.isEmpty()) {
                    parseTrack(subTrack);
                }
            }
        }
        
        LOGGER.debug("Parsed repeat syntax: count={}, tracks={}", count, subTracks.length);
    }
    
    /**
     * Find the closing parenthesis that matches the opening one at startPos.
     */
    private int findMatchingParen(String str, int startPos) {
        if (startPos < 0 || startPos >= str.length() || str.charAt(startPos) != '(') {
            return -1;
        }
        
        int depth = 1;
        for (int i = startPos + 1; i < str.length(); i++) {
            char c = str.charAt(i);
            if (c == '(') {
                depth++;
            } else if (c == ')') {
                depth--;
                if (depth == 0) {
                    return i;
                }
            }
        }
        return -1; // No matching closing paren
    }
    
    /**
     * Find the first comma that is not inside nested parentheses.
     */
    private int findUnnestedComma(String str) {
        int depth = 0;
        for (int i = 0; i < str.length(); i++) {
            char c = str.charAt(i);
            if (c == '(') {
                depth++;
            } else if (c == ')') {
                depth--;
            } else if (c == ',' && depth == 0) {
                return i;
            }
        }
        return -1;
    }

    private void parseTrack(String track) {
        track = track.trim();

        if ("auto".equalsIgnoreCase(track)) {
            tracks.add(new GridTrack(GridTrack.TrackType.AUTO, 0, 0));
            return;
        }

        if (track.endsWith("fr")) {
            try {
                int frValue = Integer.parseInt(track.substring(0, track.length() - 2));
                tracks.add(new GridTrack(GridTrack.TrackType.FRACTION, frValue, 0));
                return;
            } catch (NumberFormatException e) {
                LOGGER.warn("Invalid fraction value: {}", track);
            }
        }

        if (track.endsWith("px")) {
            try {
                int pxValue = Integer.parseInt(track.substring(0, track.length() - 2));
                tracks.add(new GridTrack(GridTrack.TrackType.PIXELS, pxValue, 0));
                return;
            } catch (NumberFormatException e) {
                LOGGER.warn("Invalid pixel value: {}", track);
            }
        }

        if (track.endsWith("%")) {
            try {
                double percentValue = Double.parseDouble(track.substring(0, track.length() - 1));
                tracks.add(new GridTrack(GridTrack.TrackType.PERCENTAGE, 0, percentValue));
                return;
            } catch (NumberFormatException e) {
                LOGGER.warn("Invalid percentage value: {}", track);
            }
        }

        // Try to parse as plain number (assume pixels)
        try {
            int pxValue = Integer.parseInt(track);
            tracks.add(new GridTrack(GridTrack.TrackType.PIXELS, pxValue, 0));
            return;
        } catch (NumberFormatException e) {
            LOGGER.warn("Could not parse track: {}", track);
            tracks.add(new GridTrack(GridTrack.TrackType.AUTO, 0, 0));
        }
    }

    /**
     * Compute actual pixel sizes for tracks given available space.
     *
     * @param availableSpace Total space available for all tracks
     * @param gapSize Gap between tracks
     * @return Array of pixel widths for each track
     */
    public int[] computePixelSizes(int availableSpace, int gapSize) {
        if (tracks.isEmpty()) {
            return new int[0];
        }

        int totalGapSize = Math.max(0, (tracks.size() - 1) * gapSize);
        int availableForTracks = availableSpace - totalGapSize;

        int[] sizes = new int[tracks.size()];
        int autoCount = 0;
        int pixelUsed = 0;
        int fractionTotal = 0;
        int autoIndices[] = new int[tracks.size()];

        // First pass: calculate fixed sizes and count auto/fraction
        for (int i = 0; i < tracks.size(); i++) {
            GridTrack track = tracks.get(i);

            switch (track.type) {
                case PIXELS -> {
                    sizes[i] = track.value;
                    pixelUsed += track.value;
                }
                case PERCENTAGE -> {
                    sizes[i] = (int) (availableForTracks * track.percent / 100.0);
                    pixelUsed += sizes[i];
                }
                case FRACTION -> {
                    fractionTotal += track.value;
                    sizes[i] = 0; // Placeholder
                }
                case AUTO -> {
                    autoIndices[autoCount] = i;
                    autoCount++;
                    sizes[i] = 0; // Placeholder
                }
            }
        }

        int remainingSpace = availableForTracks - pixelUsed;

        // Second pass: distribute remaining space to fraction and auto tracks
        if (fractionTotal > 0 && remainingSpace > 0) {
            int fractionPixel = remainingSpace / fractionTotal;
            for (int i = 0; i < tracks.size(); i++) {
                if (tracks.get(i).type == GridTrack.TrackType.FRACTION) {
                    sizes[i] = fractionPixel * tracks.get(i).value;
                }
            }
            remainingSpace -= (fractionPixel * fractionTotal);
        }

        // Third pass: distribute remaining space to auto tracks
        if (autoCount > 0 && remainingSpace > 0) {
            int autoSize = remainingSpace / autoCount;
            for (int i = 0; i < autoCount; i++) {
                sizes[autoIndices[i]] = autoSize;
            }
        } else if (autoCount > 0) {
            // Auto tracks with no remaining space default to reasonable size
            int defaultAutoSize = Math.max(50, availableForTracks / (tracks.size() + 1));
            for (int i = 0; i < autoCount; i++) {
                sizes[autoIndices[i]] = defaultAutoSize;
            }
        }

        LOGGER.debug("Computed track sizes: availableSpace={}, gapSize={}, sizes={}", availableSpace, gapSize, Arrays.toString(sizes));

        return sizes;
    }

    public List<GridTrack> getTracks() {
        return Collections.unmodifiableList(tracks);
    }

    public int getTrackCount() {
        return tracks.size();
    }

    @Override
    public String toString() {
        return "GridTrackDefinition{" + "definition='" + originalDefinition + '\'' + ", tracks=" + tracks + '}';
    }
}
