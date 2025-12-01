package dk.sdu.imada.teaching.compiler.fs25.vvpl.ast.stmt;

import java.util.List;

import dk.sdu.imada.teaching.compiler.fs25.vvpl.ast.Expr;
import dk.sdu.imada.teaching.compiler.fs25.vvpl.ast.Stmt;
import dk.sdu.imada.teaching.compiler.fs25.vvpl.ast.visitors.StmtVisitor;
import dk.sdu.imada.teaching.compiler.fs25.vvpl.scan.Token;

public class FuncDecl extends Stmt {
    private Token identifier;
    private List<ParamStmt> parameters;
    private BlockStmt body;

    public FuncDecl(Token identifier, List<ParamStmt> parameters, BlockStmt body) {
        this.identifier = identifier;
        this.parameters = parameters;
        this.body = body;
    }
    
    public <T> T accept(StmtVisitor<T> visitor) {
        return visitor.visit(this);
    }
}