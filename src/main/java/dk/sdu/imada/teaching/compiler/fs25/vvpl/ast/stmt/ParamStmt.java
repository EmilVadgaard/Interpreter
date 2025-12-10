package dk.sdu.imada.teaching.compiler.fs25.vvpl.ast.stmt;

import dk.sdu.imada.teaching.compiler.fs25.vvpl.ast.Stmt;
import dk.sdu.imada.teaching.compiler.fs25.vvpl.ast.visitors.StmtVisitor;
import dk.sdu.imada.teaching.compiler.fs25.vvpl.scan.Token;

public class ParamStmt extends Stmt {
    public final Token identifier;
    public final Token type;

    public ParamStmt(Token identifier, Token type, int line) {
        super(line);
        this.identifier = identifier;
        this.type = type;
    }
    
    public <T> T accept(StmtVisitor<T> visitor) {
        return visitor.visit(this);
    }
}