package com.PromoQuoter.promo_quoter.DTO;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
public class CartQuoteDTO {
    @Valid
    @NotEmpty(message = "Cart items cannot be empty")
    private List<CartLineDTO> items;

    @NotNull(message = "Customer segment is required")
    private String customerSegment;
}
