package ma.enset.orderservice.clients;

import lombok.RequiredArgsConstructor;
import ma.enset.orderservice.dto.InventoryResponse;
import ma.enset.orderservice.dto.StockAvailabilityResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientResponseException;
import org.springframework.web.client.ResourceAccessException;

@Component
@RequiredArgsConstructor
public class InventoryClient {

    private final RestClient restClient;

    @Value("${services.inventory.url}")
    private String inventoryServiceUrl;

    public InventoryResponse getProductBySku(String sku) {
        try {
            InventoryResponse product = restClient.get()
                    .uri(inventoryServiceUrl + "/inventory/sku/{sku}", sku)
                    .retrieve()
                    .body(InventoryResponse.class);

            if (product == null) {
                throw new IllegalArgumentException("Produit introuvable : " + sku);
            }

            return product;

        } catch (RestClientResponseException exception) {
            if (exception.getStatusCode().value() == 404) {
                throw new IllegalArgumentException("Produit introuvable : " + sku);
            }
            throw exception;

        } catch (ResourceAccessException exception) {
            throw new IllegalStateException(
                    "Impossible de contacter Inventory-Service."
            );
        }
    }

    public StockAvailabilityResponse checkAvailability(
            String sku, Integer quantity) {

        try {
            StockAvailabilityResponse response = restClient.get()
                    .uri(inventoryServiceUrl
                                    + "/inventory/check?sku={sku}&quantity={quantity}",
                            sku, quantity)
                    .retrieve()
                    .body(StockAvailabilityResponse.class);

            if (response == null) {
                throw new IllegalStateException(
                        "Impossible de vérifier le stock du produit : " + sku
                );
            }

            return response;

        } catch (ResourceAccessException exception) {
            throw new IllegalStateException(
                    "Impossible de contacter Inventory-Service."
            );
        }
    }

    public void decreaseStock(Long productId, Integer quantity) {
        try {
            restClient.post()
                    .uri(inventoryServiceUrl
                                    + "/inventory/{id}/decrease?quantity={quantity}",
                            productId, quantity)
                    .retrieve()
                    .toBodilessEntity();

        } catch (ResourceAccessException exception) {
            throw new IllegalStateException(
                    "Impossible de diminuer le stock du produit ID : " + productId
            );
        }
    }

    public void increaseStock(Long productId, Integer quantity) {
        restClient.post()
                .uri(inventoryServiceUrl
                                + "/inventory/{id}/increase?quantity={quantity}",
                        productId, quantity)
                .retrieve()
                .toBodilessEntity();
    }
}