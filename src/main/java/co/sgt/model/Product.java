package co.sgt.model;

/** Precios en pesos colombianos, sin decimales. */
public record Product(long id, String code, String name, String category,
                      long purchasePrice, long salePrice, int stock, int minStock) {
    public boolean lowStock() {
        return stock <= minStock;
    }
}
