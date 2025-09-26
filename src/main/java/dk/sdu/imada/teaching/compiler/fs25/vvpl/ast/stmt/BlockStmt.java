package dk.sdu.imada.teaching.compiler.fs25.vvpl.ast.stmt;

import java.util.List;

import dk.sdu.imada.teaching.compiler.fs25.vvpl.ast.Stmt;
import dk.sdu.imada.teaching.compiler.fs25.vvpl.ast.visitors.StmtVisitor;

public class BlockStmt extends Stmt {
    public final List<Stmt> list;

    public BlockStmt(List<Stmt> list){
        this.list = list;
    }

    public <T> T accept(StmtVisitor<T> visitor){
        return visitor.visit(this);
    }
}
