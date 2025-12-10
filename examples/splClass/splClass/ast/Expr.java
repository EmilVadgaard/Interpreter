package splClass.ast;

public interface Expr {
    public <T> T accept(ExprVisitor<T> e);
}
