package tech.syren_dev.lib.slml.builder;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.regex.MatchResult;
import java.util.regex.Pattern;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;

/** Shared measurement and drawing for XML text and button labels. */
public final class LabelStyle {
    private enum Wrap {
        NONE, WORD, CHARACTER
    }

    private static final Pattern GRAPHEME = Pattern.compile("\\X");
    private static final Pattern NEWLINE = Pattern.compile("\\R");
    private static final Pattern INITIAL = Pattern.compile("(?U)\\b\\p{L}");
    private int size = 9;
    private boolean bold;
    private boolean italic;
    private String align = "left";
    private String transform = "none";
    private TextAnimation animation;
    private Wrap wrap = Wrap.NONE;

    /**
     * Parses a LabelStyle from a CSS-like string (e.g., "fontsize:12;fontweight:bold;textalign:center").
     *
     * @param source The source string containing style declarations.
     * @return A new LabelStyle instance populated with parsed properties.
     */
    private record Line(int start, int end, int width) {
    }
    private record Layout(Font font, String source, String text, int width, List<Line> lines) {
    }

    private Layout cached;

    public static LabelStyle parse(String source) {
        LabelStyle style = new LabelStyle();
        for (String declaration : source.split(";")) {
            String[] pair = declaration.split(":", 2);
            if (pair.length != 2)
                continue;
            String key = pair[0].trim().replace("-", "").toLowerCase(Locale.ROOT);
            String value = pair[1].trim();
            try {
                switch (key) {
                    case "fontsize" -> style.size = Math.max(1, Integer.parseInt(value));
                    case "fontweight" -> style.bold = value.equalsIgnoreCase("bold");
                    case "fontstyle" -> style.italic = value.equalsIgnoreCase("italic");
                    case "textalign" -> style.align = value;
                    case "texttransform" -> style.transform = value;
                    case "textwrap" -> style.wrap = switch (value.toLowerCase(Locale.ROOT)) {
                        case "word" -> Wrap.WORD;
                        case "character" -> Wrap.CHARACTER;
                        default -> Wrap.NONE;
                    };
                    case "animation" -> style.animation = new TextAnimation(value);
                    default -> {
                    }
                }
            } catch (NumberFormatException ignored) {
                // Unresolved placeholders or malformed sizes retain the default.
            }
        }
        return style;
    }

    String transform(String text) {
        return switch (transform) {
            case "uppercase" -> text.toUpperCase(Locale.ROOT);
            case "lowercase" -> text.toLowerCase(Locale.ROOT);
            case "capitalize" -> INITIAL.matcher(text).replaceAll(match -> match.group().toUpperCase(Locale.ROOT));
            default -> text;
        };
    }

    private Component component(String text) {
        return Component.literal(text).withStyle(s -> s.withBold(bold).withItalic(italic));
    }

    public boolean wraps() {
        return wrap != Wrap.NONE;
    }

    /**
     * Gets the height of the text based on the defined font size.
     *
     * @return the height in pixels
     */
    public int height() {
        return size;
    }

    public int height(Font font, String text, int width) {
        return wraps() ? layout(font, text, width).lines.size() * size : size;
    }

    /**
     * Calculates the width of the text given a Font and the text string.
     *
     * @param font The Minecraft Font renderer.
     * @param text The text to measure.
     * @return the width in pixels
     */
    public int width(Font font, String text) {
        String transformed = transform(text);
        if (!wraps() || !NEWLINE.matcher(transformed).find())
            return measure(font, transformed);
        int widest = 0;
        for (String paragraph : NEWLINE.split(transformed))
            widest = Math.max(widest, measure(font, paragraph));
        return widest;
    }

    private int measure(Font font, String text) {
        int pixels = font == null ? text.codePointCount(0, text.length()) * 6 : font.width(component(text));
        return (int) Math.ceil(pixels * (double) size / 9);
    }

    private Layout layout(Font font, String source, int width) {
        if (cached != null && cached.font == font && cached.width == width && cached.source.equals(source))
            return cached;
        String text = transform(source);
        List<Line> lines = new ArrayList<>();
        if (wraps()) {
            int start = 0;
            var breaks = NEWLINE.matcher(text);
            while (breaks.find()) {
                wrapParagraph(lines, font, text, start, breaks.start(), width);
                start = breaks.end();
            }
            wrapParagraph(lines, font, text, start, text.length(), width);
        } else {
            lines.add(new Line(0, text.length(), measure(font, text)));
        }
        cached = new Layout(font, source, text, width, lines);
        return cached;
    }

    private void wrapParagraph(List<Line> lines, Font font, String text, int start, int end, int width) {
        if (start == end || width <= 0) {
            lines.add(new Line(start, start, 0));
            return;
        }
        int[] ends = GRAPHEME.matcher(text).region(start, end).results().mapToInt(MatchResult::end).toArray();
        int first = 0;
        while (first < ends.length) {
            int last = fittingEnd(font, text, start, width, ends, first);
            int next = last + 1;
            if (wrap == Wrap.WORD && next < ends.length) {
                // Prefer the last separator that fits. An oversized word falls back to graphemes.
                int space = next;
                while (space > first && !Character.isWhitespace(text.codePointAt(ends[space - 1])))
                    space--;
                if (space > first) {
                    last = space - 1;
                    while (last > first && Character.isWhitespace(text.codePointBefore(ends[last])))
                        last--;
                    next = space;
                    while (next < ends.length && Character.isWhitespace(text.codePointAt(ends[next - 1])))
                        next++;
                }
            }
            int stop = ends[last];
            lines.add(new Line(start, stop, measure(font, text.substring(start, stop))));
            start = ends[next - 1];
            first = next;
        }
    }

    // Probe progressively longer prefixes, then bisect. Always consume at least one grapheme.
    private int fittingEnd(Font font, String text, int start, int width, int[] ends, int first) {
        int low = first, high = first + 1;
        while (high < ends.length && measure(font, text.substring(start, ends[high])) <= width) {
            low = high;
            high = Math.min(ends.length, high + (high - first));
        }
        while (low + 1 < high) {
            int mid = low + (high - low) / 2;
            if (measure(font, text.substring(start, ends[mid])) <= width)
                low = mid;
            else
                high = mid;
        }
        return low;
    }

    public void draw(GuiGraphics graphics, Font font, String text, int x, int y, int width, int height, int color, boolean button) {
        if (font == null || text.isEmpty() || (wraps() && (width <= 0 || height <= 0)))
            return;
        Layout layout = layout(font, text, width);
        int visible = layout.text.length();
        if (animation != null) {
            var frame = animation.sample(layout.text, color, System.nanoTime() / 1_000_000);
            // Minecraft treats very low alpha values as fully opaque.
            if (frame.text().isEmpty() || (frame.color() >>> 24) < 4)
                return;
            visible = frame.text().length();
            color = frame.color();
            x += frame.x();
            y += frame.y();
        }
        int blockHeight = layout.lines.size() * size;
        int bottom = y + height;
        if (button && (!wraps() || blockHeight < height))
            y += (height - blockHeight) / 2;
        for (Line line : layout.lines) {
            if (line.start >= visible || (wraps() && y >= bottom))
                break;
            if (line.end > line.start) {
                String content = layout.text.substring(line.start, Math.min(visible, line.end));
                int offset = button || "center".equals(align) ? (width - line.width) / 2 : "right".equals(align) ? width - line.width : 0;
                // Clip only when a single grapheme or the last line cannot fit the fixed box.
                boolean clip = wraps() && (line.width > width || y + size > bottom);
                if (clip)
                    graphics.enableScissor(x, y, x + width, Math.min(bottom, y + size));
                graphics.pose().pushPose();
                try {
                    graphics.pose().translate(x + offset, y, 0);
                    graphics.pose().scale(size / 9f, size / 9f, 1);
                    graphics.drawString(font, component(content), 0, 0, color);
                } finally {
                    graphics.pose().popPose();
                    if (clip)
                        graphics.disableScissor();
                }
            }
            y += size;
        }
    }
}
