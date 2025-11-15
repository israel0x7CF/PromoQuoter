package com.PromoQuoter.promo_quoter.Utils;

import com.PromoQuoter.promo_quoter.DTO.ProductDto;
import com.PromoQuoter.promo_quoter.models.Product;
import org.springframework.stereotype.Component;

@Component
public class ProductMapper {

    public Product toEntity(ProductDto productDto){
        return Product.builder()
                .productName(productDto.getProductName())
                .productCategory(productDto.getProductCategory())
                .price(productDto.getPrice())
                .stock(productDto.getStock())
                .build();
    }
    public ProductDto toDto(Product product) {
        ProductDto dto = new ProductDto();
        dto.setId(product.getId());
        dto.setProductName(product.getProductName());
        dto.setProductCategory(product.getProductCategory());
        dto.setPrice(product.getPrice());
        dto.setStock(product.getStock());
        return dto;
    }
}
