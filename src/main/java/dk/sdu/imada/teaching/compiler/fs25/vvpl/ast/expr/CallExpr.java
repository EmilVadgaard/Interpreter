package dk.sdu.imada.teaching.compiler.fs25.vvpl.ast.expr;

import java.util.List;

import dk.sdu.imada.teaching.compiler.fs25.vvpl.ast.Expr;
import dk.sdu.imada.teaching.compiler.fs25.vvpl.ast.visitors.ExprVisitor;

public class CallExpr extends Expr {
    public final Expr identifier;
    public final List<Expr> args;
    public final int line;
    
    public CallExpr(Expr id, List<Expr> args, int line) {
        this.identifier = id;
        this.args = args;
        this.line = line;
    }

    public <T> T accept(ExprVisitor<T> visitor) {
        return visitor.visit(this);
    }

    
}