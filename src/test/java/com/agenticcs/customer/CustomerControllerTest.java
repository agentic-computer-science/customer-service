package com.agenticcs.customer;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.core.env.Environment;
import org.springframework.http.MediaType;
import org.springframework.web.client.RestClient;

/** The full app on embedded Tomcat. */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class CustomerControllerTest {

    @Autowired
    private Environment environment;

    private RestClient client() {
        return RestClient.create("http://localhost:" + environment.getProperty("local.server.port"));
    }

    @Test
    void createsReadsAndRecordsActivity() {
        Customer created = client().post().uri("/customers")
                .contentType(MediaType.APPLICATION_JSON)
                .body(new CustomerController.NewCustomer("Ada Lovelace", "ada@example.com"))
                .retrieve()
                .body(Customer.class);
        assertThat(created).isNotNull();

        Customer read = client().get().uri("/customers/{id}", created.id()).retrieve().body(Customer.class);
        assertThat(read).isNotNull();
        assertThat(read.email()).isEqualTo("ada@example.com");
        assertThat(read.createdAt().toInstant()).isEqualTo(created.createdAt().toInstant());

        List<String> activity = client().get().uri("/activity").retrieve()
                .body(new ParameterizedTypeReference<List<String>>() {});
        assertThat(activity).contains(
                "INFO customer.activity - created customer " + created.id(),
                "INFO customer.activity - read customer " + created.id());
    }

    @Test
    void unknownCustomerIs404() {
        int status = client().get().uri("/customers/424242")
                .exchange((request, response) -> response.getStatusCode().value());
        assertThat(status).isEqualTo(404);
    }
}
