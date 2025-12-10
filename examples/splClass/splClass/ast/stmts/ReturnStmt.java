package splClass.ast.stmts;

import splClass.ast.Expr;
import splClass.ast.Stmt;
import splClass.ast.StmtVisitor;

public class ReturnStmt implements Stmt {
    public final Expr expr;

    public ReturnStmt(Expr expr) {
        this.expr = expr;
    }

    @Override
    public <T> T accept(StmtVisitor<T> v) {
        return v.visit(this);
    }
}
