package dk.sdu.imada.teaching.compiler.fs25.vvpl;

import java.util.LinkedList;
import java.util.List;



public class VVPLException extends RuntimeException {
    private List<String> errors;
    private String errorType;
    public VVPLException(List<String> errors, String errorType) {
        this.errors = errors;
        this.errorType = errorType;
    }
    public List<String> getErrors() {
        List<String> formattedErrors = new LinkedList<>();
        for (String string : errors) {
            formattedErrors.add(errorType + ", " +  string);
        }
        return formattedErrors;
    }

}
