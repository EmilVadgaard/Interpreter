package dk.sdu.imada.teaching.compiler.fs25.vvpl.ast.visitors;

import dk.sdu.imada.teaching.compiler.fs25.vvpl.ast.expr.Assign;
import dk.sdu.imada.teaching.compiler.fs25.vvpl.ast.expr.Binary;
import dk.sdu.imada.teaching.compiler.fs25.vvpl.ast.expr.Identifier;
import dk.sdu.imada.teaching.compiler.fs25.vvpl.ast.expr.Unary;
import dk.sdu.imada.teaching.compiler.fs25.vvpl.ast.expr.Literal;
import dk.sdu.imada.teaching.compiler.fs25.vvpl.ast.expr.Primary;

/**
 * @author Sandra Greiner
 * @version CompilerConstruction FT 2025
 */

public interface ExprVisitor<T> {

    public T visit(Binary binary);

    public T visit(Unary unary);

    public T visit(Literal literal);

    public T visit(Assign assign);

    public T visit(Primary primary);

    public T visit(Identifier identifier);

}