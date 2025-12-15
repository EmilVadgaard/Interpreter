package dk.sdu.imada.teaching.compiler.fs25.vvpl;

import java.util.List;

import dk.sdu.imada.teaching.compiler.fs25.vvpl.analysis.functions.FunctionVisitor;
import dk.sdu.imada.teaching.compiler.fs25.vvpl.analysis.scope.ScopeAnalyser;
import dk.sdu.imada.teaching.compiler.fs25.vvpl.analysis.type.TypeAnalyser;
import dk.sdu.imada.teaching.compiler.fs25.vvpl.ast.Stmt;
import dk.sdu.imada.teaching.compiler.fs25.vvpl.interpret.Interpreter;
import dk.sdu.imada.teaching.compiler.fs25.vvpl.parse.Parser;
import dk.sdu.imada.teaching.compiler.fs25.vvpl.scan.Scanner;
import dk.sdu.imada.teaching.compiler.fs25.vvpl.scan.Token;

public class VVPLController {
    public List<String> execute(String source) {
        try {
            Scanner scanner = new Scanner(source);
            List<Token> tokens = scanner.scanTokens();

            Parser parser = new Parser(tokens);
            List<Stmt> program = parser.parse();

            List<String> output;

            FunctionVisitor functionScanner = new FunctionVisitor(program);
            functionScanner.visitFunctions();

            ScopeAnalyser scopeAnalyser = new ScopeAnalyser(program, functionScanner.getExistTable(),
                    functionScanner.getArgumentsTable());
            output = scopeAnalyser.analyse();
            if (!output.isEmpty())
                return output;

            TypeAnalyser typeAnalyser = new TypeAnalyser(program, functionScanner.getTypeTable(), functionScanner.getArgumentsTable());
            output = typeAnalyser.analyse();
            if (!output.isEmpty())
                return output;

            Interpreter interpreter = new Interpreter(program, functionScanner.getFunctionBodyTable());
            output = interpreter.interpret();
            for (String s : output) {
                System.out.println(s);
            }
           
            return output;
        } catch (VVPLException e) {
            // Do stuff
            return e.getErrors();
        }

    }

}
