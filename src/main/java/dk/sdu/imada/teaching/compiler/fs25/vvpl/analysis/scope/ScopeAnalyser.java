package dk.sdu.imada.teaching.compiler.fs25.vvpl.analysis.scope;

import java.util.ArrayList;
import java.util.LinkedList;
import java.util.List;

import dk.sdu.imada.teaching.compiler.fs25.vvpl.ErrorTypeStrings;
import dk.sdu.imada.teaching.compiler.fs25.vvpl.VVPLException;
import dk.sdu.imada.teaching.compiler.fs25.vvpl.analysis.SymbolTable;
import dk.sdu.imada.teaching.compiler.fs25.vvpl.analysis.type.VVPLType;
import dk.sdu.imada.teaching.compiler.fs25.vvpl.ast.Expr;
import dk.sdu.imada.teaching.compiler.fs25.vvpl.ast.Stmt;
import dk.sdu.imada.teaching.compiler.fs25.vvpl.ast.expr.AssignExpr;
import dk.sdu.imada.teaching.compiler.fs25.vvpl.ast.expr.BinaryExpr;
import dk.sdu.imada.teaching.compiler.fs25.vvpl.ast.expr.CallExpr;
import dk.sdu.imada.teaching.compiler.fs25.vvpl.ast.expr.GroupingExpr;
import dk.sdu.imada.teaching.compiler.fs25.vvpl.ast.expr.LiteralExpr;
import dk.sdu.imada.teaching.compiler.fs25.vvpl.ast.expr.UnaryExpr;
import dk.sdu.imada.teaching.compiler.fs25.vvpl.ast.expr.VariableExpr;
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
import dk.sdu.imada.teaching.compiler.fs25.vvpl.scan.Token;

public class ScopeAnalyser implements ExprVisitor<Void>, StmtVisitor<Void> {

    SymbolTable<Token> currentScope = new SymbolTable<>();
    SymbolTable<Boolean> existsTable;
    SymbolTable<List<VVPLType>> argumentTable;
    boolean isReturnSeen = false;
    int lastReturnSeen = -1;
    boolean isInFunction = false;
    /* boolean isInFunctionWithReturnType = false; */

    List<Stmt> program;

    List<String> scopeErrors = new LinkedList<>();

    public ScopeAnalyser(List<Stmt> program, SymbolTable<Boolean> existsTable,
            SymbolTable<List<VVPLType>> argumentTable) {
        this.program = program;
        this.existsTable = existsTable;
        this.argumentTable = argumentTable;
    }

    public List<String> analyse() {
        for (Stmt stmt : program) {
            analyse(stmt);
        }
        if(!scopeErrors.isEmpty())
            throw new VVPLException(scopeErrors, ErrorTypeStrings.SCOPE_ERROR);
        return scopeErrors;
    }

    public void analyse(Stmt stmt) {
        if (isReturnSeen) {
            error("Unreachable code. Return already seen in current branch", stmt.line);
            return;
        }
        stmt.accept(this);
    }

    public void analyse(Expr expr) {
        expr.accept(this);
    }

    @Override
    public Void visit(BlockStmt blockStmt) {
        SymbolTable<Token> oldScope = currentScope;
        currentScope = new SymbolTable<Token>(oldScope);
        for (Stmt stmt : blockStmt.stmts) {
            analyse(stmt);
        }
        /* if (!isReturnSeen && isInFunctionWithReturnType)
            error("No return statement in non-void function", blockStmt.line); */
        currentScope = oldScope;
        isReturnSeen = false;

        return null;
    }

    @Override
    public Void visit(ReturnStmt returnStmt) {
        lastReturnSeen = returnStmt.line;
        if (!isInFunction) {
            error("Return statement exists outside of function", returnStmt.line);
            return null;
        }

        isReturnSeen = true;
        if (returnStmt.expr != null)
            analyse(returnStmt.expr);

        return null;
    }

    @Override
    public Void visit(IfStmt ifStmt) {
        analyse(ifStmt.condition);
        analyse(ifStmt.thenBranch);
        if (ifStmt.elseBranch != null)
            analyse(ifStmt.elseBranch);

        return null;
    }

    @Override
    public Void visit(PrintStmt printStmt) {
        analyse(printStmt.expr);

        return null;
    }

    @Override
    public Void visit(WhileStmt whileStmt) {
        analyse(whileStmt.condition);
        analyse(whileStmt.body);

        return null;
    }

    @Override
    public Void visit(ExprStmt exprStmt) {
        analyse(exprStmt.expr);
        return null;
    }

    @Override
    public Void visit(VarDecl varDecl) {
        
        String symbol = varDecl.identifier.lexeme;
        if (isInFunction) {
            try {
                currentScope.create(symbol, varDecl.identifier);
            } catch (RuntimeException e) {
                // Fix this catch
                Token foundSymbol = currentScope.get(symbol);
                error(symbol + " already declared in scope on line: " + foundSymbol.line, varDecl.identifier.line);
            }
        } else if (currentScope.contains(symbol)) {
            Token foundSymbol = currentScope.get(symbol);
            error(symbol + " already declared in scope on line: " + foundSymbol.line, varDecl.identifier.line);
        } else {
            currentScope.create(symbol, varDecl.identifier);
        }

        if (varDecl.initializer == null) {
            error(symbol + " needs to be initialized", lastReturnSeen);
        } else {
            analyse(varDecl.initializer);
        }

        return null;
    }

    @Override
    public Void visit(FuncDecl funcDecl) {
        if (isInFunction || currentScope.outer != null)
            error("Function: '" + funcDecl.identifier + "' declared inside non-global scope", funcDecl.identifier.line);
        SymbolTable<Token> oldScope = currentScope;
        currentScope = new SymbolTable<>();
        if (funcDecl.parameters != null) {
            for (Stmt param : funcDecl.parameters) {
                analyse(param);
            }
        }
        /* if (funcDecl.type != null) {
            isInFunctionWithReturnType = true;
        } */
        isInFunction = true;
        analyse(funcDecl.body);
        isInFunction = false;
        /* isInFunctionWithReturnType = false; */
        currentScope = oldScope;

        return null;
    }

    @Override
    public Void visit(ParamStmt paramStmt) {
        currentScope.create(paramStmt.identifier.lexeme, paramStmt.type);
        return null;
    }

    @Override
    public Void visit(BinaryExpr binary) {
        analyse(binary.left);
        if (binary.right != null)
            analyse(binary.right);
        return null;
    }

    @Override
    public Void visit(UnaryExpr unary) {
        analyse(unary.expr);
        return null;
    }

    @Override
    public Void visit(LiteralExpr literal) {
        return null;
    }

    @Override
    public Void visit(AssignExpr assign) {
        String symbol = assign.identifier.lexeme;
        if (!currentScope.contains(symbol))
            error("'" + symbol + "' not declared in scope", assign.identifier.line);
        analyse(assign.expr);
        return null;
    }

    @Override
    public Void visit(VariableExpr identifier) {
        if (!currentScope.contains(identifier.identifier.lexeme))
            error("'" + identifier.identifier.lexeme + "' not declared in scope", identifier.identifier.line);
        return null;
    }

    @Override
    public Void visit(GroupingExpr groupingExpr) {
        analyse(groupingExpr.innerExpr);
        return null;
    }

    @Override
    public Void visit(CallExpr callExpr) {
        if (!existsTable.contains(callExpr.identifier.lexeme)) {
            error("Function " + callExpr.identifier.lexeme + " is not declared", callExpr.identifier.line);
        }
        int functionArgAmount = argumentTable.get(callExpr.identifier.lexeme).size();
        if (callExpr.args.size() != functionArgAmount) {
            error("Function " + callExpr.identifier.lexeme + " requires " + functionArgAmount
                    + " arguments, but " + callExpr.args.size() + " were provided", callExpr.identifier.line);
        }
        for (Expr expr : callExpr.args) {
            analyse(expr);
        }
        return null;
    }

    private void error(String message, int line) {
        scopeErrors.add("line " + line + ": " + message);
    }

}
