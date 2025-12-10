package dk.sdu.imada.teaching.compiler.fs25.vvpl.analysis.functions;

import dk.sdu.imada.teaching.compiler.fs25.vvpl.analysis.SymbolTable;
import dk.sdu.imada.teaching.compiler.fs25.vvpl.ast.Stmt;

public class Function {
    public final Stmt body;
    public final SymbolTable<Object> arguments;
    
    public Function(Stmt body, SymbolTable<Object> arguments) {
        this.body = body;
        this.arguments = arguments;
    }
}