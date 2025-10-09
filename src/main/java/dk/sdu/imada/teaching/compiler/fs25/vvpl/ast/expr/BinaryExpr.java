package dk.sdu.imada.teaching.compiler.fs25.vvpl.ast.expr;

import dk.sdu.imada.teaching.compiler.fs25.vvpl.ast.Expr;
import dk.sdu.imada.teaching.compiler.fs25.vvpl.ast.visitors.ExprVisitor;
import dk.sdu.imada.teaching.compiler.fs25.vvpl.scan.Token;

public class BinaryExpr extends Expr {
    public final Expr left;
    public final Token op;
    public final Expr right;

    public BinaryExpr(Expr left, Token op, Expr right) {
        this.left = left;
        this.op = op;
        this.right = right;
    }

    public <T> T accept(ExprVisitor<T> visitor) {
        return visitor.visit(this);
    }

}
