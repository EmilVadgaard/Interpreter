package dk.sdu.imada.teaching.compiler.fs25.vvpl.ast.expr;

import dk.sdu.imada.teaching.compiler.fs25.vvpl.ast.Expr;
import dk.sdu.imada.teaching.compiler.fs25.vvpl.ast.visitors.ExprVisitor;
import dk.sdu.imada.teaching.compiler.fs25.vvpl.scan.Token;

public class Identifier extends Expr {
    public final Token value;


    public Identifier(Token value) {
        this.value = value;
    }

    
    public <T> T accept(ExprVisitor<T> visitor) {
        return visitor.visit(this);
    }
    
}
