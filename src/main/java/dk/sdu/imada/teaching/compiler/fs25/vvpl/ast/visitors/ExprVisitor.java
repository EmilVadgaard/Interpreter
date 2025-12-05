package dk.sdu.imada.teaching.compiler.fs25.vvpl.ast.visitors;

import dk.sdu.imada.teaching.compiler.fs25.vvpl.ast.expr.AssignExpr;
import dk.sdu.imada.teaching.compiler.fs25.vvpl.ast.expr.BinaryExpr;
import dk.sdu.imada.teaching.compiler.fs25.vvpl.ast.expr.CallExpr;
import dk.sdu.imada.teaching.compiler.fs25.vvpl.ast.expr.GroupingExpr;
import dk.sdu.imada.teaching.compiler.fs25.vvpl.ast.expr.VariableExpr;
import dk.sdu.imada.teaching.compiler.fs25.vvpl.ast.expr.UnaryExpr;
import dk.sdu.imada.teaching.compiler.fs25.vvpl.ast.expr.LiteralExpr;

/**
 * @author Victor Gøth Ellefsen, Emil Vadgaard Nielsen
 * @version CompilerConstruction FT 2025
 */

public interface ExprVisitor<T> {

    public T visit(BinaryExpr binary);

    public T visit(UnaryExpr unary);

    public T visit(LiteralExpr literal);

    public T visit(AssignExpr assign);


    public T visit(VariableExpr identifier);

    public T visit(GroupingExpr groupingExpr);

    public T visit(CallExpr callExpr);

}