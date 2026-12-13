package io.github.codebynessa.stock_control.product;

public record ProductResponse(Long id, String sku, String name, Long categoryId,
                              int minimumStock, int balance, boolean active, boolean lowStock) {

    public static ProductResponse from(Product p) {
        return new ProductResponse(p.getId(), p.getSku(), p.getName(), p.getCategory().getId(),
                p.getMinimumStock(), p.getBalance(), p.isActive(), p.getBalance() <= p.getMinimumStock());
    }
}