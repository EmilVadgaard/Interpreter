package dk.sdu.imada.teaching.compiler.fs25.vvpl.analysis.type;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import dk.sdu.imada.teaching.compiler.fs25.vvpl.analysis.SymbolTable;
import dk.sdu.imada.teaching.compiler.fs25.vvpl.analysis.functions.FunctionVisitor;
import dk.sdu.imada.teaching.compiler.fs25.vvpl.ast.Expr;
import dk.sdu.imada.teaching.compiler.fs25.vvpl.ast.Stmt;
import dk.sdu.imada.teaching.compiler.fs25.vvpl.scan.TokenType;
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

public class TypeAnalyser implements StmtVisitor<Void>, ExprVisitor<VVPLType> {
    private List<Stmt> program;

    private SymbolTable<VVPLType> currentEnvironment = new SymbolTable<>();
    private SymbolTable<VVPLType> functionTypes = new SymbolTable<>();

    private static Map<TokenType, VVPLType> typeConverter;
    static {
        typeConverter = new HashMap<>();
        // Numbers
        typeConverter.put(TokenType.NUMBER, VVPLType.NUMBER);
        typeConverter.put(TokenType.NUMBER_TYPE, VVPLType.NUMBER);
        // Strings
        typeConverter.put(TokenType.STRING, VVPLType.STRING);
        typeConverter.put(TokenType.STRING_TYPE, VVPLType.STRING);
        // Booleans
        typeConverter.put(TokenType.TRUE, VVPLType.BOOL);
        typeConverter.put(TokenType.FALSE, VVPLType.BOOL);
        typeConverter.put(TokenType.BOOL_TYPE, VVPLType.BOOL);
        // Void
        typeConverter.put(null, VVPLType.VOID);
    }

    public TypeAnalyser(List<Stmt> program) {
        this.program = program;
    }

    public List<String> analyse() {
        findFunctionReturnTypes();
        for (Stmt stmt : program) {
            try {
                analyse(stmt);
            } catch (TypeException e) {
                // Do some work
            }
        }
    }

    public void analyse(Stmt stmt) {
        stmt.accept(this);
    }

    public VVPLType analyse(Expr expr) {
        return expr.accept(this);
    }

    private void findFunctionReturnTypes() {
        FunctionVisitor visitor = new FunctionVisitor(program);
        functionTypes = visitor.visitFunctions();
    }

    @Override
    public VVPLType visit(BinaryExpr binary) {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'visit'");
    }

    @Override
    public VVPLType visit(UnaryExpr unary) {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'visit'");
    }

    @Override
    public VVPLType visit(LiteralExpr literal) {
        VVPLType castType = null;
        VVPLType realType = typeConverter.get(literal.literal.type);
        if (literal.castType != null) {
            castType = typeConverter.get(literal.castType.type);
        }
        
        if (castType != null && canCast(castType, realType, literal.literal.line)) {
            return castType;
        }
        // Burde ikke kunne gå galt
        return realType;
    }

    @Override
    public VVPLType visit(AssignExpr assign) {
        VVPLType identifierType = currentEnvironment.get(assign.ID.lexeme);
        VVPLType exprType = analyse(assign.expr);

        if (identifierType == exprType) {
            return exprType;
        } else {
            throw new TypeException("Type " + identifierType.toString() + " doesn't match expression type " + exprType.toString() + " at line: "
                            + assign.ID.line);
        }
    }

    @Override
    public VVPLType visit(VariableExpr identifier) {
        VVPLType castType = null;
        VVPLType realType = typeConverter.get(identifier.value.type);
        if (identifier.castType != null) {
            castType = typeConverter.get(identifier.castType.type);
        }
        
        if (castType != null && canCast(castType, realType, identifier.value.line)) {
            return castType;
        }
        // Burde ikke kunne gå galt
        return realType;
    }

    @Override
    public VVPLType visit(GroupingExpr groupingExpr) {
        VVPLType castType = null;
        VVPLType realType = typeConverter.get(analyse(groupingExpr.innerExpr));
        if (groupingExpr.castType != null) {
            castType = typeConverter.get(groupingExpr.castType.type);
        }
        
        if (castType != null && canCast(castType, realType, groupingExpr.castType.line)) {
            return castType;
        }
        // Burde ikke kunne gå galt
        return realType;
    }

    private boolean canCast(VVPLType castType, VVPLType realType, int line) {
        if (realType == VVPLType.STRING && castType == VVPLType.NUMBER) {
            return true;
        } else if (realType == VVPLType.NUMBER && castType == VVPLType.STRING) {
            return true;
        } else if (realType == VVPLType.NUMBER && castType == VVPLType.BOOL) {
            return true;
        } else if (realType == VVPLType.BOOL && castType == VVPLType.STRING) {
            return true;
        } else {
            throw new TypeException(
                    "Cannot cast from type " + realType.toString() + " to " + castType.toString() + " at line: "
                            + line);
        }
    }

    @Override
    public VVPLType visit(CallExpr callExpr) {
        VVPLType returnType = functionTypes.get(callExpr.id.lexeme);
        
    }

    @Override
    public Void visit(BlockStmt blockStmt) {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'visit'");
    }

    @Override
    public Void visit(ReturnStmt returnStmt) {
        analyse(returnStmt.expr);
        return null;
    }

    @Override
    public Void visit(IfStmt ifStmt) {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'visit'");
    }

    @Override
    public Void visit(PrintStmt printStmt) {
        analyse(printStmt.expr);
        return null;
    }

    @Override
    public Void visit(WhileStmt whileStmt) {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'visit'");
    }

    @Override
    public Void visit(ExprStmt exprStmt) {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'visit'");
    }

    @Override
    public Void visit(VarDecl varDecl) {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'visit'");
    }

    @Override
    public Void visit(FuncDecl funcDecl) {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'visit'");
    }

    @Override
    public Void visit(ParamStmt paramStmt) {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'visit'");
    }

}

class TypeException extends RuntimeException {
    public TypeException(String message) {
        super(message);
    }
}