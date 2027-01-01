package tech.syren_dev.lib.slml.builder.layout;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.*;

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
            PIXELS, 
            PERCENTAGE, 
            FRACTION, 
            AUTO 
        }

        public final TrackType type;
        public final int value; 
        public final double percent; 

        /**
         * Creates a new GridTrack instance and initializes the internal state required for safe use by callers.
         * @param type the type input used by this operation
         * @param value the value to assign, parse, or otherwise process
         * @param percent the numeric percent value used during computation
         */
        GridTrack(TrackType type, int value, double percent) {
            this.type = type;
            this.value = value;
            this.percent = percent;
        }

        /**
         * Builds a readable representation of the current object state for logging and debugging.
         * @return a readable string describing the current object state
         */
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

    /**
     * Creates a new GridTrackDefinition instance and initializes the internal state required for safe use by callers.
     * @param definition the string value representing definition
     */
    public GridTrackDefinition(String definition) {
        this.originalDefinition = definition != null ? definition : "auto";
        this.tracks = new ArrayList<>();
        parseDefinition(this.originalDefinition);
    }

    /**
     * Parses the provided input value into the internal type expected by this API.
     * @param definition the string value representing definition
     */
    private void parseDefinition(String definition) {
        if (definition == null || definition.trim().isEmpty()) {
            tracks.add(new GridTrack(GridTrack.TrackType.AUTO, 0, 0));
            return;
        }

        String trimmed = definition.trim();

        
        
        if (trimmed.contains("repeat(")) {
            parseWithRepeat(trimmed);
        } else {
            
            String[] parts = trimmed.split("\\s+");
            for (String part : parts) {
                if (!part.isEmpty()) {
                    parseTrack(part);
                }
            }
        }

        LOGGER.trace("Parsed grid definition '{}' into {} tracks: {}", definition, tracks.size(), tracks);
    }

    /**
     * Parses the provided input value into the internal type expected by this API.
     * @param definition the string value representing definition
     */
    private void parseWithRepeat(String definition) {
        
        

        int pos = 0;
        RepeatContext ctx = new RepeatContext();

        for (int i = 0; i < definition.length(); i++) {
            char c = definition.charAt(i);
            handleCharacter(definition, i, c, ctx);

            if (ctx.repeatFound) {
                processRepeatBlock(definition, pos, ctx);
                pos = ctx.repeatEnd + 1;
                ctx.reset();
            }
        }

        processRemainingTokens(definition, pos);
    }

    private static class RepeatContext {
        int depth = 0;
        int repeatStart = -1;
        int repeatEnd = -1;
        boolean repeatFound = false;

        /**
         * Performs the reset operation for this instance.
         */
        void reset() {
            depth = 0;
            repeatStart = -1;
            repeatEnd = -1;
            repeatFound = false;
        }
    }

    /**
     * Handles the provided input event and updates state when necessary.
     * @param definition the string value representing definition
     * @param i the numeric i value used during computation
     * @param c the c input used by this operation
     * @param ctx the ctx input used by this operation
     */
    private void handleCharacter(String definition, int i, char c, RepeatContext ctx) {
        if (c == '(') {
            if (ctx.depth == 0 && isRepeatKeyword(definition, i)) {
                ctx.repeatStart = i - 6;
            }
            ctx.depth++;
        } else if (c == ')') {
            ctx.depth--;
            if (ctx.depth == 0 && ctx.repeatStart >= 0) {
                ctx.repeatEnd = i;
                ctx.repeatFound = true;
            }
        }
    }

    /**
     * Checks whether repeat keyword is currently enabled or satisfied.
     * @param definition the string value representing definition
     * @param parenPos the numeric paren pos value used during computation
     * @return true if the requested condition is met; otherwise, false
     */
    private boolean isRepeatKeyword(String definition, int parenPos) {
        int start = Math.max(0, parenPos - 6);
        return definition.substring(start, parenPos).endsWith("repeat");
    }

    /**
     * Performs the process repeat block operation for this instance.
     * @param definition the string value representing definition
     * @param pos the numeric pos value used during computation
     * @param ctx the ctx input used by this operation
     */
    private void processRepeatBlock(String definition, int pos, RepeatContext ctx) {
        
        if (ctx.repeatStart > pos) {
            parseTokensBefore(definition, pos, ctx.repeatStart);
        }

        
        String repeatBlock = definition.substring(ctx.repeatStart, ctx.repeatEnd + 1);
        parseRepeatSyntax(repeatBlock);
    }

    /**
     * Parses the provided input value into the internal type expected by this API.
     * @param definition the string value representing definition
     * @param start the numeric start value used during computation
     * @param end the numeric end value used during computation
     */
    private void parseTokensBefore(String definition, int start, int end) {
        String before = definition.substring(start, end).trim();
        if (!before.isEmpty()) {
            parseTokens(before);
        }
    }

    /**
     * Performs the process remaining tokens operation for this instance.
     * @param definition the string value representing definition
     * @param pos the numeric pos value used during computation
     */
    private void processRemainingTokens(String definition, int pos) {
        if (pos < definition.length()) {
            String after = definition.substring(pos).trim();
            if (!after.isEmpty()) {
                parseTokens(after);
            }
        }
    }

    /**
     * Parses the provided input value into the internal type expected by this API.
     * @param tokenString the string value representing token string
     */
    private void parseTokens(String tokenString) {
        String[] parts = tokenString.split("\\s+");
        for (String part : parts) {
            if (!part.isEmpty()) {
                parseTrack(part);
            }
        }
    }

    /**
     * Parses the provided input value into the internal type expected by this API.
     * @param repeatSyntax the string value representing repeat syntax
     */
    private void parseRepeatSyntax(String repeatSyntax) {
        
        
        

        
        int openParen = repeatSyntax.indexOf('(');
        int closeParen = findMatchingParen(repeatSyntax, openParen);

        if (openParen < 0 || closeParen < 0) {
            LOGGER.warn("Invalid repeat syntax (no parentheses): {}", repeatSyntax);
            tracks.add(new GridTrack(GridTrack.TrackType.AUTO, 0, 0));
            return;
        }

        
        String content = repeatSyntax.substring(openParen + 1, closeParen).trim();

        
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
            
            count = 1; 
            LOGGER.trace("auto-fill/auto-fit repeat: treating as flexible");
        } else {
            try {
                count = Integer.parseInt(countStr);
            } catch (NumberFormatException e) {
                LOGGER.warn("Invalid repeat count: {}", countStr);
                tracks.add(new GridTrack(GridTrack.TrackType.AUTO, 0, 0));
                return;
            }
        }

        
        
        String[] subTracks = trackStr.split("\\s+");
        for (int i = 0; i < count; i++) {
            for (String subTrack : subTracks) {
                if (!subTrack.isEmpty()) {
                    parseTrack(subTrack);
                }
            }
        }

        LOGGER.trace("Parsed repeat syntax: count={}, tracks={}", count, subTracks.length);
    }

    /**
     * Finds and returns the first matching value for the requested criteria.
     * @param str the string value representing str
     * @param startPos the numeric start pos value used during computation
     * @return the matching matching paren value, or null when no match is available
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
        return -1; 
    }

    /**
     * Finds and returns the first matching value for the requested criteria.
     * @param str the string value representing str
     * @return the matching unnested comma value, or null when no match is available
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

    /**
     * Parses the provided input value into the internal type expected by this API.
     * @param track the string value representing track
     */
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

        
        try {
            int pxValue = Integer.parseInt(track);
            tracks.add(new GridTrack(GridTrack.TrackType.PIXELS, pxValue, 0));
        } catch (NumberFormatException e) {
            LOGGER.warn("Could not parse track: {}", track);
            tracks.add(new GridTrack(GridTrack.TrackType.AUTO, 0, 0));
        }
    }

    /**
     * Computes and returns the compute pixel sizes operation for this instance.
     * @param availableSpace the numeric available space value used during computation
     * @param gapSize the numeric gap size value used during computation
     * @return the computed result produced by this operation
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
        int[] autoIndices = new int[tracks.size()];

        
        TrackMetrics metrics = computeFirstPass(sizes, autoIndices, availableForTracks);
        autoCount = metrics.autoCount;
        pixelUsed = metrics.pixelUsed;
        fractionTotal = metrics.fractionTotal;

        int remainingSpace = availableForTracks - pixelUsed;

        
        remainingSpace = distributeFractionTracks(sizes, remainingSpace, fractionTotal);

        
        distributeAutoTracks(sizes, autoIndices, autoCount, remainingSpace, availableForTracks);

        LOGGER.trace("Computed track sizes: availableSpace={}, gapSize={}, sizes={}", availableSpace, gapSize, Arrays.toString(sizes));

        return sizes;
    }

    /**
     * Computes and returns the compute first pass operation for this instance.
     * @param sizes the sizes input used by this operation
     * @param autoIndices the auto indices input used by this operation
     * @param availableForTracks the numeric available for tracks value used during computation
     * @return the computed result produced by this operation
     */
    private TrackMetrics computeFirstPass(int[] sizes, int[] autoIndices, int availableForTracks) {
        TrackMetrics metrics = new TrackMetrics();
        for (int i = 0; i < tracks.size(); i++) {
            GridTrack track = tracks.get(i);
            switch (track.type) {
                case PIXELS -> {
                    sizes[i] = track.value;
                    metrics.pixelUsed += track.value;
                }
                case PERCENTAGE -> {
                    sizes[i] = (int) (availableForTracks * track.percent / 100.0);
                    metrics.pixelUsed += sizes[i];
                }
                case FRACTION -> {
                    metrics.fractionTotal += track.value;
                    sizes[i] = 0;
                }
                case AUTO -> {
                    autoIndices[metrics.autoCount] = i;
                    metrics.autoCount++;
                    sizes[i] = 0;
                }
            }
        }
        return metrics;
    }

    /**
     * Computes and returns the distribute fraction tracks operation for this instance.
     * @param sizes the sizes input used by this operation
     * @param remainingSpace the numeric remaining space value used during computation
     * @param fractionTotal the numeric fraction total value used during computation
     * @return the computed result produced by this operation
     */
    private int distributeFractionTracks(int[] sizes, int remainingSpace, int fractionTotal) {
        if (fractionTotal > 0 && remainingSpace > 0) {
            int fractionPixel = remainingSpace / fractionTotal;
            for (int i = 0; i < tracks.size(); i++) {
                if (tracks.get(i).type == GridTrack.TrackType.FRACTION) {
                    sizes[i] = fractionPixel * tracks.get(i).value;
                }
            }
            remainingSpace -= (fractionPixel * fractionTotal);
        }
        return remainingSpace;
    }

    /**
     * Performs the distribute auto tracks operation for this instance.
     * @param sizes the sizes input used by this operation
     * @param autoIndices the auto indices input used by this operation
     * @param autoCount the numeric auto count value used during computation
     * @param remainingSpace the numeric remaining space value used during computation
     * @param availableForTracks the numeric available for tracks value used during computation
     */
    private void distributeAutoTracks(int[] sizes, int[] autoIndices, int autoCount, int remainingSpace, int availableForTracks) {
        if (autoCount > 0 && remainingSpace > 0) {
            int autoSize = remainingSpace / autoCount;
            for (int i = 0; i < autoCount; i++) {
                sizes[autoIndices[i]] = autoSize;
            }
        } else if (autoCount > 0) {
            int defaultAutoSize = Math.max(50, availableForTracks / (tracks.size() + 1));
            for (int i = 0; i < autoCount; i++) {
                sizes[autoIndices[i]] = defaultAutoSize;
            }
        }
    }

    private static class TrackMetrics {
        int autoCount = 0;
        int pixelUsed = 0;
        int fractionTotal = 0;
    }

    /**
     * Returns the current tracks stored on this instance.
     * @return the current tracks value
     */
    public List<GridTrack> getTracks() {
        return Collections.unmodifiableList(tracks);
    }

    /**
     * Returns the current track count stored on this instance.
     * @return the current track count value
     */
    public int getTrackCount() {
        return tracks.size();
    }

    /**
     * Builds a readable representation of the current object state for logging and debugging.
     * @return a readable string describing the current object state
     */
    @Override
    public String toString() {
        return "GridTrackDefinition{" + "definition='" + originalDefinition + '\'' + ", tracks=" + tracks + '}';
    }
}
