package splClass.ast.exprs;

import splClass.ast.Expr;
import splClass.ast.ExprVisitor;
import splClass.scan.Token;

public class Logical implements Expr {
    public final Expr left;
    public final Token operator;
    public final Expr right;

    public Logical(Expr left, Token operator, Expr right) {
        this.left = left;
        this.operator = operator;
        this.right = right;
    }

    @Override
    public <T> T accept(ExprVisitor<T> v) {
        return v.visit(this);
    }
}
