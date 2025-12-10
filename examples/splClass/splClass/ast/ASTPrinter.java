package splClass.ast;

import splClass.ast.exprs.Assign;
import splClass.ast.exprs.Binary;
import splClass.ast.exprs.Literals;
import splClass.ast.exprs.Logical;
import splClass.ast.exprs.Unary;
import splClass.ast.stmts.BlockStmt;
import splClass.ast.stmts.ExprStmt;
import splClass.ast.stmts.IfStmt;
import splClass.ast.stmts.PrintStmt;
import splClass.ast.stmts.WhileStmt;

public class ASTPrinter implements ExprVisitor<Void>, StmtVisitor<Void> {

    private int indent = 0;

    @Override
    public Void visit(ExprStmt exprStmt) {
        exprStmt.expr.accept(this);

        return null;
    }

    @Override
    public Void visit(WhileStmt whileStmt) {
        whileStmt.conditional.accept(this);
        whileStmt.body.accept(this);

        return null;
    }

    @Override
    public Void visit(IfStmt ifStmt) {
        ifStmt.cond.accept(this);
        ifStmt.thenBlock.accept(this);
        ifStmt.elseBlock.accept(this);
        return null;
    }

    @Override
    public Void visit(PrintStmt printStmt) {
        printStmt.expr.accept(this);

        return null;
    }

    @Override
    public Void visit(BlockStmt blockStmt) {
        for (Stmt stmt : blockStmt.stmts) {
            stmt.accept(this);
        }
        return null;
    }

    @Override
    public Void visit(Assign assign) {
        assign.expr.accept(this);

        return null;
    }

    @Override
    public Void visit(Logical logical) {
        logical.left.accept(this);
        logical.right.accept(this);

        return null;
    }

    @Override
    public Void visit(Binary binary) {
        indent++;
        binary.left.accept(this);
        indent--;

        System.out.println(" ".repeat(indent) + binary.operator.lexeme);

        indent++;
        binary.right.accept(this);
        indent--;

        return null;
    }

    @Override
    public Void visit(Unary unary) {
        System.out.println(" ".repeat(indent) + unary.operator.lexeme);
        indent++;
        unary.expr.accept(this);
        indent--;

        return null;
    }

    @Override
    public Void visit(Literals literals) {
        System.out.println(" ".repeat(indent) + literals.token.lexeme);

        return null;
    }

}
