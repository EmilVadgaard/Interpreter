package splClass.scan;

public enum TokenType {
	// Single-character tokens
	LEFT_PAREN,
	RIGHT_PAREN,
	// LEFT_BRACKET,
	// RIGHT_BRACKET,
	LEFT_BRACE,
	RIGHT_BRACE,
	SEMICOLON,
	PLUS,
	MINUS,
	MULT,
	// One or two character tokens
	SLASH,
	NOT_EQUALS,
	EQUALS,
	ASSIGNEMENT,
	NOT,
	LESS_THAN,
	GREATER_THAN,
	LESS_EQUAL,
	GREATER_EQUAL,
	AND,
	OR,
	// fill with:
	// Literals
	STRING,
	NUMBER,
	IDENTIFIER,
	// Keywords
	TRUE,
	FALSE,
	VAR,
	IF,
	PRINT,
	ELSE,
	WHILE,
	FUNC,
	RETURN,
	COMMA,
	///////////////////////
	// End-of-file
	EOF
}
