package com.PromoQuoter.promo_quoter.services.Promotion;

import com.PromoQuoter.promo_quoter.DTO.CartLineDTO;
import com.PromoQuoter.promo_quoter.models.Product;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class PromotionContext {
    private List<CartLineDTO> cartItems;
    private Map<Long, Product> productMap;
    private Map<Long, BigDecimal> itemPrices;
    private Map<Long, BigDecimal> itemDiscounts;
    private String customerSegment;

    public BigDecimal getCurrentPrice(Long productId) {
        return itemPrices.getOrDefault(productId, BigDecimal.ZERO);
    }

    public void applyDiscount(Long productId, BigDecimal discount) {
        BigDecimal currentDiscount = itemDiscounts.getOrDefault(productId, BigDecimal.ZERO);
        itemDiscounts.put(productId, currentDiscount.add(discount));
    }
}
