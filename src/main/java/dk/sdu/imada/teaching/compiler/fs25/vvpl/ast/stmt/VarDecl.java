package dk.sdu.imada.teaching.compiler.fs25.vvpl.ast.stmt;

import dk.sdu.imada.teaching.compiler.fs25.vvpl.ast.Expr;
import dk.sdu.imada.teaching.compiler.fs25.vvpl.ast.Stmt;
import dk.sdu.imada.teaching.compiler.fs25.vvpl.ast.visitors.StmtVisitor;
import dk.sdu.imada.teaching.compiler.fs25.vvpl.scan.Token;

public class VarDecl extends Stmt {
    public final Token identifier;
    public final Token type;
    public final Expr initializer;
    
    public VarDecl(Token iD, Token type, Expr expr, int line) {
        super(line);
        identifier = iD;
        this.type = type;
        this.initializer = expr;
    }

    @Override
    public <T> T accept(StmtVisitor<T> visitor) {
        return visitor.visit(this);
    }
    
}
