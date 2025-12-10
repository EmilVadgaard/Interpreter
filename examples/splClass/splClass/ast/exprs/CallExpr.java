package splClass.ast.exprs;

import java.util.List;

import splClass.ast.Expr;
import splClass.ast.ExprVisitor;
import splClass.scan.Token;

public class CallExpr implements Expr {
    public final Token id;
    public final List<Expr> args;

    public CallExpr(Token id, List<Expr> args) {
        this.id = id;
        this.args = args;
    }

    @Override
    public <T> T accept(ExprVisitor<T> v) {
        return v.visit(this);
    }
}
