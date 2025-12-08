package com.schmidt.benedikt.payroll_accounting.common.utils;

public class ExceptionCauseHelper {

    private static final String POSTGRESQL_DUPLICATE_KEY_EXCEPTION_NUMBER = "23505";

    private ExceptionCauseHelper() {
    }

    public static Throwable unwrapCause(Throwable ex) {
        while (ex.getCause() != null) {
            ex = ex.getCause();
        }
        return ex;
    }

    public static boolean isPostgresqlDuplicateKeyViolation(Throwable unwrappedCause) {
        // this is hideous, but I can't find a more reliable way at the moment
        // SqlExceptionHandler is wrapping the exception in something more meaningful,
        // but for specifics, I need to dig deep and rely on error codes
        return (unwrappedCause instanceof org.postgresql.util.PSQLException psql)
                && POSTGRESQL_DUPLICATE_KEY_EXCEPTION_NUMBER.equals(psql.getSQLState());
    }

    // more checks could be done here
    // maybe with one private function that works with an exception class and an error code
}
