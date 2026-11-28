package com.agenticcs.customer;

import java.io.StringWriter;
import java.util.List;

import org.apache.log4j.Level;
import org.apache.log4j.Logger;
import org.apache.log4j.PatternLayout;
import org.apache.log4j.WriterAppender;
import org.springframework.stereotype.Component;

/** Records customer activity with Log4j 1 and keeps the formatted lines in memory. */
@Component
public class ActivityLog {

    static final String PATTERN = "%p %c - %m%n";

    private final StringWriter buffer = new StringWriter();
    private final Logger logger;

    public ActivityLog() {
        this("customer.activity");
    }

    ActivityLog(String loggerName) {
        logger = Logger.getLogger(loggerName);
        logger.setAdditivity(false);
        logger.setLevel(Level.INFO);
        logger.removeAllAppenders();
        WriterAppender appender = new WriterAppender(new PatternLayout(PATTERN), buffer);
        appender.setImmediateFlush(true);
        logger.addAppender(appender);
    }

    public void record(String event) {
        logger.info(event);
    }

    public synchronized List<String> lines() {
        String text = buffer.toString();
        return text.isEmpty() ? List.of() : List.of(text.split("\\R"));
    }
}
