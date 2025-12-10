package splClass.ast.stmts;

import splClass.ast.Expr;
import splClass.ast.Stmt;
import splClass.ast.StmtVisitor;

public class WhileStmt implements Stmt {
    public final Expr conditional;
    public final Stmt body;

    public WhileStmt(Expr conditional, Stmt body) {
        this.conditional = conditional;
        this.body = body;
    }

    @Override
    public <T> T accept(StmtVisitor<T> v) {
        return v.visit(this);
    }

}
