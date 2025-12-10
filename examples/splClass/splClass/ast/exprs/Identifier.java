package splClass.ast.exprs;

import splClass.ast.Expr;
import splClass.ast.ExprVisitor;
import splClass.scan.Token;

public class Identifier implements Expr {
    public final Token id;

    public Identifier(Token id) {
        this.id = id;
    }

    @Override
    public <T> T accept(ExprVisitor<T> e) {
        return e.visit(this);
    }

}
