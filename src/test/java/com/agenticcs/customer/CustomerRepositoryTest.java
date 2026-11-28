package com.agenticcs.customer;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.OffsetDateTime;
import java.time.ZoneOffset;

import org.junit.jupiter.api.Test;

/** Exercises H2: JDBC, generated keys and TIMESTAMP WITH TIME ZONE. */
class CustomerRepositoryTest {

    private final CustomerRepository repository = new CustomerRepository();

    @Test
    void createsAndReadsCustomer() {
        OffsetDateTime created = OffsetDateTime.of(2026, 3, 14, 9, 26, 53, 589_000_000, ZoneOffset.ofHours(1));
        Customer customer = repository.create("Ada Lovelace", "ada@example.com", created);
        assertThat(customer.id()).isPositive();
        assertThat(repository.findById(customer.id())).contains(customer);
        assertThat(customer.name()).isEqualTo("Ada Lovelace");
    }

    @Test
    void keepsTheTimeZoneOffset() {
        OffsetDateTime created = OffsetDateTime.of(2026, 12, 31, 23, 59, 0, 0, ZoneOffset.ofHoursMinutes(5, 30));
        Customer customer = repository.create("Grace Hopper", "grace@example.com", created);
        assertThat(customer.createdAt()).isEqualTo(created);
        assertThat(customer.createdAt().getOffset()).isEqualTo(ZoneOffset.ofHoursMinutes(5, 30));
    }

    @Test
    void unknownIdIsEmpty() {
        assertThat(repository.findById(999)).isEmpty();
    }
}
