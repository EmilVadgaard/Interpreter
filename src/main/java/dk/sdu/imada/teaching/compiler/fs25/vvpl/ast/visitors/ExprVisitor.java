package dk.sdu.imada.teaching.compiler.fs25.vvpl.ast.visitors;

import dk.sdu.imada.teaching.compiler.fs25.vvpl.ast.expr.Assign;
import dk.sdu.imada.teaching.compiler.fs25.vvpl.ast.expr.Binary;
import dk.sdu.imada.teaching.compiler.fs25.vvpl.ast.expr.GroupingExpr;
import dk.sdu.imada.teaching.compiler.fs25.vvpl.ast.expr.Identifier;
import dk.sdu.imada.teaching.compiler.fs25.vvpl.ast.expr.Unary;
import dk.sdu.imada.teaching.compiler.fs25.vvpl.ast.expr.Literal;

/**
 * @author Sandra Greiner
 * @version CompilerConstruction FT 2025
 */

public interface ExprVisitor<T> {

    public T visit(Binary binary);

    public T visit(Unary unary);

    public T visit(Literal literal);

    public T visit(Assign assign);


    public T visit(Identifier identifier);

    public T visit(GroupingExpr groupingExpr);

}