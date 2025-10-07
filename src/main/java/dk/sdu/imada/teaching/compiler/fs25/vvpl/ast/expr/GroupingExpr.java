package dk.sdu.imada.teaching.compiler.fs25.vvpl.ast.expr;

import dk.sdu.imada.teaching.compiler.fs25.vvpl.ast.Expr;
import dk.sdu.imada.teaching.compiler.fs25.vvpl.ast.visitors.ExprVisitor;
import dk.sdu.imada.teaching.compiler.fs25.vvpl.scan.Token;

public class GroupingExpr extends Expr {
    public final Token castType;
    public final Expr innerExpr;

    
    public GroupingExpr(Token castType, Expr innerExpr) {
        this.castType = castType;
        this.innerExpr = innerExpr;
    }

    public <T> T accept(ExprVisitor<T> visitor) {
        return visitor.visit(this);
    }
    
}
