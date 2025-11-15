package com.PromoQuoter.promo_quoter.services.Promotion;

import com.PromoQuoter.promo_quoter.models.Promotion;

import java.math.BigDecimal;

public interface PromotionStrategy {
    BigDecimal apply(Promotion promotion,PromotionContext promotionContext);
    boolean supports(Promotion promotion);
}
