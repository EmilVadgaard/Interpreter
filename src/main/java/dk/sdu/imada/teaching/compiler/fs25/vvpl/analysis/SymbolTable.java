package dk.sdu.imada.teaching.compiler.fs25.vvpl.analysis;

import java.util.HashMap;
import java.util.Map;

public class SymbolTable<T> {
    private Map<String, T> symbols = new HashMap<>();
    public SymbolTable<T> outer = null;

    public SymbolTable() {
    }

    public SymbolTable(SymbolTable<T> outer) {
        this.outer = outer;
    }

    public void create(String symbol) {
        if (symbols.containsKey(symbol))
            throw new SymbolTableException(symbol + " already exists");
        symbols.put(symbol, null);
    }

    public void create(String symbol, T value) {
        if (symbols.containsKey(symbol))
            throw new SymbolTableException(symbol + " already exists");
        symbols.put(symbol, value);
    }

    public void update(String symbol, T value) {
        if (symbols.containsKey(symbol)) {
            symbols.replace(symbol, value);
        } else if (outer != null) {
            outer.update(symbol, value);
        } else {
            throw new SymbolTableException(symbol + " does not exist");
        }
    }

    public T getValue(String symbol) {
        if (symbols.containsKey(symbol)) {
            return symbols.get(symbol);
        } else if (outer != null) {
            return outer.getValue(symbol);
        } else {
            throw new SymbolTableException(symbol + " does not exist");
        }
    }

    public boolean contains(String symbol) {
        if (symbols.containsKey(symbol)) {
            return true;
        } else if (outer != null) {
            return outer.contains(symbol);
        } else {
            return false;
        }
    }

}

class SymbolTableException extends RuntimeException {
    public SymbolTableException(String message) {
        super(message);
    }
}