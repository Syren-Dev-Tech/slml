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
     * Constructs a new TextStyle with default values.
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
     * Creates a TextStyle from a JSON object.
     *
     * @param json The JSON object containing style properties.
     * @return A new TextStyle instance.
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
     * Parses a hex color string into an integer.
     * Supports formats like "#RRGGBB" or "RRGGBB" or "AARRGGBB".
     *
     * @param colorStr The hex color string.
     * @return The integer representation of the color.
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
     * @return The text color.
     */
    public int getColor() {
        return color;
    }

    /**
     * @param color The text color to set.
     */
    public void setColor(int color) {
        this.color = color;
    }

    /**
     * @return The text size.
     */
    public int getSize() {
        return size;
    }

    /**
     * @param size The text size to set.
     */
    public void setSize(int size) {
        this.size = size;
    }

    /**
     * @return The font resource location.
     */
    public String getFont() {
        return font;
    }

    /**
     * @param font The font resource location to set.
     */
    public void setFont(String font) {
        this.font = font;
    }

    /**
     * @return True if bold is enabled.
     */
    public boolean isBold() {
        return bold;
    }

    /**
     * @param bold True to enable bold.
     */
    public void setBold(boolean bold) {
        this.bold = bold;
    }

    /**
     * @return True if italic is enabled.
     */
    public boolean isItalic() {
        return italic;
    }

    /**
     * @param italic True to enable italic.
     */
    public void setItalic(boolean italic) {
        this.italic = italic;
    }

    /**
     * @return True if underline is enabled.
     */
    public boolean isUnderline() {
        return underline;
    }

    /**
     * @param underline True to enable underline.
     */
    public void setUnderline(boolean underline) {
        this.underline = underline;
    }

    /**
     * @return True if strikethrough is enabled.
     */
    public boolean isStrikethrough() {
        return strikethrough;
    }

    /**
     * @param strikethrough True to enable strikethrough.
     */
    public void setStrikethrough(boolean strikethrough) {
        this.strikethrough = strikethrough;
    }

    /**
     * @return True if obfuscated is enabled.
     */
    public boolean isObfuscated() {
        return obfuscated;
    }

    /**
     * @param obfuscated True to enable obfuscation.
     */
    public void setObfuscated(boolean obfuscated) {
        this.obfuscated = obfuscated;
    }

    /**
     * Builds a Minecraft formatting code string based on the current style.
     *
     * @return A string containing the formatting codes (e.g., "§l§o").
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
