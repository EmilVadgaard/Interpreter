package splClass.ast;

import splClass.ast.stmts.BlockStmt;
import splClass.ast.stmts.ExprStmt;
import splClass.ast.stmts.FuncDeclStmt;
import splClass.ast.stmts.IfStmt;
import splClass.ast.stmts.PrintStmt;
import splClass.ast.stmts.ReturnStmt;
import splClass.ast.stmts.VarDecl;
import splClass.ast.stmts.WhileStmt;

public interface StmtVisitor<T> {

    T visit(ExprStmt exprStmt);

    T visit(WhileStmt whileStmt);

    T visit(IfStmt ifStmt);

    T visit(PrintStmt printStmt);

    T visit(BlockStmt blockStmt);

    T visit(VarDecl varDecl);

    T visit(ReturnStmt returnStmt);

    T visit(FuncDeclStmt funcDeclStmt);
}
