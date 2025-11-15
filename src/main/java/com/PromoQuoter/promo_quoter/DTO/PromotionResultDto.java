package com.PromoQuoter.promo_quoter.DTO;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.util.List;

@Setter
@Getter
@AllArgsConstructor
public class PromotionResultDto {

    private List<AppliedPromotionDto> appliedPromotions;
    private BigDecimal totalDiscount;
}
