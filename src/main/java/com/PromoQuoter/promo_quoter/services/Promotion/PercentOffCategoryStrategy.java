package com.PromoQuoter.promo_quoter.services.Promotion;

import com.PromoQuoter.promo_quoter.Enums.PromotionType;
import com.PromoQuoter.promo_quoter.models.Product;
import com.PromoQuoter.promo_quoter.models.Promotion;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.math.RoundingMode;

@Component
public class PercentOffCategoryStrategy implements  PromotionStrategy{

    @Override
    public boolean supports(Promotion promotion) {
        return promotion.getPromotionType() == PromotionType.PERCENT_OFF_CATEGORY
                && promotion.getTargetCatagorey() !=null
                && promotion.getBulkDiscountPercent() != null;
    }
    @Override
    public BigDecimal apply(Promotion promotion, PromotionContext promotionContext) {
       BigDecimal totalDiscount = BigDecimal.ZERO;

       for (var cartItem : promotionContext.getCartItems()){
           Product product = promotionContext.getProductMap().get(cartItem.getProductId());

           if( product != null && product.getProductCategory() == promotion.getTargetCatagorey()){
               BigDecimal itemTotal = promotionContext.getCurrentPrice(product.getId())
                       .multiply(BigDecimal.valueOf(cartItem.getQuantity()));

               BigDecimal discount = itemTotal.multiply(promotion.getBulkDiscountPercent())
                       .divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP);

               promotionContext.applyDiscount(product.getId(), discount);
               totalDiscount = totalDiscount.add(discount);


           }

       }
       return  totalDiscount;
    }


}
