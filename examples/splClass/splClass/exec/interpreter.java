package splClass.exec;

import java.util.List;

import splClass.ast.Expr;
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

public class interpreter implements ExprVisitor<Object>, StmtVisitor<Void> {

    private SymbolTable currentEnviroment = new SymbolTable();
    private SymbolTable globalEnviroment = currentEnviroment;
    private SymbolTable functionsTable = new SymbolTable(); // todo make func class and use generic symbol table

    private List<Stmt> program;

    public interpreter(List<Stmt> program) {
        this.program = program;
    }

    public void interpret() {

        try {
            for (Stmt stmt : program) {
                stmt.accept(this);
            }
        } catch (RuntimeInterpretationError e) {
            System.err.println("Error on line: " + e.token.line);
            System.err.println("Reason: " + e.reason);
            e.printStackTrace();
            System.exit(-1);
        }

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
        Object cond = ifStmt.cond.accept(this);

        if (!(cond instanceof Boolean)) {
            throw new RuntimeInterpretationError();
        }

        if ((Boolean) cond) {
            // execute then branch
        } else {

            // execute else branch if not null
        }

        return null;
    }

    @Override
    public Void visit(PrintStmt printStmt) {

        System.out.println(printStmt.expr.accept(this));

        return null;
    }

    @Override
    public Void visit(BlockStmt blockStmt) {
        SymbolTable oldTable = currentEnviroment;
        currentEnviroment = new SymbolTable(currentEnviroment);

        for (Stmt stmt : blockStmt.stmts) {
            stmt.accept(this);
        }

        currentEnviroment = oldTable;

        return null;
    }

    @Override
    public Void visit(VarDecl varDecl) {
        try {
            currentEnviroment.creation(varDecl.id.lexeme);
        } catch (SymbolTableException e) {
            // this shouldn't happen because we scope checked
            throw new RuntimeInterpretationError();
        }

        if (varDecl.expr != null) {
            Object value = varDecl.expr.accept(this);

            currentEnviroment.update(varDecl.id.lexeme, value);

        }

        return null;
    }

    @Override
    public Object visit(Assign assign) {

        Object value = assign.expr.accept(this);

        try {
            currentEnviroment.update(assign.ID.lexeme, value);
        } catch (SymbolTableException e) {
            // this shouldn't happen because we scope checked
            throw new RuntimeInterpretationError(e, assign.ID, "Variable not declared.");
        }

        return value;
    }

    @Override
    public Object visit(Logical logical) {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'visit'");
    }

    @Override
    public Object visit(Binary binary) {
        Object left = binary.left.accept(this);
        Object right = binary.right.accept(this);

        switch (binary.operator.type) {
            case PLUS:
                if (left instanceof Double && right instanceof Double) {
                    return ((Double) left) + ((Double) right);
                }

                if (left instanceof String && right instanceof String) {
                    return ((String) left).concat((String) right);
                }
                throw new RuntimeInterpretationError();
            case MINUS:
                checkBothNumbers(left, right);
                return ((Double) left) - ((Double) right);
            case SLASH:
            case MULT:
            case GREATER_EQUAL:
            case GREATER_THAN:
            case LESS_EQUAL:
            case LESS_THAN:

            case EQUALS:
                return left.equals(right);
            case NOT_EQUALS:
                return !left.equals(right);

            default:
                // unsupported operator
                throw new UnsupportedOperationException();
        }
    }

    private void checkBothNumbers(Object left, Object right) {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'checkBothNumbers'");
    }

    @Override
    public Object visit(Unary unary) {
        Object value = unary.expr.accept(this);

        switch (unary.operator.type) {
            case NOT:
                if (value instanceof Boolean) {
                    return !((Boolean) value);
                } else {
                    throw new RuntimeInterpretationError();
                }
            case MINUS:
                if (value instanceof Double) {
                    return -((Double) value);
                } else {
                    throw new RuntimeInterpretationError();
                }

            default:
                // unsupported operator
                throw new UnsupportedOperationException();
        }
    }

    @Override
    public Object visit(Literals literals) {
        return literals.token.literal;
    }

    @Override
    public Object visit(Identifier identifier) {
        Object value;

        value = currentEnviroment.getValue(identifier.id.lexeme);

        if (value == null) {
            throw new RuntimeInterpretationError();
        }

        return value;
    }

    @Override
    public Void visit(ReturnStmt returnStmt) {
        Object value = null;
        if (returnStmt.expr != null) {
            value = returnStmt.expr.accept(this);
        }

        throw new ReturnExcpetion(value);
    }

    @Override
    public Void visit(FuncDeclStmt funcDeclStmt) {
        // our function can only be declared in global scope:
        if (globalEnviroment != currentEnviroment) {
            // should be checked in scope analyser
            throw new RuntimeInterpretationError();
        }

        functionsTable.creation(funcDeclStmt.id.lexeme);
        functionsTable.update(funcDeclStmt.id.lexeme, funcDeclStmt);

        return null;
    }

    @Override
    public Object visit(CallExpr callExpr) {
        FuncDeclStmt func = (FuncDeclStmt) functionsTable.getValue(callExpr.id.lexeme);

        List<Token> params = func.params;
        List<Expr> args = callExpr.args;

        SymbolTable oldTable = currentEnviroment;
        currentEnviroment = new SymbolTable(currentEnviroment);

        for (int i = 0; i < params.size(); i++) {
            currentEnviroment.creation(params.get(i).lexeme);
            currentEnviroment.update(params.get(i).lexeme, args.get(i).accept(this));
        }
        Object returnValue = null;

        try {
            for (Stmt stmt : func.block.stmts) {
                stmt.accept(this);
            }
        } catch (ReturnExcpetion e) {
            returnValue = e.value;
        }

        currentEnviroment = oldTable;

        return returnValue;
    }

    private static class ReturnExcpetion extends RuntimeException {
        public final Object value;

        public ReturnExcpetion(Object value) {
            this.value = value;
        }
    }

}

class RuntimeInterpretationError extends RuntimeException {
    public Token token;
    public String reason;

    public RuntimeInterpretationError() {
    }

    public RuntimeInterpretationError(Token token, String reason) {
        this.token = token;
        this.reason = reason;
    }

    public RuntimeInterpretationError(Exception exception, Token token, String reason) {
        super(exception);
    }

}
