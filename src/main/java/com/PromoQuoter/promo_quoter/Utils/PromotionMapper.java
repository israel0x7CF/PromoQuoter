package com.PromoQuoter.promo_quoter.Utils;

import com.PromoQuoter.promo_quoter.DTO.PromotionDTO;
import com.PromoQuoter.promo_quoter.models.Promotion;

public class PromotionMapper {

    // DTO → Entity
    public static Promotion toEntity(PromotionDTO dto) {
        if (dto == null) return null;

        return Promotion.builder()

                .promotionType(dto.getPromotionType())
                .targetCatagorey(dto.getTargetCategory())
                .percentOff(dto.getDiscountPercent())
                .productId(dto.getTargetProductId() != null ? dto.getTargetProductId() : 0L)
                .buyX(dto.getBuyX())
                .getY(dto.getGetY())
                .bulkQuantity(dto.getBulkQuantity())
                .bulkDiscountPercent(dto.getBulkDiscountPercent())
                .priority(dto.getPriority())
                .isActive(dto.isActive())
                .build();
    }

    // Entity → DTO
    public static PromotionDTO toDTO(Promotion entity) {
        if (entity == null) return null;

        PromotionDTO dto = new PromotionDTO();
        dto.setId(entity.getId());
        dto.setPromotionType(entity.getPromotionType());
        dto.setTargetCategory(entity.getTargetCatagorey());
        dto.setDiscountPercent(entity.getPercentOff());
        dto.setTargetProductId(entity.getProductId());
        dto.setBuyX(entity.getBuyX());
        dto.setGetY(entity.getGetY());
        dto.setBulkQuantity(entity.getBulkQuantity());
        dto.setBulkDiscountPercent(entity.getBulkDiscountPercent());
        dto.setPriority(entity.getPriority());
        dto.setActive(entity.isActive());

        // These exist in DTO but not in Entity:
        dto.setName(null);
        dto.setDescription(null);
        dto.setMinQuantity(null);
        dto.setDiscountAmount(null);

        return dto;
    }
}
