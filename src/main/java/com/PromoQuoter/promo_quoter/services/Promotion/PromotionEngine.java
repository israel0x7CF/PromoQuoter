package com.PromoQuoter.promo_quoter.services.Promotion;


import com.PromoQuoter.promo_quoter.DTO.AppliedPromotionDto;
import com.PromoQuoter.promo_quoter.DTO.PromotionResultDto;
import com.PromoQuoter.promo_quoter.Repositories.PromotionRepository;
import com.PromoQuoter.promo_quoter.models.Promotion;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Service
public class PromotionEngine {
    private PromotionRepository promotionRepository;
    private List<PromotionStrategy> strategyList;


    public PromotionEngine(PromotionRepository promotionRepository, List<PromotionStrategy> strategyList) {
        this.promotionRepository = promotionRepository;
        this.strategyList = strategyList;
    }

    public PromotionResultDto applyPromotions(PromotionContext promotionContext) {
        List<AppliedPromotionDto> appliedPromotions = new ArrayList<>();
        BigDecimal totalDiscount = BigDecimal.ZERO;

        List<Promotion> activePromotions = promotionRepository.findByIsActiveTrueOrderByPriorityAsc();

        for (Promotion promotion : activePromotions) {
            for (PromotionStrategy strategy : this.strategyList) {
                if (strategy.supports(promotion)) {
                    BigDecimal discount = strategy.apply(promotion, promotionContext);
                    if (discount.compareTo(BigDecimal.ZERO) > 0) {
                        AppliedPromotionDto appliedPromo = new AppliedPromotionDto();
                        appliedPromo.setPromotionName(promotion.getPromotionType().name());
                        appliedPromo.setDiscountAmount(discount);
                        appliedPromotions.add(appliedPromo);
                        totalDiscount = totalDiscount.add(discount);
                    }
                }
                break;
            }

        }

        return new PromotionResultDto(appliedPromotions, totalDiscount);

    }
}