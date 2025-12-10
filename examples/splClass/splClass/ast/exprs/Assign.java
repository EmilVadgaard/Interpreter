package splClass.ast.exprs;

import splClass.ast.Expr;
import splClass.ast.ExprVisitor;
import splClass.scan.Token;

public class Assign implements Expr {
    public final Token ID;
    public final Expr expr;

    public Assign(Token iD, Expr expr) {
        ID = iD;
        this.expr = expr;
    }

    @Override
    public <T> T accept(ExprVisitor<T> v) {
        return v.visit(this);
    }

}
