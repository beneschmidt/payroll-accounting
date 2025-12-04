package com.schmidt.benedikt.payroll_accounting.config.logging;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.stereotype.Component;

import java.util.Optional;

@Component
public class PloggerFactory {

    private final ObjectMapper objectMapper;

    public PloggerFactory(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;  // Spring-injected, already configured
    }

    public Plogger get() {
        return new Plogger(resolveCaller(), objectMapper);
    }

    private Class<?> resolveCaller() {
        Optional<Class<?>> walk = StackWalker.getInstance(StackWalker.Option.RETAIN_CLASS_REFERENCE)
                .walk(frames -> frames
                        .skip(2) // skip Plogger internal calls
                        .findFirst()
                        .map(StackWalker.StackFrame::getDeclaringClass));
        return walk.orElse((Class<?>) Plogger.class);
    }
}
