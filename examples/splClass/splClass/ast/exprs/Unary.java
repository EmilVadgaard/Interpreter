package splClass.ast.exprs;

import splClass.ast.Expr;
import splClass.ast.ExprVisitor;
import splClass.scan.Token;

public class Unary implements Expr {
    public final Token operator;
    public final Expr expr;

    public Unary(Token operator, Expr expr) {
        this.operator = operator;
        this.expr = expr;
    }

    @Override
    public <T> T accept(ExprVisitor<T> v) {
        return v.visit(this);
    }

}
