package dk.sdu.imada.teaching.compiler.fs25.vvpl.scan;

import java.util.HashMap;

//import static scan.TokenType.*;

import java.util.LinkedList;
import java.util.List;
import java.util.Map;

/**
 * @author Sandra Greiner
 * @version CompilerConstruction FT 2025
 */

public class Scanner {

    private static final Map<String, TokenType> keywords;
	static {
		keywords = new HashMap<>();
        
        // Keyword
        keywords.put("variable", TokenType.VAR);
        keywords.put("has_type", TokenType.TYPE);
        keywords.put("is", TokenType.ASSIGN);
        keywords.put("function", TokenType.FUNCTION);
        keywords.put("cast_to", TokenType.CAST_TYPE);
        keywords.put("write_to_console", TokenType.PRINT);
        keywords.put("true", TokenType.TRUE);
        keywords.put("false", TokenType.FALSE);
        
        // Logic
        keywords.put("OR", TokenType.OR);
        keywords.put("AND", TokenType.AND);
        
        // Equality
		keywords.put("EQUALS", TokenType.EQUALS);
        keywords.put("NOT_EQUALS", TokenType.NOT_EQUALS);
        keywords.put("GREATER", TokenType.GREATER);
        keywords.put("GREATER_EQUAL", TokenType.GREATER_EQUAL);
        keywords.put("LESS", TokenType.LESS);
        keywords.put("LESS_EQUAL", TokenType.LESS_EQUAL);

        // Arithmetic
        keywords.put("add", TokenType.ADD);
        keywords.put("subtract", TokenType.SUB);
        keywords.put("divide", TokenType.DIV);
        keywords.put("multiply", TokenType.MULT);

        // Expression
        keywords.put("if", TokenType.IF);
        keywords.put("else", TokenType.ELSE);
        keywords.put("loop_while", TokenType.WHILE);
        keywords.put("return", TokenType.RETURN);

        // Misc
        keywords.put("NOT", TokenType.NOT);

        // Types
        keywords.put("Number", TokenType.TYPE_NUMBER);
        keywords.put("String", TokenType.TYPE_STRING);
        keywords.put("Bool", TokenType.TYPE_BOOL);

	}

    private final String inputString;
    private final List<Token> tokens =  new LinkedList<>();
    // Scanning state
    private int start = 0;
    private int current = 0;
    private int line = 1;

    public Scanner(String inputString) {
        this.inputString = inputString;
    }

    public List<Token> scanTokens() {
        while (!isAtEnd()) {
			start = current;
			scanToken();
		}
		tokens.add(new Token(TokenType.EOF, "", null, line));
        
        return tokens;
    }

    private void scanToken() {
        char c = advance();
        switch (c) {
            // White spaces
            case ' ', '\t', '\r':
                break;
            case '\n':
                line++;
                break;

            // Single characters
            case '(':
                tokens.add(new Token(TokenType.LEFT_PAREN, "(", null, line));
                break;
            case ')':
                tokens.add(new Token(TokenType.RIGHT_PAREN, ")", null, line));
                break;
            case '{':
                tokens.add(new Token(TokenType.LEFT_BRACKET, "{", null, line));
                break;
            case '}':
                tokens.add(new Token(TokenType.RIGHT_BRACKET, "}", null, line));
                break;
            case ';':
                tokens.add(new Token(TokenType.SEMI_COLON, ";", null, line));
                break;
            case '#':
                while (!isAtEnd() && advance() != '\n') ; // Ignore remaining characters on this line
                line++;
                break;
            case '\"':
                string();
                break;
            
            default:
                if (c == '-' || Character.isDigit(c)){
                    number(c);
                }
        }
    }

    //////////////////////////////////////////////////////////////////////
    // helper methods
    //////////////////////////////////////////////////////////////////////
    private char advance() {
        return inputString.charAt(current++);
    }

    private void number(char first){
        boolean dotOccoured = false;

        while (Character.isDigit(peekNext()) || peekNext() == '.'){
            if (peekNext() == '.') {
                if (dotOccoured) ;//error
                else dotOccoured = true;
            } 
            advance();
        }

        String subString = inputString.substring(start, current-1);

        tokens.add(new Token(TokenType.LITERAL_NUMBER, 
                    subString, 
                    Double.parseDouble(subString), 
                    line));
    }

    private void string(){
        boolean newlineOccoured = false;

        while (advance() != '\"' && !isAtEnd()) {
            if (peek() == '\n' && !newlineOccoured){
                newlineOccoured = true;
                line++;
            } else if(peek() == '\n' && newlineOccoured) {
                //error
            }
            
        }

        tokens.add(new Token(TokenType.LITERAL_STRING, 
                    inputString.substring(start, current-1), 
                    inputString.substring(start+1, current-2),
                    line));
    }
    /*
    private void string(){
        boolean newlineOccoured = false;

        while (peek() != '\"' && !isAtEnd()) {
            if (peekNext() == '\n' && !newlineOccoured){
                newlineOccoured = true;
                line++;
            } else if(peek() == '\n' && newlineOccoured) {
                //error
            }
            advance();
            
        }

        tokens.add(new Token(TokenType.LITERAL_STRING, 
                    inputString.substring(start, current-1), 
                    inputString.substring(start+1, current-2),
                    line));
    }
     */

    private char peek() {
        if (isAtEnd())
            return '\0';
        return inputString.charAt(current);
    }

    private char peekNext() {
        if (current+1 >= inputString.length())
            return '\0';
        return inputString.charAt(current + 1);
    }

    private boolean isAtEnd() {
        return current >= inputString.length();
    }
}
