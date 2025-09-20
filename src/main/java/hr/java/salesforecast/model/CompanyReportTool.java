package hr.java.salesforecast.model;

import java.math.BigDecimal;
import java.util.Map;

/**
 * Omogućuje tvrtki izračun nekih važnih podataka u vezi poslovanja.
 */

public sealed interface CompanyReportTool permits Company {

    /**
     * Izračunava i vraća broj postiglih ciljeva tvrtke u prodajama.
     * @return vraća broj postiglih ciljeva
     */

    Integer getNumberOfReachedSaleGoals();

    /**
     * Izračunava i vraća broj ciljeva tvrtke u prodajama koji se još nisu postigli.
     * @return vraća broj neuspjelih ciljeva
     */

    Integer getNumberOfFailedSaleGoals();

    /**
     * Izračunava profit tvrtke u cijelom svom poslovanju.
     * @return vraća profit
     */

    BigDecimal calculateAllTimeProfit();

    /**
     * Izračunava za svaki proizvod broj prodaja koji je ostvaren
     * @return
     */

    Map<Product, Integer> calculateSalesPerProduct();
}
