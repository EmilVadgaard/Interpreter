package dk.sdu.imada.teaching.compiler.fs25.vvpl.scan;

import java.util.HashMap;

//import static scan.TokenType.*;

import java.util.LinkedList;
import java.util.List;
import java.util.Map;

import dk.sdu.imada.teaching.compiler.fs25.vvpl.ErrorTypeStrings;
import dk.sdu.imada.teaching.compiler.fs25.vvpl.VVPLException;

/**
 * @author Victor Gøth Ellefsen, Emil Vadgaard Nielsen
 * @version CompilerConstruction FT 2025
 */

public class Scanner {

    private static final Map<String, TokenType> keywords;
	static {
		keywords = new HashMap<>();
        
        // Keyword
        keywords.put("variable", TokenType.VAR);
        keywords.put("has_type", TokenType.TYPE_DEF);
        keywords.put("is", TokenType.ASSIGN);
        keywords.put("cast_to", TokenType.CAST);
        keywords.put("write_to_console", TokenType.PRINT);
        keywords.put("true", TokenType.TRUE);
        keywords.put("false", TokenType.FALSE);
        keywords.put("if", TokenType.IF);
        keywords.put("else", TokenType.ELSE);
        keywords.put("loop_while", TokenType.WHILE);
        keywords.put("function", TokenType.FUNCTION);
        keywords.put("return", TokenType.RETURN);
        
        // Logic
        keywords.put("OR", TokenType.OR);
        keywords.put("AND", TokenType.AND);
        keywords.put("NOT", TokenType.NOT);
        
        // Equality
		keywords.put("EQUALS", TokenType.EQUALS);
        keywords.put("NOT_EQUALS", TokenType.NOT_EQUALS);
        keywords.put("GREATER", TokenType.GREATER);
        keywords.put("GREATER_EQUAL", TokenType.GREATER_EQUAL);
        keywords.put("LESS", TokenType.LESS);
        keywords.put("LESS_EQUAL", TokenType.LESS_EQUAL);

        // Arithmetic
        keywords.put("add", TokenType.PLUS);
        keywords.put("subtract", TokenType.SUB);
        keywords.put("divide", TokenType.DIV);
        keywords.put("multiply", TokenType.MULT);

        // Types
        keywords.put("Number", TokenType.NUMBER_TYPE);
        keywords.put("String", TokenType.STRING_TYPE);
        keywords.put("Bool", TokenType.BOOL_TYPE);

	}

    List<String> scanErrors = new LinkedList<>();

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

        if (!scanErrors.isEmpty())
            throw new VVPLException(scanErrors, ErrorTypeStrings.SCAN_ERROR);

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
                addToken(TokenType.LEFT_PAREN, "(");
                break;
            case ')':
                addToken(TokenType.RIGHT_PAREN, ")");
                break;
            case '{':
                addToken(TokenType.LEFT_BRACE, "{");
                break;
            case '}':
                addToken(TokenType.RIGHT_BRACE, "}");
                break;
            case ';':
                addToken(TokenType.SEMICOLON, ";");
                break;
            case '-':
                addToken(TokenType.MINUS, "-");
                break;
            case '#':
                while (!isAtEnd() && advance() != '\n') ; // Ignore remaining characters on this line
                line++;
                break;
            case '\"':
                string();
                break;
            case ',':
                addToken(TokenType.COMMA, ",");    
                break;            
            default:
                if (Character.isDigit(c)) {
                    number(false);
                } else if (c == '.') {
                    number(true);
                } else if (Character.isLetter(c) || c == '_'){
                    identifier();
                } else {
                    error("Unexpected character '" + c + "'", line);
                }
        }
    }

    
    private void addToken(TokenType type, String lexeme){
        tokens.add(new Token(type, lexeme, null, line));
    }

    private void addToken(TokenType type, String lexeme, Double literal){
        tokens.add(new Token(type, lexeme, literal, line));
    }
    
    private char advance() {
        return inputString.charAt(current++);
    }

    private void number(boolean startDot){
        boolean dotOccoured = startDot;

        while (Character.isDigit(peek()) || peek() == '.'){
            if (peek() == '.') {
                if (dotOccoured) {
                    error("Multiple decimal points in number", line);
                    return;
                }
                else {
                    dotOccoured = true;
                }
            } 
            advance();
        }
        
        String wrongChars = "";
        while (!isAtEnd() && Character.isLetterOrDigit(peek())) {
            wrongChars += peek();
            advance();
        }
        if (!wrongChars.equals("")) {
            String multipleChars = wrongChars.length() == 1 ? "" : "s";
            error("Unexpected character" + multipleChars + " '" + wrongChars + "' in number", line);
            return;
        }

        String subString = inputString.substring(start, current);

        if (subString.equals(".")) {
            error("No digits after decimal point", line);
            return;
        }


        addToken(TokenType.NUMBER, 
                    subString,
                    Double.parseDouble(subString));
    }

    private void string(){
        boolean newlineOccoured = false;
        int startLine = line;

        while (!isAtEnd() && advance() != '\"') {
            if (peek() == '\n' && !newlineOccoured){
                newlineOccoured = true;
                line++;
            } else if(peek() == '\n') {
                error("String spans more than two lines", startLine);
                return;
            }
            
        }
        if (isAtEnd()) {
            error("Unexpected end-of-file", line);
            return;
        }

        tokens.add(new Token(TokenType.STRING, 
                    inputString.substring(start, current), 
                    inputString.substring(start+1, current-1),
                    startLine));
    }

    private void identifier(){

        while (Character.isLetterOrDigit(peek()) || peek() == '_'){
            advance();
        }

        String substring = inputString.substring(start, current);
        if (keywords.containsKey(substring)){
            addToken(keywords.get(substring), substring);
        } else {
            addToken(TokenType.IDENTIFIER, substring);
        }
    }

    private char peek() {
        if (isAtEnd())
            return '\0';
        return inputString.charAt(current);
    }

    private boolean isAtEnd() {
        return current >= inputString.length();
    }

    private void error(String message, int line) {
        scanErrors.add("line " + line + ": " + message);
    }
}

