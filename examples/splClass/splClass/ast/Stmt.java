package splClass.ast;

public interface Stmt {
    public <T> T accept(StmtVisitor<T> v);
}
