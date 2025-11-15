package com.PromoQuoter.promo_quoter.models;

import com.PromoQuoter.promo_quoter.Enums.ProductCategory;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@Entity
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Product {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private long id;
    private String productName;
    @Enumerated(EnumType.STRING)
    private ProductCategory productCategory;
    private BigDecimal price;
    private int stock;
    @Version
    private int version;

}
