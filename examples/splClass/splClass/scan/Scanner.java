package splClass.scan;

import static splClass.scan.TokenType.AND;
import static splClass.scan.TokenType.ELSE;
import static splClass.scan.TokenType.EOF;
import static splClass.scan.TokenType.FALSE;
import static splClass.scan.TokenType.FUNC;
import static splClass.scan.TokenType.IF;
import static splClass.scan.TokenType.LEFT_PAREN;
import static splClass.scan.TokenType.NOT;
import static splClass.scan.TokenType.NOT_EQUALS;
import static splClass.scan.TokenType.PRINT;
import static splClass.scan.TokenType.RETURN;
import static splClass.scan.TokenType.SLASH;
import static splClass.scan.TokenType.STRING;
import static splClass.scan.TokenType.TRUE;
import static splClass.scan.TokenType.VAR;
import static splClass.scan.TokenType.WHILE;
import static splClass.scan.TokenType.COMMA;

// import static spl.scan.TokenType.*;

import java.util.HashMap;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;

import splClass.Spl;
import splClass.scan.Token;
import splClass.scan.TokenType;

/**
 * Implements a hand-written scanner with error handling and character-wise
 * reading.
 * 
 * @author Compiler Construction
 * @version Efterar 2025
 * 
 */
public class Scanner {
	// Keyword-map
	private static final Map<String, TokenType> keywords;
	static {
		keywords = new HashMap<>();
		// add the keywords
		keywords.put("TRUE", TRUE);
		keywords.put("FALSE", FALSE);
		keywords.put("VAR", VAR);
		keywords.put("IF", IF);
		keywords.put("PRINT", PRINT);
		keywords.put("ELSE", ELSE);
		keywords.put("WHILE", WHILE);
		keywords.put("func", FUNC);
		keywords.put("return", RETURN);
		// todo make strings lowercase
	}

	// In and output
	private final String source;
	private final List<Token> tokens = new LinkedList<>();

	// Scan state
	private int start = 0;
	private int current = 0;
	private int line = 1;

	public Scanner(String source) {
		this.source = source;
	}

	// Scan tokens
	public List<Token> scanTokens() {
		while (!isAtEnd()) {
			// We are at the beginning of the next lexeme.
			start = current;
			scanToken();
		}
		tokens.add(new Token(EOF, "", null, line));
		return tokens;
	}

	// Scan token
	private void scanToken() {
		char c = advance();
		// remember group assign deadline friday
		switch (c) {
			// white spaces
			case ' ':
			case '\r':
				break;
			case '\n':
				line++;
				break;
			// single-char-tokens
			case '(':
				tokens.add(new Token(LEFT_PAREN, "(", null, line));
				break;
			case ',':
				tokens.add(new Token(COMMA, ",", null, line));
				break;
			// TODO

			// tokens of multiple tokens
			case '/':
				if (match('/')) {
					// comment
					while (!isAtEnd() && advance() != '\n')
						;
					line++;
				} else {
					tokens.add(new Token(SLASH, "/", null, line));
				}
				break;
			case '!':
				if (match('=')) {
					// !=
					tokens.add(new Token(NOT_EQUALS, "!=", null, line));
				} else {
					// !
					tokens.add(new Token(NOT, "!", null, line));
				}
				break;
			case '&':
				if (!match('&')) {
					Spl.error(line, "did not find & for &&");
					return;
				}
				tokens.add(new Token(AND, "&&", null, line));
				break;
			// string
			case '"':
				// TODO move into string()
				while (!isAtEnd() && advance() != '"') {
					if (source.charAt(current - 1) == '\n') {
						line++;
					}
				}

				if (isAtEnd()) {
					Spl.error(line, "no closing \" for string");
					return;
				}
				tokens.add(new Token(
						STRING,
						source.substring(start, current),
						source.substring(start + 1, current - 1),
						line));
				break;
			// numbers: one way to do it
			case '0':
			case '1':
				// ...
			case '9':
				// ...
				break;
			// literals
			default:

		}
	}

	private void identifier() {
	}

	private void number() {

	}

	private void string() {

	}

	private char advance() {
		return source.charAt(current++);
	}

	private boolean match(char expected) {
		if (peek() == expected) {
			current++;
			return true;
		}
		return false;
	}

	private char peek() {
		if (isAtEnd())
			return '\0';
		return source.charAt(current);
	}

	private boolean isAtEnd() {
		return current >= source.length();
	}
}
