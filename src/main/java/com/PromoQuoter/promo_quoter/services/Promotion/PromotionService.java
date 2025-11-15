package com.PromoQuoter.promo_quoter.services.Promotion;

import com.PromoQuoter.promo_quoter.DTO.PromotionDTO;
import com.PromoQuoter.promo_quoter.Repositories.PromotionRepository;
import com.PromoQuoter.promo_quoter.Utils.PromotionMapper;
import com.PromoQuoter.promo_quoter.models.Promotion;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class PromotionService {
    private final PromotionRepository promotionRepository;


    public PromotionService(PromotionRepository promotionRepository) {
        this.promotionRepository = promotionRepository;

    }
    public Promotion createPromotion(PromotionDTO promotionDto) {
        Promotion promotion = PromotionMapper.toEntity(promotionDto);
        return this.promotionRepository.save(promotion);
    }
    public List<Promotion> getAllPromotions() {
        return promotionRepository.findAll();
    }

    public List<Promotion> getActivePromotions() {
        return promotionRepository.findByIsActiveTrueOrderByPriorityAsc();
    }


    public Promotion getPromotionById(Long id) {
        return promotionRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Promotion not found with id: " + id
                ));
    }
}
