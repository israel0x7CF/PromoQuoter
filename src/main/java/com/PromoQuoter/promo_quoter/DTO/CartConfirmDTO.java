package com.PromoQuoter.promo_quoter.DTO;

import com.PromoQuoter.promo_quoter.Enums.OrderStatus;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

@Setter
@Getter
public class CartConfirmDTO {
    private String orderId;
    private BigDecimal finalPrice;
    private String orderNumber;
    private OrderStatus status;
    private String message;
}
