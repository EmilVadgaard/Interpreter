import org.junit.jupiter.api.Test;

import java.io.IOException;

/**
 * @author Victor Ellefsen, Emil Vadgaard
 * @version Compiler Construction FT 2025
 */
public class CustomAnalysisTest {

    @Test
    public void testAnalyses() {
        try {
            TestUtil.runTestFiles("src/test/resources/custom-tests/scope-analysis/");
            TestUtil.runTestFiles("src/test/resources/custom-tests/type-analysis/");
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
