package com.PromoQuoter.promo_quoter;

import com.PromoQuoter.promo_quoter.Enums.ProductCategory;
import com.PromoQuoter.promo_quoter.Enums.PromotionType;
import com.PromoQuoter.promo_quoter.Repositories.PromotionRepository;
import com.PromoQuoter.promo_quoter.models.Promotion;
import com.PromoQuoter.promo_quoter.services.Promotion.BuyXGetYStrategy;
import com.PromoQuoter.promo_quoter.services.Promotion.PercentOffCategoryStrategy;
import com.PromoQuoter.promo_quoter.services.Promotion.PromotionContext;
import com.PromoQuoter.promo_quoter.services.Promotion.PromotionEngine;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class PromotionEngineTest {

    @Mock
    private PromotionRepository promotionRepository;
    @Mock private PercentOffCategoryStrategy percentStrategy;
    @Mock private BuyXGetYStrategy buyXGetYStrategy;
    @InjectMocks
    private PromotionEngine promotionEngine;

    @Test
    void applyPromotions_ActivePromotions_AppliesInPriorityOrder() {
        // Given
        Promotion promo1 = Promotion.builder()
                .id(1L)
                .promotionType(PromotionType.PERCENT_OFF_CATEGORY)
                .targetCatagorey(ProductCategory.ELECTRONICS)
                .percentOff(new BigDecimal("10.00"))
                .priority(1)
                .isActive(true)
                .build();

        Promotion promo2 = Promotion.builder()
                .id(2L)
                .promotionType(PromotionType.BUY_X_GET_Y)
                .priority(2)
                .isActive(true)
                .build();

        when(promotionRepository.findByIsActiveTrueOrderByPriorityAsc())
                .thenReturn(List.of(promo1, promo2));
        when(percentStrategy.supports(promo1)).thenReturn(true);
        when(buyXGetYStrategy.supports(promo2)).thenReturn(true);

        // When
        promotionEngine.applyPromotions(new PromotionContext());

        // Then
        verify(percentStrategy).apply(promo1, any());
        verify(buyXGetYStrategy).apply(promo2, any());
    }
}
