package splClass.ast.stmts;

import java.util.List;

import splClass.ast.Stmt;
import splClass.ast.StmtVisitor;
import splClass.scan.Token;

public class FuncDeclStmt implements Stmt {
    public final Token id;
    public final List<Token> params;
    public final BlockStmt block;

    public FuncDeclStmt(Token id, List<Token> params, BlockStmt block) {
        this.id = id;
        this.params = params;
        this.block = block;
    }

    @Override
    public <T> T accept(StmtVisitor<T> v) {
        return v.visit(this);
    }

}
