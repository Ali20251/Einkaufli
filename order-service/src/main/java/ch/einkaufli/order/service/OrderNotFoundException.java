package ch.einkaufli.order.service;

public class OrderNotFoundException extends RuntimeException {

    public OrderNotFoundException(Long id) {
        super("Bestellung " + id + " nicht gefunden");
    }
}
