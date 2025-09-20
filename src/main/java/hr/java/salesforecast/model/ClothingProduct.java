package hr.java.salesforecast.model;

import java.util.Objects;

/**
 * Predstavlja vrstu proizvoda odjeća definirana bojom, velićinom i varijablama iz nadklase
 */

public class ClothingProduct extends Product {
    private String color;
    private String size;

    public ClothingProduct(Product product, String color, String size) {
        super(product.getId(), product.getProductName(), product.getSalePrice(), product.getProductionCost());
        this.color = color;
        this.size = size;
    }

    public String getColor() {
        return color;
    }

    public void setColor(String color) {
        this.color = color;
    }

    public String getSize() {
        return size;
    }

    public void setSize(String size) {
        this.size = size;
    }

    @Override
    public boolean equals(Object o) {
        if (o == null || getClass() != o.getClass()) return false;
        if (!super.equals(o)) return false;
        ClothingProduct that = (ClothingProduct) o;
        return Objects.equals(color, that.color) && Objects.equals(size, that.size);
    }

    @Override
    public int hashCode() {
        return Objects.hash(super.hashCode(), color, size);
    }
}
