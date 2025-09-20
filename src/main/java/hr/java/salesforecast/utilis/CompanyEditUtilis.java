package hr.java.salesforecast.utilis;

import hr.java.salesforecast.model.*;

/**
 * Utility klasa sadrzi pomoćne metode koje se koriste kod <code>CompanyEditController</code> klase
 */

public class CompanyEditUtilis {

    private CompanyEditUtilis() {}

    /**
     * Prema dobivenoj tvrtki dobiva koju vrstu proizvoda prodaje
     * @param company Tvrtka kojoj određujemo vrstu proizvoda
     * @return Vraćamo vrstu proizvoda koju tvrtka ima u string obliku
     */

    public static String detectCompanyType(Company<Product> company) {
        Product companyProduct = company.getCompanyProducts().getFirst().findOutWhatTypeOfProduct();
        if (companyProduct instanceof ElectronicProduct) return "Electronic";
        if (companyProduct instanceof FurnitureProduct) return "Furniture";
        return "Clothing";
    }

    /**
     * Uspoređuje da li se označeni tip podudara sa vrstom proizvoda
     * @param product Proizvod koji uspoređujemo
     * @param selectedType Odabrani tip koji uspoređujemo s proizvodom
     * @return Vraćamo true ako se podudaraju i false ako ne
     */

    public static Boolean matchesCompanyType(Product product, String selectedType) {
        return (selectedType.equals("Electronic") && product instanceof ElectronicProduct) ||
                (selectedType.equals("Clothing") && product instanceof ClothingProduct) ||
                (selectedType.equals("Furniture") && product instanceof FurnitureProduct);
    }

}
