package com.PromoQuoter.promo_quoter.DTO;

import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Getter
@Setter
@Builder
public class OrderDto{

    private Long id;
    private String orderNumber;
    private String customerSegment;
    private BigDecimal totalAmount;
    private BigDecimal finalAmount;
    private LocalDateTime orderDate;
    private List<OrderLineDto> items;
    private String idempotencyKey;
}
