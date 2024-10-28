package gusto.COMMON.utils.error_message_formatter;

public final class ErrorMessageFormatter {

    private static final StackWalker stackWalker = StackWalker.getInstance(StackWalker.Option.RETAIN_CLASS_REFERENCE);

    private ErrorMessageFormatter() {
    }

    /**
     * Formats an error message for database operations.
     *
     * @param errorMessage The specific error message.
     * @return A formatted error message string.
     */
    public static String formatError(String errorMessage) {

        StackWalker.StackFrame frame = stackWalker.walk(frames -> frames.skip(1).findFirst()).orElseThrow();
        String className = frame.getClassName();
        String methodName = frame.getMethodName();

        return String.format(
                "[%s.%s] Error: %s",
                className,
                methodName,
                errorMessage
        );
    }
}
