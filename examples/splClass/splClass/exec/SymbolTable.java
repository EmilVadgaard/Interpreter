package splClass.exec;

import java.util.HashMap;
import java.util.Map;

import splClass.scan.Token;

public class SymbolTable {
    private Map<String, Object> symbols = new HashMap<>();
    public SymbolTable outer = null;

    public SymbolTable() {
    }

    public SymbolTable(SymbolTable outer) {
        this.outer = outer;
    }

    // creation
    public void creation(String symbol) throws SymbolTableException {
        if (symbols.containsKey(symbol)) {
            throw new SymbolTableException();
        }
        symbols.put(symbol, null);
    }

    // update

    public void update(String symbol, Object value) throws SymbolTableException {

        if (symbols.containsKey(symbol)) {
            symbols.put(symbol, value);
        } else if (outer != null) {
            outer.update(symbol, value);
        } else {
            // shouldn't happen since we already scope checked
            throw new SymbolTableException();
        }
    }

    // get value
    public Object getValue(String Symbol) throws SymbolTableException {

        if (symbols.containsKey(Symbol)) {
            return symbols.get(Symbol);
        } else if (outer != null) {
            return outer.getValue(Symbol);
        } else {
            // shouldn't happen since we already scope checked
            throw new SymbolTableException();
        }

    }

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

class SymbolTableException extends RuntimeException {
    // TODO create constructor with string for cause
}