package dk.sdu.imada.teaching.compiler.fs25.vvpl.ast.expr;

import dk.sdu.imada.teaching.compiler.fs25.vvpl.ast.Expr;
import dk.sdu.imada.teaching.compiler.fs25.vvpl.ast.visitors.ExprVisitor;
import dk.sdu.imada.teaching.compiler.fs25.vvpl.scan.Token;

public class VariableExpr extends Expr {
    public final Token castType;
    public final Token identifier;


    public VariableExpr(Token value, Token castType) {
        this.castType = castType;
        this.identifier = value;
    }

    
    public <T> T accept(ExprVisitor<T> visitor) {
        return visitor.visit(this);
    }
    
}
