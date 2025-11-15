package com.PromoQuoter.promo_quoter.models;


import com.PromoQuoter.promo_quoter.Enums.ProductCategory;
import com.PromoQuoter.promo_quoter.Enums.PromotionType;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@Entity
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Promotion {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Enumerated(EnumType.STRING)
    private PromotionType promotionType;
    @Enumerated(EnumType.STRING)
    private ProductCategory targetCatagorey;
    private BigDecimal percentOff;
    private Long productId;
    private Integer buyX;
    private Integer getY;
    private Integer bulkQuantity;
    private BigDecimal bulkDiscountPercent;
    private Integer priority;
    private boolean isActive;

}
