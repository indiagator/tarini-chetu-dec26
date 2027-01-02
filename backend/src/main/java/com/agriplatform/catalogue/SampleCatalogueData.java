package com.agriplatform.catalogue;

import com.agriplatform.catalogue.api.Products;
import com.agriplatform.shared.CurrencyCode;
import com.agriplatform.shared.Unit;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

@Component
@ConditionalOnProperty(name = "app.sample-data", havingValue = "true")
class SampleCatalogueData implements ApplicationRunner {

    private static final UUID SUNNY_STEPPE = UUID.fromString("00000005-0000-4000-8000-000000000201");
    private static final List<Product> PRODUCTS = List.of(
            product("00000007-0000-4000-8000-000000000101", "Yellow peas", "20000.000", 2_500, Products.Status.ACTIVE),
            product("00000007-0000-4000-8000-000000000102", "Green lentils", "8000.000", 3_200, Products.Status.ACTIVE),
            product("00000007-0000-4000-8000-000000000103", "Chickpeas", "5000.000", 2_800, Products.Status.ACTIVE),
            product("00000007-0000-4000-8000-000000000104", "Buckwheat", "1000.000", 4_100, Products.Status.HIDDEN));

    private final ProductRepository products;

    SampleCatalogueData(ProductRepository products) {
        this.products = products;
    }

    @Override
    public void run(ApplicationArguments args) {
        for (Product product : PRODUCTS) {
            if (!products.existsById(product.getId())) products.save(product);
        }
    }

    private static Product product(String id, String name, String quantity, long priceMinor, Products.Status status) {
        return new Product(UUID.fromString(id), SUNNY_STEPPE, name, "Pulses", "A", Unit.KG,
                new BigDecimal(quantity), priceMinor, CurrencyCode.INR, status);
    }
}
