package hr.java.salesforecast.model;

import java.math.BigDecimal;
import java.util.Objects;

/**
 * Predstavlja elektroničku vrstu proizvoda definirana trajanjem jamstva,
 * potrošnjom struje i varijablama iz nadklase
 */

public class ElectronicProduct extends Product {
    private Integer warrantyMonths;
    private BigDecimal powerUsage;

    public ElectronicProduct(Product product, Integer warrantyMonths, BigDecimal powerUsage) {
        super(product.getId(), product.getProductName(), product.getSalePrice(), product.getProductionCost());
        this.warrantyMonths = warrantyMonths;
        this.powerUsage = powerUsage;
    }

    public Integer getWarrantyMonths() {
        return warrantyMonths;
    }

    public void setWarrantyMonths(Integer warrantyMonths) {
        this.warrantyMonths = warrantyMonths;
    }

    public BigDecimal getPowerUsage() {
        return powerUsage;
    }

    public void setPowerUsage(BigDecimal powerUsage) {
        this.powerUsage = powerUsage;
    }

    @Override
    public boolean equals(Object o) {
        if (o == null || getClass() != o.getClass()) return false;
        if (!super.equals(o)) return false;
        ElectronicProduct that = (ElectronicProduct) o;
        return Objects.equals(warrantyMonths, that.warrantyMonths) && Objects.equals(powerUsage, that.powerUsage);
    }

    @Override
    public int hashCode() {
        return Objects.hash(super.hashCode(), warrantyMonths, powerUsage);
    }
}
