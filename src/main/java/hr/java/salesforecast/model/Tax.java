package hr.java.salesforecast.model;

import java.math.BigDecimal;

/**
 * Predstavlja zapise o postojećim porezima koji se moraju platiti u prodaji
 * @param name Naziv poreza
 * @param taxRate Postotak koji se oporezuje (zapisan kao decimalan broj)
 */

public record Tax(String name, BigDecimal taxRate) {
    @Override
    public String toString() {
        return name + " rate: " + taxRate;
    }
}
