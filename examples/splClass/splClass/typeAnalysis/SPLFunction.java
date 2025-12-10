package splClass.typeAnalysis;

import java.util.List;

import splClass.ast.Stmt;
import splClass.scan.Token;

public class SPLFunction {
    public final List<Token> params;
    public final List<Stmt> body;

    public SPLFunction(List<Token> params, List<Stmt> body) {
        this.params = params;
        this.body = body;
    }

}
