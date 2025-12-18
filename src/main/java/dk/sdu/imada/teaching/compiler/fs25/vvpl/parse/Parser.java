package dk.sdu.imada.teaching.compiler.fs25.vvpl.parse;

import java.util.ArrayList;
import java.util.LinkedList;
import java.util.List;

import dk.sdu.imada.teaching.compiler.fs25.vvpl.ErrorTypeStrings;
import dk.sdu.imada.teaching.compiler.fs25.vvpl.VVPLException;
import dk.sdu.imada.teaching.compiler.fs25.vvpl.ast.Expr;
import dk.sdu.imada.teaching.compiler.fs25.vvpl.ast.Stmt;
import dk.sdu.imada.teaching.compiler.fs25.vvpl.ast.expr.AssignExpr;
import dk.sdu.imada.teaching.compiler.fs25.vvpl.ast.expr.BinaryExpr;
import dk.sdu.imada.teaching.compiler.fs25.vvpl.ast.expr.CallExpr;
import dk.sdu.imada.teaching.compiler.fs25.vvpl.ast.expr.GroupingExpr;
import dk.sdu.imada.teaching.compiler.fs25.vvpl.ast.expr.VariableExpr;
import dk.sdu.imada.teaching.compiler.fs25.vvpl.ast.expr.LiteralExpr;
import dk.sdu.imada.teaching.compiler.fs25.vvpl.ast.expr.UnaryExpr;
import dk.sdu.imada.teaching.compiler.fs25.vvpl.ast.stmt.BlockStmt;
import dk.sdu.imada.teaching.compiler.fs25.vvpl.ast.stmt.ExprStmt;
import dk.sdu.imada.teaching.compiler.fs25.vvpl.ast.stmt.FuncDecl;
import dk.sdu.imada.teaching.compiler.fs25.vvpl.ast.stmt.IfStmt;
import dk.sdu.imada.teaching.compiler.fs25.vvpl.ast.stmt.ParamStmt;
import dk.sdu.imada.teaching.compiler.fs25.vvpl.ast.stmt.PrintStmt;
import dk.sdu.imada.teaching.compiler.fs25.vvpl.ast.stmt.ReturnStmt;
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

    private List<String> parseErrors = new LinkedList<>();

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
            } catch (ParseException e) {
                parseErrors.add("line " + e.line + ": " + e.getMessage());
                synchronize();
            }
        }

        consume(TokenType.EOF);

        if (!parseErrors.isEmpty()) {
            throw new VVPLException(parseErrors, ErrorTypeStrings.PARSE_ERROR);
        } else {
            return statements;
        }
    }

    private Stmt decl() {
        if (peek().type.equals(TokenType.VAR))
            return varDecl();
        else if (peek().type.equals(TokenType.FUNCTION))
            return funcDecl();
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
                case TokenType.RETURN:
                case TokenType.VAR:
                case TokenType.EOF:
                    syncPointFound = true;
                    break;
                case TokenType.RIGHT_BRACE:
                case TokenType.SEMICOLON:
                    current++;
                    syncPointFound = true;
                    break;
                default:
                    break;
            }
            if (!syncPointFound)
                current++;
        }
    }

    private Stmt varDecl() {
        int line = peek().line;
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
        consume(TokenType.SEMICOLON);

        return new VarDecl(id, type, expr, line);
    }

    private Stmt funcDecl() {
        int line = peek().line;
        consume(TokenType.FUNCTION);
        Token id = peek();
        consume(TokenType.IDENTIFIER);
        consume(TokenType.LEFT_PAREN);
        // Has params
        List<Stmt> params = null;
        if (peek().type.equals(TokenType.IDENTIFIER)) {
            params = parameters();
        }
        consume(TokenType.RIGHT_PAREN);
        Token type = null;
        if (peek().type.equals(TokenType.TYPE_DEF)) {
            consume(TokenType.TYPE_DEF);
            type = peek();
            consumeTypes();
        }
        Stmt body = blockStatement();
        return new FuncDecl(id, params, type, body, line);
    }

    private List<Stmt> parameters() {
        int line = peek().line;
        List<Stmt> params = new ArrayList<>();
        do {
            Token id = peek();
            consume(TokenType.IDENTIFIER);
            consume(TokenType.TYPE_DEF);
            Token type = peek();
            consumeTypes();
            params.add(new ParamStmt(id, type, line));
        } while (consumeIf(TokenType.COMMA));
        return params;
    }

    private Stmt statement() {
        if (peek().type == TokenType.EOF)
            throw new ParseException("Unexpected end-of-file", peek().line - 1);
        switch (peek().type) {
            case TokenType.IF:
                return ifStatement();
            case TokenType.PRINT:
                return printStatement();
            case TokenType.WHILE:
                return whileStatement();
            case TokenType.LEFT_BRACE:
                return blockStatement();
            case TokenType.RETURN:
                return returnStatement();
            default:
                return expressionStatement();
        }
    }

    private Expr expression() {
        if (peek().type == TokenType.EOF)
            throw new ParseException("Unexpected end-of-file", peek().line - 1);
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
            consume(TokenType.AND);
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
                || peek().type.equals(TokenType.GREATER_EQUAL)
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
        Expr primary = primary();
        if (peek().type.equals(TokenType.LEFT_PAREN)) {
            int line = peek().line;
            consume(TokenType.LEFT_PAREN);
            List<Expr> args = new LinkedList<>();
            if (!peek().type.equals(TokenType.RIGHT_PAREN)) {
                args = arguments();
            }
            consume(TokenType.RIGHT_PAREN);
            return new CallExpr(primary, args, line);
        } else {
            return primary;
        }
    }

    private List<Expr> arguments() {
        List<Expr> args = new ArrayList<Expr>();
        do {
            Expr e = expression();
            args.add(e);
        } while (consumeIf(TokenType.COMMA));
        return args;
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
        } else if (peek().type.equals(TokenType.STRING)
                || peek().type.equals(TokenType.NUMBER)
                || peek().type.equals(TokenType.TRUE)
                || peek().type.equals(TokenType.FALSE)) {
            Token lit = peek();
            consumeLiterals();
            return new LiteralExpr(lit, newType);
        } else {
            throw new ParseException("Unrecognized token, expected expression but got: " + peek().type, peek().line);
        }
    }

    private Stmt expressionStatement() {
        int line = peek().line;
        Expr expr = expression();
        consume(TokenType.SEMICOLON);
        return new ExprStmt(expr, line);
    }

    private Stmt blockStatement() {
        int line = peek().line;
        List<Stmt> blockStatements = new ArrayList<>();
        consume(TokenType.LEFT_BRACE);
        while (!isAtEnd() && !peek().type.equals(TokenType.RIGHT_BRACE)) {
            try {
                blockStatements.add(decl());
            } catch (ParseException e) {
                parseErrors.add("line " + e.line + ": " + e.getMessage());
                synchronize();
            }
        }
        consume(TokenType.RIGHT_BRACE);
        return new BlockStmt(blockStatements, line);
    }

    private Stmt printStatement() {
        int line = peek().line;
        consume(TokenType.PRINT);
        Expr expr = expression();
        consume(TokenType.SEMICOLON);

        return new PrintStmt(expr, line);
    }

    private Stmt whileStatement() {
        int line = peek().line;
        consume(TokenType.WHILE);
        consume(TokenType.LEFT_PAREN);
        Expr expr = expression();
        consume(TokenType.RIGHT_PAREN);
        Stmt stmt = statement();

        return new WhileStmt(expr, stmt, line);
    }

    private Stmt ifStatement() {
        int line = peek().line;
        consume(TokenType.IF);
        consume(TokenType.LEFT_PAREN);
        Expr expr = expression();
        consume(TokenType.RIGHT_PAREN);

        if (peek().type.equals(TokenType.ELSE))
            throw new ParseException("Unrecognized token, expected then branch after if-statement", line);

        Stmt thenBranch = statement();
        Stmt elseBranch = null;
        if (peek().type.equals(TokenType.ELSE)) {
            consume(TokenType.ELSE);
            elseBranch = statement();
        }

        return new IfStmt(expr, thenBranch, elseBranch, line);
    }

    private Stmt returnStatement() {
        int line = peek().line;
        consume(TokenType.RETURN);
        Expr expr = null;
        if (!peek().type.equals(TokenType.SEMICOLON)) {
            expr = expression();
        }
        consume(TokenType.SEMICOLON);
        return new ReturnStmt(expr, line);
    }

    private void consume(TokenType t) {
        Token currentToken = peek();
        if (t.equals(currentToken.type)) {
            current++;
            return;
        }

        if (currentToken.type.equals(TokenType.EOF)) {
            throw new ParseException(
                    "Unrecognized token, expected: " + t.toString() + " got: " + peek().type.toString(),
                    currentToken.line - 1);
        } else {
            throw new ParseException(
                    "Unrecognized token, expected: " + t.toString() + " got: " + peek().type.toString(),
                    currentToken.line);
        }
    }

    private boolean consumeIf(TokenType t) {
        Token currentToken = peek();
        if (t.equals(currentToken.type)) {
            current++;
            return true;
        } else {
            return false;
        }
    }

    private boolean consumeTypes() {
        if (peek().type.equals(TokenType.BOOL_TYPE)) {
            current++;
            return true;
        }
        if (peek().type.equals(TokenType.NUMBER_TYPE)) {
            current++;
            return true;
        }
        if (peek().type.equals(TokenType.STRING_TYPE)) {
            current++;
            return true;
        }

        throw new ParseException(
                "Unrecognized token, expected TYPE" + " got: " + peek().type.toString(),
                peek().line);
    }

    private boolean consumeOperators() {
        if (peek().type.equals(TokenType.PLUS)) {
            current++;
            return true;
        }
        if (peek().type.equals(TokenType.SUB)) {
            current++;
            return true;
        }
        if (peek().type.equals(TokenType.DIV)) {
            current++;
            return true;
        }
        if (peek().type.equals(TokenType.MULT)) {
            current++;
            return true;
        }

        // This should not happen
        throw new ParseException(
                "Unrecognized token, expected arithmetic operator, but got: " + peek().type.toString(),
                peek().line);
    }

    private boolean consumeLiterals() {
        Token currentToken = peek();
        if (currentToken.type.equals(TokenType.STRING)) {
            current++;
            return true;
        }
        if (currentToken.type.equals(TokenType.NUMBER)) {
            current++;
            return true;
        }
        if (currentToken.type.equals(TokenType.TRUE)) {
            current++;
            return true;
        }
        if (currentToken.type.equals(TokenType.FALSE)) {
            current++;
            return true;
        }

        throw new ParseException(
                "Unrecognized token, expected LITERAL " + "got: " + peek().type.toString(),
                currentToken.line);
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

class ParseException extends RuntimeException {
    public final int line;

    public ParseException(String message, int line) {
        super(message);
        this.line = line;
    }

}