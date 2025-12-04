package com.schmidt.benedikt.payroll_accounting.config.logging;

import com.fasterxml.jackson.core.JacksonException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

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
 *     private final Plogger log;
 *
 *     public PayrollService(PloggerFactory ploggerFactory) {
 *         this.log = ploggerFactory.get(); // binds to PayrollService.class
 *     }
 *
 *     public void run() {
 *         log.info("Starting payroll...");
 *         log.debug(Map.of("status", "running"));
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
@Component
@Scope("prototype")
public class Plogger {

    private final Logger logger;
    private final ObjectMapper objectMapper;

    // created only by the factory
    Plogger(Class<?> clazz, ObjectMapper objectMapper) {
        this.logger = LoggerFactory.getLogger(clazz);
        this.objectMapper = objectMapper;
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

    // --- helper to convert object to JSON string ---
    private String convert(Object obj) {
        if (obj == null) return "null";
        try {
            return objectMapper.writeValueAsString(obj);
        } catch (JacksonException e) {
            return obj.toString(); // fallback
        }
    }
}
