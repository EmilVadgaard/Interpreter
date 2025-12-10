package dk.sdu.imada.teaching.compiler.fs25.vvpl.analysis.functions;

import java.util.List;

import dk.sdu.imada.teaching.compiler.fs25.vvpl.analysis.SymbolTable;
import dk.sdu.imada.teaching.compiler.fs25.vvpl.ast.Stmt;

public class Function {
    public final Stmt body;
    public final List<String> argumentNames;
    
    public Function(Stmt body, List<String> argumentNames) {
        this.body = body;
        this.argumentNames = argumentNames;
    }
}