package splClass.typeAnalysis;

import java.util.ArrayList;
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

public class TypeAnalyser implements ExprVisitor<SPLTypes>, StmtVisitor<Void> {

    private SymbolTable<SPLTypes> currentEnviroment = new SymbolTable<>();
    private SymbolTable<SPLFunction> functionsTable = new SymbolTable<>(); // todo make func class
    private SPLTypes currentFuncReturnType = SPLTypes.UNKNOWN;

    private List<Stmt> program;

    private List<String> errors = new ArrayList<>();

    public TypeAnalyser(List<Stmt> program) {
        this.program = program;
    }

    public void analyse() {

        for (Stmt stmt : program) {
            stmt.accept(this);
        }

    }

    private void report() {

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
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'visit'");
    }

    @Override
    public Void visit(PrintStmt printStmt) {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'visit'");
    }

    @Override
    public Void visit(BlockStmt blockStmt) {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'visit'");
    }

    @Override
    public Void visit(VarDecl varDecl) {
        currentEnviroment.creation(varDecl.id.lexeme);

        if (varDecl.expr == null) {
            currentEnviroment.update(varDecl.id.lexeme, SPLTypes.UNKNOWN);
        } else {
            currentEnviroment.update(varDecl.id.lexeme, varDecl.expr.accept(this));
        }

        return null;
    }

    @Override
    public Void visit(ReturnStmt returnStmt) {
        SPLTypes exprType;

        if (returnStmt.expr == null) {
            exprType = SPLTypes.NOTHING;
        } else {
            exprType = returnStmt.expr.accept(this);
        }

        if (currentFuncReturnType == SPLTypes.UNKNOWN) {
            currentFuncReturnType = exprType;

        } else if (currentFuncReturnType != exprType) {
            report(); // report wrong return type
        }

        return null;
    }

    @Override
    public Void visit(FuncDeclStmt funcDeclStmt) {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'visit'");
    }

    @Override
    public SPLTypes visit(Assign assign) {
        SPLTypes exprType = assign.expr.accept(this);
        SPLTypes varType = currentEnviroment.getValue(assign.ID.lexeme);

        if (varType == SPLTypes.UNKNOWN) {
            // set the type
            currentEnviroment.update(assign.ID.lexeme, exprType);
            return exprType;
        }

        if (varType != exprType) {
            report();
        }

        return varType;

    }

    @Override
    public SPLTypes visit(Logical logical) {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'visit'");
    }

    @Override
    public SPLTypes visit(Binary binary) {
        SPLTypes left = binary.left.accept(this);
        SPLTypes right = binary.right.accept(this);

        // only one error in a long expr version:
        // if (left == SPLTypes.UNKNOWN || right == SPLTypes.UNKNOWN) {
        // return SPLTypes.UNKNOWN;
        // }

        // more errors in a long expr version:
        if (left == SPLTypes.UNKNOWN && right == SPLTypes.UNKNOWN) {
            return SPLTypes.UNKNOWN;
        }

        if (left == SPLTypes.UNKNOWN) {
            left = right;
        }

        if (right == SPLTypes.UNKNOWN) {
            right = left;
        }

        switch (binary.operator.type) {
            case PLUS:
                if (left == SPLTypes.NUMBER && right == SPLTypes.NUMBER) {
                    return SPLTypes.NUMBER;
                }

                if (left == SPLTypes.STRING && right == SPLTypes.STRING) {
                    return SPLTypes.STRING;
                }
                report(); // wrong types for plus operator

                return SPLTypes.UNKNOWN;
            case MINUS:
            case SLASH:
            case MULT:
                if (!(left == SPLTypes.NUMBER && right == SPLTypes.NUMBER)) {
                    report();
                }
                return SPLTypes.NUMBER;

            case GREATER_EQUAL:
            case GREATER_THAN:
            case LESS_EQUAL:
            case LESS_THAN:
                if (!(left == SPLTypes.NUMBER && right == SPLTypes.NUMBER)) {
                    report();
                }
                return SPLTypes.BOOL;

            case EQUALS:
            case NOT_EQUALS:
                if (left != right) {
                    report();
                }
                return SPLTypes.BOOL;

            default:
                // unsupported operator
                throw new UnsupportedOperationException();
        }
    }

    @Override
    public SPLTypes visit(Unary unary) {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'visit'");
    }

    @Override
    public SPLTypes visit(Literals literals) {
        return switch (literals.token.literal) {
            case Double d -> SPLTypes.NUMBER;
            case Boolean b -> SPLTypes.BOOL;
            case String s -> SPLTypes.STRING;

            default -> null; // should never happen, unless new types are introduced
        };

    }

    @Override
    public SPLTypes visit(Identifier identifier) {
        return currentEnviroment.getValue(identifier.id.lexeme);
    }

    @Override
    public SPLTypes visit(CallExpr callExpr) {
        SPLFunction func = functionsTable.getValue(callExpr.id.lexeme);

        List<Token> params = func.params;
        List<Expr> args = callExpr.args;

        SymbolTable<SPLTypes> oldTable = currentEnviroment;
        currentEnviroment = new SymbolTable<>(currentEnviroment);

        for (int i = 0; i < params.size(); i++) {
            currentEnviroment.creation(params.get(i).lexeme);
            currentEnviroment.update(params.get(i).lexeme, args.get(i).accept(this));
        }

        currentFuncReturnType = SPLTypes.UNKNOWN;

        for (Stmt stmt : func.body) {
            stmt.accept(this);
        }

        currentEnviroment = oldTable;

        return currentFuncReturnType;
    }

}
