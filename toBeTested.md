# Observationer
## parse-error med semicolon pis
hvis vi fixer denne her med et implicit semicolon, så fejler den anden
```
variable a2 has_type Bool is true 	# missing semicolon

a is add(b,c);
```
og den giver en fejl på `EQUA` og `false` fordi den forventer et semicolon (`EQUA` bliver parset som en identifier)

```
variable a has_type Bool is true EQUA false;
```

## Coverage
```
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
```
`MULT` får ikke begge "branches" checked, fordi den altid evaluerer til sand når den når dertil 

# Interpreter
## Functional (done)

### Binary

Greater
Greater_equal (true and or false)
Not_equal (true and or false)
AND / OR

### Cast
cast string to number
cast bool (true and false)

### Grouping
cast and not cast

### Literal
cast

### Unary
NOT and Minus

### ReturnStmt
return null

## Error (done)

### Binary
Divide by 0 (done)
### Cast
cast error (invalid string to number) (done)

# Type analyser
## Functional

### Binary
    examined file: expression_typeError.in
        line 3: Operator 'add' can only be applied to numerical values
        line 3: Variable c declared as: BOOL is not compatible with expression type of: NUMBER
        line 6: Expected BOOL in condition of if-statement, got STRING
        line 7: Variable d declared as: STRING is not compatible with expression type of: NUMBER
        line 10: Variable e declared as: STRING is not compatible with expression type of: BOOL
        line 13: Left side (type NUMBER) does not match right side (typeBOOL) of expression (line
        line 15: Type NUMBER doesn't match expression type BOOL)

    We report both errors on line 3
    
### Cast (done)
cast from boolean to string
cast from same to same

## Error
### Binary (done)
-Arithmetic where atleast one side is not a number
-Comparison where atleast one side is not a number
-Logical where atleast one side is not a boolean

### Unary (done)
Unary negate non boolean or non number

### Cast (semi-done)
test incompatible types


### Return 
try to return wrong type (done)


### While (done)
condition type is not bool

# Scope
## Functional



## Errors

### Unreachable code (done)
### Return outside of function (done)
### Redeclare variable (done)
### Non initialized declaration (done)
### Nested function definition (done)
### Call undefined function (done)
### Call not enough arguments (done)
### no return in function with return type (maybe)