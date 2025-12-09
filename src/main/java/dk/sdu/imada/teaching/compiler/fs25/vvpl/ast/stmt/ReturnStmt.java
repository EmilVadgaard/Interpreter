package dk.sdu.imada.teaching.compiler.fs25.vvpl.ast.stmt;

import dk.sdu.imada.teaching.compiler.fs25.vvpl.ast.Expr;
import dk.sdu.imada.teaching.compiler.fs25.vvpl.ast.Stmt;
import dk.sdu.imada.teaching.compiler.fs25.vvpl.ast.visitors.StmtVisitor;

public class ReturnStmt extends Stmt {
    public final Expr expr;
    public final int line;

    public ReturnStmt(Expr expr, int line) {
        this.expr = expr;
        this.line = line;
    }

    public <T> T accept(StmtVisitor<T> visitor) {
        return visitor.visit(this);
    }
    
}
