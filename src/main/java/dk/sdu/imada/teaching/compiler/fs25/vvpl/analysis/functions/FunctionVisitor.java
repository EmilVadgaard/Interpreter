package dk.sdu.imada.teaching.compiler.fs25.vvpl.analysis.functions;

import java.util.ArrayList;
import java.util.List;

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

public class FunctionVisitor implements StmtVisitor<VVPLType> {
    private List<Stmt> program;
    private SymbolTable<Boolean> existTable = new SymbolTable<>();
    private SymbolTable<VVPLType> typeTable = new SymbolTable<>();
    private SymbolTable<List<VVPLType>> argumentsTable = new SymbolTable<>();
    private SymbolTable<Stmt> functionBodyTable = new SymbolTable<>();

    public FunctionVisitor(List<Stmt> program) {
        this.program = program;
    }

    public void visitFunctions() {
        for (Stmt stmt : program) {
            try {
                stmt.accept(this);
            } catch (Exception e) {
                // Something happened
            }
        }
    }

    @Override
    public VVPLType visit(BlockStmt blockStmt) {
        return null;
    }

    @Override
    public VVPLType visit(ReturnStmt returnStmt) {
        return null;
    }

    @Override
    public VVPLType visit(IfStmt ifStmt) {
        return null;
    }

    @Override
    public VVPLType visit(PrintStmt printStmt) {
        return null;
    }

    @Override
    public VVPLType visit(WhileStmt whileStmt) {
        return null;
    }

    @Override
    public VVPLType visit(ExprStmt exprStmt) {
        return null;
    }

    @Override
    public VVPLType visit(VarDecl varDecl) {
        return null;
    }

    @Override
    public VVPLType visit(FuncDecl funcDecl) {
        try {
            existTable.create(funcDecl.identifier.lexeme, true);
        } catch (Exception e) {
            throw new ScopeException("Function with name " + funcDecl.identifier.lexeme + " already declared (" + funcDecl.identifier.line + ")");
        }
        functionBodyTable.create(funcDecl.identifier.lexeme, funcDecl.body);
        // Set return type
        typeTable.create(funcDecl.identifier.lexeme);
        switch (funcDecl.type.type) {
            case TokenType.NUMBER_TYPE:
                typeTable.update(funcDecl.identifier.lexeme, VVPLType.NUMBER);
                break;
            case TokenType.STRING_TYPE:
                typeTable.update(funcDecl.identifier.lexeme, VVPLType.STRING);
                break;
            case TokenType.BOOL_TYPE:
                typeTable.update(funcDecl.identifier.lexeme, VVPLType.BOOL);
                break;
            case null:
                typeTable.update(funcDecl.identifier.lexeme, VVPLType.VOID);
                break;
                
            default:
                // We assume all other parts of the program works, so this shouldn't happen
                break;
        }

        // Set param types
        
        argumentsTable.create(funcDecl.identifier.lexeme, new ArrayList<VVPLType>());
        for (Stmt param : funcDecl.parameters) {
            argumentsTable.get(funcDecl.identifier.lexeme).add(param.accept(this));
        }
        // 
        return null;
    }

    @Override
    public VVPLType visit(ParamStmt paramStmt) {
        switch (paramStmt.type.type) {
            case TokenType.NUMBER_TYPE:
                return VVPLType.NUMBER;
            case TokenType.STRING_TYPE:
                return VVPLType.STRING;
            case TokenType.BOOL_TYPE:
                return VVPLType.BOOL;
            default:
                return null;
        }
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

    public SymbolTable<Stmt> getFunctionBodyTable() {
        return functionBodyTable;
    }

    
    
}