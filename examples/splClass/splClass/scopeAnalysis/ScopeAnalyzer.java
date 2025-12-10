package splClass.scopeAnalysis;

import java.util.LinkedList;
import java.util.List;

import splClass.ErrorTypeStrings;
import splClass.ast.Expr;
import splClass.ast.ExprVisitor;
import splClass.ast.Stmt;
import splClass.ast.StmtVisitor;
import splClass.ast.exprs.Assign;
import splClass.ast.exprs.Binary;
import splClass.ast.exprs.Identifier;
import splClass.ast.exprs.Literals;
import splClass.ast.exprs.Logical;
import splClass.ast.exprs.Unary;
import splClass.ast.stmts.BlockStmt;
import splClass.ast.stmts.ExprStmt;
import splClass.ast.stmts.IfStmt;
import splClass.ast.stmts.PrintStmt;
import splClass.ast.stmts.VarDecl;
import splClass.ast.stmts.WhileStmt;
import splClass.exec.SymbolTable;

public class ScopeAnalyzer implements ExprVisitor<Void>, StmtVisitor<Void> {

    private SymbolTable currentEnviroment = new SymbolTable();
    private List<String> scopeErrors = new LinkedList<>();
    private List<Stmt> program;

    private boolean isReturnSeen = false;

    public ScopeAnalyzer(List<Stmt> program) {
        this.program = program;
    }

    public List<String> analyse() {
        for (Stmt stmt : program) {
            analyse(stmt);
        }

        return this.scopeErrors;
    }

    private void analyse(Stmt stmt) {
        stmt.accept(this);
    }

    private void analyse(Expr expr) {
        expr.accept(this);
    }

    @Override
    public Void visit(ExprStmt exprStmt) {
        analyse(exprStmt.expr);
        return null;
    }

    @Override
    public Void visit(WhileStmt whileStmt) {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'visit'");
    }

    @Override
    public Void visit(IfStmt ifStmt) {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'visit'");
    }

    @Override
    public Void visit(PrintStmt printStmt) {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'visit'");
    }

    @Override
    public Void visit(BlockStmt blockStmt) {
        SymbolTable oldTable = currentEnviroment;
        currentEnviroment = new SymbolTable(currentEnviroment);
        isReturnSeen = false;
        for (Stmt stmt : blockStmt.stmts) {
            analyse(stmt);
        }

        currentEnviroment = oldTable;

        return null;
    }

    @Override
    public Void visit(VarDecl varDecl) {
        try {
            currentEnviroment.put(varDecl.id.lexeme, varDecl.id);
        } catch (SymbolTableException e) {
            scopeErrors.add(ErrorTypeStrings.SCOPE_ERROR_MSG + ", line " + varDecl.id.line
                    + ": variable [insert name here] already exist in scope.");
        }
        if (varDecl.expr != null) {
            analyse(varDecl.expr);
        }

        return null;
    }

    @Override
    public Void visit(Assign assign) {
        if (!currentEnviroment.contains(assign.ID.lexeme)) {
            scopeErrors.add(ErrorTypeStrings.SCOPE_ERROR_MSG + ", line " + assign.ID.line
                    + ": variable [insert name here] does not exist in scope or any parent scopes.");
        }

        analyse(assign.expr);

        return null;
    }

    @Override
    public Void visit(Logical logical) {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'visit'");
    }

    @Override
    public Void visit(Binary binary) {
        analyse(binary.left);
        analyse(binary.right);
        return null;
    }

    @Override
    public Void visit(Unary unary) {
        analyse(unary.expr);
        return null;
    }

    @Override
    public Void visit(Literals literals) {
        return null;
    }

    @Override
    public Void visit(Identifier identifier) {
        if (!currentEnviroment.contains(identifier.id.lexeme)) {
            scopeErrors.add(ErrorTypeStrings.SCOPE_ERROR_MSG + ", line " + identifier.id.line
                    + ": variable [insert name here] does not exist in scope or any parent scopes.");
        }
        return null;
    }

}
