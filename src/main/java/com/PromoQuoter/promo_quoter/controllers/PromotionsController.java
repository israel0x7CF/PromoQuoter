package com.PromoQuoter.promo_quoter.controllers;

import com.PromoQuoter.promo_quoter.DTO.ApiResponse;
import com.PromoQuoter.promo_quoter.DTO.PromotionDTO;
import com.PromoQuoter.promo_quoter.models.Product;
import com.PromoQuoter.promo_quoter.models.Promotion;
import com.PromoQuoter.promo_quoter.services.Promotion.PromotionService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/promotions")
public class PromotionsController {

    private final PromotionService promotionService;

    public PromotionsController(PromotionService promotionService) {
        this.promotionService = promotionService;
    }

    @PostMapping
    public ResponseEntity<ApiResponse<Promotion>> createPromotion(@Valid @RequestBody PromotionDTO promotionDto) {
        try {
            Promotion createdPromotion = promotionService.createPromotion(promotionDto);
            ApiResponse<Promotion> response = ApiResponse.success("promotion saved successfully", createdPromotion);
            return ResponseEntity.status(HttpStatus.CREATED).body(response);
        } catch (Exception e) {
            ApiResponse<Promotion> response = ApiResponse.error(e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }

    }
}
