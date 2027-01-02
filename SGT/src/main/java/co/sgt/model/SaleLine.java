package co.sgt.model;

public record SaleLine(String productName, int quantity, long unitPrice) {
    public long subtotal() {
        return quantity * unitPrice;
    }
}
