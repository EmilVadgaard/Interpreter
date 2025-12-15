#Interpreter
##Functional (done)

###Binary

Greater
Greater_equal (true and or false)
Not_equal (true and or false)
AND / OR

###Cast
cast string to number
cast bool (true and false)

###Grouping
cast and not cast

###Literal
cast

###Unary
NOT and Minus

###ReturnStmt
return null

##Error (done)

###Binary
Divide by 0 (done)
###Cast
cast error (invalid string to number) (done)

#Type analyser
##Functional

###Binary
    examined file: expression_typeError.in
        line 3: Operator 'add' can only be applied to numerical values
        line 3: Variable c declared as: BOOL is not compatible with expression type of: NUMBER
        line 6: Expected BOOL in condition of if-statement, got STRING
        line 7: Variable d declared as: STRING is not compatible with expression type of: NUMBER
        line 10: Variable e declared as: STRING is not compatible with expression type of: BOOL
        line 13: Left side (type NUMBER) does not match right side (typeBOOL) of expression (line
        line 15: Type NUMBER doesn't match expression type BOOL)

    We report both errors on line 3
    
###Cast (done)
cast from boolean to string
cast from same to same

##Error
###Binary (done)
-Arithmetic where atleast one side is not a number
-Comparison where atleast one side is not a number
-Logical where atleast one side is not a boolean

###Unary (done)
Unary negate non boolean or non number

###Cast (semi-done)
test incompatible types


###Return 
try to return wrong type (done)


###While (done)
condition type is not bool

#Scope
##Functional



##Errors

###Unreachable code (done)
###Return outside of function
###Redeclare variable
###Non initialized declaration
###Nested function definition
###Call undefined function
###Call not enough arguments
###no return in function with return type (maybe)