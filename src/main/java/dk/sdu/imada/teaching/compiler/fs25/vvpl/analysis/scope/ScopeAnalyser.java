package dk.sdu.imada.teaching.compiler.fs25.vvpl.analysis.scope;

import java.util.ArrayList;
import java.util.List;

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

    List<Stmt> program;

    List<String> scopeErrors = new ArrayList<>();

    public ScopeAnalyser(List<Stmt> program, SymbolTable<Boolean> existsTable,
            SymbolTable<List<VVPLType>> argumentTable) {
        this.program = program;
        this.existsTable = existsTable;
        this.argumentTable = argumentTable;
    }

    public List<String> analyse() {
        for (Stmt stmt : program) {
            try {
                analyse(stmt);
            } catch (ScopeException e) {
                // do something
            }
        }
        return scopeErrors;
    }

    public void analyse(Stmt stmt) {
        if (isReturnSeen)
            throw new ScopeException(
                    "Unreachable code. Return already seen in current branch on line " + lastReturnSeen);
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
        currentScope = oldScope;
        isReturnSeen = false;

        return null;
    }

    @Override
    public Void visit(ReturnStmt returnStmt) {
        lastReturnSeen = returnStmt.line;
        if (!isInFunction)
            throw new ScopeException("return statement exists outside of function (line " + returnStmt.line + ")");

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
        analyse(whileStmt.expr);
        analyse(whileStmt.stmt);

        return null;
    }

    @Override
    public Void visit(ExprStmt exprStmt) {
        analyse(exprStmt.expr);
        return null;
    }

    @Override
    public Void visit(VarDecl varDecl) {
        String symbol = varDecl.ID.lexeme;
        if (isInFunction) {
            try {
                currentScope.create(symbol, varDecl.ID);
            } catch (RuntimeException e) {
                // Fix this catch
                Token foundSymbol = currentScope.get(symbol);
                throw new ScopeException(symbol + " already declared in scope on line: " + foundSymbol.line + "("
                        + varDecl.ID.line + ")");
            }
        } else if (currentScope.contains(symbol)) {
            Token foundSymbol = currentScope.get(symbol);
            throw new ScopeException(
                    symbol + " already declared in scope on line: " + foundSymbol.line + "(" + varDecl.ID.line + ")");
        } else {
            currentScope.create(symbol, varDecl.ID);
        }

        if (varDecl.expr != null) {
            analyse(varDecl.expr);
        }

        return null;
    }

    @Override
    public Void visit(FuncDecl funcDecl) {
        if (isInFunction || currentScope.outer != null)
            throw new ScopeException("function declaration inside non-global scope (" + funcDecl.identifier.line + ")");
        SymbolTable<Token> oldScope = currentScope;
        currentScope = new SymbolTable<>();
        for (Stmt param : funcDecl.parameters) {
            analyse(param);
        }
        isInFunction = true;
        analyse(funcDecl.body);
        isInFunction = false;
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
        String symbol = assign.ID.lexeme;
        if (!currentScope.contains(symbol))
            throw new ScopeException(symbol + " not declared in scope (line " + assign.ID.line + ")");

        analyse(assign.expr);
        return null;
    }

    @Override
    public Void visit(VariableExpr identifier) {
        return null;
    }

    @Override
    public Void visit(GroupingExpr groupingExpr) {
        analyse(groupingExpr.innerExpr);
        return null;
    }

    @Override
    public Void visit(CallExpr callExpr) {
        if (!existsTable.contains(callExpr.id.lexeme)) {
            throw new ScopeException(
                    "Function " + callExpr.id.lexeme + " is not declared (line " + callExpr.id.line + ")");
        }
        int functionArgAmount = argumentTable.get(callExpr.id.lexeme).size();
        if (callExpr.args.size() != functionArgAmount) {
            throw new ScopeException("Function " + callExpr.id.lexeme + " requires " + functionArgAmount
                    + " arguments, but " + callExpr.args.size() + " were provided (line " + callExpr.id.line + ")");
        }
        for (Expr expr : callExpr.args) {
            analyse(expr);
        }
        return null;
    }

}
