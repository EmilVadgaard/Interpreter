package dk.sdu.imada.teaching.compiler.fs25.vvpl.analysis.scope;

import java.util.Comparator;
import java.util.LinkedList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import dk.sdu.imada.teaching.compiler.fs25.vvpl.ErrorTypeStrings;
import dk.sdu.imada.teaching.compiler.fs25.vvpl.analysis.SymbolTable;
import dk.sdu.imada.teaching.compiler.fs25.vvpl.analysis.SymbolTableException;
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
    List<String> functionScopeErrors;


    boolean isReturnSeen = false;
    boolean isReturnSeenInBranch = false;
    boolean isInFunction = false;
    boolean isInFunctionWithReturnType = false;

    int lastReturnSeen = -1;    // purely for error messages
    
    List<Stmt> program;

    List<String> scopeErrors = new LinkedList<>();

    public ScopeAnalyser(List<Stmt> program, SymbolTable<Boolean> existsTable,
            SymbolTable<List<VVPLType>> argumentTable, List<String> functionScopeErrors) {
        this.program = program;
        this.existsTable = existsTable;
        this.argumentTable = argumentTable;
        this.functionScopeErrors = functionScopeErrors;
    }

    public List<String> analyse() {
        for (Stmt stmt : program) {
            analyse(stmt);
        }
        // remember to add errors from function visitor
        for (String error : functionScopeErrors) {
            scopeErrors.add(error);
        }
        if (!scopeErrors.isEmpty()) {
            // sort the errors by their line number
            Pattern pattern = Pattern.compile("\\d+");
            scopeErrors.sort(Comparator.comparingInt(s -> {
                Matcher matcher = pattern.matcher(s);
                matcher.find();
                return Integer.parseInt(matcher.group());
            }));
        }

        return scopeErrors;
    }

    public void analyse(Stmt stmt) {
        if (isReturnSeen) {
            scopeError("Unreachable code. Return already seen in current branch", stmt.line);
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

        currentScope = oldScope;

        return null;
    }

    @Override
    public Void visit(ReturnStmt returnStmt) {
        lastReturnSeen = returnStmt.line;
        if (!isInFunction) {
            scopeError("Return statement exists outside of function", returnStmt.line);
            return null;
        }
        
        isReturnSeenInBranch = true;
        isReturnSeen = true;
        if (returnStmt.expr != null)
            analyse(returnStmt.expr);

        return null;
    }

    @Override
    public Void visit(IfStmt ifStmt) {
        analyse(ifStmt.condition);
        if (isInFunction) {
            boolean returnInIfBranch = false;
            boolean returnInElseBranch = false;

            isReturnSeenInBranch = false;
            analyse(ifStmt.thenBranch);
            isReturnSeen = false;   // make sure else branch can be analysed
            returnInIfBranch = isReturnSeenInBranch;

            isReturnSeenInBranch = false;
            if (ifStmt.elseBranch != null) {
                analyse(ifStmt.elseBranch);
            }
            returnInElseBranch = isReturnSeenInBranch;

            isReturnSeen = returnInIfBranch && returnInElseBranch ? true : false;
        } else {
            analyse(ifStmt.thenBranch);
            if (ifStmt.elseBranch != null) 
                analyse(ifStmt.elseBranch);
        }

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
        isReturnSeen = false;   // after the while body the code could still be reachable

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
        try {
            currentScope.create(symbol, varDecl.identifier);
        } catch (SymbolTableException e) {
            Token foundSymbol = currentScope.get(symbol);
            scopeError("'" + symbol + "' already declared in scope on line: " + foundSymbol.line, varDecl.identifier.line);
        }

        if (varDecl.initializer == null) {
            scopeError(symbol + " needs to be initialized", varDecl.line);
        } else {
            analyse(varDecl.initializer);
        }

        return null;
    }

    @Override
    public Void visit(FuncDecl funcDecl) {
        if (isInFunction || currentScope.outer != null)
            scopeError("Function: '" + funcDecl.identifier.lexeme + "' declared inside non-global scope",
                    funcDecl.identifier.line);
        SymbolTable<Token> oldScope = currentScope;
        currentScope = new SymbolTable<>();
        if (funcDecl.parameters != null) {
            for (Stmt param : funcDecl.parameters) {
                analyse(param);
            }
        }
        
        if (funcDecl.type != null) {
            isInFunctionWithReturnType = true;
        }
        
        isInFunction = true;
        analyse(funcDecl.body);
        if (isInFunctionWithReturnType && !isReturnSeen)
            scopeError("No return statement seen in function '" + funcDecl.identifier.lexeme + "' which expects a return value", funcDecl.line);
        isReturnSeen = false;
        isInFunction = false;
        isInFunctionWithReturnType = false;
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
            scopeError("'" + symbol + "' not declared in scope", assign.identifier.line);
        analyse(assign.expr);
        return null;
    }

    @Override
    public Void visit(VariableExpr identifier) {
        if (!currentScope.contains(identifier.identifier.lexeme))
            scopeError("'" + identifier.identifier.lexeme + "' not declared in scope", identifier.identifier.line);
        return null;
    }

    @Override
    public Void visit(GroupingExpr groupingExpr) {
        analyse(groupingExpr.innerExpr);
        return null;
    }

    @Override
    public Void visit(CallExpr callExpr) {
        if (!(callExpr.identifier instanceof VariableExpr)) {
            scopeError("Function does not exist", callExpr.line);
            return null;
        }
        VariableExpr funcIdentifier = (VariableExpr) callExpr.identifier;
        if (!existsTable.contains(funcIdentifier.identifier.lexeme)) {
            scopeError("Function " + funcIdentifier.identifier.lexeme + " is not declared", funcIdentifier.identifier.line);
            return null;
        }
        int functionArgAmount = argumentTable.get(funcIdentifier.identifier.lexeme).size();
        if (callExpr.args.size() != functionArgAmount) {
            String wasOrWere = callExpr.args.size() == 1 ? "was" : "were"; // yay grammar
            functionError("Function " + funcIdentifier.identifier.lexeme + " requires " + functionArgAmount
                    + " arguments, but " + callExpr.args.size() + " " + wasOrWere + " provided",
                    funcIdentifier.identifier.line);
        }
        for (Expr expr : callExpr.args) {
            analyse(expr);
        }
        return null;
    }

    private void scopeError(String message, int line) {
        scopeErrors.add(ErrorTypeStrings.SCOPE_ERROR + ", line " + line + ": " + message);
    }

    private void functionError(String message, int line) {
        scopeErrors.add(ErrorTypeStrings.FUNC_ERROR + ", line " + line + ": " + message);
    }

}
