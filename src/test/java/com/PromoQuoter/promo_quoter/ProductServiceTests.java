package com.PromoQuoter.promo_quoter;

import com.PromoQuoter.promo_quoter.DTO.ProductDto;
import com.PromoQuoter.promo_quoter.Enums.ProductCategory;
import com.PromoQuoter.promo_quoter.Repositories.ProductRepository;
import com.PromoQuoter.promo_quoter.Utils.ProductMapper;
import com.PromoQuoter.promo_quoter.models.Product;
import com.PromoQuoter.promo_quoter.services.ProductService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ProductServiceTests {

    @Mock
    private ProductRepository productRepository;
    @Mock
    private ProductMapper productMapper;
    @InjectMocks
    private ProductService productService;

    @Test
    void createProduct_ValidDto_ReturnsProduct() {
        // Given
        ProductDto dto = new ProductDto();
        dto.setProductName("Laptop");
        dto.setProductCategory(ProductCategory.ELECTRONICS);
        dto.setPrice(new BigDecimal("999.99"));
        dto.setStock(10);

        Product product = Product.builder().productName("Laptop").build();

        when(productMapper.toEntity(dto)).thenReturn(product);
        when(productRepository.save(product)).thenReturn(product);

        // When
        Product result = productService.createProduct(dto);

        // Then
        assertThat(result).isEqualTo(product); // Now imported
        verify(productRepository).save(product); // Now imported
    }

    @Test
    void getProductById_NotFound_ThrowsException() {
        when(productRepository.findById(1L)).thenReturn(Optional.empty());

        assertThrows(ResponseStatusException.class, () ->
                productService.getProductById(1L));
    }
}