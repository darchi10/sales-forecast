package hr.java.salesforecast.model;

import java.math.BigDecimal;
import java.util.Objects;

/**
 * Predstavlja vrstu proizvoda namještaj definirama materijalom, težinom i varijablama iz nadklase.
 */

public class FurnitureProduct extends Product {
    private String material;
    private BigDecimal weight;

    public FurnitureProduct(Product product, String material, BigDecimal weight) {
        super(product.getId(), product.getProductName(), product.getSalePrice(), product.getProductionCost());
        this.material = material;
        this.weight = weight;
    }

    public String getMaterial() {
        return material;
    }

    public void setMaterial(String material) {
        this.material = material;
    }

    public BigDecimal getWeight() {
        return weight;
    }

    public void setWeight(BigDecimal weight) {
        this.weight = weight;
    }

    @Override
    public boolean equals(Object o) {
        if (o == null || getClass() != o.getClass()) return false;
        if (!super.equals(o)) return false;
        FurnitureProduct that = (FurnitureProduct) o;
        return Objects.equals(material, that.material) && Objects.equals(weight, that.weight);
    }

    @Override
    public int hashCode() {
        return Objects.hash(super.hashCode(), material, weight);
    }
}
