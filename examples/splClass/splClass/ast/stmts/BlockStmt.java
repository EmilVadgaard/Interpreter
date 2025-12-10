package splClass.ast.stmts;

import java.util.List;

import splClass.ast.Stmt;
import splClass.ast.StmtVisitor;

public class BlockStmt implements Stmt {
    public final List<Stmt> stmts;

    public BlockStmt(List<Stmt> stmts) {
        this.stmts = stmts;
    }

    @Override
    public <T> T accept(StmtVisitor<T> v) {
        return v.visit(this);
    }

}
