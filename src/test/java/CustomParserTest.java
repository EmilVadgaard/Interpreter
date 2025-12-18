import org.junit.jupiter.api.Test;

import java.io.IOException;

/**
 * @author Victor Ellefsen, Emil Vadgaard
 * @version Compiler Construction FT 2025
 */
public class CustomParserTest {

    @Test
    public void testParses() {
        try {
            TestUtil.runTestFiles("src/test/resources/custom-tests/parse/");
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
