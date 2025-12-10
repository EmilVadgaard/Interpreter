package splClass.ast.exprs;

import splClass.ast.Expr;
import splClass.ast.ExprVisitor;
import splClass.scan.Token;

public class Literals implements Expr {
    public final Token token;

    public Literals(Token token) {
        this.token = token;
    }

    @Override
    public <T> T accept(ExprVisitor<T> v) {
        return v.visit(this);
    }
}
