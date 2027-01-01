package tech.syren_dev.lib.slml.builder;

/**
 * Context information for UI rendering, containing screen dimensions and other metadata.
 */
public class UIContext {
    private int screenWidth;
    private int screenHeight;
    private double guiScale;
    private java.util.Map<String, Object> placeholders;

    /**
     * Creates a new UIContext instance and initializes the internal state required for safe use by callers.
     * @param screenWidth the available screen width in pixels
     * @param screenHeight the available screen height in pixels
     * @param guiScale the current GUI scale factor applied by the client
     */
    public UIContext(int screenWidth, int screenHeight, double guiScale) {
        this.screenWidth = screenWidth;
        this.screenHeight = screenHeight;
        this.guiScale = guiScale;
        this.placeholders = new java.util.HashMap<>();
    }

     /**
      * Returns the current screen width stored on this instance.
      * @return the current screen width value
      */
     public int getScreenWidth() {
        return screenWidth;
    }

    /**
     * Updates the screen width setting used by this instance in subsequent operations.
     * @param screenWidth the available screen width in pixels
     */
    public void setScreenWidth(int screenWidth) {
        this.screenWidth = screenWidth;
    }

    /**
     * Returns the current screen height stored on this instance.
     * @return the current screen height value
     */
    public int getScreenHeight() {
        return screenHeight;
    }

    /**
     * Updates the screen height setting used by this instance in subsequent operations.
     * @param screenHeight the available screen height in pixels
     */
    public void setScreenHeight(int screenHeight) {
        this.screenHeight = screenHeight;
    }

    /**
     * Returns the current gui scale stored on this instance.
     * @return the current gui scale value
     */
    public double getGuiScale() {
        return guiScale;
    }

    /**
     * Updates the gui scale setting used by this instance in subsequent operations.
     * @param guiScale the current GUI scale factor applied by the client
     */
    public void setGuiScale(double guiScale) {
        this.guiScale = guiScale;
    }

    /**
     * Updates the placeholder setting used by this instance in subsequent operations.
     * @param key the key used to look up or store associated values
     * @param value the value to assign, parse, or otherwise process
     */
    public void setPlaceholder(String key, Object value) {
        placeholders.put(key, value);
    }

    /**
     * Returns the current placeholder stored on this instance.
     * @param key the key used to look up or store associated values
     * @param defaultValue the string value representing default value
     * @return the current placeholder value
     */
    public Object getPlaceholder(String key, Object defaultValue) {
        return placeholders.getOrDefault(key, defaultValue);
    }

    /**
     * Gets a copy of all current placeholders.
     *
     * @return a map of all placeholders
     */
    public java.util.Map<String, Object> getPlaceholders() {
        return new java.util.HashMap<>(placeholders);
    }

    /**
     * Updates the placeholders setting used by this instance in subsequent operations.
     * @param placeholders the placeholder values used to replace template tokens
     */
    public void setPlaceholders(java.util.Map<String, ?> placeholders) {
        this.placeholders = new java.util.HashMap<>(placeholders);
    }

    /**
     * Clears the current state and resets any cached values tied to it.
     */
    public void clearPlaceholders() {
        placeholders.clear();
    }
}
