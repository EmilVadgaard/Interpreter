package dk.sdu.imada.teaching.compiler.fs25.vvpl.analysis.type;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;

import dk.sdu.imada.teaching.compiler.fs25.vvpl.ErrorTypeStrings;
import dk.sdu.imada.teaching.compiler.fs25.vvpl.VVPLException;
import dk.sdu.imada.teaching.compiler.fs25.vvpl.analysis.SymbolTable;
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
    private SymbolTable<List<VVPLType>> argumentsTable;

    VVPLType currentExpectedReturnType = null;

    private List<String> typeErrors = new LinkedList<>();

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

    public TypeAnalyser(List<Stmt> program, SymbolTable<VVPLType> functionTypes,  SymbolTable<List<VVPLType>> argumentsTable) {
        this.program = program;
        this.functionTypes = functionTypes;
        this.argumentsTable = argumentsTable;
    }

    public List<String> analyse() {
        for (Stmt stmt : program) {
            analyse(stmt);
        }

        if (!typeErrors.isEmpty())
            throw new VVPLException(typeErrors, ErrorTypeStrings.TYPE_ERROR);

        return typeErrors;
    }

    public void analyse(Stmt stmt) {
        stmt.accept(this);
    }

    public VVPLType analyse(Expr expr) {
        return expr.accept(this);
    }

    @Override
    public VVPLType visit(BinaryExpr binary) {
        VVPLType left = analyse(binary.left);
        if (binary.right == null)
            return left;
        VVPLType right = analyse(binary.right);

        switch (binary.operator.type) {
            case TokenType.PLUS:
            case TokenType.SUB:
            case TokenType.MULT:
            case TokenType.DIV:
                if (!(left == VVPLType.NUMBER && right == VVPLType.NUMBER))
                    error("Operator '" + binary.operator.lexeme + "' can only be applied to numerical values",
                            binary.operator.line);
                return VVPLType.NUMBER;
            case TokenType.LESS:
            case TokenType.LESS_EQUAL:
            case TokenType.GREATER:
            case TokenType.GREATER_EQUAL:
                // Maybe tell which side isn't compatable.
                if (!(left == VVPLType.NUMBER && right == VVPLType.NUMBER))
                    error("Operator '" + binary.operator.lexeme + "' can only be applied to numerical values",
                            binary.operator.line);
                return VVPLType.BOOL;
            case TokenType.AND:
            case TokenType.OR:
                // Maybe tell which side isn't compatable.
                if (!(left == VVPLType.BOOL && right == VVPLType.BOOL))
                    error("Operator '" + binary.operator.lexeme + "' can only be applied to boolean values",
                            binary.operator.line);
                return VVPLType.BOOL;
            case TokenType.EQUALS:
            case TokenType.NOT_EQUALS:
                if (!(left == right))
                    error("Left side (type " + left + ") does not match right side (type" + right
                            + ") of expression (line ", binary.operator.line);
                return VVPLType.BOOL;

            default:
                return null;
        }
    }

    @Override
    public VVPLType visit(UnaryExpr unary) {
        VVPLType type = analyse(unary.expr);
        if ((unary.operator.type == TokenType.MINUS && type != VVPLType.NUMBER)
                || (unary.operator.type == TokenType.NOT && type != VVPLType.BOOL)) {
            error("Expression of type " + type.toString() + " is not compatible with the operator '"
                    + unary.operator.lexeme + "'", unary.operator.line);
        }
        return type;
    }

    @Override
    public VVPLType visit(LiteralExpr literal) {
        VVPLType castType = null;
        VVPLType realType = typeConverter.get(literal.value.type);

        if (literal.castType != null) {
            castType = typeConverter.get(literal.castType.type);
            if (realType.equals(VVPLType.NUMBER) && castType.equals(VVPLType.BOOL)) {
                error("Casting literal number to boolean not allowed", literal.value.line);
            return castType;
            }
        }

        if (castType != null && canCast(castType, realType, literal.value.line)) {
            return castType;
        }
        // Burde ikke kunne gå galt
        return realType;
    }

    @Override
    public VVPLType visit(AssignExpr assign) {
        VVPLType identifierType = currentEnvironment.get(assign.identifier.lexeme);
        VVPLType exprType = analyse(assign.expr);

        if (identifierType != exprType) {
            error("Type " + identifierType.toString() + " doesn't match expression type "
                    + exprType.toString(), assign.identifier.line);
        }
        return exprType;
    }

    @Override
    public VVPLType visit(VariableExpr identifier) {
        VVPLType castType = null;
        VVPLType realType = currentEnvironment.get(identifier.identifier.lexeme);
        if (identifier.castType != null) {
            castType = typeConverter.get(identifier.castType.type);
        }

        if (castType != null && canCast(castType, realType, identifier.identifier.line)) {
            return castType;
        }
        // Burde ikke kunne gå galt
        return realType;
    }

    @Override
    public VVPLType visit(GroupingExpr groupingExpr) {
        VVPLType castType = null;
        VVPLType realType = analyse(groupingExpr.innerExpr);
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
        } else if (realType == castType) {
            return true;
        } else {
            error("Cannot cast from type " + realType.toString() + " to " + castType.toString(), line);
            return false;
        }
    }

    @Override
    public VVPLType visit(CallExpr callExpr) {
        VariableExpr funcIdentifier = (VariableExpr) callExpr.identifier;
        VVPLType returnType = functionTypes.get(funcIdentifier.identifier.lexeme);
        List<VVPLType> argumentTypes = new ArrayList<>();

        for (Expr arg : callExpr.args) {
            argumentTypes.add(analyse(arg));
        }
        
        String args = argumentTypes.toString().replace('[', '(').replace(']', ')');
        String expected = argumentsTable.get(funcIdentifier.identifier.lexeme).toString().replace('[', '(').replace(']', ')') ;

        for (int i = 0; i < argumentTypes.size(); i++) {
            if (!argumentTypes.get(i).equals(argumentsTable.get(funcIdentifier.identifier.lexeme).get(i))) {
                error("Function '" + funcIdentifier.identifier.lexeme + "' expects the parameter types: " + expected + " but got: " + args, funcIdentifier.identifier.line);
                break;
            }
        }

        return returnType;

    }

    @Override
    public Void visit(BlockStmt blockStmt) {
        for (Stmt stmt : blockStmt.stmts) {
            analyse(stmt);
        }
        return null;
    }

    @Override
    public Void visit(ReturnStmt returnStmt) {
        if (returnStmt.expr != null) {
            VVPLType returnType = analyse(returnStmt.expr);
            if (!returnType.equals(currentExpectedReturnType)) {
                error("Return type " + returnType.toString() + ", doesn't match expected return type "
                        + currentExpectedReturnType.toString(), returnStmt.line);
            }
        }
        return null;
    }

    @Override
    public Void visit(IfStmt ifStmt) {
        VVPLType condType = analyse(ifStmt.condition);

        if (condType != VVPLType.BOOL) {
            error("Expected " + VVPLType.BOOL.toString() + " in condition of if-statement, got " + condType.toString(), ifStmt.line);
        }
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
        VVPLType condType = analyse(whileStmt.condition);

        if (condType != VVPLType.BOOL) {
            error("Expected " + VVPLType.BOOL.toString() + " in condition of while-statement, got " + condType.toString(), whileStmt.line);
        }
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
        VVPLType varType = typeConverter.get(varDecl.type.type);
        currentEnvironment.create(varDecl.identifier.lexeme, varType);
        
        VVPLType exprType = analyse(varDecl.initializer);
        if (varType != exprType)
            error("Variable '" + varDecl.identifier.lexeme + "' declared as: " + varType  + " is not compatible with expression type of: " + exprType, varDecl.line);
        return null;
    }

    @Override
    public Void visit(FuncDecl funcDecl) {
        SymbolTable<VVPLType> oldTable = currentEnvironment;
        currentEnvironment = new SymbolTable<>();
        if (funcDecl.parameters != null) {
            for (Stmt param : funcDecl.parameters) {
                analyse(param);
            }
        }
        if (funcDecl.type == null)
            currentExpectedReturnType = VVPLType.VOID;
        else
            currentExpectedReturnType = typeConverter.get(funcDecl.type.type);
        analyse(funcDecl.body);
        currentEnvironment = oldTable;
        return null;
    }

    @Override
    public Void visit(ParamStmt paramStmt) {
        currentEnvironment.create(paramStmt.identifier.lexeme, typeConverter.get(paramStmt.type.type));
        return null;
    }

    private void error(String message, int line) {
        typeErrors.add("line " + line + ": " + message);
    }

}
