package ma.enset.inventoryservice.exceptions;

public class InventoryNotFoundException extends RuntimeException {

    public InventoryNotFoundException(Long id) {
        super("Produit introuvable avec l'id : " + id);
    }
}