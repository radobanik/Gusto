package gusto.common.utils;

import java.io.PrintWriter;
import java.io.StringWriter;

public class Error {

    private final Exception exception;

    public Error(Exception exception) {
        this.exception = exception;
    }

    private String stackTrace() {
        StringWriter stringWriter = new StringWriter();
        try (PrintWriter printWriter = new PrintWriter(stringWriter)) {
            exception.printStackTrace(printWriter);
        }
        return stringWriter.toString();
    }

    private String className() {
        return exception.getStackTrace().length > 0
                ? exception.getStackTrace()[0].getClassName()
                : "UnknownClass";
    }

    private String methodName() {
        return exception.getStackTrace().length > 0
                ? exception.getStackTrace()[0].getMethodName()
                : "UnknownMethod";
    }

    public String getMessage() {
        return String.format(
                "[%s.%s] Error: %s, Stack Trace: %s",
                className(),
                methodName(),
                exception.getMessage(),
                stackTrace()
        );
    }
}
