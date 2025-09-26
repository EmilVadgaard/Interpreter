package dk.sdu.imada.teaching.compiler.fs25.vvpl.ast.expr;

import dk.sdu.imada.teaching.compiler.fs25.vvpl.ast.Expr;
import dk.sdu.imada.teaching.compiler.fs25.vvpl.ast.Stmt;
import dk.sdu.imada.teaching.compiler.fs25.vvpl.ast.visitors.ExprVisitor;
import dk.sdu.imada.teaching.compiler.fs25.vvpl.ast.visitors.StmtVisitor;
import dk.sdu.imada.teaching.compiler.fs25.vvpl.scan.Token;

public class VarDecl extends Expr {
    public final Token ID;
    public final Token type;
    public final Expr expr;
    
    public VarDecl(Token iD, Token type, Expr expr) {
        ID = iD;
        this.type = type;
        this.expr = expr;
    }

    public <T> T accept(ExprVisitor<T> visitor) {
        return visitor.visit(this);
    }
    
}
