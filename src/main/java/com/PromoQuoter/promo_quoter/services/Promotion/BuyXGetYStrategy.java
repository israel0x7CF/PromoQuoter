package com.PromoQuoter.promo_quoter.services.Promotion;

import com.PromoQuoter.promo_quoter.Enums.PromotionType;
import com.PromoQuoter.promo_quoter.models.Product;
import com.PromoQuoter.promo_quoter.models.Promotion;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

@Component
public class BuyXGetYStrategy implements PromotionStrategy {
    @Override
    public boolean supports(Promotion promotion) {
        return promotion.getPromotionType() == PromotionType.BUY_X_GET_Y
             && promotion.getProductId() > 0
                && promotion.getBuyX() != null
                && promotion.getGetY() != null
                && promotion.getBuyX() > 0;
    }
    @Override
    public BigDecimal apply(Promotion promotion, PromotionContext promotionContext) {
        BigDecimal totalDiscount = BigDecimal.ZERO;
        Long targetProductId = promotion.getProductId();

        var targetItem = promotionContext
                .getCartItems()
                .stream()
                .filter(item -> item.getProductId().equals(targetProductId))
                .findFirst();
        if(targetItem.isPresent()){
            var cartItem = targetItem.get();
            Product product = promotionContext.getProductMap().get(targetProductId);

            if(product != null && cartItem.getQuantity() >= promotion.getBuyX()){
                int yItems = (cartItem.getQuantity() / promotion.getBuyX()) * promotion.getGetY();
                BigDecimal discount = promotionContext.getCurrentPrice(targetProductId)
                        .multiply(BigDecimal.valueOf(yItems));

                promotionContext.applyDiscount(targetProductId, discount);
                totalDiscount = totalDiscount.add(discount);

            }

        }
        return  totalDiscount;
    }


}
