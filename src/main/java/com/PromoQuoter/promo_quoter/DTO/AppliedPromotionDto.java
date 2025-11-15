package com.PromoQuoter.promo_quoter.DTO;

import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

@Setter
@Getter
public class AppliedPromotionDto
{
    private String promotionName;
    private String description;
    private BigDecimal discountAmount;
    private String appliedTo;
}
