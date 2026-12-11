package ch.einkaufli.order.service;

public class EmptyCartException extends RuntimeException {

    public EmptyCartException(String customerId) {
        super("Warenkorb von " + customerId + " ist leer");
    }
}
