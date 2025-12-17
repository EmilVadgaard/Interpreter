package dk.sdu.imada.teaching.compiler.fs25.vvpl.interpret;

import java.util.ArrayList;
import java.util.LinkedList;
import java.util.List;

import dk.sdu.imada.teaching.compiler.fs25.vvpl.ErrorTypeStrings;
import dk.sdu.imada.teaching.compiler.fs25.vvpl.analysis.SymbolTable;
import dk.sdu.imada.teaching.compiler.fs25.vvpl.analysis.functions.Function;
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
import dk.sdu.imada.teaching.compiler.fs25.vvpl.scan.TokenType;


public class Interpreter implements StmtVisitor<Void>, ExprVisitor<Object> {

    private SymbolTable<Object> currentEnvironment = new SymbolTable<Object>();
    private SymbolTable<Function> functionBodyTable;

    Object returnValue = null;

    private List<Stmt> program;

    private List<String> output = new ArrayList<>();

    public Interpreter(List<Stmt> program, SymbolTable<Function> functionBodyTable) {
        this.program = program;
        this.functionBodyTable = functionBodyTable;
    }

    public List<String> interpret() {
        for (Stmt stmt : program) {
            try {
                evaluate(stmt);
            } catch (InterpretationError e) {
                output.add(ErrorTypeStrings.RUNTIME_ERROR + ", line " + e.getLine() + ": " + e.getMessage());
                return output;
            }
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
        if (binary.right == null)
            return left;
        
        Object right = execute(binary.right);

        switch (binary.operator.type) {
            case PLUS:
                return (Double) left + (Double) right;
            case SUB:
                return (Double) left - (Double) right;
            case DIV:
                if ( ((Double) right).equals(Double.valueOf(0)))
                    throw new InterpretationError("Division by zero", binary.operator.line);
                else
                    return (Double) left / (Double) right;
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
        Object value = literal.value.literal;
        if (literal.value.type.equals(TokenType.TRUE))
            value = true;
        else if (literal.value.type.equals(TokenType.FALSE))
            value = false;
        if (literal.castType != null)
            return cast(literal.castType.type, value, literal.value.line);  
        return value;
    }

    @Override
    public Object visit(AssignExpr assign) {
        Object exprValue = execute(assign.expr);
        currentEnvironment.update(assign.identifier.lexeme, exprValue);
        return exprValue;
    }

    @Override
    public Object visit(VariableExpr variable) {
        Object value = currentEnvironment.get(variable.identifier.lexeme);
        if (variable.castType != null)
            return cast(variable.castType.type, value, variable.castType.line); 
        return value;
    }

    @Override
    public Object visit(GroupingExpr groupingExpr) {
        Object expr = execute(groupingExpr.innerExpr);
        if (groupingExpr.castType != null)
            return cast(groupingExpr.castType.type, expr, groupingExpr.castType.line);  
        return expr;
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
                // bool -> bool
                if (value instanceof Boolean) 
                    return value;
                // number -> bool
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
        SymbolTable<Object> oldTable = currentEnvironment;
        Function func = functionBodyTable.get( ((VariableExpr) callExpr.identifier).identifier.lexeme);
        List<Object> argValues = new LinkedList<>();
        for (int i = 0; i < callExpr.args.size(); i++) {
            argValues.add(execute(callExpr.args.get(i)));
        }
        currentEnvironment = new SymbolTable<>();
        for (int i = 0; i < func.argumentNames.size(); i++) {
            currentEnvironment.create(func.argumentNames.get(i), argValues.get(i));
        }
        returnValue = null;
        evaluate(func.body);
        currentEnvironment = oldTable;
        return returnValue;
    }

    @Override
    public Void visit(BlockStmt blockStmt) {
        currentEnvironment = new SymbolTable<Object>(currentEnvironment);
        for (Stmt stmt : blockStmt.stmts) {
            try {
                evaluate(stmt);
            } catch (ReturnException v) {
                returnValue = v.value;
            }
        }
        currentEnvironment = currentEnvironment.outer;
        return null;
    }

    @Override
    public Void visit(ReturnStmt returnStmt) {
        if (returnStmt.expr == null)
            throw new ReturnException(null);
        else
            throw new ReturnException(execute(returnStmt.expr));
    }

    @Override
    public Void visit(IfStmt ifStmt) {
        Boolean condition = (Boolean) execute(ifStmt.condition);
        if (condition) {    // if no worky, java weird
            evaluate(ifStmt.thenBranch);
        } else if (ifStmt.elseBranch != null){
            evaluate(ifStmt.elseBranch);
        }
        return null;
    }

    @Override
    public Void visit(PrintStmt printStmt) {
        output.add(execute(printStmt.expr).toString());
        return null;
    }

    @Override
    public Void visit(WhileStmt whileStmt) {
        while ((Boolean) execute(whileStmt.condition)) {
            evaluate(whileStmt.body);
        }
        return null;
    }

    @Override
    public Void visit(ExprStmt exprStmt) {
        execute(exprStmt.expr);
        return null;
    }

    @Override
    public Void visit(VarDecl varDecl) {
        currentEnvironment.create(varDecl.identifier.lexeme, execute(varDecl.initializer));
        return null;
    }

    @Override
    public Void visit(FuncDecl funcDecl) {
        return null;
    }

    @Override
    public Void visit(ParamStmt paramStmt) {
        return null;
    }

    private class ReturnException extends RuntimeException {
        Object value;
        ReturnException(Object value) {
            this.value = value;
        }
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

