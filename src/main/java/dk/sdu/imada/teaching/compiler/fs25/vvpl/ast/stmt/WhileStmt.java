package dk.sdu.imada.teaching.compiler.fs25.vvpl.ast.stmt;

import dk.sdu.imada.teaching.compiler.fs25.vvpl.ast.Expr;
import dk.sdu.imada.teaching.compiler.fs25.vvpl.ast.Stmt;
import dk.sdu.imada.teaching.compiler.fs25.vvpl.ast.visitors.StmtVisitor;

public class WhileStmt extends Stmt {

    public final Expr condition;
    public final Stmt body;

    public WhileStmt(Expr expr, Stmt stmt, int line) {
        super(line);
        this.condition = expr;
        this.body = stmt;
    }

    @Override
    public <T> T accept(StmtVisitor<T> visitor) {
        return visitor.visit(this);
    }
    
}
