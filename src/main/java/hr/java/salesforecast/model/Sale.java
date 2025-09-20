package hr.java.salesforecast.model;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Objects;

/**
 * Predstavlja količinu prodaje u jednom danu za određenu tvrtku i proizvod
 */

public class Sale extends Entity implements MathTool {
    private Product product;
    private Integer quantity;
    private LocalDate dateOfSale;
    private Company<Product> company;
    private Tax tax;

    public static class Builder {
        private Long id;
        private Product product;
        private Integer quantity;
        private LocalDate dateOfSale;
        private Company<Product> company;
        private Tax tax;

        public Builder withId(Long id) {
            this.id = id;
            return this;
        }

        public Builder withProduct(Product product) {
            this.product = product;
            return this;
        }

        public Builder withQuantity(Integer quantity) {
            this.quantity = quantity;
            return this;
        }

        public Builder withDateOfSale(LocalDate dateOfSale) {
            this.dateOfSale = dateOfSale;
            return this;
        }

        public Builder withCompany(Company<Product> company) {
            this.company = company;
            return this;
        }

        public Builder withTax(Tax tax) {
            this.tax = tax;
            return this;
        }

        public Sale build() {
            Sale sale = new Sale();
            sale.setId(id);
            sale.product = product;
            sale.quantity = quantity;
            sale.dateOfSale = dateOfSale;
            sale.company = company;
            sale.tax = tax;

            return sale;
        }
    }

    private Sale() {}

    public Product getProduct() {
        return product;
    }

    public void setProduct(Product product) {
        this.product = product;
    }

    public Integer getQuantity() {
        return quantity;
    }

    public void setQuantity(Integer quantity) {
        this.quantity = quantity;
    }

    public LocalDate getDateOfSale() {
        return dateOfSale;
    }

    public void setDateOfSale(LocalDate dateOfSale) {
        this.dateOfSale = dateOfSale;
    }

    public Company<Product> getCompany() {
        return company;
    }

    public void setCompany(Company<Product> company) {
        this.company = company;
    }

    public Tax getTax() {
        return tax;
    }

    public void setTax(Tax tax) {
        this.tax = tax;
    }

    @Override
    public boolean equals(Object o) {
        if (o == null || getClass() != o.getClass()) return false;
        if (!super.equals(o)) return false;
        Sale sale = (Sale) o;
        return Objects.equals(product, sale.product) && Objects.equals(quantity, sale.quantity) && Objects.equals(dateOfSale, sale.dateOfSale) && Objects.equals(company, sale.company) && Objects.equals(tax, sale.tax);
    }

    @Override
    public int hashCode() {
        return Objects.hash(super.hashCode(), product, quantity, dateOfSale, company, tax);
    }

    @Override
    public BigDecimal calculateProfit() {
        BigDecimal gains = product.getSalePrice().multiply(new BigDecimal(quantity));
        BigDecimal productionCost = product.getProductionCost().multiply(new BigDecimal(quantity));
        BigDecimal profit = gains.subtract(productionCost);
        if (profit.compareTo(BigDecimal.ZERO) > 0) {
            BigDecimal taxAmount = profit.multiply(tax.taxRate());
            profit = profit.subtract(taxAmount);
        }

        return profit;
    }

    @Override
    public String toString() {
        return company + " sales: " + product;
    }
}
