package com.agenticcs.customer;

import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class CustomerController {

    private final CustomerRepository customers;
    private final ActivityLog activity;

    public CustomerController(CustomerRepository customers, ActivityLog activity) {
        this.customers = customers;
        this.activity = activity;
    }

    public record NewCustomer(String name, String email) {}

    @PostMapping("/customers")
    @ResponseStatus(HttpStatus.CREATED)
    public Customer create(@RequestBody NewCustomer request) {
        Customer customer = customers.create(request.name(), request.email(), OffsetDateTime.now(ZoneOffset.UTC));
        activity.record("created customer " + customer.id());
        return customer;
    }

    @GetMapping("/customers/{id}")
    public Customer get(@PathVariable long id) {
        Customer customer = customers.findById(id)
                .orElseThrow(() -> new NoSuchElementException("Unknown customer: " + id));
        activity.record("read customer " + id);
        return customer;
    }

    @GetMapping("/activity")
    public List<String> activity() {
        return activity.lines();
    }

    @ExceptionHandler(NoSuchElementException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public Map<String, String> unknownCustomer(NoSuchElementException e) {
        return Map.of("error", e.getMessage());
    }
}
