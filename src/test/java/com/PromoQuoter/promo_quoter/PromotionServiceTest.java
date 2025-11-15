package com.PromoQuoter.promo_quoter;

import com.PromoQuoter.promo_quoter.DTO.PromotionDTO;
import com.PromoQuoter.promo_quoter.Enums.ProductCategory;
import com.PromoQuoter.promo_quoter.Enums.PromotionType;
import com.PromoQuoter.promo_quoter.Repositories.PromotionRepository;
import com.PromoQuoter.promo_quoter.models.Promotion;
import com.PromoQuoter.promo_quoter.services.Promotion.PromotionService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class PromotionServiceTest {

    @Mock private PromotionRepository promotionRepository;
    @InjectMocks private PromotionService promotionService;

    @Test
    void createPromotion_ValidPercentOff_ReturnsPromotion() {
        // Given
        PromotionDTO dto = new PromotionDTO();
        dto.setPromotionType(PromotionType.PERCENT_OFF_CATEGORY);
        dto.setTargetCategory(ProductCategory.ELECTRONICS);
        dto.setDiscountPercent(new BigDecimal("15.00"));
        dto.setPriority(1);
        dto.setActive(true);

        when(promotionRepository.save(any(Promotion.class))).thenAnswer(inv -> inv.getArgument(0));

        // When
        Promotion result = promotionService.createPromotion(dto);

        // Then
        assertThat(result.getPromotionType()).isEqualTo(PromotionType.PERCENT_OFF_CATEGORY);
        assertThat(result.getTargetCatagorey()).isEqualTo(ProductCategory.ELECTRONICS);
        verify(promotionRepository).save(any(Promotion.class));
    }

    @Test
    void createPromotion_MissingPriority_ThrowsException() {
        // Given
        PromotionDTO dto = new PromotionDTO();
        dto.setPromotionType(PromotionType.PERCENT_OFF_CATEGORY);
        dto.setTargetCategory(ProductCategory.ELECTRONICS);
        // No priority set

        // When/Then
        ResponseStatusException exception = assertThrows(ResponseStatusException.class,
                () -> promotionService.createPromotion(dto));

        assertThat(exception.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
    }

    @Test
    void getPromotionById_NotFound_ThrowsException() {
        // Given
        when(promotionRepository.findById(1L)).thenReturn(Optional.empty());

        // When/Then
        ResponseStatusException exception = assertThrows(ResponseStatusException.class,
                () -> promotionService.getPromotionById(1L));

        assertThat(exception.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
    }
}