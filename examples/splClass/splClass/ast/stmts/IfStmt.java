package splClass.ast.stmts;

import splClass.ast.Expr;
import splClass.ast.Stmt;
import splClass.ast.StmtVisitor;

public class IfStmt implements Stmt {
    public final Expr cond;
    public final Stmt thenBlock;
    public final Stmt elseBlock;

    public IfStmt(Expr cond, Stmt thenBlock, Stmt elseBlock) {
        this.cond = cond;
        this.thenBlock = thenBlock;
        this.elseBlock = elseBlock;
    }

    @Override
    public <T> T accept(StmtVisitor<T> v) {
        return v.visit(this);
    }
}
