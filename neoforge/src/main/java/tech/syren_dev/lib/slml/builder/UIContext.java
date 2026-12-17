package tech.syren_dev.lib.slml.builder;

/**
 * Context information for UI rendering, containing screen dimensions and other metadata.
 */
public class UIContext {
    private int screenWidth;
    private int screenHeight;
    private double guiScale;
    private java.util.Map<String, String> placeholders;

    public UIContext(int screenWidth, int screenHeight, double guiScale) {
        this.screenWidth = screenWidth;
        this.screenHeight = screenHeight;
        this.guiScale = guiScale;
        this.placeholders = new java.util.HashMap<>();
    }

    /**
     * Gets the current screen width.
     *
     * @return the screen width
     */
     public int getScreenWidth() {
        return screenWidth;
    }

    /**
     * Sets the current screen width.
     *
     * @param screenWidth the screen width to set
     */
    public void setScreenWidth(int screenWidth) {
        this.screenWidth = screenWidth;
    }

    /**
     * Gets the current screen height.
     *
     * @return the screen height
     */
    public int getScreenHeight() {
        return screenHeight;
    }

    /**
     * Sets the current screen height.
     *
     * @param screenHeight the screen height to set
     */
    public void setScreenHeight(int screenHeight) {
        this.screenHeight = screenHeight;
    }

    /**
     * Gets the current GUI scale.
     *
     * @return the GUI scale
     */
    public double getGuiScale() {
        return guiScale;
    }

    /**
     * Sets the current GUI scale.
     *
     * @param guiScale the GUI scale to set
     */
    public void setGuiScale(double guiScale) {
        this.guiScale = guiScale;
    }

    /**
     * Sets a placeholder value for a given key.
     *
     * @param key the placeholder key
     * @param value the placeholder value
     */
    public void setPlaceholder(String key, String value) {
        placeholders.put(key, value);
    }

    /**
     * Gets a placeholder value for a given key, or a default value if not found.
     *
     * @param key the placeholder key
     * @param defaultValue the default value to return if the key is not found
     * @return the placeholder value or the default value
     */
    public String getPlaceholder(String key, String defaultValue) {
        return placeholders.getOrDefault(key, defaultValue);
    }

    /**
     * Gets a copy of all current placeholders.
     *
     * @return a map of all placeholders
     */
    public java.util.Map<String, String> getPlaceholders() {
        return new java.util.HashMap<>(placeholders);
    }

    /**
     * Sets the placeholders map.
     *
     * @param placeholders the map of placeholders to set
     */
    public void setPlaceholders(java.util.Map<String, String> placeholders) {
        this.placeholders = new java.util.HashMap<>(placeholders);
    }

    /**
     * Clears all current placeholders.
     */
    public void clearPlaceholders() {
        placeholders.clear();
    }
}
