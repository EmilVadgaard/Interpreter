package splClass.IR;

import java.util.LinkedList;
import java.util.List;

//TODO fix bad imports
import spl.ast.ExprVisitor;
import spl.ast.StmtVisitor;
import spl.ast.expr.Assign;
import spl.ast.expr.Binary;
import spl.ast.expr.Grouping;
import spl.ast.expr.Literal;
import spl.ast.expr.Logical;
import spl.ast.expr.Unary;
import spl.ast.expr.Variable;
import spl.ast.stmt.Block;
import spl.ast.stmt.Expression;
import spl.ast.stmt.If;
import spl.ast.stmt.Print;
import spl.ast.stmt.Var;
import spl.ast.stmt.While;
import splClass.ast.Stmt;

public class IRVisitor implements StmtVisitor<Void>, ExprVisitor<String> {
    // private SymbolTable currentEnviroment = new SymbolTable();
    private List<Stmt> program;
    private String IR = "";

    public IRVisitor(List<Stmt> program) {
        this.program = program;
    }

    public List<String> convert() {
        for (Stmt stmt : program) {

        }
    }

    private String getNewTemp() {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'getNewTemp'");
    }

    private void releaseTemp(String left) {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'releaseTemp'");
    }

    private String getNewLabel() {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'getNewLabel'");
    }

    @Override
    public String visitAssignExpr(Assign expr) {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'visitAssignExpr'");
    }

    @Override
    public String visitBinaryExpr(Binary expr) {
        String left = expr.left.accept(this);
        String right = expr.right.accept(this);
        String tempVar = getNewTemp();
        IR += tempVar + " = " + left + " " + expr.operator.lexeme + " " + right;
        releaseTemp(left);
        releaseTemp(right);
        return tempVar;
    }

    @Override
    public String visitGroupingExpr(Grouping expr) {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'visitGroupingExpr'");
    }

    @Override
    public String visitLiteralExpr(Literal expr) {
        String tempVar = getNewTemp();
        IR += tempVar + " = " + expr.value.toString() + "\n";
        return tempVar;
    }

    @Override
    public String visitLogicalExpr(Logical expr) {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'visitLogicalExpr'");
    }

    @Override
    public String visitUnaryExpr(Unary expr) {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'visitUnaryExpr'");
    }

    @Override
    public String visitVariableExpr(Variable expr) {
        return expr.name.lexeme;
    }

    @Override
    public Void visitBlockStmt(Block stmt) {
        for (Stmt s : stmt.statements) {
            s.accept(this);
        }
    }

    @Override
    public Void visitExpressionStmt(Expression stmt) {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'visitExpressionStmt'");
    }

    @Override
    public Void visitIfStmt(If stmt) {
        String cond = stmt.condition.accept(this);
        String elselabel = getNewLabel();
        String endLabel = "";
        IR += "\tIfZ " + cond + " Goto " + elselabel + ";\n";

        releaseTemp(cond);

        stmt.thenBranch.accept(this);

        if (stmt.elseBranch != null) {
            endLabel = getNewLabel();
            IR += "\tGoto " + endLabel + ";\n";
        }
        IR += elselabel + ":\n";

        if (stmt.elseBranch != null) {
            stmt.elseBranch.accept(this);
            IR += endLabel + ":\n";
        }

        return null;
    }

    @Override
    public Void visitPrintStmt(Print stmt) {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'visitPrintStmt'");
    }

    @Override
    public Void visitVarStmt(Var stmt) {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'visitVarStmt'");
    }

    @Override
    public Void visitWhileStmt(While stmt) {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'visitWhileStmt'");
    }
}
