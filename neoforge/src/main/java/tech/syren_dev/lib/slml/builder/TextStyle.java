package tech.syren_dev.lib.slml.builder;

import com.google.gson.JsonObject;

/**
 * Configuration for text styling and appearance.
 */
public class TextStyle {
    /** Default color (White). */
    public static final int DEFAULT_COLOR = 0xFFFFFF;
    /** Default font size. */
    public static final int DEFAULT_SIZE = 12;
    /** Default font resource location. */
    public static final String DEFAULT_FONT = "minecraft:default";

    private int color;
    private int size;
    private String font;
    private boolean bold;
    private boolean italic;
    private boolean underline;
    private boolean strikethrough;
    private boolean obfuscated;

    /**
     * Creates a new TextStyle instance and initializes the internal state required for safe use by callers.
     */
    public TextStyle() {
        this.color = DEFAULT_COLOR;
        this.size = DEFAULT_SIZE;
        this.font = DEFAULT_FONT;
        this.bold = false;
        this.italic = false;
        this.underline = false;
        this.strikethrough = false;
        this.obfuscated = false;
    }

    /**
     * Creates and returns an instance from the provided json source data.
     * @param json the JSON object containing source values to parse
     * @return the computed result produced by this operation
     */
    public static TextStyle fromJson(JsonObject json) {
        TextStyle style = new TextStyle();

        if (json.has("color")) {
            String colorStr = json.get("color").getAsString();
            style.color = parseHexColor(colorStr);
        }

        if (json.has("size")) {
            style.size = json.get("size").getAsInt();
        }

        if (json.has("font")) {
            style.font = json.get("font").getAsString();
        }

        if (json.has("bold")) {
            style.bold = json.get("bold").getAsBoolean();
        }

        if (json.has("italic")) {
            style.italic = json.get("italic").getAsBoolean();
        }

        if (json.has("underline")) {
            style.underline = json.get("underline").getAsBoolean();
        }

        if (json.has("strikethrough")) {
            style.strikethrough = json.get("strikethrough").getAsBoolean();
        }

        if (json.has("obfuscated")) {
            style.obfuscated = json.get("obfuscated").getAsBoolean();
        }

        return style;
    }

    /**
     * Parses the provided input value into the internal type expected by this API.
     * @param colorStr the string value describing color
     * @return the parsed value produced from the provided input
     */
    public static int parseHexColor(String colorStr) {
        if (colorStr.startsWith("#")) {
            colorStr = colorStr.substring(1);
        }

        if (colorStr.length() == 6) {
            return Integer.parseInt(colorStr, 16) | 0xFF000000;
        } else if (colorStr.length() == 8) {
            return Integer.parseUnsignedInt(colorStr, 16);
        }

        return DEFAULT_COLOR;
    }

    /**
     * Returns the current color stored on this instance.
     * @return the current color value
     */
    public int getColor() {
        return color;
    }

    /**
     * Updates the color setting used by this instance in subsequent operations.
     * @param color the numeric color value used during computation
     */
    public void setColor(int color) {
        this.color = color;
    }

    /**
     * Returns the current size stored on this instance.
     * @return the current size value
     */
    public int getSize() {
        return size;
    }

    /**
     * Updates the size setting used by this instance in subsequent operations.
     * @param size the numeric size value used during computation
     */
    public void setSize(int size) {
        this.size = size;
    }

    /**
     * Returns the current font stored on this instance.
     * @return the current font value
     */
    public String getFont() {
        return font;
    }

    /**
     * Updates the font setting used by this instance in subsequent operations.
     * @param font the font renderer used to measure and draw text
     */
    public void setFont(String font) {
        this.font = font;
    }

    /**
     * Checks whether bold is currently enabled or satisfied.
     * @return true if the requested condition is met; otherwise, false
     */
    public boolean isBold() {
        return bold;
    }

    /**
     * Updates the bold setting used by this instance in subsequent operations.
     * @param bold true to enable bold; false to disable it
     */
    public void setBold(boolean bold) {
        this.bold = bold;
    }

    /**
     * Checks whether italic is currently enabled or satisfied.
     * @return true if the requested condition is met; otherwise, false
     */
    public boolean isItalic() {
        return italic;
    }

    /**
     * Updates the italic setting used by this instance in subsequent operations.
     * @param italic true to enable italic; false to disable it
     */
    public void setItalic(boolean italic) {
        this.italic = italic;
    }

    /**
     * Checks whether underline is currently enabled or satisfied.
     * @return true if the requested condition is met; otherwise, false
     */
    public boolean isUnderline() {
        return underline;
    }

    /**
     * Updates the underline setting used by this instance in subsequent operations.
     * @param underline true to enable underline; false to disable it
     */
    public void setUnderline(boolean underline) {
        this.underline = underline;
    }

    /**
     * Checks whether strikethrough is currently enabled or satisfied.
     * @return true if the requested condition is met; otherwise, false
     */
    public boolean isStrikethrough() {
        return strikethrough;
    }

    /**
     * Updates the strikethrough setting used by this instance in subsequent operations.
     * @param strikethrough true to enable strikethrough; false to disable it
     */
    public void setStrikethrough(boolean strikethrough) {
        this.strikethrough = strikethrough;
    }

    /**
     * Checks whether obfuscated is currently enabled or satisfied.
     * @return true if the requested condition is met; otherwise, false
     */
    public boolean isObfuscated() {
        return obfuscated;
    }

    /**
     * Updates the obfuscated setting used by this instance in subsequent operations.
     * @param obfuscated true to enable obfuscated; false to disable it
     */
    public void setObfuscated(boolean obfuscated) {
        this.obfuscated = obfuscated;
    }

    /**
     * Builds and returns a derived value from the supplied parameters.
     * @return the computed result produced by this operation
     */
    public String buildFormattingCode() {
        StringBuilder code = new StringBuilder("§");

        if (bold)
            code.append("l");
        if (italic)
            code.append("o");
        if (underline)
            code.append("n");
        if (strikethrough)
            code.append("m");
        if (obfuscated)
            code.append("k");

        return code.length() > 1 ? code.toString() : "";
    }
}
