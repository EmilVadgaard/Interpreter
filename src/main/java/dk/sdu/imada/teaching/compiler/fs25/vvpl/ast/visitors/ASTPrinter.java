package dk.sdu.imada.teaching.compiler.fs25.vvpl.ast.visitors;

import dk.sdu.imada.teaching.compiler.fs25.vvpl.ast.Stmt;
import dk.sdu.imada.teaching.compiler.fs25.vvpl.ast.expr.Assign;
import dk.sdu.imada.teaching.compiler.fs25.vvpl.ast.expr.Binary;
import dk.sdu.imada.teaching.compiler.fs25.vvpl.ast.expr.GroupingExpr;
import dk.sdu.imada.teaching.compiler.fs25.vvpl.ast.expr.Identifier;
import dk.sdu.imada.teaching.compiler.fs25.vvpl.ast.expr.Literal;
import dk.sdu.imada.teaching.compiler.fs25.vvpl.ast.expr.Unary;
import dk.sdu.imada.teaching.compiler.fs25.vvpl.ast.stmt.BlockStmt;
import dk.sdu.imada.teaching.compiler.fs25.vvpl.ast.stmt.ExprStmt;
import dk.sdu.imada.teaching.compiler.fs25.vvpl.ast.stmt.IfStmt;
import dk.sdu.imada.teaching.compiler.fs25.vvpl.ast.stmt.PrintStmt;
import dk.sdu.imada.teaching.compiler.fs25.vvpl.ast.stmt.ReturnStmt;
import dk.sdu.imada.teaching.compiler.fs25.vvpl.ast.stmt.VarDecl;
import dk.sdu.imada.teaching.compiler.fs25.vvpl.ast.stmt.WhileStmt;
import dk.sdu.imada.teaching.compiler.fs25.vvpl.scan.TokenType;

/**
 * @author Emil Vadgaard Nielsen, Victor Gøth Ellefsen
 * @version CompilerConstruction FT 2025
 */

public class ASTPrinter implements ExprVisitor<String>, StmtVisitor<String> {

  private int indent;

  public ASTPrinter() {
    indent = 0;
  }

  public String print(Stmt stmt) {
    String res = stmt.accept(this);
    System.out.println(res);
    return res; 
    
    //return stmt.accept(this);
  }

  public String visit(VarDecl varDecl) {
    String out = "";
    out = addLine(out, "VarDecl");
    indent++;
    out = addLine(out, varDecl.ID.lexeme);
    out = addLine(out, varDecl.type.lexeme);

    if (varDecl.expr != null) {
      out = out.concat(varDecl.expr.accept(this));
    }

    indent--;
    return out;
  }

  public String visit(ExprStmt exprStmt) {
    String out = "";
    out = addLine(out, "ExprStmt");
    indent++;
    out = out.concat(exprStmt.expr.accept(this));
    indent--;
    return out;
  }

  public String visit(Assign assign) {
    String out = "";
    out = addLine(out, "AssignExpr");
    indent++;
    out = addLine(out, assign.ID.lexeme);
    out = out.concat(assign.expr.accept(this));
    indent--;
    return out;
  }

  public String visit(BlockStmt blockStmt) {
    String out = "";
    out = addLine(out, "BlockStmt");
    indent++;
    for (Stmt stmt : blockStmt.list) {
      out = out.concat(stmt.accept(this));
    }
    indent--;
    return out;
  }

  public String visit(IfStmt ifStmt) {
    String out = "";
    out = addLine(out, "IfStmt");
    indent++;
    out = out.concat(ifStmt.condition.accept(this));
    out = out.concat(ifStmt.thenBranch.accept(this));
    if (ifStmt.elseBranch != null) {
      out = out.concat(ifStmt.elseBranch.accept(this));
    }
    indent--;
    return out;
  }

  public String visit(WhileStmt whileStmt) {
    String out = "";
    out = addLine(out, "WhileStmt");
    indent++;
    out = out.concat(whileStmt.expr.accept(this));
    out = out.concat(whileStmt.stmt.accept(this));
    indent--;
    return out;
  }

  public String visit(PrintStmt printStmt) {
    String out = "";
    out = addLine(out, "PrintStmt");
    indent++;
    out = out.concat(printStmt.expr.accept(this));
    indent--;
    return out;
  }

  public String visit(ReturnStmt returnStmt) {
    throw new UnsupportedOperationException("not yet implemented");
  }

  public String visit(Binary binary) {
    String out = "";

    if (binary.op == null) {
      return binary.left.accept(this);
    }

    if (isLogical(binary.op.type)) {
      out = addLine(out, "LogicalExpr");
    } else {
      out = addLine(out, "BinaryExpr");
    }

    indent++;
    out = out.concat(binary.left.accept(this));

    out = addLine(out, binary.op.lexeme);
    out = out.concat(binary.right.accept(this));
    indent--;
    return out;
  }

  private boolean isLogical(TokenType op) {
    if (op.equals(TokenType.OR) || op.equals(TokenType.AND))
      return true;
    return false;
  }

  public String visit(Unary unary) {
    String out = "";
    out = addLine(out, "UnaryExpr");
    indent++;
    out = addLine(out, unary.operator.lexeme);
    out = out.concat(unary.expr.accept(this));
    indent--;
    return out;
  }

  public String visit(GroupingExpr groupingExpr) {
    String out = "";
    out = addLine(out, "GroupingExpr");
    indent++;
    if (groupingExpr.castType != null) {
      out = addLine(out, "Cast_To " + groupingExpr.castType.lexeme);
    }
    out = out.concat(groupingExpr.innerExpr.accept(this));
    indent--;
    return out;
  }

  public String visit(Identifier identifier) {
    String out = "";
    out = addLine(out, "VariableExpr");
    indent++;
    if (identifier.castType != null) {
      out = addLine(out, "Cast_To " + identifier.castType.lexeme);
    }
    out = addLine(out, identifier.value.lexeme);
    indent--;
    return out;
  }

  public String visit(Literal literal) {
    String out = "";
    out = addLine(out, "LiteralExpr");
    indent++;
    if (literal.castType != null) {
      out = addLine(out, "Cast_To " + literal.castType.lexeme);
    }
    if (literal.literal.type.equals(TokenType.NUMBER))
      out = addLine(out, literal.literal.literal.toString());
    else
      out = addLine(out, literal.literal.lexeme);
    indent--;
    return out;
  }

  private String addLine(String out, String str) {
    return out.concat("  ".repeat(indent) + str + "\n");
  }

  private String addCast(String out, String str) {
    int i;
    for (i = 0; i < out.length(); i++) {
      if (out.charAt(i) == '\n')
        break;
    }

    String left = out.substring(0, i+1);
    String right = out.substring(i+1, out.length());

    left = left.concat("  ".repeat(indent+1) + "Cast_To " + str + "\n");
    left = left.concat(right);

    return left;
  }

  

}
