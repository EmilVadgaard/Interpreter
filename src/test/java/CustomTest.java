import org.junit.jupiter.api.Test;

import java.io.IOException;

/**
 * @author Victor Ellefsen, Emil Vadgaard
 * @version Compiler Construction FT 2025
 */
public class CustomTest {

    @Test
    public void testInterpretations() {
        try {
            TestUtil.runTestFiles("src/test/resources/custom-tests/interpret/");
            TestUtil.runTestFiles("src/test/resources/custom-tests/interpret/errors/");
            TestUtil.runTestFiles("src/test/resources/custom-tests/scope-analysis/");
            TestUtil.runTestFiles("src/test/resources/custom-tests/type-analysis/");
            TestUtil.runTestFiles("src/test/resources/custom-tests/parse/");
            TestUtil.runTestFiles("src/test/resources/custom-tests/scan/");
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
