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
    private int u; 
    private int v; 
    private int texWidth; 
    private int texHeight; 
    private boolean isItem; 
    private int offsetY; 

    /**
     * Creates a new TextureElement instance and initializes the internal state required for safe use by callers.
     * @param x the horizontal coordinate in pixels
     * @param y the vertical coordinate in pixels
     * @param width the width in pixels for the target region
     * @param height the height in pixels for the target region
     * @param textureLocation the texture location input used by this operation
     */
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

    /**
     * Creates a new TextureElement instance and initializes the internal state required for safe use by callers.
     * @param x the horizontal coordinate in pixels
     * @param y the vertical coordinate in pixels
     * @param width the width in pixels for the target region
     * @param height the height in pixels for the target region
     * @param textureLocation the texture location input used by this operation
     */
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
     * Creates and returns an instance from the provided xml source data.
     * @param xmlElement the XML element that provides source attributes and child nodes
     * @return the computed result produced by this operation
     */
    public static TextureElement fromXml(Element xmlElement) {
        String textureStr = xmlElement.getAttribute(Constants.PROP_TEXTURE);
        if (textureStr.isEmpty()) {
            throw new IllegalArgumentException("TextureElement requires 'texture' attribute");
        }
        ResourceLocation texture = ResourceLocation.parse(textureStr);

        
        Dimension[] dims = DimensionParser.parseAllDimensionsFromXml(xmlElement, 0, 0, 16, 16);
        Dimension x = dims[0];
        Dimension y = dims[1];
        Dimension width = dims[2];
        Dimension height = dims[3];

        TextureElement element = new TextureElement(x, y, width, height, texture);

        
        String scaleStr = xmlElement.getAttribute(Constants.PROP_SCALE);
        if (!scaleStr.isEmpty()) {
            try {
                element.scale = Float.parseFloat(scaleStr);
            } catch (NumberFormatException e) {
                
            }
        }

        String uStr = xmlElement.getAttribute(Constants.PROP_U);
        if (!uStr.isEmpty()) {
            try {
                element.u = Integer.parseInt(uStr);
            } catch (NumberFormatException e) {
                
            }
        }

        String vStr = xmlElement.getAttribute(Constants.PROP_V);
        if (!vStr.isEmpty()) {
            try {
                element.v = Integer.parseInt(vStr);
            } catch (NumberFormatException e) {
                
            }
        }

        String texWidthStr = xmlElement.getAttribute(Constants.PROP_TEX_WIDTH);
        if (!texWidthStr.isEmpty()) {
            try {
                element.texWidth = Integer.parseInt(texWidthStr);
            } catch (NumberFormatException e) {
                
            }
        }

        String texHeightStr = xmlElement.getAttribute(Constants.PROP_TEX_HEIGHT);
        if (!texHeightStr.isEmpty()) {
            try {
                element.texHeight = Integer.parseInt(texHeightStr);
            } catch (NumberFormatException e) {
                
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
                
            }
        }

        return element;
    }

    /**
     * Updates the scale setting used by this instance in subsequent operations.
     * @param scale the numeric scale value used during computation
     */
    public void setScale(float scale) {
        this.scale = Math.max(0.1f, scale);
    }

    /**
     * Returns the current scale stored on this instance.
     * @return the current scale value
     */
    public float getScale() {
        return scale;
    }

    /**
     * Updates the texture coordinates setting used by this instance in subsequent operations.
     * @param u the numeric u value used during computation
     * @param v the numeric v value used during computation
     * @param texWidth the numeric tex width value used during computation
     * @param texHeight the numeric tex height value used during computation
     */
    public void setTextureCoordinates(int u, int v, int texWidth, int texHeight) {
        this.u = u;
        this.v = v;
        this.texWidth = texWidth;
        this.texHeight = texHeight;
    }

    /**
     * Returns the current texture location stored on this instance.
     * @return the current texture location value
     */
    public ResourceLocation getTextureLocation() {
        return textureLocation;
    }

    /**
     * Updates the texture location setting used by this instance in subsequent operations.
     * @param location the location input used by this operation
     */
    public void setTextureLocation(ResourceLocation location) {
        this.textureLocation = location;
    }

    /**
     * Renders this component using the current layout and rendering context.
     * @param graphics the rendering context used to issue draw commands
     * @param mouseX the mouse X position in screen coordinates
     * @param mouseY the mouse Y position in screen coordinates
     * @param partialTick the interpolation value for smooth frame rendering
     */
    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        if (isItem) {
            renderItemTexture(graphics);
        } else {
            renderTextureQuad(graphics);
        }
    }

    /**
     * Renders this component using the current layout and rendering context.
     * @param graphics the rendering context used to issue draw commands
     */
    private void renderTextureQuad(GuiGraphics graphics) {
        int x = this.getX();
        int y = this.getY();
        int width = this.getWidth();
        int height = this.getHeight();
        graphics.blit(textureLocation, x, y + offsetY, (float) u, (float) v, width, height, texWidth, texHeight);
    }

    /**
     * Renders this component using the current layout and rendering context.
     * @param graphics the rendering context used to issue draw commands
     */
    private void renderItemTexture(GuiGraphics graphics) {
        int x = this.getX();
        int y = this.getY();
        int width = this.getWidth();
        int height = this.getHeight();
        
        try {
            graphics.blit(InventoryMenu.BLOCK_ATLAS, x, y + offsetY, 0, (float) u, (float) v, width, height, texWidth, texHeight);
        } catch (Exception e) {
            
            graphics.fill(x, y + offsetY, x + width, y + height + offsetY, 0xFFFF00FF);
        }
    }
}
