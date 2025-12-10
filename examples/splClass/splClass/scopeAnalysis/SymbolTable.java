package splClass.scopeAnalysis;

import java.util.HashMap;
import java.util.Map;

import splClass.scan.Token;

public class SymbolTable {
    private Map<String, Token> symbols = new HashMap<>();
    public SymbolTable outer = null;

    public SymbolTable() {
    }

    public SymbolTable(SymbolTable outer) {
        this.outer = outer;
    }

    // put symbol
    public void put(String symbol, Token token) throws SymbolTableException {
        if (symbols.containsKey(symbol)) {
            throw new SymbolTableException();
        }
        symbols.put(symbol, token);
    }

    // get value

    // contains
    public boolean contains(String symbol) {
        if (symbols.containsKey(symbol)) {
            return true;
        }

        if (outer != null) {
            return outer.contains(symbol);
        }

        return false;
    }

}

class SymbolTableException extends Exception {
    // TODO create constructor with string for cause
}