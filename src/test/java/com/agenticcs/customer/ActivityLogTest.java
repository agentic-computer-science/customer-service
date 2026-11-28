package com.agenticcs.customer;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

/** Exercises Log4j 1: Logger, WriterAppender and PatternLayout. */
class ActivityLogTest {

    @Test
    void formatsEachEventOnItsOwnLine() {
        ActivityLog log = new ActivityLog("test.activity.format");
        log.record("created customer 1");
        log.record("read customer 1");
        assertThat(log.lines()).containsExactly(
                "INFO test.activity.format - created customer 1",
                "INFO test.activity.format - read customer 1");
    }

    @Test
    void startsEmpty() {
        assertThat(new ActivityLog("test.activity.empty").lines()).isEmpty();
    }
}
