package dk.sdu.imada.teaching.compiler.fs25.vvpl.ast.expr;

import dk.sdu.imada.teaching.compiler.fs25.vvpl.ast.Expr;
import dk.sdu.imada.teaching.compiler.fs25.vvpl.ast.visitors.ExprVisitor;
import dk.sdu.imada.teaching.compiler.fs25.vvpl.scan.Token;

public class Primary extends Expr {
    public final Token type;
    public final Expr value;

    public Primary(Token castTo, Expr value) {
        this.type = castTo;
        this.value = value;
    }

    public <T> T accept(ExprVisitor<T> visitor) {
        return visitor.visit(this);
    }
}
