package dk.sdu.imada.teaching.compiler.fs25.vvpl.ast.expr;

import java.util.List;

import dk.sdu.imada.teaching.compiler.fs25.vvpl.ast.Expr;
import dk.sdu.imada.teaching.compiler.fs25.vvpl.ast.visitors.ExprVisitor;
import dk.sdu.imada.teaching.compiler.fs25.vvpl.scan.Token;

public class CallExpr extends Expr {
    public final Token identifier;
    public final List<Expr> args;
    
    public CallExpr(Token id, List<Expr> args) {
        this.identifier = id;
        this.args = args;
    }

    public <T> T accept(ExprVisitor<T> visitor) {
        return visitor.visit(this);
    }

    
}