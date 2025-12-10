package splClass.ast;

import splClass.ast.exprs.Assign;
import splClass.ast.exprs.Binary;
import splClass.ast.exprs.CallExpr;
import splClass.ast.exprs.Identifier;
import splClass.ast.exprs.Literals;
import splClass.ast.exprs.Logical;
import splClass.ast.exprs.Unary;

public interface ExprVisitor<T> {

    T visit(Assign assign);

    T visit(Logical logical);

    T visit(Binary binary);

    T visit(Unary unary);

    T visit(Literals literals);

    T visit(Identifier identifier);

    T visit(CallExpr callExpr);

}
