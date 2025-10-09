package dk.sdu.imada.teaching.compiler.fs25.vvpl.parse;

import java.util.ArrayList;
import java.util.List;

import dk.sdu.imada.teaching.compiler.fs25.vvpl.ast.Expr;
import dk.sdu.imada.teaching.compiler.fs25.vvpl.ast.Stmt;
import dk.sdu.imada.teaching.compiler.fs25.vvpl.ast.expr.AssignExpr;
import dk.sdu.imada.teaching.compiler.fs25.vvpl.ast.expr.BinaryExpr;
import dk.sdu.imada.teaching.compiler.fs25.vvpl.ast.expr.GroupingExpr;
import dk.sdu.imada.teaching.compiler.fs25.vvpl.ast.expr.VariableExpr;
import dk.sdu.imada.teaching.compiler.fs25.vvpl.ast.expr.LiteralExpr;
import dk.sdu.imada.teaching.compiler.fs25.vvpl.ast.expr.UnaryExpr;
import dk.sdu.imada.teaching.compiler.fs25.vvpl.ast.stmt.BlockStmt;
import dk.sdu.imada.teaching.compiler.fs25.vvpl.ast.stmt.ExprStmt;
import dk.sdu.imada.teaching.compiler.fs25.vvpl.ast.stmt.IfStmt;
import dk.sdu.imada.teaching.compiler.fs25.vvpl.ast.stmt.PrintStmt;
import dk.sdu.imada.teaching.compiler.fs25.vvpl.ast.stmt.VarDecl;
import dk.sdu.imada.teaching.compiler.fs25.vvpl.ast.stmt.WhileStmt;
import dk.sdu.imada.teaching.compiler.fs25.vvpl.scan.Token;
import dk.sdu.imada.teaching.compiler.fs25.vvpl.scan.TokenType;

/**
 * @author Victor Gøth Ellefsen, Emil Vadgaard Nielsen
 * @version CompilerConstruction FT 2025
 */

public class Parser {

    private List<Token> tokens;

    private List<Stmt> statements;

    private int current = 0;

    public Parser(List<Token> tokens) {
        this.tokens = tokens;
    }

    public List<Stmt> parse() {
        statements = new ArrayList<>();

        // DO STUFF
        while (!isAtEnd()) {
            try {
                statements.add(decl());
            } catch (RuntimeException e) {
                synchronize();
            }
        }

        consume(TokenType.EOF);

        return statements;
    }

    private Stmt decl() {
        if (peek().type.equals(TokenType.VAR))
            return varDecl();
        return statement();
    }

    private void synchronize() {
        boolean syncPointFound = false;
        while (!syncPointFound) {
            switch (peek().type) {
                case TokenType.IF:
                case TokenType.WHILE:
                case TokenType.PRINT:
                case TokenType.LEFT_BRACE:
                case TokenType.VAR:
                case TokenType.EOF:
                    syncPointFound = true;
                    break;
                case TokenType.RIGHT_BRACE:
                case TokenType.SEMICOLON:
                    current++;
                    syncPointFound = true;
                    break;
            }
            if (!syncPointFound)
                current++;
            if (isAtEnd())
                syncPointFound = true;
        }
    }

    private Stmt varDecl() {
        consume(TokenType.VAR);
        Token id = peek();
        consume(TokenType.IDENTIFIER);
        consume(TokenType.TYPE_DEF);
        Token type = peek();
        consumeTypes();
        Expr expr = null;
        if (peek().type.equals(TokenType.ASSIGN)) {
            consume(TokenType.ASSIGN);
            expr = expression();
        }
        if (peek().type.equals(TokenType.MINUS)) {
            consume(TokenType.MINUS);
        }
        consume(TokenType.SEMICOLON);

        return new VarDecl(id, type, expr);
    }

    private Stmt statement() {

        switch (peek().type) {
            case TokenType.IF:
                return ifStatement();
            case TokenType.PRINT:
                return printStatement();
            case TokenType.WHILE:
                return whileStatement();
            case TokenType.LEFT_BRACE:
                return blockStatement();
            default:
                return expressionStatement();
        }
    }

    private Expr expression() {
        if (peekNext().type.equals(TokenType.ASSIGN)) {
            Token id = peek();
            consume(TokenType.IDENTIFIER);
            consume(TokenType.ASSIGN);
            Expr expr = expression();

            return new AssignExpr(id, expr);
        } else {
            return logicOr();
        }
    }

    private Expr logicOr() {
        Expr left = logicAnd();
        Token op = null;
        Expr right = null;
        while (peek().type.equals(TokenType.OR)) {
            op = peek();
            consume(TokenType.OR);
            right = logicAnd();
        }

        return new BinaryExpr(left, op, right);
    }

    private Expr logicAnd() {
        Expr left = equality();
        Token op = null;
        Expr right = null;
        while (peek().type.equals(TokenType.AND)) {
            op = peek();
            consume(TokenType.OR);
            right = equality();
        }

        return new BinaryExpr(left, op, right);
    }

    private Expr equality() {
        Expr left = comparison();
        Token op = null;
        Expr right = null;
        while (peek().type.equals(TokenType.NOT_EQUALS)
                || peek().type.equals(TokenType.EQUALS)) {
            op = peek();
            consume(op.type);
            right = comparison();
        }

        return new BinaryExpr(left, op, right);
    }

    private Expr comparison() {
        Expr left = term();
        Token op = null;
        Expr right = null;
        while (peek().type.equals(TokenType.GREATER)
                || peek().type.equals(TokenType.GREATER)
                || peek().type.equals(TokenType.LESS)
                || peek().type.equals(TokenType.LESS_EQUAL)) {
            op = peek();
            consume(op.type);
            right = term();
        }

        return new BinaryExpr(left, op, right);
    }

    private Expr term() {
        if (peek().type.equals(TokenType.PLUS)
                || peek().type.equals(TokenType.SUB)
                || peek().type.equals(TokenType.DIV)
                || peek().type.equals(TokenType.MULT)) {
            Token op = peek();
            consumeOperators();

            consume(TokenType.LEFT_PAREN);
            Expr left = term();
            Expr right = term();
            consume(TokenType.RIGHT_PAREN);

            return new BinaryExpr(left, op, right);
        }
        return unary();
    }

    private Expr unary() {
        if (peek().type.equals(TokenType.NOT) || peek().type.equals(TokenType.MINUS)) {
            Token op = peek();
            consume(op.type);
            Expr next = unary();
            return new UnaryExpr(next, op);
        }

        return call();
    }

    private Expr call() {
        return primary();
    }

    private Expr primary() {
        Token newType = null;
        if (peek().type.equals(TokenType.CAST)) {
            consume(TokenType.CAST);
            newType = peek();
            consumeTypes();
        }
        if (peek().type.equals(TokenType.LEFT_PAREN)) {
            consume(TokenType.LEFT_PAREN);
            Expr expr = expression();
            consume(TokenType.RIGHT_PAREN);
            return new GroupingExpr(newType, expr);
        } else if (peek().type.equals(TokenType.IDENTIFIER)) {
            Token id = peek();
            consume(TokenType.IDENTIFIER);
            return new VariableExpr(id, newType);
        } else {
            Token lit = peek();
            consumeLiterals();
            return new LiteralExpr(lit, newType);
        }
    }

    private Stmt expressionStatement() {
        Expr expr = expression();
        consume(TokenType.SEMICOLON);
        return new ExprStmt(expr);
    }

    private Stmt blockStatement() {
        List<Stmt> blockStatements = new ArrayList<>();
        consume(TokenType.LEFT_BRACE);
        while (!peek().type.equals(TokenType.RIGHT_BRACE)) {
            blockStatements.add(decl());
        }
        consume(TokenType.RIGHT_BRACE);

        return new BlockStmt(blockStatements);
    }

    private Stmt printStatement() {
        consume(TokenType.PRINT);
        Expr expr = expression();
        consume(TokenType.SEMICOLON);

        return new PrintStmt(expr);
    }

    private Stmt whileStatement() {
        consume(TokenType.WHILE);
        consume(TokenType.LEFT_PAREN);
        Expr expr = expression();
        consume(TokenType.RIGHT_PAREN);
        Stmt stmt = statement();

        return new WhileStmt(expr, stmt);
    }

    private Stmt ifStatement() {
        consume(TokenType.IF);
        consume(TokenType.LEFT_PAREN);
        Expr expr = expression();
        consume(TokenType.RIGHT_PAREN);
        Stmt thenBranch = statement();
        Stmt elseBranch = null;
        if (peek().type.equals(TokenType.ELSE)) {
            consume(TokenType.ELSE);
            elseBranch = statement();
        }

        return new IfStmt(expr, thenBranch, elseBranch);
    }

    private boolean consume(TokenType t) throws RuntimeException {
        if (t.equals(tokens.get(current).type)) {
            current++;
            return true;
        }
        //Temporary solution
        throw new RuntimeException(
                "Unrecognized token, expected: " + t.toString() + " got: " + tokens.get(current).type.toString());
    }

    private boolean consumeTypes() {
        if (tokens.get(current).type.equals(TokenType.BOOL_TYPE)) {
            current++;
            return true;
        }
        if (tokens.get(current).type.equals(TokenType.NUMBER_TYPE)) {
            current++;
            return true;
        }
        if (tokens.get(current).type.equals(TokenType.STRING_TYPE)) {
            current++;
            return true;
        }

        //Temporary solution
        throw new RuntimeException(
                "Unrecognized token, expected TYPE" + " got: " + tokens.get(current).type.toString());
    }

    private boolean consumeOperators() {
        if (tokens.get(current).type.equals(TokenType.PLUS)) {
            current++;
            return true;
        }
        if (tokens.get(current).type.equals(TokenType.SUB)) {
            current++;
            return true;
        }
        if (tokens.get(current).type.equals(TokenType.DIV)) {
            current++;
            return true;
        }
        if (tokens.get(current).type.equals(TokenType.MULT)) {
            current++;
            return true;
        }
        //Temporary solution
        throw new RuntimeException(
                "Unrecognized token, expected OPERATOR " + "got: " + tokens.get(current).type.toString());
    }

    private boolean consumeLiterals() {
        if (tokens.get(current).type.equals(TokenType.STRING)) {
            current++;
            return true;
        }
        if (tokens.get(current).type.equals(TokenType.NUMBER)) {
            current++;
            return true;
        }
        if (tokens.get(current).type.equals(TokenType.TRUE)) {
            current++;
            return true;
        }
        if (tokens.get(current).type.equals(TokenType.FALSE)) {
            current++;
            return true;
        }
        //Temporary solution
        throw new RuntimeException(
                "Unrecognized token, expected LITERAL " + "got: " + tokens.get(current).type.toString());
    }

    private Token peek() {
        return tokens.get(current);
    }

    private Token peekNext() {
        return tokens.get(current + 1);
    }

    private boolean isAtEnd() {
        return current >= tokens.size() - 1;
    }

}