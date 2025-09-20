package hr.java.salesforecast.model;

import hr.java.salesforecast.repository.SaleRepository;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * Predstavlja entitet tvrtke koja ima ime, listu proizvoda, ciljeve u prodaji te drzava u kojoj se nalazi
 * @param <T> Tvrtka moze proizvodit neku od vrsta proizvoda T
 */

public non-sealed class Company<T extends Product> extends Entity implements CompanyReportTool {
    private String companyName;
    private String companyCountry;
    private List<T> companyProducts;
    private SaleGoal<T, Integer> saleGoal;

    public Company(Long id, String companyName, String companyCountry, List<T> companyProducts, SaleGoal<T, Integer> saleGoal) {
        super(id);
        this.companyName = companyName;
        this.companyCountry = companyCountry;
        this.companyProducts = companyProducts;
        this.saleGoal = saleGoal;
    }

    public Company(String companyName, String companyCountry, List<T> companyProducts, SaleGoal<T, Integer> saleGoal) {
        this.companyName = companyName;
        this.companyCountry = companyCountry;
        this.companyProducts = companyProducts;
        this.saleGoal = saleGoal;
    }

    public String getCompanyName() {
        return companyName;
    }

    public void setCompanyName(String companyName) {
        this.companyName = companyName;
    }

    public String getCompanyCountry() {
        return companyCountry;
    }

    public void setCompanyCountry(String companyCountry) {
        this.companyCountry = companyCountry;
    }

    public List<T> getCompanyProducts() {
        return companyProducts;
    }

    public void setCompanyProducts(List<T> companyProducts) {
        this.companyProducts = companyProducts;
    }

    public SaleGoal<T, Integer> getSaleGoal() {
        return saleGoal;
    }

    public void setSaleGoal(SaleGoal<T, Integer> saleGoal) {
        this.saleGoal = saleGoal;
    }

    @Override
    public boolean equals(Object o) {
        if (o == null || getClass() != o.getClass()) return false;
        if (!super.equals(o)) return false;
        Company<?> company = (Company<?>) o;
        return Objects.equals(companyName, company.companyName) && Objects.equals(companyCountry, company.companyCountry) && Objects.equals(companyProducts, company.companyProducts) && Objects.equals(saleGoal, company.saleGoal);
    }

    @Override
    public int hashCode() {
        return Objects.hash(super.hashCode(), companyName, companyCountry, companyProducts, saleGoal);
    }

    @Override
    public String toString() {
        return companyName;
    }


    @Override
    public Map<Product, Integer> calculateSalesPerProduct() {
        SaleRepository<Sale> saleRepository = new SaleRepository<>();
        List<Sale> allSales = saleRepository.extractAllObjectsFromDatabase();

        Map<Product, Integer> salePerProduct = new HashMap<>();
        for (Sale sale : allSales) {
            if (sale.getCompany().equals(this)) {
                if (salePerProduct.containsKey(sale.getProduct())) {
                    salePerProduct.put(sale.getProduct(), salePerProduct.get(sale.getProduct()) + sale.getQuantity());
                }
                else {
                    salePerProduct.put(sale.getProduct(), sale.getQuantity());
                }
            }
        }

        return salePerProduct;
    }

    @Override
    public Integer getNumberOfReachedSaleGoals() {
        Integer numberOfReachedSaleGoals = 0;
        Map<Product, Integer> salePerProduct = calculateSalesPerProduct();
        Map<T, Integer> saleGoals = saleGoal.numberOfExcpectedSalesPerProduct;

        for (Map.Entry<Product, Integer> entry : salePerProduct.entrySet()) {
            Product saleGoalProduct = entry.getKey();
            Integer numberOfOccurredSales = entry.getValue();
            Integer numberOfExpectedSales = saleGoals.get(saleGoalProduct);
            if (numberOfOccurredSales > numberOfExpectedSales) {
                numberOfReachedSaleGoals++;
            }
        }

        return numberOfReachedSaleGoals;
    }

    @Override
    public Integer getNumberOfFailedSaleGoals() {
        return companyProducts.size() - getNumberOfReachedSaleGoals();
    }

    @Override
    public BigDecimal calculateAllTimeProfit() {
        SaleRepository<Sale> saleRepository = new SaleRepository<>();
        List<Sale> allSales = saleRepository.extractAllObjectsFromDatabase();
        BigDecimal allTimeProfit = BigDecimal.ZERO;

        for (Sale sale : allSales) {
            if (sale.getCompany().equals(this)) {
                allTimeProfit = allTimeProfit.add(sale.calculateProfit());
            }
        }

        return allTimeProfit;
    }
}
