package dk.sdu.imada.teaching.compiler.fs25.vvpl.ast.expr;

import dk.sdu.imada.teaching.compiler.fs25.vvpl.ast.Expr;
import dk.sdu.imada.teaching.compiler.fs25.vvpl.ast.visitors.ExprVisitor;
import dk.sdu.imada.teaching.compiler.fs25.vvpl.scan.Token;

public class UnaryExpr extends Expr {
    public final Expr expr;
    public final Token operator;

    public UnaryExpr(Expr expr, Token operator) {
        this.expr = expr;
        this.operator = operator;
    }

    public <T> T accept(ExprVisitor<T> visitor) {
        return visitor.visit(this);
    }
}