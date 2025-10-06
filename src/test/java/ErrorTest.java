import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.List;

import dk.sdu.imada.teaching.compiler.fs25.vvpl.ast.Stmt;
import dk.sdu.imada.teaching.compiler.fs25.vvpl.ast.visitors.ASTPrinter;
import dk.sdu.imada.teaching.compiler.fs25.vvpl.parse.Parser;
import dk.sdu.imada.teaching.compiler.fs25.vvpl.scan.Scanner;
import dk.sdu.imada.teaching.compiler.fs25.vvpl.scan.Token;

public class ErrorTest {
    private static String file = "src/test/resources/input.in";
    private static String inputString;
    public static void main(String[] args) {
        try {
            inputString = new String(Files.readAllBytes(Paths.get(file)));
        } catch (Exception e) {
            e.printStackTrace();
        }

        Scanner scanner = new Scanner(inputString);
        List<Token> tokens = scanner.scanTokens();
        
        Parser parser = new Parser(tokens);
        List<Stmt> statements = parser.parse();

        StringBuilder builder = new StringBuilder();
        ASTPrinter printer = new ASTPrinter();
        for (Stmt stmt : statements) {
            builder.append(printer.print(stmt));
        }
        System.out.println(builder.toString());
        
    }
}
