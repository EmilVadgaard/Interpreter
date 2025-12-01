package dk.sdu.imada.teaching.compiler.fs25.vvpl.ast.visitors;

import dk.sdu.imada.teaching.compiler.fs25.vvpl.ast.stmt.BlockStmt;
import dk.sdu.imada.teaching.compiler.fs25.vvpl.ast.stmt.ReturnStmt;
import dk.sdu.imada.teaching.compiler.fs25.vvpl.ast.stmt.VarDecl;
import dk.sdu.imada.teaching.compiler.fs25.vvpl.ast.stmt.IfStmt;
import dk.sdu.imada.teaching.compiler.fs25.vvpl.ast.stmt.ParamStmt;
import dk.sdu.imada.teaching.compiler.fs25.vvpl.ast.stmt.PrintStmt;
import dk.sdu.imada.teaching.compiler.fs25.vvpl.ast.stmt.WhileStmt;
import dk.sdu.imada.teaching.compiler.fs25.vvpl.ast.stmt.ExprStmt;
import dk.sdu.imada.teaching.compiler.fs25.vvpl.ast.stmt.FuncDecl;

/**
 * @author Victor Gøth Ellefsen, Emil Vadgaard Nielsen
 * @version CompilerConstruction FT 2025
 */

public interface StmtVisitor<T> {
    public T visit(BlockStmt blockStmt);

    public T visit(ReturnStmt returnStmt);

    public T visit(IfStmt ifStmt);

    public T visit(PrintStmt printStmt);

    public T visit(WhileStmt whileStmt);

    public T visit(ExprStmt exprStmt);

    public T visit(VarDecl varDecl);

    public T visit(FuncDecl funcDecl);

    public T visit(ParamStmt paramStmt);

}