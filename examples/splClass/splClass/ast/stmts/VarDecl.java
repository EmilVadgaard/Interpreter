package splClass.ast.stmts;

import splClass.ast.Expr;
import splClass.ast.Stmt;
import splClass.ast.StmtVisitor;
import splClass.scan.Token;

public class VarDecl implements Stmt {
    public final Token id;
    public final Expr expr;

    public VarDecl(Token id, Expr expr) {
        this.id = id;
        this.expr = expr;
    }

    @Override
    public <T> T accept(StmtVisitor<T> v) {
        return v.visit(this);
    }

}
