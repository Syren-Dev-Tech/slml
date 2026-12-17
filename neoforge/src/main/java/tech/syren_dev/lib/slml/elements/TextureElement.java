package tech.syren_dev.lib.slml.elements;

import tech.syren_dev.lib.slml.builder.Dimension;
import tech.syren_dev.lib.slml.builder.DimensionParser;
import tech.syren_dev.lib.slml.elements.base.BaseUIElement;
import tech.syren_dev.lib.slml.helpers.Constants;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.inventory.InventoryMenu;
import org.w3c.dom.Element;

/**
 * A texture element for displaying items, blocks, or other textures.
 */
public class TextureElement extends BaseUIElement {
    private ResourceLocation textureLocation;

    private float scale;
    private int u; // Texture U coordinate
    private int v; // Texture V coordinate
    private int texWidth; // Texture width
    private int texHeight; // Texture height
    private boolean isItem; // If true, renders from item atlas
    private int offsetY; // Vertical render offset (for centering, etc)

    public TextureElement(int x, int y, int width, int height, ResourceLocation textureLocation) {
        super(x, y, width, height);
        this.textureLocation = textureLocation;
        this.scale = 1.0f;
        this.u = 0;
        this.v = 0;
        this.texWidth = 16;
        this.texHeight = 16;
        this.isItem = false;
        this.offsetY = 0;
    }

    public TextureElement(Dimension x, Dimension y, Dimension width, Dimension height, ResourceLocation textureLocation) {
        super(x, y, width, height);
        this.textureLocation = textureLocation;
        this.scale = 1.0f;
        this.u = 0;
        this.v = 0;
        this.texWidth = 16;
        this.texHeight = 16;
        this.isItem = false;
        this.offsetY = 0;
    }

    /**
     * Create a TextureElement from an XML element. Expected XML attributes: texture, x, y, width, height, scale (optional), u (optional), v (optional), texWidth (optional), texHeight (optional), isItem (optional), offsetY (optional)
     */
    public static TextureElement fromXml(Element xmlElement) {
        String textureStr = xmlElement.getAttribute(Constants.PROP_TEXTURE);
        if (textureStr.isEmpty()) {
            throw new IllegalArgumentException("TextureElement requires 'texture' attribute");
        }
        ResourceLocation texture = ResourceLocation.parse(textureStr);

        // Parse dimensions using DimensionParser to support percentages
        Dimension[] dims = DimensionParser.parseAllDimensionsFromXml(xmlElement, 0, 0, 16, 16);
        Dimension x = dims[0];
        Dimension y = dims[1];
        Dimension width = dims[2];
        Dimension height = dims[3];

        TextureElement element = new TextureElement(x, y, width, height, texture);

        // Parse optional attributes
        String scaleStr = xmlElement.getAttribute(Constants.PROP_SCALE);
        if (!scaleStr.isEmpty()) {
            try {
                element.scale = Float.parseFloat(scaleStr);
            } catch (NumberFormatException e) {
                // Use default
            }
        }

        String uStr = xmlElement.getAttribute(Constants.PROP_U);
        if (!uStr.isEmpty()) {
            try {
                element.u = Integer.parseInt(uStr);
            } catch (NumberFormatException e) {
                // Use default
            }
        }

        String vStr = xmlElement.getAttribute(Constants.PROP_V);
        if (!vStr.isEmpty()) {
            try {
                element.v = Integer.parseInt(vStr);
            } catch (NumberFormatException e) {
                // Use default
            }
        }

        String texWidthStr = xmlElement.getAttribute(Constants.PROP_TEX_WIDTH);
        if (!texWidthStr.isEmpty()) {
            try {
                element.texWidth = Integer.parseInt(texWidthStr);
            } catch (NumberFormatException e) {
                // Use default
            }
        }

        String texHeightStr = xmlElement.getAttribute(Constants.PROP_TEX_HEIGHT);
        if (!texHeightStr.isEmpty()) {
            try {
                element.texHeight = Integer.parseInt(texHeightStr);
            } catch (NumberFormatException e) {
                // Use default
            }
        }

        String isItemStr = xmlElement.getAttribute(Constants.PROP_IS_ITEM);
        if (!isItemStr.isEmpty()) {
            element.isItem = Boolean.parseBoolean(isItemStr);
        }

        String offsetYStr = xmlElement.getAttribute(Constants.PROP_OFFSET_Y);
        if (!offsetYStr.isEmpty()) {
            try {
                element.offsetY = Integer.parseInt(offsetYStr);
            } catch (NumberFormatException e) {
                // Use default
            }
        }

        return element;
    }

    public void setScale(float scale) {
        this.scale = Math.max(0.1f, scale);
    }

    public float getScale() {
        return scale;
    }

    public void setTextureCoordinates(int u, int v, int texWidth, int texHeight) {
        this.u = u;
        this.v = v;
        this.texWidth = texWidth;
        this.texHeight = texHeight;
    }

    public ResourceLocation getTextureLocation() {
        return textureLocation;
    }

    public void setTextureLocation(ResourceLocation location) {
        this.textureLocation = location;
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        if (isItem) {
            renderItemTexture(graphics);
        } else {
            renderTextureQuad(graphics);
        }
    }

    private void renderTextureQuad(GuiGraphics graphics) {
        int x = this.getX();
        int y = this.getY();
        int width = this.getWidth();
        int height = this.getHeight();
        graphics.blit(textureLocation, x, y + offsetY, (float) u, (float) v, width, height, texWidth, texHeight);
    }

    private void renderItemTexture(GuiGraphics graphics) {
        int x = this.getX();
        int y = this.getY();
        int width = this.getWidth();
        int height = this.getHeight();
        // For item rendering, we need to use the item atlas
        try {
            graphics.blit(InventoryMenu.BLOCK_ATLAS, x, y + offsetY, 0, (float) u, (float) v, width, height, texWidth, texHeight);
        } catch (Exception e) {
            // Fallback if item rendering fails
            graphics.fill(x, y + offsetY, x + width, y + height + offsetY, 0xFFFF00FF);
        }
    }
}
