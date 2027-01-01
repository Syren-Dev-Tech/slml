package tech.syren_dev.lib.slml.builder;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.regex.Pattern;

/** Independent tracks share a first-render clock. All times are milliseconds. */
final class TextAnimation {
    private static final Pattern CHARACTER = Pattern.compile("\\X");
    private static final Pattern WORD = Pattern.compile("\\S+", Pattern.UNICODE_CHARACTER_CLASS);

    private record Track(String effect, double duration, double delay, double dx, double dy) {
    }
    /**
     * Computes and returns the frame operation for this instance.
     * @param text the string value representing text
     * @param color the numeric color value used during computation
     * @param x the horizontal coordinate in pixels
     * @param y the vertical coordinate in pixels
     * @return the computed result produced by this operation
     */
    record Frame(String text, int color, int x, int y) {
    }

    private final List<Track> tracks = new ArrayList<>();
    private long start;
    private String previous;
    private Pattern revealUnit;
    private int[] boundaries;

    /**
     * Creates a new TextAnimation instance and initializes the internal state required for safe use by callers.
     * @param source the string value representing source
     */
    TextAnimation(String source) {
        for (String spec : source.split(",")) {
            String[] parts = spec.trim().toLowerCase(Locale.ROOT).split("\\s+");
            try {
                double duration = parts.length > 1 ? milliseconds(parts[1]) : 500;
                double delay = parts.length > 2 ? milliseconds(parts[2]) : 0;
                String direction = parts.length > 3 ? parts[3] : "left";
                double angle = switch (direction) {
                    case "left" -> 180;
                    case "right" -> 0;
                    case "up", "top" -> -90;
                    case "down", "bottom" -> 90;
                    default -> Double.parseDouble(direction.replace("deg", ""));
                };
                double distance = parts.length > 4 ? Double.parseDouble(parts[4]) : 16;
                if (duration > 0 && delay >= 0 && Double.isFinite(duration + delay + angle + distance)) {
                    switch (parts[0]) {
                        case "typewriter", "character-by-character" -> revealUnit = CHARACTER;
                        case "word-by-word" -> revealUnit = WORD;
                        case "slide-in", "slide-out", "fade-in", "fade-out" -> {
                        }
                        default -> {
                            continue;
                        }
                    }
                    tracks.add(new Track(parts[0], duration, delay, distance * Math.cos(Math.toRadians(angle)), distance * Math.sin(Math.toRadians(angle))));
                }
            } catch (NumberFormatException ignored) {
                
            }
        }
    }

    /**
     * Computes and returns the milliseconds operation for this instance.
     * @param value the value to assign, parse, or otherwise process
     * @return the computed result produced by this operation
     */
    private static double milliseconds(String value) {
        if (value.endsWith("ms"))
            return Double.parseDouble(value.substring(0, value.length() - 2));
        if (value.endsWith("s"))
            return Double.parseDouble(value.substring(0, value.length() - 1)) * 1000;
        return Double.parseDouble(value);
    }

    /**
     * Computes and returns the sample operation for this instance.
     * @param text the string value representing text
     * @param color the numeric color value used during computation
     * @param now the numeric now value used during computation
     * @return the computed result produced by this operation
     */
    Frame sample(String text, int color, long now) {
        if (!text.equals(previous)) {
            start = now;
            previous = text;
            if (revealUnit != null) {
                boundaries = revealUnit.matcher(text).results().mapToInt(java.util.regex.MatchResult::end).toArray();
            }
        }
        double opacity = 1, x = 0, y = 0;
        String visible = text;
        for (Track track : tracks) {
            double t = Math.clamp((now - start - track.delay) / track.duration, 0, 1);
            switch (track.effect) {
                case "fade-in" -> opacity *= t;
                case "fade-out" -> opacity *= 1 - t;
                case "slide-in", "slide-out" -> {
                    boolean entering = track.effect.equals("slide-in");
                    if (!entering && t == 1)
                        opacity = 0;
                    double offset = entering ? 1 - t : t;
                    x += track.dx * offset;
                    y += track.dy * offset;
                }
                case "typewriter", "character-by-character", "word-by-word" -> {
                    int count = (int) (boundaries.length * t);
                    visible = t == 1 ? text : count == 0 ? "" : text.substring(0, boundaries[count - 1]);
                }
            }
        }
        int alpha = (int) Math.round((color >>> 24) * opacity);
        return new Frame(visible, (color & 0xFFFFFF) | (alpha << 24), (int) Math.round(x), (int) Math.round(y));
    }
}
