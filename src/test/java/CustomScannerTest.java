import org.junit.jupiter.api.Test;

import java.io.IOException;

/**
 * @author Victor Ellefsen, Emil Vadgaard
 * @version Compiler Construction FT 2025
 */
public class CustomScannerTest {

    @Test
    public void testScans() {
        try {
            TestUtil.runTestFiles("src/test/resources/custom-tests/scan/");
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
