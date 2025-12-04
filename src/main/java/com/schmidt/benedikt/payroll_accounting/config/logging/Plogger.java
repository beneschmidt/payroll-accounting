package com.schmidt.benedikt.payroll_accounting.config.logging;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Optional;

/**
 * A lightweight logging wrapper around SLF4J that adds convenient JSON serialization
 * for objects and automatically binds the logger to the calling class.
 *
 * <p>The {@code Plogger} is intended as a drop-in replacement for the standard SLF4J logger.
 * <h2>Usage</h2>
 *
 * <pre>{@code
 * @Service
 * public class PayrollService {
 *
 *     private static final Plogger log = Plogger.get();
 *
 *     public void run() {
 *         log.info("Saving {} timeentries ", timeentries.size());
 *         log.debug(timeentries);
 *     }
 * }
 * }</pre>
 *
 * <p>The logger automatically detects the calling class using {@link StackWalker},
 * which removes the need to pass {@code MyClass.class} explicitly.
 *
 *
 * <p><strong>Note:</strong> Resolving the caller class via stack walking has a small
 * performance cost. This happens only once per class instantiation, so it is recommended
 * to declare Plogger instances as {@code static final} fields.
 */
public class Plogger {

    private final Logger logger;

    // created only by the factory
    private Plogger(Class<?> clazz) {
        this.logger = LoggerFactory.getLogger(clazz);
    }

    public static Plogger get() {
        return new Plogger(resolveCaller());
    }

    private static Class<?> resolveCaller() {
        Optional<Class<?>> walk = StackWalker.getInstance(StackWalker.Option.RETAIN_CLASS_REFERENCE)
                .walk(frames -> frames
                        .skip(2) // skip Plogger internal calls
                        .findFirst()
                        .map(StackWalker.StackFrame::getDeclaringClass));
        return walk.orElse(Object.class);
    }

    // INFO
    public void info(String msg) {
        logger.info(msg);
    }

    public void info(String msg, Object... args) {
        logger.info(msg, args);
    }

    public void info(Object obj) {
        logger.info(convert(obj));
    }

    // DEBUG
    public void debug(String msg) {
        logger.debug(msg);
    }

    public void debug(String msg, Object... args) {
        logger.debug(msg, args);
    }

    public void debug(Object obj) {
        logger.debug(convert(obj));
    }

    // WARN
    public void warn(String msg) {
        logger.warn(msg);
    }

    public void warn(String msg, Object... args) {
        logger.warn(msg, args);
    }

    public void warn(Object obj) {
        logger.warn(convert(obj));
    }

    // ERROR
    public void error(String msg) {
        logger.error(msg);
    }

    public void error(String msg, Object... args) {
        logger.error(msg, args);
    }

    public void error(Object obj) {
        logger.error(convert(obj));
    }

    public void error(String msg, Throwable t) {
        logger.error(msg, t);
    }

    // ---  ---

    /**
     * helper to convert object to string
     *
     * @param obj
     * @return converted string
     */
    private String convert(Object obj) {
        return (obj == null) ? "null" : obj.toString();
    }
}
