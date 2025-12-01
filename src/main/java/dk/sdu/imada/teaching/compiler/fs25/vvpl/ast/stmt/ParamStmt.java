package dk.sdu.imada.teaching.compiler.fs25.vvpl.ast.stmt;

import dk.sdu.imada.teaching.compiler.fs25.vvpl.ast.Stmt;
import dk.sdu.imada.teaching.compiler.fs25.vvpl.ast.visitors.StmtVisitor;
import dk.sdu.imada.teaching.compiler.fs25.vvpl.scan.Token;

public class ParamStmt extends Stmt {
    private Token identifier;
    private Token type;

    public ParamStmt(Token identifier, Token type) {
        this.identifier = identifier;
        this.type = type;
    }
    
    public <T> T accept(StmtVisitor<T> visitor) {
        return visitor.visit(this);
    }
}