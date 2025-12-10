package dk.sdu.imada.teaching.compiler.fs25.vvpl.ast.stmt;

import java.util.List;

import dk.sdu.imada.teaching.compiler.fs25.vvpl.ast.Expr;
import dk.sdu.imada.teaching.compiler.fs25.vvpl.ast.Stmt;
import dk.sdu.imada.teaching.compiler.fs25.vvpl.ast.visitors.StmtVisitor;
import dk.sdu.imada.teaching.compiler.fs25.vvpl.scan.Token;

public class FuncDecl extends Stmt {
    public final Token identifier;
    public final List<Stmt> parameters;
    public final Token type;
    public final Stmt body;

    public FuncDecl(Token identifier, List<Stmt> parameters, Token type, Stmt body, int line) {
        super(line);
        this.identifier = identifier;
        this.parameters = parameters;
        this.type = type;
        this.body = body;
    }
    
    public <T> T accept(StmtVisitor<T> visitor) {
        return visitor.visit(this);
    }
}