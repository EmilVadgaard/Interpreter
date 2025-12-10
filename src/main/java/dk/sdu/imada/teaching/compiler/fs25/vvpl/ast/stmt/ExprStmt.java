package dk.sdu.imada.teaching.compiler.fs25.vvpl.ast.stmt;

import dk.sdu.imada.teaching.compiler.fs25.vvpl.ast.Expr;
import dk.sdu.imada.teaching.compiler.fs25.vvpl.ast.Stmt;
import dk.sdu.imada.teaching.compiler.fs25.vvpl.ast.visitors.StmtVisitor;

public class ExprStmt extends Stmt {
    public final Expr expr;

    public ExprStmt(Expr expr, int line) {
        super(line);
        this.expr = expr;
    }

    public <T> T accept(StmtVisitor<T> visitor) {
        return visitor.visit(this);
    }

}
