package splClass.parse;

import static splClass.scan.TokenType.*;

import java.util.ArrayList;
import java.util.LinkedList;
import java.util.List;

import splClass.Spl;
import splClass.ast.Expr;
import splClass.ast.Stmt;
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
import splClass.scan.Token;
import splClass.scan.TokenType;

public class Parser {
    List<Token> tokens;
    // init tokens inthe constructor

    List<Stmt> program = new LinkedList<>();

    int current = 0;

    public Parser(List<Token> tokens) {
        this.tokens = tokens;
    }

    public List<Stmt> parse() {

        while (tokens.size() > 0) {
            try {
                program.add(decl());
            } catch (ParseError e) {
                synchronise();
            }
        }
        return program;
    }

    private void synchronise() {
        // todo: what happens with end of file
        while (true) {
            switch (peek().type) {
                case IF:
                case WHILE:
                case PRINT:
                case LEFT_BRACE:
                case VAR:
                    return;

                case SEMICOLON:
                    current++;
                    return;

                default:
                    break;
            }
            current++;
        }
    }

    private Stmt decl() {
        if (match(VAR)) {
            // return vardecl
            consume(IDENTIFIER, "expected Identifier");
            Token id = previous();
            Expr expr = null;

            if (match(ASSIGNEMENT)) {
                expr = expr();

            }
            consume(SEMICOLON, "expected semicolon");

            return new VarDecl(id, expr);
        }

        if (match(FUNC)) {
            return funcDecl();
        }

        return stmt();
    }

    private Stmt stmt() {
        if (match(PRINT))
            return print();

        if (match(IF))
            return ifStmt();

        if (match(WHILE))
            return whileStmt();

        if (match(LEFT_BRACE))
            return block();

        if (match(RETURN))
            return ret();

        return exprStmt();
    }

    private Stmt print() {
        Expr value = expr();
        consume(SEMICOLON, "");
        return new PrintStmt(value);
    }

    private Stmt block() { // todo: allow syncs in blocks
        consume(LEFT_BRACE, "");
        List<Stmt> statements = new LinkedList<>();
        while (!match(RIGHT_BRACE) && !isAtEnd()) {
            statements.add(decl());
        }
        consume(RIGHT_BRACE, "");
        return new BlockStmt(statements);
    }

    private Stmt ifStmt() {
        consume(LEFT_PAREN, "");
        Expr cond = expr();
        consume(RIGHT_PAREN, "");

        Stmt thenBranch = stmt();
        Stmt elseBranch = null;
        if (match(ELSE)) {
            elseBranch = stmt();
        }
        return new IfStmt(cond, thenBranch, elseBranch);
    }

    private Stmt exprStmt() {
        Expr expr = expr();
        consume(SEMICOLON, null);

        return new ExprStmt(expr);
    }

    private Expr expr() {
        return assign();
    }

    private Expr assign() {
        Expr expr = or();

        if (match(ASSIGNEMENT)) {
            if (!(expr instanceof Identifier)) {
                // throw error
            } else {
                Token id = previous();
                expr = assign();

                return new Assign(id, expr);
            }

        }

        return expr;
    }

    public Expr or() {
        Expr left = and();

        while (match(OR)) {
            Token operator = previous();
            Expr right = and();
            left = new Logical(left, operator, right);
        }
        return left;
    }

    private Expr equality() {
        Expr left = comp();

        while (match(NOT_EQUALS) || match(EQUALS)) {
            Token op = previous();

            Expr right = comp();
            left = new Binary(left, op, right);
        }

        return left;
    }

    private Expr unary() {
        if (match(NOT) || match(MINUS)) {
            Token op = previous();
            Expr expr = unary();
            return new Unary(op, expr);
        }

        return call();
    }

    private Expr call() {
        Expr expr = primary();

        if (match(LEFT_PAREN)) {
            if (!(expr instanceof Identifier)) {
                throw new ParseError();
            }
            List<Expr> args = new ArrayList<>();

            while (!match(RIGHT_PAREN)) {
                args.add(expr());
                if (!match(COMMA)) {
                    break;
                }
            }

            consume(RIGHT_PAREN, ""); // very ugly don't do it like this, do it like we did in funcDecl()

            Token id = ((Identifier) expr).id;

            expr = new CallExpr(id, args);
        }

        return expr;
    }

    private Stmt ret() {
        consume(RETURN, "");
        Expr expr = null;

        if (!match(SEMICOLON)) {
            expr = expr();
            consume(SEMICOLON, "");
        }

        return new ReturnStmt(expr);

    }

    private Expr primary() {
        Expr expr;
        switch (peek().type) {
            case FALSE:
            case TRUE:
            case NUMBER:
            case STRING:
                expr = new Literals(peek());
                current++;
                return expr;

            case IDENTIFIER:
                expr = new Identifier(peek());
                current++;
                return expr;

            default:
                consume(LEFT_PAREN, null);
                expr = expr();
                consume(RIGHT_PAREN, null);
                return expr;

        }
    }

    private Stmt funcDecl() {
        consume(FUNC, "");

        Token id = consume(IDENTIFIER, "");

        consume(LEFT_PAREN, "");
        List<Token> params = null;
        if (match(IDENTIFIER)) {
            params = params();
        }

        consume(RIGHT_PAREN, "");

        Stmt block = block();

        return new FuncDeclStmt(id, params, block);

    }

    private List<Token> params() {
        List<Token> params = new ArrayList<>();

        do {
            params.add(consume(IDENTIFIER, ""));
        } while (match(COMMA));

        return params;
    }

    //
    Token peek() {
        return tokens.get(current);
    }

    Boolean match(TokenType t) {
        if (peek().type.equals(t)) {
            current++;
            return true;
        }
        return false;
    }

    Token consume(TokenType t, String message) {
        if (peek().type.equals(t)) {
            return tokens.get(current++);
        } else {
            Spl.error(current, message); // assume we change this to be correct
            throw new ParseError();
        }
    }

    private Token previous() {
        return tokens.get(current - 1);
    }

    private class ParseError extends RuntimeException {
    }
}
