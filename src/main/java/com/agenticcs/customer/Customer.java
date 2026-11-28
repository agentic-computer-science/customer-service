package com.agenticcs.customer;

import java.time.OffsetDateTime;

public record Customer(long id, String name, String email, OffsetDateTime createdAt) {}
