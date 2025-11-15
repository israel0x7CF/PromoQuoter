package com.PromoQuoter.promo_quoter.DTO;

import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.util.List;

@Setter
@Getter
public class CartQuoteResponseDTO {
    private List<OrderLineDto> lineItems;
    private List<AppliedPromotionDto> appliedPromotions;
    private BigDecimal subtotal;
    private BigDecimal totalDiscount;
    private BigDecimal finalTotal;
    private String quoteId;
}
