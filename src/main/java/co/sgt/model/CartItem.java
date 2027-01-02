package co.sgt.model;

public record CartItem(Product product, int quantity) {
    public long subtotal() {
        return product.salePrice() * quantity;
    }
}
