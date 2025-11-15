package com.PromoQuoter.promo_quoter.Repositories;

import com.PromoQuoter.promo_quoter.Enums.ProductCategory;
import com.PromoQuoter.promo_quoter.Enums.PromotionType;
import com.PromoQuoter.promo_quoter.models.Promotion;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface PromotionRepository extends JpaRepository<Promotion, Long> {
    List<Promotion> findByIsActiveTrueOrderByPriorityAsc();

    List<Promotion> findByPromotionTypeAndIsActiveTrue(PromotionType promotionType);

    List<Promotion> findByTargetCatagoreyAndIsActiveTrue(ProductCategory targetCategory);

    List<Promotion> findByProductIdAndIsActiveTrue(Long productId);

    @Query("SELECT p FROM Promotion p WHERE p.isActive = true AND " +
            "(:productId IS NULL OR p.productId = :productId) AND " +
            "(:category IS NULL OR p.targetCatagorey = :category) AND " +
            "(:type IS NULL OR p.promotionType = :type) " +
            "ORDER BY p.priority ASC")
    List<Promotion> findActivePromotionsByFilters(
            @Param("productId") Long productId,
            @Param("category") ProductCategory category,
            @Param("type") PromotionType type);

    boolean existsByPromotionTypeAndTargetCatagoreyAndIsActiveTrue(
            PromotionType promotionType, ProductCategory targetCategory);

    boolean existsByPromotionTypeAndProductIdAndIsActiveTrue(
            PromotionType promotionType, Long productId);
}
