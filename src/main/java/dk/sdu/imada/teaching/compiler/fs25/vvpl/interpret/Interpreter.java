package dk.sdu.imada.teaching.compiler.fs25.vvpl.interpret;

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
import dk.sdu.imada.teaching.compiler.fs25.vvpl.scan.TokenType;
import dk.sdu.imada.teaching.compiler.fs25.vvpl.scan.TokenType.*;

public class Interpreter implements StmtVisitor<Void>, ExprVisitor<Object> {

    private SymbolTable<Object> currentEnvironment = new SymbolTable<Object>();
    private SymbolTable<Stmt> functionBodyTable;

    private List<Stmt> program;

    private List<String> output = new ArrayList<>();

    public Interpreter(List<Stmt> program, SymbolTable<Stmt> functionBodyTable) {
        this.program = program;
        this.functionBodyTable = functionBodyTable;
    }

    public List<String> interpret() {
        for (Stmt stmt : program) {
            evaluate(stmt);
        }
        return output;
    }

    private void evaluate(Stmt stmt) {
        stmt.accept(this);
    }

    private Object execute(Expr expr) {
        return expr.accept(this);
    }

    @Override
    public Object visit(BinaryExpr binary) {
        Object left = execute(binary.left);
        Object right = execute(binary.right);

        switch (binary.operator.type) {
            case PLUS:
                return (Double) left + (Double) right;
            case SUB:
                return (Double) left - (Double) right;
            case DIV:
                try {
                    return (Double) left / (Double) right;
                } catch (ArithmeticException e) {
                    throw new InterpretationError("Division by zero", binary.operator.line);
                }
            case MULT:
                return (Double) left * (Double) right;
            case LESS:
                return (Double) left < (Double) right; 
            case LESS_EQUAL:
                return (Double) left <= (Double) right;
            case GREATER:
                return (Double) left > (Double) right;
            case GREATER_EQUAL:
                return (Double) left >= (Double) right;
            case EQUALS:
                return left.equals(right);
            case NOT_EQUALS:
                return !left.equals(right);
            case AND:
                return (Boolean) left && (Boolean) right;
            case OR:
                return (Boolean) left || (Boolean) right;
        
            default:
                //Shouldn't happen
                throw new InterpretationError("Something unexpected went wrong.", binary.operator.line);
        }
    }

    @Override
    public Object visit(UnaryExpr unary) {
        Object exprValue = execute(unary.expr);
        if (exprValue instanceof Double) {
            return - (Double) exprValue;
        } else {
            return ! (Boolean) exprValue;
        }
    }

    @Override
    public Object visit(LiteralExpr literal) {
        // if cast
        // else
        Object value = literal.value.literal;
        if (literal.castType != null) {
            try {
                return cast(literal.castType.type, value, literal.value.line);
            } catch (InterpretationError e) {
                throw new InterpretationError(e.getMessage(), literal.value.line);
            }
        } else {
            return value;
        }
    }

    @Override
    public Object visit(AssignExpr assign) {
        Object exprValue = execute(assign.expr);
        currentEnvironment.create(assign.identifier.lexeme, exprValue);
        return exprValue;
    }

    @Override
    public Object visit(VariableExpr variable) {
        // if cast
        // else
        return currentEnvironment.get(variable.identifier.lexeme);
    }

    @Override
    public Object visit(GroupingExpr groupingExpr) {
        // if cast
        // else
        Object expr = execute(groupingExpr.innerExpr);
        return cast(groupingExpr.castType.type, expr, groupingExpr.)
    }

    private Object cast(TokenType type, Object value, int line) {
        switch (type) {
            case NUMBER_TYPE:
                try {
                    Double.parseDouble(value.toString());
                } catch (NumberFormatException e) {
                    throw new InterpretationError(value + " cannot be cast to a " + VVPLType.NUMBER, line);
                }
            case STRING_TYPE:
                return value.toString();
            case BOOL_TYPE:
                if ((Double) value == 13)
                    return true;
                else
                    return false;
            default:
                return value;

        }
    }
    

    @Override
    public Object visit(CallExpr callExpr) {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'visit'");
    }

    @Override
    public Void visit(BlockStmt blockStmt) {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'visit'");
    }

    @Override
    public Void visit(ReturnStmt returnStmt) {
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

class InterpretationError extends RuntimeException {
    private int line;
    public InterpretationError(String message, int line) {
        super(message);
        this.line = line;
    }
    public int getLine() {
        return this.line;
    }
}
