grammar MicroC;

// parser
program : translation_unit EOF ;

translation_unit
    : external_declaration
    | translation_unit external_declaration
    ;

external_declaration
    : function_definition
    | declaration
    ;

function_definition
    : function_def_header function_body
    ;

function_def_header
    : return_type identifier '(' parameters_def ')'
    ;

return_type
    : type
    | 'void'
    ;

parameters_def
    : parameter_def_list
    | 'void'
    ;

parameter_def_list
    : type identifier
    | parameter_def_list ',' type identifier
    ;

function_body
    : '{' declarations statement_list '}'
    ;

declarations
    : declarations declaration
    |
    ;

declaration
    : variable_declaration
    | function_declaration
    ;

variable_declaration
    : type identifier_list ';'
    ;

function_declaration
    : return_type identifier '(' parameters_decl ')' ';'
    ;

parameters_decl
    : parameter_decl_list
    | parameter_decl_list ',' '...'
    | 'void'
    ;

parameter_decl_list
    : parameter_decl_spec
    | parameter_decl_list ',' parameter_decl_spec
    ;

parameter_decl_spec
    : type identifier
    | 'char' '*' identifier
    ;

statement_list
    : statement_list statement
    | statement
    ;

statement
    : expression ';'
    | 'return' ';'
    | 'return' expression ';'
    | 'while' '(' expression ')' statement
    | 'repeat' statement 'until' '(' expression ')' ';'
    | 'if' '(' expression ')' statement
    | 'if' '(' expression ')' statement 'else' statement
    | '{' statement_list '}'
    | 'break' ';'
    | 'continue' ';'
    ;

expression
    : equality_expression '=' equality_expression
    | equality_expression
    ;

equality_expression
    : relational_expression eq_op relational_expression
    | relational_expression
    ;

relational_expression
    : simple_expression rel_op simple_expression
    | simple_expression
    ;

simple_expression
    : simple_expression add_op term
    | term
    ;

term
    : term mul_op factor
    | factor
    ;

factor
    : constant
    | identifier
    | '(' expression ')'
    | add_op factor
    | identifier '(' expression_list ')'
    | identifier '(' ')'
    ;

constant
    : string_constant
    | numeric_constant
    | char_constant
    ;

numeric_constant
    : integer_constant
    ;

expression_list
    : expression
    | expression_list ',' expression
    ;

identifier_list
    : identifier
    | identifier_list ',' identifier
    ;

type
    : 'int'
    | 'char'
    ;

// Puente.
identifier       : IDENTIFIER ;
integer_constant : INTEGER_CONSTANT ;
string_constant  : STRING_CONSTANT ;
char_constant    : CHAR_CONSTANT ;

eq_op  : '==' | '!=' ;
rel_op : '<' | '<=' | '>' | '>=' ;
add_op : '+' | '-' ;
mul_op : '*' | '/' ;

// lexeer
IDENTIFIER       : [a-zA-Z_] [a-zA-Z_0-9]* ;

INTEGER_CONSTANT : '0' [xX] [0-9a-fA-F]+
                 | [0-9]+
                 ;

CHAR_CONSTANT    : '\'' ~['\r\n] '\'' ;

STRING_CONSTANT  : '"' ( '\\' ["n\\] | ~["\\\r\n] )* '"' ;

WS      : [ \t\r\n]+ -> skip ;
COMMENT : '/*' .*? '*/' -> skip ;
