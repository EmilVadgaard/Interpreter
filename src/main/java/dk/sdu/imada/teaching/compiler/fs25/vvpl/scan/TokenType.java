package dk.sdu.imada.teaching.compiler.fs25.vvpl.scan;

/**
 * @author Sandra Greiner
 * @version CompilerConstruction FT 2025
 */

public enum TokenType {
    // Single-character tokens
    LEFT_BRACKET, RIGHT_BRACKET,
    LEFT_PAREN, RIGHT_PAREN,
    SEMI_COLON,

    //Keyword 
    VAR, TYPE, ASSIGN, FUNCTION, CAST_TYPE, PRINT,

    //Logic and 
    OR, AND, 

    //Equality Keywords
    EQUALS, NOT_EQUALS, GREATER, GREATER_EQUAL, LESS, LESS_EQUAL,

    //Arithmetic keywords
    DIV, ADD, SUB, MULT,

    //Expression Keywords
    IF, ELSE, WHILE, RETURN, 

    //Misc Keywords
    NOT, 

    //Literal
    LITERAL_STRING, LITERAL_NUMBER, TRUE, FALSE,

    //TYPES
    TYPE_STRING, TYPE_NUMBER, TYPE_BOOL,

    //Idetifier
    IDENTIFIER, 

    // TODO add the token types
    // End-of-file
    EOF
}
