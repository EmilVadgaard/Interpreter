package splClass.typeAnalysisPrep;

import java.util.LinkedList;
import java.util.List;

import splClass.ast.ExprVisitor;
import splClass.ast.Stmt;
import splClass.ast.StmtVisitor;
import splClass.ast.exprs.Assign;
import splClass.ast.exprs.Binary;
import splClass.ast.exprs.CallExpr;
import splClass.ast.exprs.Identifier;
import splClass.ast.exprs.Literals;
import splClass.ast.exprs.Logical;
import splClass.ast.exprs.Unary;
import splClass.ast.stmts.BlockStmt;
import splClass.ast.stmts.ExprStmt;
import splClass.ast.stmts.FuncDeclStmt;
import splClass.ast.stmts.IfStmt;
import splClass.ast.stmts.PrintStmt;
import splClass.ast.stmts.ReturnStmt;
import splClass.ast.stmts.VarDecl;
import splClass.ast.stmts.WhileStmt;
import splClass.scan.Token;

public class TypeAnalyser implements ExprVisitor<Types>, StmtVisitor<Void> {

    private SymbolTable<Types> currentEnviroment = new SymbolTable<>();
    private List<String> typeErrors = new LinkedList<>();
    private SymbolTable<FuncDeclStmt> functionsTable = new SymbolTable<>(); // todo make func class to use as generic

    private List<Stmt> program;

    public TypeAnalyser(List<Stmt> program) {
        this.program = program;
    }

    public void analyse() {

        for (Stmt stmt : program) {
            stmt.accept(this);
        }

    }

    private void error(Token token, String reason) {

    }

    @Override
    public Void visit(ExprStmt exprStmt) {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'visit'");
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
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'visit'");
    }

    @Override
    public Void visit(VarDecl varDecl) {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'visit'");
    }

    @Override
    public Void visit(ReturnStmt returnStmt) {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'visit'");
    }

    @Override
    public Void visit(FuncDeclStmt funcDeclStmt) {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'visit'");
    }

    @Override
    public Types visit(Assign assign) {
        Types curType = currentEnviroment.getValue(assign.ID.lexeme);

        Types assignType = assign.expr.accept(this);

        if (curType == Types.UNKNOWN) {
            currentEnviroment.update(assign.ID.lexeme, assignType);

            return assignType;
        }

        if (curType != assignType) {
            error(null, null);
        }

        return curType;
    }

    @Override
    public Types visit(Logical logical) {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'visit'");
    }

    @Override
    public Types visit(Binary binary) {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'visit'");
    }

    @Override
    public Types visit(Unary unary) {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'visit'");
    }

    @Override
    public Types visit(Literals literals) {
        return switch (literals.token.literal) {
            case Double d -> Types.NUMBER;
            case String s -> Types.STRING;
            case Boolean b -> Types.BOOL;
            default -> throw new RuntimeException();
        };
    }

    @Override
    public Types visit(Identifier identifier) {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'visit'");
    }

    @Override
    public Types visit(CallExpr callExpr) {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'visit'");
    }

}