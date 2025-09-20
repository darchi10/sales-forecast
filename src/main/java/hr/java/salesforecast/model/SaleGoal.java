package hr.java.salesforecast.model;

import javafx.scene.control.ListView;
import javafx.util.Pair;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * Predstavlja broj očekivanih prodaja (ciljevi) za svaki proizvod.
 * @param <T> Označava proizvode koji mogu nasljeđivati klasu <Code>Product</Code>.
 * @param <D> Označava da se može koristit bilo koji tip podataka brojeva za označavanje broja očekivanja prodaje
 */

public class SaleGoal <T extends Product, D extends Number> extends Entity{
    Map<T, D> numberOfExcpectedSalesPerProduct;

    public SaleGoal(Map<T, D> numberOfExcpectedSalesPerProduct) {
        this.numberOfExcpectedSalesPerProduct = numberOfExcpectedSalesPerProduct;
    }

    public Map<T, D> getNumberOfExcpectedSalesPerProduct() {
        return numberOfExcpectedSalesPerProduct;
    }

    public void setNumberOfExcpectedSalesPerProduct(Map<T, D> numberOfExcpectedSalesPerProduct) {
        this.numberOfExcpectedSalesPerProduct = numberOfExcpectedSalesPerProduct;
    }

    @Override
    public boolean equals(Object o) {
        if (o == null || getClass() != o.getClass()) return false;
        if (!super.equals(o)) return false;
        SaleGoal<?, ?> saleGoal = (SaleGoal<?, ?>) o;
        return Objects.equals(numberOfExcpectedSalesPerProduct, saleGoal.numberOfExcpectedSalesPerProduct);
    }

    @Override
    public int hashCode() {
        return Objects.hash(super.hashCode(), numberOfExcpectedSalesPerProduct);
    }

    @Override
    public String toString() {
        return numberOfExcpectedSalesPerProduct.toString();
    }

    /**
     * Pretvara lisu parova proizvoda i očekivanih prodaja u mapu
     * @param listView Lista parova proizvoda i broja očekivanih prodaja
     * @return Vraća mapu proizvoda i broja očekivanih prodaja
     */

    public static Map<Product, Integer> getProductMapFromPair(ListView<Pair<Product, Integer>> listView) {
        List<Pair<Product, Integer>> pairList = listView.getItems().stream().toList();
        Map<Product, Integer> productMap = new HashMap<>();
        for (Pair<Product, Integer> pair : pairList) {
            productMap.put(pair.getKey(), pair.getValue());
        }
        return productMap;
    }
}
