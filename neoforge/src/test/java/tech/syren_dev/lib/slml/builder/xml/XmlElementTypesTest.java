package tech.syren_dev.lib.slml.builder.xml;

import org.junit.Test;
import static org.junit.Assert.*;

/** Verify SLML normalization and substitution, not raw DOM attribute round trips. */
public class XmlElementTypesTest {
    private final XMLLayoutParser parser = new XMLLayoutParser();

    @Test
    public void testTextElementBasic() {
        var elem = parser.parseXmlString("<text id='label1' text='Hello World'></text>");
        assertEquals("label1", elem.get("id").getAsString());
        assertEquals("Hello World", elem.get("text").getAsString());
    }

    @Test
    public void testTextElementContent() {
        var elem = parser.parseXmlString("<text id='label2'>Content Text</text>");
        assertEquals("label2", elem.get("id").getAsString());
        assertEquals("Content Text", elem.get("text").getAsString());
    }

    @Test
    public void testTextElementPlaceholder() {
        parser.setPlaceholder("message", "Hello");
        var elem = parser.parseXmlString("<text text='{{message}}'></text>");
        assertEquals("Hello", elem.get("text").getAsString());
    }

    @Test
    public void testTextElementFlex() {
        var elem = parser.parseXmlString("<text text='Growing' flex-grow='1'></text>");
        assertEquals("1", elem.get("flexGrow").getAsString());
    }

    @Test
    public void testTextElementDimensions() {
        var elem = parser.parseXmlString("<text text='Sized' width='100' height='20'></text>");
        assertEquals("100", elem.get("width").getAsString());
        assertEquals("20", elem.get("height").getAsString());
    }

    // =========================================================================
    // BUTTON ELEMENT TESTS
    // =========================================================================

    @Test
    public void testButtonElementBasic() {
        var elem = parser.parseXmlString("<button id='btn1' label='Click Me'></button>");
        assertEquals("btn1", elem.get("id").getAsString());
        assertEquals("Click Me", elem.get("label").getAsString());
    }

    @Test
    public void testButtonElementVanilla() {
        var elem = parser.parseXmlString("<button label='Styled' vanilla='true'></button>");
        assertEquals("true", elem.get("vanilla").getAsString());
    }

    @Test
    public void testButtonElementDisabled() {
        var elem = parser.parseXmlString("<button label='Disabled' disabled='true'></button>");
        assertEquals("true", elem.get("disabled").getAsString());
    }

    @Test
    public void testButtonElementPlaceholder() {
        parser.setPlaceholder("buttonText", "OK");
        var elem = parser.parseXmlString("<button label='{{buttonText}}'></button>");
        assertEquals("OK", elem.get("label").getAsString());
    }

    // =========================================================================
    // ITEM ELEMENT TESTS
    // =========================================================================

    @Test
    public void testItemElementBasic() {
        var elem = parser.parseXmlString("<item id='item1' item='minecraft:diamond'></item>");
        assertEquals("item1", elem.get("id").getAsString());
        assertEquals("minecraft:diamond", elem.get("item").getAsString());
    }

    @Test
    public void testItemElementShowCount() {
        var elem = parser.parseXmlString("<item item='minecraft:apple' showCount='true'></item>");
        assertEquals("true", elem.get("showcount").getAsString());
    }

    @Test
    public void testItemElementCount() {
        var elem = parser.parseXmlString("<item item='minecraft:dirt' count='64'></item>");
        assertEquals("64", elem.get("count").getAsString());
    }

    @Test
    public void testItemElementPlaceholder() {
        parser.setPlaceholder("selectedItem", "minecraft:apple");
        var elem = parser.parseXmlString("<item item='{{selectedItem}}'></item>");
        assertEquals("minecraft:apple", elem.get("item").getAsString());
    }

    // =========================================================================
    // CONTAINER/PART ELEMENT TESTS
    // =========================================================================

    @Test
    public void testContainerElementBasicFlex() {
        var elem = parser.parseXmlString("<part id='container' display='flex' flex-direction='row'></part>");
        assertEquals("container", elem.get("id").getAsString());
        assertEquals("flex", elem.get("display").getAsString());
        assertEquals("row", elem.getAsJsonObject("flexLayout").get("direction").getAsString());
    }

    @Test
    public void testContainerElementGrid() {
        var elem = parser.parseXmlString("<part display='grid' grid-template-columns='1fr 1fr'></part>");
        assertTrue(elem.has("gridLayout"));
        assertEquals("1fr 1fr", elem.getAsJsonObject("gridLayout").get("templateColumns").getAsString());
    }

    @Test
    public void testContainerElementPadding() {
        var elem = parser.parseXmlString("<part id='padded' padding='10 20'></part>");
        assertEquals("10 20", elem.get("padding").getAsString());
    }

    @Test
    public void testContainerElementGap() {
        var elem = parser.parseXmlString("<part id='gapped' gap='10'></part>");
        assertEquals("10", elem.getAsJsonObject("flexLayout").get("gap").getAsString());
    }

    // =========================================================================
    // TEXTURE ELEMENT TESTS
    // =========================================================================

    @Test
    public void testTextureElementBasic() {
        var elem = parser.parseXmlString("<texture id='tex1' texture='namespace:textures/my_texture'></texture>");
        assertEquals("tex1", elem.get("id").getAsString());
        assertEquals("namespace:textures/my_texture", elem.get("texture").getAsString());
    }

    @Test
    public void testTextureElementScale() {
        var elem = parser.parseXmlString("<texture texture='minecraft:textures/block/stone' scale='2.0'></texture>");
        assertEquals("2.0", elem.get("scale").getAsString());
    }

    @Test
    public void testTextureElementUV() {
        var elem = parser.parseXmlString("<texture texture='test:tex' u='0' v='0' width='16' height='16'></texture>");
        assertEquals("0", elem.get("u").getAsString());
        assertEquals("0", elem.get("v").getAsString());
        assertEquals("16", elem.get("width").getAsString());
        assertEquals("16", elem.get("height").getAsString());
    }

    @Test
    public void testTextureElementItemAtlas() {
        var elem = parser.parseXmlString("<texture texture='minecraft:textures/atlas/blocks' fromItemAtlas='true'></texture>");
        assertEquals("true", elem.get("fromitematlas").getAsString());
    }

    // =========================================================================
    // INPUT ELEMENT TESTS
    // =========================================================================

    @Test
    public void testTextInputBasic() {
        var elem = parser.parseXmlString("<input-text id='input1' placeholder='Enter text'></input-text>");
        assertEquals("input1", elem.get("id").getAsString());
        assertEquals("Enter text", elem.get("placeholder").getAsString());
    }

    @Test
    public void testTextInputMaxLength() {
        var elem = parser.parseXmlString("<input-text placeholder='Max 10' maxLength='10'></input-text>");
        assertEquals("10", elem.get("maxlength").getAsString());
    }

    @Test
    public void testNumericInputRange() {
        var elem = parser.parseXmlString("<input-numeric id='num1' minValue='0' maxValue='100' allowNegative='false'></input-numeric>");
        assertEquals("0", elem.get("minvalue").getAsString());
        assertEquals("100", elem.get("maxvalue").getAsString());
        assertEquals("false", elem.get("allownegative").getAsString());
    }

    @Test
    public void testCheckboxBasic() {
        var elem = parser.parseXmlString("<input-checkbox id='check1' label='Option'></input-checkbox>");
        assertEquals("check1", elem.get("id").getAsString());
        assertEquals("Option", elem.get("label").getAsString());
    }

    @Test
    public void testCheckboxChecked() {
        var elem = parser.parseXmlString("<input-checkbox label='Checked' checked='true'></input-checkbox>");
        assertEquals("true", elem.get("checked").getAsString());
    }
}
