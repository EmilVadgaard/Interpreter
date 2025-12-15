package dk.sdu.imada.teaching.compiler.fs25.vvpl.analysis.functions;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedList;
import java.util.List;

import dk.sdu.imada.teaching.compiler.fs25.vvpl.analysis.functions.Function;
import dk.sdu.imada.teaching.compiler.fs25.vvpl.analysis.SymbolTable;
import dk.sdu.imada.teaching.compiler.fs25.vvpl.analysis.type.VVPLType;
import dk.sdu.imada.teaching.compiler.fs25.vvpl.ast.Stmt;
import dk.sdu.imada.teaching.compiler.fs25.vvpl.ast.stmt.BlockStmt;
import dk.sdu.imada.teaching.compiler.fs25.vvpl.ast.stmt.ExprStmt;
import dk.sdu.imada.teaching.compiler.fs25.vvpl.ast.stmt.FuncDecl;
import dk.sdu.imada.teaching.compiler.fs25.vvpl.ast.stmt.IfStmt;
import dk.sdu.imada.teaching.compiler.fs25.vvpl.ast.stmt.ParamStmt;
import dk.sdu.imada.teaching.compiler.fs25.vvpl.ast.stmt.PrintStmt;
import dk.sdu.imada.teaching.compiler.fs25.vvpl.ast.stmt.ReturnStmt;
import dk.sdu.imada.teaching.compiler.fs25.vvpl.ast.stmt.VarDecl;
import dk.sdu.imada.teaching.compiler.fs25.vvpl.ast.stmt.WhileStmt;
import dk.sdu.imada.teaching.compiler.fs25.vvpl.ast.visitors.ExprVisitor;
import dk.sdu.imada.teaching.compiler.fs25.vvpl.ast.visitors.StmtVisitor;
import dk.sdu.imada.teaching.compiler.fs25.vvpl.scan.TokenType;
import dk.sdu.imada.teaching.compiler.fs25.vvpl.analysis.scope.ScopeException;

public class FunctionVisitor implements StmtVisitor<Void> {
    private List<Stmt> program;
    private SymbolTable<Boolean> existTable = new SymbolTable<>();
    private SymbolTable<VVPLType> typeTable = new SymbolTable<>();
    private SymbolTable<List<VVPLType>> argumentsTable = new SymbolTable<>();
    private SymbolTable<Function> functionBodyTable = new SymbolTable<>();

    private List<String> scopeErrors = new LinkedList<>();

    String currentFunction = null;

    public FunctionVisitor(List<Stmt> program) {
        this.program = program;
    }

    public void visitFunctions() {
        for (Stmt stmt : program) {
            stmt.accept(this);
        }
        if (!scopeErrors.isEmpty())
            throw new ScopeException("SCOPE_ERROR", scopeErrors);
    }

    @Override
    public Void visit(BlockStmt blockStmt) {
        return null;
    }

    @Override
    public Void visit(ReturnStmt returnStmt) {
        return null;
    }

    @Override
    public Void visit(IfStmt ifStmt) {
        return null;
    }

    @Override
    public Void visit(PrintStmt printStmt) {
        return null;
    }

    @Override
    public Void visit(WhileStmt whileStmt) {
        return null;
    }

    @Override
    public Void visit(ExprStmt exprStmt) {
        return null;
    }

    @Override
    public Void visit(VarDecl varDecl) {
        return null;
    }

    @Override
    public Void visit(FuncDecl funcDecl) {
        currentFunction = funcDecl.identifier.lexeme;
        try {
            existTable.create(currentFunction, true);
        } catch (Exception e) {
            scopeError("Function with name " + currentFunction + " already declared", funcDecl.identifier.line);
            return null;
        }
        
        // Set return type
        typeTable.create(funcDecl.identifier.lexeme);
        if (funcDecl.type == null)
            typeTable.update(currentFunction, VVPLType.VOID);
        else
            switch (funcDecl.type.type) {
                case TokenType.NUMBER_TYPE:
                    typeTable.update(currentFunction, VVPLType.NUMBER);
                    break;
                case TokenType.STRING_TYPE:
                    typeTable.update(currentFunction, VVPLType.STRING);
                    break;
                case TokenType.BOOL_TYPE:
                    typeTable.update(currentFunction, VVPLType.BOOL);
                    break;
                case null:
                    typeTable.update(currentFunction, VVPLType.VOID);
                    break;
                    
                default:
                    // We assume all other parts of the program works, so this shouldn't happen
                    break;
            }

        // Set params
        functionBodyTable.create(currentFunction, new Function(funcDecl.body, new ArrayList<String>()));
        argumentsTable.create(currentFunction, new ArrayList<VVPLType>());
        if (funcDecl.parameters != null)
            for (Stmt param : funcDecl.parameters) {
                param.accept(this);
            }
        // 
        return null;
    }

    @Override
    public Void visit(ParamStmt paramStmt) {
        VVPLType paramType = null;
        switch (paramStmt.type.type) {
            case TokenType.NUMBER_TYPE:
                paramType = VVPLType.NUMBER;
                break;
            case TokenType.STRING_TYPE:
                paramType = VVPLType.STRING;
                break;
            case TokenType.BOOL_TYPE:
                paramType = VVPLType.BOOL;
                break;
            default:
                paramType = null;
                break;
        }

        argumentsTable.get(currentFunction).add(paramType);
        functionBodyTable.get(currentFunction).argumentNames.add(paramStmt.identifier.lexeme);
        return null;
    }

    public SymbolTable<Boolean> getExistTable() {
        return existTable;
    }

    public SymbolTable<VVPLType> getTypeTable() {
        return typeTable;
    }

    public SymbolTable<List<VVPLType>> getArgumentsTable() {
        return argumentsTable;
    }

    public SymbolTable<Function> getFunctionBodyTable() {
        return functionBodyTable;
    }

    private void scopeError(String message, int line) {
        scopeErrors.add("Error on line " + line + ": " + message);
    }
    
    
}