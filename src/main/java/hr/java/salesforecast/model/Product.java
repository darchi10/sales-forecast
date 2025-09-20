package hr.java.salesforecast.model;

import hr.java.salesforecast.repository.ClothingProductRepository;
import hr.java.salesforecast.repository.ElectronicProductRepository;
import hr.java.salesforecast.repository.FurnitureProductRepository;

import java.math.BigDecimal;
import java.util.List;
import java.util.Objects;

/**
 * Predstavlja proizvod koji je definiran imenom, cijenom proizvodnje i cijenom prodaje.
 */

public class Product extends Entity {
    private String productName;
    private BigDecimal salePrice;
    private BigDecimal productionCost;

    public Product(Long id, String productName, BigDecimal salePrice, BigDecimal productionCost) {
        super(id);
        this.productName = productName;
        this.salePrice = salePrice;
        this.productionCost = productionCost;
    }

    public Product(String productName, BigDecimal salePrice, BigDecimal productionCost) {
        this.productName = productName;
        this.salePrice = salePrice;
        this.productionCost = productionCost;
    }

    public String getProductName() {
        return productName;
    }

    public void setProductName(String productName) {
        this.productName = productName;
    }

    public BigDecimal getSalePrice() {
        return salePrice;
    }

    public void setSalePrice(BigDecimal salePrice) {
        this.salePrice = salePrice;
    }

    public BigDecimal getProductionCost() {
        return productionCost;
    }

    public void setProductionCost(BigDecimal productionCost) {
        this.productionCost = productionCost;
    }

    @Override
    public boolean equals(Object o) {
        if (o == null || getClass() != o.getClass()) return false;
        if (!super.equals(o)) return false;
        Product product = (Product) o;
        return Objects.equals(productName, product.productName) && Objects.equals(salePrice, product.salePrice) && Objects.equals(productionCost, product.productionCost);
    }

    @Override
    public int hashCode() {
        return Objects.hash(super.hashCode(), productName, salePrice, productionCost);
    }

    @Override
    public String toString() {
        return productName;
    }

    ElectronicProductRepository<ElectronicProduct> electronicProductRepository = new ElectronicProductRepository<>();
    FurnitureProductRepository<FurnitureProduct> furnitureProductRepository = new FurnitureProductRepository<>();
    ClothingProductRepository<ClothingProduct> clothingProductRepository = new ClothingProductRepository<>();

    /**
     * Provjeravamo koja je vrsta proizvoda kako bi pristupili varijablama podklase.
     * @return Vraća proizvod koji sadrži varijable podklase Product
     */

    public Product findOutWhatTypeOfProduct() {
        List<ElectronicProduct> electronicProductList = electronicProductRepository.extractAllObjectsFromDatabase();
        List<FurnitureProduct> furnitureProductList = furnitureProductRepository.extractAllObjectsFromDatabase();
        List<ClothingProduct> clothingProductList = clothingProductRepository.extractAllObjectsFromDatabase();

        for (ElectronicProduct electronicProduct : electronicProductList) {
            if (electronicProduct.getId().equals(getId())) {
                return electronicProduct;
            }
        }

        for (FurnitureProduct furnitureProduct : furnitureProductList) {
            if (furnitureProduct.getId().equals(getId())) {
                return furnitureProduct;
            }
        }

        for (ClothingProduct clothingProduct : clothingProductList) {
            if (clothingProduct.getId().equals(getId())) {
                return clothingProduct;
            }
        }

        return this;
    }
}
