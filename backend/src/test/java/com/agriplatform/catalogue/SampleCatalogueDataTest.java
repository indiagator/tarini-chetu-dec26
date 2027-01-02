package com.agriplatform.catalogue;

import com.agriplatform.catalogue.api.Products;
import com.agriplatform.shared.CurrencyCode;
import com.agriplatform.shared.Unit;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class SampleCatalogueDataTest {

    @Test
    void insertsTheFourFixedProductsWhenMissing() {
        ProductRepository repository = mock(ProductRepository.class);
        SampleCatalogueData data = new SampleCatalogueData(repository);

        data.run(null);

        ArgumentCaptor<Product> saved = ArgumentCaptor.forClass(Product.class);
        verify(repository, times(4)).save(saved.capture());
        assertThat(saved.getAllValues()).extracting(Product::getId).containsExactly(
                id("00000007-0000-4000-8000-000000000101"),
                id("00000007-0000-4000-8000-000000000102"),
                id("00000007-0000-4000-8000-000000000103"),
                id("00000007-0000-4000-8000-000000000104"));
        assertThat(saved.getAllValues()).extracting(Product::getName)
                .containsExactly("Yellow peas", "Green lentils", "Chickpeas", "Buckwheat");
        assertThat(saved.getAllValues()).extracting(Product::getQuantityAvailable)
                .containsExactly(new java.math.BigDecimal("20000.000"), new java.math.BigDecimal("8000.000"),
                        new java.math.BigDecimal("5000.000"), new java.math.BigDecimal("1000.000"));
        assertThat(saved.getAllValues()).extracting(Product::getPriceMinor).containsExactly(2_500L, 3_200L, 2_800L, 4_100L);
        assertThat(saved.getAllValues()).extracting(Product::getStatus).containsExactly(
                Products.Status.ACTIVE, Products.Status.ACTIVE, Products.Status.ACTIVE, Products.Status.HIDDEN);
        assertThat(saved.getAllValues()).allSatisfy(product -> {
            assertThat(product.getCompanyId()).isEqualTo(id("00000005-0000-4000-8000-000000000201"));
            assertThat(product.getCategory()).isEqualTo("Pulses");
            assertThat(product.getGrade()).isEqualTo("A");
            assertThat(product.getUnit()).isEqualTo(Unit.KG);
            assertThat(product.getCurrency()).isEqualTo(CurrencyCode.INR);
        });
    }

    @Test
    void doesNotInsertProductsThatAlreadyExist() {
        ProductRepository repository = mock(ProductRepository.class);
        when(repository.existsById(org.mockito.ArgumentMatchers.any())).thenReturn(true);
        SampleCatalogueData data = new SampleCatalogueData(repository);

        data.run(null);

        verify(repository, times(4)).existsById(org.mockito.ArgumentMatchers.any());
        verify(repository, never()).save(org.mockito.ArgumentMatchers.any());
    }

    private static UUID id(String value) {
        return UUID.fromString(value);
    }
}
