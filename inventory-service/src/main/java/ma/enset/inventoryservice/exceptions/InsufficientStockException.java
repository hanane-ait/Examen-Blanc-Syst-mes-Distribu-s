package ma.enset.inventoryservice.exceptions;

public class InsufficientStockException extends RuntimeException {

    public InsufficientStockException(String sku) {
        super("Stock insuffisant pour le produit : " + sku);
    }
}