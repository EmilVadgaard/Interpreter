package splClass.ast.stmts;

import splClass.ast.Expr;
import splClass.ast.Stmt;
import splClass.ast.StmtVisitor;

public class PrintStmt implements Stmt {
    public final Expr expr;

    public PrintStmt(Expr expr) {
        this.expr = expr;
    }

    @Override
    public <T> T accept(StmtVisitor<T> v) {
        return v.visit(this);
    }

}
