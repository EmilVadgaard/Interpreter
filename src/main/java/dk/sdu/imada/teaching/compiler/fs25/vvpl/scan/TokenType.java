package dk.sdu.imada.teaching.compiler.fs25.vvpl.scan;

/**
 * @author Victor Gøth Ellefsen, Emil Vadgaard Nielsen
 * @version CompilerConstruction FT 2025
 */

public enum TokenType {
    // Single-character tokens
    LEFT_BRACE, RIGHT_BRACE,
    LEFT_PAREN, RIGHT_PAREN,
    SEMICOLON, COMMA,

    //Keyword 
    VAR, TYPE_DEF, ASSIGN, FUNCTION, CAST, PRINT,

    //Logic and 
    OR, AND, 

    //Equality Keywords
    EQUALS, NOT_EQUALS, GREATER, GREATER_EQUAL, LESS, LESS_EQUAL,

    //Arithmetic keywords
    DIV, PLUS, SUB, MULT, MINUS, 

    //Expression Keywords
    IF, ELSE, WHILE, RETURN, 

    //Misc Keywords
    NOT, 

    //Literal
    STRING, NUMBER, TRUE, FALSE,

    //TYPES
    STRING_TYPE, NUMBER_TYPE, BOOL_TYPE,

    //Idetifier
    IDENTIFIER, 

    // End-of-file
    EOF
}
