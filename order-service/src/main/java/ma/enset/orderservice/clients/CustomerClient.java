package ma.enset.orderservice.clients;

import lombok.RequiredArgsConstructor;
import ma.enset.orderservice.dto.CustomerResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientResponseException;
import org.springframework.web.client.ResourceAccessException;

@Component
@RequiredArgsConstructor
public class CustomerClient {

    private final RestClient restClient;

    @Value("${services.customer.url}")
    private String customerServiceUrl;

    public CustomerResponse getCustomer(Long customerId) {
        try {
            CustomerResponse customer = restClient.get()
                    .uri(customerServiceUrl + "/customers/{id}", customerId)
                    .retrieve()
                    .body(CustomerResponse.class);

            if (customer == null) {
                throw new IllegalArgumentException(
                        "Client introuvable : " + customerId
                );
            }

            return customer;

        } catch (RestClientResponseException exception) {
            if (exception.getStatusCode().value() == 404) {
                throw new IllegalArgumentException(
                        "Client introuvable : " + customerId
                );
            }
            throw exception;

        } catch (ResourceAccessException exception) {
            throw new IllegalStateException(
                    "Impossible de contacter Customer-Service. Vérifiez qu'il est démarré."
            );
        }
    }
}