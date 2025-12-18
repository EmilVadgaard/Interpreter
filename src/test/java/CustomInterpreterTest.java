import org.junit.jupiter.api.Test;

import java.io.IOException;

/**
 * @author Victor Ellefsen, Emil Vadgaard
 * @version Compiler Construction FT 2025
 */
public class CustomInterpreterTest {

    @Test
    public void testInterpretations() {
        try {
            TestUtil.runTestFiles("src/test/resources/custom-tests/interpret/");
            TestUtil.runTestFiles("src/test/resources/custom-tests/interpret/errors/");
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
