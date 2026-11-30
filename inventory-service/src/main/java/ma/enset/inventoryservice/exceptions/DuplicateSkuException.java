package ma.enset.inventoryservice.exceptions;

public class DuplicateSkuException extends RuntimeException {

    public DuplicateSkuException(String sku) {
        super("Un produit existe déjà avec le SKU : " + sku);
    }
}