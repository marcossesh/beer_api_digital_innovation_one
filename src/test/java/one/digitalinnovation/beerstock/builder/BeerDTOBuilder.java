package one.digitalinnovation.beerstock.builder;

import one.digitalinnovation.beerstock.dto.BeerDTO;
import one.digitalinnovation.beerstock.entity.Beer;
import one.digitalinnovation.beerstock.enums.BeerType;

/**
 * Simple test builder helper used in unit tests.
 */
public class BeerDTOBuilder {

    private Long id = 1L;
    private String name = "Brahma";
    private String brand = "Ambev";
    private int max = 50;
    private int quantity = 10;
    private BeerType type = BeerType.LAGER;

    public static BeerDTOBuilder builder() {
        return new BeerDTOBuilder();
    }

    public BeerDTOBuilder id(Long id) {
        this.id = id;
        return this;
    }

    public BeerDTOBuilder name(String name) {
        this.name = name;
        return this;
    }

    public BeerDTOBuilder brand(String brand) {
        this.brand = brand;
        return this;
    }

    public BeerDTOBuilder max(int max) {
        this.max = max;
        return this;
    }

    public BeerDTOBuilder quantity(int quantity) {
        this.quantity = quantity;
        return this;
    }

    public BeerDTOBuilder type(BeerType type) {
        this.type = type;
        return this;
    }

    public BeerDTO build() {
        return new BeerDTO(id, name, brand, max, quantity, type);
    }

    public Beer toBeer() {
        Beer beer = new Beer();
        beer.setId(id);
        beer.setName(name);
        beer.setBrand(brand);
        beer.setMax(max);
        beer.setQuantity(quantity);
        beer.setType(type);
        return beer;
    }

    public BeerDTO toBeerDTO() {
        return build();
    }
}
