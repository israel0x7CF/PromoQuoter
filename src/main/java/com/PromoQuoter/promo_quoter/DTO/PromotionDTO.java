package com.PromoQuoter.promo_quoter.DTO;

import com.PromoQuoter.promo_quoter.Enums.ProductCategory;
import com.PromoQuoter.promo_quoter.Enums.PromotionType;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

@Setter
@Getter
public class PromotionDTO {
    private Long id;
    @NotNull(message = "Promotion type is required")
    private PromotionType promotionType;
    private String name;
    private String description;
    private ProductCategory targetCategory;
    private BigDecimal discountPercent;
    private Long targetProductId;
    private Integer buyX;
    private Integer getY;
    private Integer minQuantity;
    private BigDecimal discountAmount;
    private Integer bulkQuantity;
    private BigDecimal bulkDiscountPercent;

    @NotNull(message = "Priority is required")
    private Integer priority;

    private boolean isActive;
}
