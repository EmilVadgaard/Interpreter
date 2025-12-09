package dk.sdu.imada.teaching.compiler.fs25.vvpl;

import java.util.List;

import dk.sdu.imada.teaching.compiler.fs25.vvpl.analysis.functions.FunctionVisitor;
import dk.sdu.imada.teaching.compiler.fs25.vvpl.analysis.scope.ScopeAnalyser;
import dk.sdu.imada.teaching.compiler.fs25.vvpl.analysis.type.TypeAnalyser;
import dk.sdu.imada.teaching.compiler.fs25.vvpl.ast.Stmt;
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

        FunctionVisitor functionScanner = new FunctionVisitor(program);

        ScopeAnalyser scopeAnalyser = new ScopeAnalyser(program, functionScanner.getExistTable(), functionScanner.getArgumentsTable()); // Bør få noget fra function visitor
        TypeAnalyser typeAnalyser = new TypeAnalyser(program, functionScanner.getArgumentsTable()); //Bør få noget fra function visitor
        return null;
        } catch (Exception e) {
            //Do stuff
            System.err.println();
            return null;
        }

    }


}
