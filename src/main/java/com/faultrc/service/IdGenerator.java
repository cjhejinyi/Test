package com.faultrc.service;

import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.concurrent.atomic.AtomicLong;

@Component
public class IdGenerator {
    private static final DateTimeFormatter DAY_FMT = DateTimeFormatter.ofPattern("yyyyMMdd");
    private static final java.util.Map<String, AtomicLong> SEQ = java.util.Map.of(
            "F", new AtomicLong(0),
            "SYM", new AtomicLong(0),
            "EV", new AtomicLong(0),
            "RC", new AtomicLong(0),
            "TL", new AtomicLong(0),
            "RES", new AtomicLong(0));
    private static final java.util.Set<String> KEYS = java.util.Set.copyOf(SEQ.keySet());

    public synchronized String next(String prefix) {
        AtomicLong counter = SEQ.get(prefix);
        if (counter == null) {
            throw new IllegalArgumentException("unknown id prefix: " + prefix);
        }
        long seq = counter.incrementAndGet();
        if (prefix.equals("F")) {
            return "F-" + LocalDate.now().format(DAY_FMT) + "-" + String.format("%04d", seq);
        }
        return prefix + "-" + String.format("%04d", seq);
    }
}
