package dk.sdu.imada.teaching.compiler.fs25.vvpl.analysis.scope;

import java.util.List;

public class ScopeException extends RuntimeException {
    private List<String> scopeErrors;
    public ScopeException(String message, List<String> scopeErrors) {
        super(message);
        this.scopeErrors = scopeErrors;
    }

    public List<String> getScopeErrors() {
        return scopeErrors;
    }
}