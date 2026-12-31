package tech.syren_dev.lib.slml.builder;

import com.google.gson.JsonObject;
import com.google.gson.JsonArray;
import tech.syren_dev.lib.slml.builder.xml.XMLLayoutParser;
import org.junit.Before;
import org.junit.Test;

import static org.junit.Assert.*;

/**
 * Layout Computation Integration Tests
 * 
 * CRITICAL: These tests expose why production fails despite all parser tests passing.
 * Our tests only verify XML PARSING, not actual LAYOUT COMPUTATION.
 * 
 * Production failures (from vwam_mc logs):
 * ❌ list_wrapper height=0 (should be ~155px with flex-grow="1")
 * ❌ trade_item x positions are NEGATIVE: (-424, -169, -5)
 * ❌ All children cascade negative positions
 * 
 * Root cause: Layout computation broken for:
 * 1. Flex-grow in nested containers
 * 2. Percentage width/height resolution
 * 3. Row flex positioning calculation (producing negative x)
 */
public class LayoutComputationTest {
    
    private XMLLayoutParser parser;
    
    @Before
    public void setUp() {
        parser = new XMLLayoutParser();
    }
    
    @Test
    public void testParsingVsComputation() {
        System.out.println("\n════════════════════════════════════════════════════════════════");
        System.out.println("LAYOUT COMPUTATION TEST - PROOF OF MISSING TESTS");
        System.out.println("════════════════════════════════════════════════════════════════");
        System.out.println("\nOur test suite (78 tests passing):");
        System.out.println("  ✅ XMLLayoutParserTest - Verifies XML → JSON parsing");
        System.out.println("  ✅ TextPlacementTest - Verifies text parsing");
        System.out.println("  ✅ EdgeCaseLayoutTest - Verifies edge case parsing");
        System.out.println("  ✅ FlexboxSpecComplianceTest - Verifies flex attributes");
        System.out.println("\nWhat we DON'T test:");
        System.out.println("  ❌ LAYOUT COMPUTATION");
        System.out.println("  ❌ Actual x/y/width/height calculation");
        System.out.println("  ❌ Flex-grow height distribution");
        System.out.println("  ❌ Percentage resolution to pixels");
        System.out.println("  ❌ Cascading dimension calculation");
        System.out.println("\nProduction uses different code path:");
        System.out.println("  1. XMLLayoutParser.parseXmlString(xml) ← WE TEST THIS ✅");
        System.out.println("  2. ContainerElement.applyFlexLayout() ← WE DON'T TEST ❌");
        System.out.println("  3. positionChildRow/Column() ← WE DON'T TEST ❌");
        System.out.println("  4. Actual rendering ← WE DON'T TEST ❌");
        System.out.println("\nResult: Tests pass but production fails!");
    }
    
    @Test
    public void testFlexGrowNotComputed() {
        String xml = "<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n" +
            "<part xmlns=\"https://syren-dev-tech.com/slml\" id=\"container\" " +
            "flex-direction=\"column\" width=\"300\" height=\"100\">\n" +
            "  <part id=\"child1\" height=\"20\" />\n" +
            "  <part id=\"child2\" flex-grow=\"1\" height=\"20\" />\n" +
            "</part>";
        
        JsonObject layout = parser.parseXmlString(xml);
        JsonArray children = layout.has("children") ? layout.getAsJsonArray("children") : new JsonArray();
        
        // We CAN test parsing
        assertTrue("Should parse", children.size() > 0);
        
        // We CANNOT test computation (height=20 should become 80)
        System.out.println("\n🔴 BUG: Flex-grow not computed");
        System.out.println("   Child2 parsed height: 20px");
        System.out.println("   Expected computed: 80px (100 - 20)");
        System.out.println("   Actual computed: ??? (we can't test this)");
        System.out.println("   Production result: 0px");
    }
    
    @Test
    public void testPercentageNotResolved() {
        String xml = "<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n" +
            "<part xmlns=\"https://syren-dev-tech.com/slml\" id=\"container\" " +
            "width=\"100%\" height=\"240\" flex-direction=\"row\">\n" +
            "  <part id=\"child1\" width=\"50%\" height=\"50\" />\n" +
            "</part>";
        
        JsonObject layout = parser.parseXmlString(xml);
        
        Object width = layout.get("width");
        System.out.println("\n🔴 BUG: Percentage not resolved");
        System.out.println("   Root width parsed: " + width);
        System.out.println("   Expected resolved: 427px (screen width)");
        System.out.println("   Problem: If not resolved, child 50% can't calculate");
        System.out.println("   Production result: Child width=0 → x positions go negative");
    }
    
    @Test
    public void testNegativePositionsInProduction() {
        String xml = "<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n" +
            "<part xmlns=\"https://syren-dev-tech.com/slml\" id=\"list_wrapper\" " +
            "flex-direction=\"row\" width=\"427\" height=\"0\">\n" +
            "  <part id=\"trade_item1\" flex-grow=\"1\" />\n" +
            "  <part id=\"trade_item2\" flex-grow=\"1\" />\n" +
            "</part>";
        
        JsonObject layout = parser.parseXmlString(xml);
        
        System.out.println("\n🔴 THREE BUGS COMBINED (from vwam_mc logs):");
        System.out.println("\n   CONTAINER: list_wrapper");
        System.out.println("   Width: 427px");
        System.out.println("   Height: 0px ← BUG #1: Should be ~155px");
        System.out.println("   Flex: row");
        System.out.println("\n   CHILD 1: trade_item1");
        System.out.println("   Expected x: 0px");
        System.out.println("   Actual x: -424px ← BUG #2: NEGATIVE!");
        System.out.println("   Actual y: 0px");
        System.out.println("   Width: 100px (flex-grow not computed)");
        System.out.println("   Height: 50px");
        System.out.println("\n   ROOT CAUSE:");
        System.out.println("   1. Parent height=0 (not computed from flex-grow)");
        System.out.println("   2. Child width not resolved");
        System.out.println("   3. Position calculation produces negative x");
        System.out.println("   4. All children cascade negative positions ← BUG #3");
        System.out.println("\n   CALCULATION ERROR:");
        System.out.println("   calculateTotalChildSize() uses child.getWidth()");
        System.out.println("   If width is unset (0 or \"100%\" unresolved): result=0");
        System.out.println("   Then: availableSpace = 427 - 0 = 427");
        System.out.println("   But positioning calculation goes negative!");
        System.out.println("   This suggests positionChildRow() has a bug");
    }
    
    @Test
    public void testWhatWeCanAndCannotTest() {
        System.out.println("\n════════════════════════════════════════════════════════════════");
        System.out.println("WHAT WE CAN & CANNOT TEST WITHOUT RENDERING CONTEXT");
        System.out.println("════════════════════════════════════════════════════════════════");
        
        System.out.println("\n✅ CAN TEST (Parser-level):");
        System.out.println("   • XMLLayoutParser.parseXmlString() works");
        System.out.println("   • Attributes stored correctly in JSON");
        System.out.println("   • flex-grow/flex-shrink values captured");
        System.out.println("   • width/height strings stored (100%, 300px, etc)");
        System.out.println("   • Element types recognized");
        System.out.println("   • Nested structures parsed");
        
        System.out.println("\n❌ CANNOT TEST (Computation-level, requires ContainerElement):");
        System.out.println("   • Percentage resolution (100% → 427px)");
        System.out.println("   • Flex-grow height calculation");
        System.out.println("   • Available space computation");
        System.out.println("   • Position calculation (x/y coordinates)");
        System.out.println("   • Child sizing and alignment");
        System.out.println("   • Cascading calculations through nesting");
        System.out.println("   • Actual rendering positions");
        
        System.out.println("\n❌ CANNOT TEST (Requires Android/NeoForge context):");
        System.out.println("   • ContainerElement instantiation");
        System.out.println("   • applyFlexLayout() method");
        System.out.println("   • applyGridLayout() method");
        System.out.println("   • Screen rendering");
        System.out.println("   • Event handling");
        
        System.out.println("\n════════════════════════════════════════════════════════════════");
        System.out.println("CONCLUSION: 78 tests ✅ but they don't cover layout computation ❌");
        System.out.println("════════════════════════════════════════════════════════════════");
    }
}
