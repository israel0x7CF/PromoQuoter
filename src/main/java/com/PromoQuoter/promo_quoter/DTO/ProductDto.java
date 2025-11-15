package com.PromoQuoter.promo_quoter.DTO;

import com.PromoQuoter.promo_quoter.Enums.ProductCategory;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
@Setter
@Getter
@AllArgsConstructor
@NoArgsConstructor
public class ProductDto {
    private long id;
    @NotNull(message = "Product Must Have A Name")
    private String productName;
    @NotNull(message = "Product Must Have A Category")
    private ProductCategory productCategory;
    @NotNull(message = "Price is mandatory")
    @Positive(message = "Price must be positive")
    private BigDecimal price;
    @NotNull(message = "Product Must be in Stock")
    @Positive(message = "Price must be positive")
    private int stock;
}
